package es.upm.etsiinf.triviaapp.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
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

public class CreateQuestionActivity extends AppCompatActivity {

    private TextView tvTitulo;
    private EditText pregunta;
    private EditText respuestaCor;
    private EditText respuestaIncor1;
    private EditText respuestaIncor2;
    private EditText respuestaIncor3;
    private Button btnGuardar;
    private Button btnCancelar;
    private Button btnBorrar;

    private QuestionRepository repositorio;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Question preguntaEditando = null;
    private ArrayAdapter<Question> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_question);

        repositorio = new QuestionRepository(this);
        tvTitulo = findViewById(R.id.tvTituloFormPregunta);
        pregunta = findViewById(R.id.editPreguntaPropia);
        respuestaCor = findViewById(R.id.editRespuestaCorrecta);
        respuestaIncor1 = findViewById(R.id.editIncorrecta1);
        respuestaIncor2 = findViewById(R.id.editIncorrecta2);
        respuestaIncor3 = findViewById(R.id.editIncorrecta3);
        btnGuardar = findViewById(R.id.btnGuardarPregunta);
        btnCancelar = findViewById(R.id.btnCancelarPregunta);
        btnBorrar = findViewById(R.id.btnBorrarPregunta);

        ListView lvMisPreguntas = findViewById(R.id.lvMisPreguntas);
        adapter = new ArrayAdapter<>(this,android.R.layout.simple_list_item_1);
        lvMisPreguntas.setAdapter(adapter);


        btnGuardar.setOnClickListener(v -> GuardarPregunta());
        btnBorrar.setOnClickListener(v -> borrarActual());
        btnCancelar.setOnClickListener(v -> {
            if(preguntaEditando != null) limpiar();
            else finish();
        });

        lvMisPreguntas.setOnItemClickListener((parent, view, pos, id) -> cargarEnFormulario(adapter.getItem(pos)));

        cargarMisPreguntas();
    }

    private void cargarMisPreguntas(){
        executor.execute(() -> {
            List<Question> propias = repositorio.getAllByCategory(Question.OWN_CATEGORY);
            runOnUiThread(() -> {
                if(isFinishing() || isDestroyed()) return;
                adapter.clear();
                adapter.addAll(propias);
            });
        });
    }

    private void cargarEnFormulario(Question q) {
        if (q == null) return;
        preguntaEditando = q;
        tvTitulo.setText("Editar pregunta");
        pregunta.setText(q.getQuestion());
        respuestaCor.setText(q.getCorrectAnswer());
        respuestaIncor1.setText(q.getIncorrect(0));
        respuestaIncor2.setText(q.getIncorrect(1));
        respuestaIncor3.setText(q.getIncorrect(2));
        btnGuardar.setText("Actualizar pregunta");
        btnBorrar.setVisibility(View.VISIBLE);
    }

    private void limpiar() {
        preguntaEditando = null;
        tvTitulo.setText("Crear pregunta");
        pregunta.setText("");
        respuestaCor.setText("");
        respuestaIncor1.setText("");
        respuestaIncor2.setText("");
        respuestaIncor3.setText("");
        btnGuardar.setText("Guardar pregunta");
        btnBorrar.setVisibility(View.GONE);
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


        executor.execute(() -> {
            boolean ok;
            if(preguntaEditando==null){
                Question q = new Question(textoPregunta,textoRespuestaCor,textoRespuestaIncor1,textoRespuestaIncor2,textoRespuestaIncor3);
                q.setAnswered(false);
                ok=repositorio.addQuestion(q) != -1;
            }else{
                preguntaEditando.setQuestion(textoPregunta);
                preguntaEditando.setCorrectAnswer(textoRespuestaCor);
                ArrayList<String> incr= new ArrayList<>();
                incr.add(textoRespuestaIncor1);
                incr.add(textoRespuestaIncor2);
                incr.add(textoRespuestaIncor3);

                preguntaEditando.setIncorrectAnswers(incr);
                ok = repositorio.updateQuestion(preguntaEditando);
            }


                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    btnGuardar.setEnabled(true);
                    Toast.makeText(this, ok ? "Guardado" : "Error o pregunta duplicada", Toast.LENGTH_SHORT).show();
                    if (ok) {
                        limpiar();
                        cargarMisPreguntas();
                    }
                });
        });
    }

    public void borrarActual(){
        if(preguntaEditando == null) return;
        long id = preguntaEditando.getId();
        executor.execute(()-> {
            boolean borrada = repositorio.deleteQuestion(id);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if(borrada){
                    Toast.makeText(this,"Pregunta borrada",Toast.LENGTH_SHORT).show();
                    limpiar();
                    cargarMisPreguntas();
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
