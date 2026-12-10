package es.upm.etsiinf.triviaapp.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.upm.etsiinf.triviaapp.adapter.CategoryAdapter;
import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.api.QuestionDownloader;
import es.upm.etsiinf.triviaapp.db.QuestionRepository;
import es.upm.etsiinf.triviaapp.modelData.Category;
import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.util.SesionManager;
import es.upm.etsiinf.triviaapp.api.RetrofitClient;
import es.upm.etsiinf.triviaapp.util.ImageStorageUtils;

import okhttp3.ResponseBody;        // para la respuesta de http
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private static final int QUESTIONS_PER_GAME = 10;
    private TextView miLives;
    private TextView miTimer;
    private ListView miList;
    private SesionManager sessionManager;
    private ProgressBar progressBar;
    private QuestionRepository repository;
    private CategoryAdapter adapter;
    private List<Category> categories;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final int REQUEST_NOTIFICATIONS = 100;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            updateLives();
            mainHandler.postDelayed(this, 1000); // cada segundo se actualiza el tiempo
        }
    };
    private static final long RATE_LIMIT_MS = 5100;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        sessionManager = new SesionManager(this);
        repository = new QuestionRepository(this);
        miLives = findViewById(R.id.miLives);
        miTimer = findViewById(R.id.miTimer);
        miList = findViewById(R.id.miListaTrivia);
        Button btnCreate = findViewById(R.id.btnCrearPregunta);
        progressBar = findViewById(R.id.progressBar);

        //sessionManager.refillLives();

        // prueba
        categories = new ArrayList<>();
        categories.add(new Category(9, "Ciencia", 0, Color.parseColor("#4285F4"))); // Azul
        categories.add(new Category(21, "Deportes", 0, Color.parseColor("#34A853"))); // Verde
        categories.add(new Category(11, "Cine", 0, Color.parseColor("#A142F4"))); // Morado
        categories.add(new Category(22, "Geografía", 0, Color.parseColor("#FBBC05"))); // Amarillo
        categories.add(new Category(23, "Historia", 0, Color.parseColor("#F4511E")));    // Naranja
        categories.add(new Category(12, "Música", 0, Color.parseColor("#E91E63")));      // Rosa
        categories.add(new Category(15, "Videojuegos", 0, Color.parseColor("#00ACC1"))); // Cian
        categories.add(new Category(27, "Animales", 0, Color.parseColor("#8BC34A")));
        categories.add(new Category(Question.OWN_CATEGORY, "Mis preguntas", 0, Color.parseColor("#EA4335"))); // Rojo

        // conectamos el adaptador
        adapter = new CategoryAdapter(this, categories);
        miList.setAdapter(adapter);

        loadQuestions();
        loadImages();

        // al pulsar alguna categoria
        miList.setOnItemClickListener((parent, view, position, id) -> {
                    Category category = categories.get(position);

                    if (sessionManager.getLives() <= 0) {
                        Toast.makeText(this, "No te quedan vidas", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    play(category);

            });
        btnCreate.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,CreateQuestionActivity.class);
            startActivity(intent);
        });

        pedirPermisoNotificaciones();

        }


    protected void onResume(){
        super.onResume();
        updateLives();
        howManyQuestionsLeft();
        mainHandler.postDelayed(timerRunnable, 1000);   // cada vez que entramos en pantalla principal actualizamos el temporizador
    }

    @Override
    protected void onPause() {
        super.onPause();
        mainHandler.removeCallbacks(timerRunnable);
    }


    private void howManyQuestionsLeft(){
               executor.execute(() -> {
                   for(Category c : categories){
                       int cnt = repository.getTotalCountByCategory(c.getId());
                        c.setNumeroPreguntas(cnt);
                   }
                   runOnUiThread(() -> {
                       if (!isFinishing() && !isDestroyed()) {
                           adapter.notifyDataSetChanged();
                       }

                   });
               });
    }
    private void updateLives(){
        int lives = sessionManager.getLives();
        miLives.setText("Vidas: " + lives + "/" + SesionManager.MAX_LIVES);

        if(lives == SesionManager.MAX_LIVES) {
            miTimer.setText("Vidas al máximo");
        } else {
            long seconds = sessionManager.getRemainingTime() / 1000;
            long hours = seconds/3600;
            long minutes = (seconds%3600) /60;
            seconds = seconds%60;

            miTimer.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
        }
    }

    private void loadQuestions(){
        List<Category> toDownload = new ArrayList<>();
        executor.execute(() -> {
            for (Category c : categories) {
                if (c.getId() != Question.OWN_CATEGORY &&
                        repository.getUnansweredCountByCategory(c.getId()) == 0) {
                    toDownload.add(c);
                }
            }
            if (!toDownload.isEmpty()) {
                runOnUiThread(() -> downloadNextCategory(toDownload, 0));
            }
        });
    }

    private void downloadNextCategory(List<Category> list, int index) {
        if (isFinishing() || isDestroyed()) return;

        if (index >= list.size()) {
            progressBar.setVisibility(View.GONE);
            miList.setEnabled(true);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        miList.setEnabled(false);

        Category current = list.get(index);
        QuestionDownloader.download(
                MainActivity.this,
                current.getId(),
                null,
                new QuestionDownloader.OnDownloadListener() {
                    @Override
                    public void onSuccess(List<Question> questions) {
                        if (isFinishing() || isDestroyed()) return;
                        executor.execute(() -> {
                            repository.addQuestions(questions);
                            howManyQuestionsLeft();
                            runOnUiThread(() -> scheduleNext(list, index));
                         });
                    }

                    @Override
                    public void onError(String mensajeError) {
                        executor.execute(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            scheduleNext(list, index);
                        });
                    }
                }
        );
    }
    private void scheduleNext(List<Category> list, int index) {
        boolean esLaUltima = index + 1 >= list.size();
        mainHandler.postDelayed(
                () -> downloadNextCategory(list, index + 1),
                esLaUltima ? 0 : RATE_LIMIT_MS
        );
    }

    private void play(Category category){
        progressBar.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            List<Question> questionsAvailable = repository.getQuestionsAvailable(category.getId(), QUESTIONS_PER_GAME);

            if(questionsAvailable.isEmpty()){
                if(repository.resetPlayable(category.getId())>0){
                    questionsAvailable = repository.getQuestionsAvailable(category.getId(), QUESTIONS_PER_GAME);
                }
            }
            List<Question> finalQuestionsAvailable = questionsAvailable;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                if (finalQuestionsAvailable.isEmpty()) {
                    Toast.makeText(this, "No hay preguntas disponibles en esta categoría", Toast.LENGTH_SHORT).show();
                    return;
                }
                launchGameActivity(category, finalQuestionsAvailable);
            });
        });
    }
    private void launchGameActivity(Category category, List<Question> questions) {
        GameActivity.questionsDownloaded = questions;

        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        intent.putExtra("categoria_id", category.getId());
        intent.putExtra("nombre_categoria", category.getNombre());
        startActivity(intent);
    }

    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        executor.shutdown();
        super.onDestroy();
    }

    private void downloadImages(List<Category> list) {
        for (Category c : list) {
            try {
                String url = "id/" + getPicsumIdForCategory(c.getId()) + "/400/300";

                Response<ResponseBody> response =
                        RetrofitClient.imageService.download(url).execute();

                if (response.isSuccessful() && response.body() != null) {
                    try (ResponseBody body = response.body()) {
                        Bitmap image = BitmapFactory.decodeStream(body.byteStream());

                        if (image != null) {
                            String path = ImageStorageUtils.saveImage(this, image, c.getId());

                            if (path != null) {
                                repository.saveCategoryImage(c.getId(), path);
                            }

                            runOnUiThread(() -> {
                                if (!isFinishing() && !isDestroyed()) {
                                    c.setImage(image);
                                    adapter.notifyDataSetChanged();
                                }
                            });
                        }
                    }
                } else if (response.errorBody() != null) {
                    response.errorBody().close();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void loadImages() {
        List<Category> toDownload = new ArrayList<>();

        executor.execute(() -> {
            for (Category c : categories) {
                String path = repository.getCategoryImagePath(c.getId());
                Bitmap image = ImageStorageUtils.loadImage(this, path);

                if (image == null) {
                    toDownload.add(c);
                } else {
                    runOnUiThread(() -> {
                        if(!isFinishing() && !isDestroyed()) {
                            c.setImage(image);
                            adapter.notifyDataSetChanged();
                        }
                    });
                }
            }

            if (!toDownload.isEmpty()) {
                downloadImages(toDownload);
            }
        });
    }

    private int getPicsumIdForCategory(int categoryId) {
        switch (categoryId) {
            case 9:  return 444; // Ciencia (libros)
            case 21: return 73;   // Deportes (beisbol)
            case 11: return 250;  // Cine (cámara vintage)
            case 22: return 11;   // Geografía (paisaje natural)
            case 23: return 142;  // Historia (edificio guapo)
            case 12: return 453;  // Música (guitarra)
            case 15: return 96;   // Videojuegos (mando de consola)
            case 27: return 237;  // Animales (perro)
            case Question.OWN_CATEGORY:
            default: return 885;  // Mis preguntas (cuaderno y portátil)
        }
    }


    private void pedirPermisoNotificaciones() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
    }

    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATIONS) {
            if (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "No te avisaremos cuando recuperes las vidas", Toast.LENGTH_SHORT).show();
            }
        }
    }
}