package es.upm.etsiinf.triviaapp.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.db.QuestionRepository;
import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.util.QuestionDownloader;
import es.upm.etsiinf.triviaapp.util.SesionManager;

public class GameActivity extends AppCompatActivity {

    public static List<Question> questionsDownloaded = new ArrayList<>();
    private TextView txtCategory, txtQuestion;
    private Button btn1, btn2, btn3, btn4, btnBack;

    private SesionManager sessionManager;
    private QuestionRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private String categoryName;
    private int actualIndex = 0;
    private int rights = 0;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        sessionManager = new SesionManager(this);
        repository = new QuestionRepository(this);
        txtCategory = findViewById(R.id.txtCategoriaJuego);
        txtQuestion = findViewById(R.id.txtPreguntaJuego);
        btn1 = findViewById(R.id.btnRespuesta1);
        btn2 = findViewById(R.id.btnRespuesta2);
        btn3 = findViewById(R.id.btnRespuesta3);
        btn4 = findViewById(R.id.btnRespuesta4);
        btnBack = findViewById(R.id.btnVolverCategorias);


        categoryId = getIntent().getIntExtra("categoria_id", 9);
        categoryName = getIntent().getStringExtra("nombre_categoria");

        if (categoryName == null) {
            categoryName = "Trivia";
        }

        if (questionsDownloaded == null || questionsDownloaded.isEmpty()) {
            Toast.makeText(this, "No hay preguntas disponibles", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        btnBack.setOnClickListener(v -> {
            finish(); // Cierra GameActivity y regresa directamente a MainActivity
        });

        showQuestion();

    }
    private void showQuestion(){
        if(actualIndex >= questionsDownloaded.size()){
           newQuestions();
            return;
        }

        Question actualQuestion = questionsDownloaded.get(actualIndex);

        txtCategory.setText(categoryName + "(" + (actualIndex + 1) + "/" + questionsDownloaded.size() + ") · Vidas: " + sessionManager.getLives());
        txtQuestion.setText(actualQuestion.getQuestion());

        List<String> options = actualQuestion.getShuffleAnswers();
        String correct = actualQuestion.getCorrectAnswer();

        btn1.setText(options.get(0));
        btn2.setText(options.get(1));
        btn3.setText(options.get(2));
        btn4.setText(options.get(3));

        enableBtns(true);
        // botones de las respuestas
        btn1.setOnClickListener(v -> comprobarRespuesta(btn1.getText().toString(),correct));
        btn2.setOnClickListener(v -> comprobarRespuesta(btn2.getText().toString(),correct));
        btn3.setOnClickListener(v -> comprobarRespuesta(btn3.getText().toString(),correct));
        btn4.setOnClickListener(v -> comprobarRespuesta(btn4.getText().toString(),correct));
    }

    // comprobamos si es correcta la respuesta
    private void comprobarRespuesta(String selected, String correct) {
        if (selected.equals(correct)) {
            rights++;
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
        } else {
            sessionManager.loseLife();
            Toast.makeText(this, "Incorrect! Was: " + correct, Toast.LENGTH_SHORT).show();
            if(sessionManager.getLives() <= 0){
                Toast.makeText(this,"You ran out of lives! You got " +rights+ " rigth",Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        actualIndex++;
        showQuestion();
    }

    private void newQuestions(){
        enableBtns(false);
        txtQuestion.setText("Getting 10 more questions...");

        QuestionDownloader.download(this, categoryId, null, new QuestionDownloader.OnDownloadListener() {
            @Override
            public void onSuccess(List<Question> questions) {
                executor.execute(() -> {
                    repository.addQuestions(questions);
                    List<Question> nextBatch = repository.getQuestionsAvailable(categoryId, 10);

                   runOnUiThread(() ->{
                       if (isFinishing() || isDestroyed()) return;
                       if (nextBatch.isEmpty()) {
                           Toast.makeText(GameActivity.this, "No llegaron preguntas nuevas. Aciertos: " + rights, Toast.LENGTH_LONG).show();
                           finish();
                       } else {
                           questionsDownloaded = nextBatch;
                           actualIndex = 0;
                           showQuestion();
                       }
                   });
                });

            }

            @Override
            public void onError(String mensajeError) {
                Toast.makeText(GameActivity.this, "No conexion to download more. Rights: " + rights, Toast.LENGTH_LONG).show();                finish();
            }
        });
    }

    private void enableBtns(boolean enabled){
        btn1.setEnabled(enabled);
        btn2.setEnabled(enabled);
        btn3.setEnabled(enabled);
        btn4.setEnabled(enabled);

    }
    @Override
    protected void onDestroy() {
        executor.execute(() -> repository.close());
        executor.shutdown();
        super.onDestroy();
    }
}