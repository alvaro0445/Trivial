package es.upm.etsiinf.triviaapp.ui;

import android.content.Intent;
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
import es.upm.etsiinf.triviaapp.api.QuestionDownloader;
import es.upm.etsiinf.triviaapp.db.QuestionRepository;
import es.upm.etsiinf.triviaapp.modelData.Question;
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
    private int correct = 0;
    private int categoryId;
    private int totalInDb = 0;
    private int answeredInDb = 0;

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


        categoryId = getIntent().getIntExtra("categoria_id", -1);
        categoryName = getIntent().getStringExtra("nombre_categoria");

        if (categoryName == null) {
            categoryName = "Trivia";
        }

        if (questionsDownloaded == null || questionsDownloaded.isEmpty()) {
            Toast.makeText(this, "No questions available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        btnBack.setOnClickListener(v -> {
            finish(); // Cierra GameActivity y regresa directamente a MainActivity
        });

        if (savedInstanceState != null) {
            actualIndex = savedInstanceState.getInt("actualIndex", 0);
            correct = savedInstanceState.getInt("rights", 0);
        }
        showQuestion();

    }
    private void showQuestion(){
        if(actualIndex >= questionsDownloaded.size()){
           newQuestions();
            return;
        }

        Question actualQuestion = questionsDownloaded.get(actualIndex);

        executor.execute(() -> {
            int total = repository.getTotalCountByCategory(categoryId);
            int unanswered = repository.getUnansweredCountByCategory(categoryId);
            int answered = Math.max(0, total - unanswered);

            runOnUiThread(() -> {
                if(isFinishing() || isDestroyed()) return;
                totalInDb = total;
                answeredInDb = answered;

                int actual = Math.min(answered+1,totalInDb);
                txtCategory.setText(categoryName + " (" + actual + "/" + totalInDb + ")  Lives:" + sessionManager.getLives());
            });
        });

        txtQuestion.setText(actualQuestion.getQuestion());
        List<String> options = actualQuestion.getShuffleAnswers();
        String correct = actualQuestion.getCorrectAnswer();

        if (options.size() < 4) {
            actualIndex++;
            showQuestion();
            return;
        }

        btn1.setText(options.get(0));
        btn2.setText(options.get(1));
        btn3.setText(options.get(2));
        btn4.setText(options.get(3));

        enableBtns(true);
        // botones de las respuestas
        btn1.setOnClickListener(v -> comprobarRespuesta(actualQuestion, btn1.getText().toString(), correct));
        btn2.setOnClickListener(v -> comprobarRespuesta(actualQuestion, btn2.getText().toString(), correct));
        btn3.setOnClickListener(v -> comprobarRespuesta(actualQuestion, btn3.getText().toString(), correct));
        btn4.setOnClickListener(v -> comprobarRespuesta(actualQuestion, btn4.getText().toString(), correct));
    }

    // comprobamos si es correcta la respuesta
    private void comprobarRespuesta(Question actualQuestion,String selected, String correct) {
        long questionId = actualQuestion.getId();
        if (questionId > 0) {
            executor.execute(() -> repository.markQuestionAsAnswered(questionId));
        }
        if (selected.equals(correct)) {
            this.correct = sessionManager.incrementStreak();
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
        } else {
            sessionManager.loseLife();
            Toast.makeText(this, "Incorrect! Was: " + correct, Toast.LENGTH_SHORT).show();
            if(sessionManager.getLives() <= 0){
                int rachaFinal = sessionManager.getCurrentStreak();
                sessionManager.resetStreak();
                this.correct = rachaFinal;
                goToResult();
                return;
            }
        }

        actualIndex++;
        showQuestion();
    }

    private void newQuestions(){
        if (categoryId == Question.OWN_CATEGORY) {
            Toast.makeText(this, "¡You completed all the questions! Score: " + correct, Toast.LENGTH_LONG).show();
            goToResult();
            return;
        }

        enableBtns(false);
        txtQuestion.setText("Getting 10 more questions...");

        QuestionDownloader.download(this, categoryId, null, new QuestionDownloader.OnDownloadListener() {
            @Override
            public void onSuccess(List<Question> questions) {
                if (isFinishing() || isDestroyed()) return;
                executor.execute(() -> {
                    repository.addQuestions(questions);
                    List<Question> nextBatch = repository.getQuestionsAvailable(categoryId, 10);

                   runOnUiThread(() ->{
                       if (isFinishing() || isDestroyed()) return;
                       if (nextBatch.isEmpty()) {
                           Toast.makeText(GameActivity.this, "No new questions downloaded. Score: " + correct, Toast.LENGTH_LONG).show();
                           goToResult();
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
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(GameActivity.this, "No internet to download more. Score: " + correct, Toast.LENGTH_LONG).show();
                goToResult();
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
        executor.shutdown();
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("actualIndex", actualIndex);
        outState.putInt("correct", correct);
    }

    private void goToResult() {
        Intent intent = new Intent(GameActivity.this, ResultActivity.class);
        intent.putExtra(ResultActivity.RESPUESTAS_CORRECTAS, correct);
        startActivity(intent);
        finish();
    }
}