package es.upm.etsiinf.triviaapp.ui;

import android.content.Intent;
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
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.upm.etsiinf.triviaapp.adapter.CategoryAdapter;
import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.db.QuestionRepository;
import es.upm.etsiinf.triviaapp.modelData.Category;
import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.util.QuestionDownloader;
import es.upm.etsiinf.triviaapp.util.SesionManager;

public class MainActivity extends AppCompatActivity {
    private static final int QUESTIONS_PER_GAME = 10;
    private TextView miLives;
    private ListView miList;
    private SesionManager sessionManager;
    private ProgressBar progressBar;
    private QuestionRepository repository;
    private CategoryAdapter adapter;
    private List<Category> categories;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final long RATE_LIMIT_MS = 5100;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        sessionManager = new SesionManager(this);
        sessionManager.refillLives();
        repository = new QuestionRepository(this);
        miLives = findViewById(R.id.miLives);
         miList = findViewById(R.id.miListaTrivia);
        Button btnCreate = findViewById(R.id.btnCrearPregunta);
        progressBar = findViewById(R.id.progressBar);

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
        }


    protected void onResume(){
        super.onResume();
        updateLives();
        howManyQuestionsLeft();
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
        miLives.setText("Vidas: " + sessionManager.getLives() + "/" + SesionManager.MAX_LIVES);
    }

    private void loadQuestions(){
        List<Category> toDownload = new ArrayList<>();
        executor.execute(() -> {
            for (Category c : categories) {
                if (c.getId() != Question.OWN_CATEGORY &&
                        repository.getUnansweredCountByCategory(c.getId()) < QUESTIONS_PER_GAME) {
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
                         });
                        scheduleNext(list,index);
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
        executor.execute(() -> {repository.close();});
        executor.shutdown();
        super.onDestroy();
    }
}