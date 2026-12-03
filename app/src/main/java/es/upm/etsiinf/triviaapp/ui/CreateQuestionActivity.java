package es.upm.etsiinf.triviaapp.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.db.QuestionRepository;
import es.upm.etsiinf.triviaapp.modelData.Question;

public class CreateQuestionActivity extends AppCompatActivity {
    private EditText pregunta;
    private EditText respuestaCor;
    private EditText respuestaIncor1;
    private EditText respuestaIncor2;
    private EditText respuestaIncor3;
    private Button btnGuardar;
    private Button btnCancelar;
    private QuestionRepository repositorio;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_question);

        repositorio = new QuestionRepository(this);
        pregunta = findViewById(R.id.editPreguntaPropia);
        respuestaCor = findViewById(R.id.editRespuestaCorrecta);
        respuestaIncor1 = findViewById(R.id.editIncorrecta1);
        respuestaIncor2 = findViewById(R.id.editIncorrecta2);
        respuestaIncor3 = findViewById(R.id.editIncorrecta3);
        btnGuardar = findViewById(R.id.btnGuardarPregunta);
        btnCancelar = findViewById(R.id.btnCancelarPregunta);

        btnGuardar.setOnClickListener(v -> GuardarPregunta());
        btnCancelar.setOnClickListener(v->finish());
    }
    private void GuardarPregunta(){
        String textoPregunta = pregunta.getText().toString().trim();
        String textoRespuestaCor = respuestaCor.getText().toString().trim();
        String textoRespuestaIncor1 = respuestaIncor1.getText().toString().trim();
        String textoRespuestaIncor2 = respuestaIncor2.getText().toString().trim();
        String textoRespuestaIncor3 = respuestaIncor3.getText().toString().trim();

        if(textoPregunta.isEmpty() || textoRespuestaCor.isEmpty() || textoRespuestaIncor1.isEmpty()
                || textoRespuestaIncor2.isEmpty() || textoRespuestaIncor3.isEmpty()){
            Toast.makeText(this, "Rellena todos los huecos para guardar la pregunta",Toast.LENGTH_SHORT).show();
            return;
        }
        btnGuardar.setEnabled(false);

        Question question = new Question(textoPregunta,textoRespuestaCor,textoRespuestaIncor1,textoRespuestaIncor2,textoRespuestaIncor3);
        question.setAnswered(false);

        executor.execute(() -> {
            long idInsertado = repositorio.addQuestion(question);
            runOnUiThread(()->{
                if (!isFinishing() && !isDestroyed()) {
                    if (idInsertado != -1){
                        Toast.makeText(this,"Pregunta guardada",Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    else{
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this,"Esta pregunta ya existe",Toast.LENGTH_SHORT).show();
                    }
                }

            });
        });

    }
    protected void onDestroy() {
        executor.execute(() -> {repositorio.close();});
        executor.shutdown();
        super.onDestroy();
    }
}
