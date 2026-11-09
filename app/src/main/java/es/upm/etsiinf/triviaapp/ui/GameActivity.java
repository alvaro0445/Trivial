package es.upm.etsiinf.triviaapp.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.modelData.Question;

public class GameActivity extends AppCompatActivity {

    private TextView txtCategoria, txtPregunta;
    private Button btn1, btn2, btn3, btn4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        txtCategoria = findViewById(R.id.txtCategoriaJuego);
        txtPregunta = findViewById(R.id.txtPreguntaJuego);
        btn1 = findViewById(R.id.btnRespuesta1);
        btn2 = findViewById(R.id.btnRespuesta2);
        btn3 = findViewById(R.id.btnRespuesta3);
        btn4 = findViewById(R.id.btnRespuesta4);

        // hacemos get del intent de mainactivity
        String nombreCategoria = getIntent().getStringExtra("nombre_categoria");

        if (nombreCategoria != null) {
            txtCategoria.setText("Categoría: " + nombreCategoria);
        }

        // pregunta de prueba
        Question preguntaFalsa = new Question();

        txtPregunta.setText(" ¿cual es el símbolo quimico del oro? ");

        btn1.setText("Ag"); //correcta
        btn2.setText("Au");
        btn3.setText("Fe");
        btn4.setText("Pb");

        // botones de las respuestas
        btn1.setOnClickListener(v -> comprobarRespuesta(true));
        btn2.setOnClickListener(v -> comprobarRespuesta(false));
        btn3.setOnClickListener(v -> comprobarRespuesta(false));
        btn4.setOnClickListener(v -> comprobarRespuesta(false));
    }

    // comprobamos si es correcta la respuesta
    private void comprobarRespuesta(boolean esCorrecta) {
        if (esCorrecta) {
            Toast.makeText(this, "Correcto!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Incorrecto!", Toast.LENGTH_SHORT).show();
        }

        // aqui habrá que restar vidas o no
        finish();
    }
}