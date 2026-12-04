package es.upm.etsiinf.triviaapp.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import es.upm.etsiinf.triviaapp.R;

public class ResultActivity extends AppCompatActivity{


    public static final String RESPUESTAS_CORRECTAS = "correct_answers";
    public static final String RECORD = "record";




        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_result);
            TextView respuestasCor = findViewById(R.id.tvAcertadas);
            TextView record = findViewById(R.id.tvRecord);
            Button btnMenu = findViewById(R.id.btnVolverMenu);
            Button btnCompartir = findViewById(R.id.btnCompartirResultado);

            int respuestasCorAct = getIntent().getIntExtra(RESPUESTAS_CORRECTAS,0);
            SharedPreferences preferences = getSharedPreferences("trivia_prefs", MODE_PRIVATE);
            int recordActual = preferences.getInt(RECORD, 0);
            boolean esNuevoRecord= false;

            if (respuestasCorAct > recordActual) {
                recordActual = respuestasCorAct;
                esNuevoRecord = true;
                SharedPreferences.Editor editor = preferences.edit();
                editor.putInt(RECORD, recordActual);
                editor.apply();
            }
            respuestasCor.setText("Preguntas acertadas: " + respuestasCorAct);
            record.setText(esNuevoRecord ? "¡Nuevo récord!: " + recordActual :
                    "Record actual: " + recordActual);

            final int recordfinal=recordActual;
            final boolean nuevoRecordFinal = esNuevoRecord;


            btnCompartir.setOnClickListener(v->{
                String estadoCompartir;
                if(nuevoRecordFinal){
                    estadoCompartir = "Estoy que me salgo, ¡NUEVO RECORD!";
                }else if ( respuestasCorAct==0){
                    estadoCompartir = "Estoy gafado, o ha sido mi día";
                }else if(respuestasCorAct >= 10){
                    estadoCompartir="Me la he marcado, vaya racha";
                }else{
                    estadoCompartir="Me he echado una partidilla al CS2";
                }

                String textoCompartir= estadoCompartir + "\n\n" +
                        "Aciertos esta partida: " +  respuestasCorAct + "\n"+
                        "Mi récord: "+ recordfinal + "\n\n" +
                        "¿A que no me superas?";

                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, textoCompartir);
                sendIntent.setType("text/plain");
                Intent shareIntent = Intent.createChooser(sendIntent, "Compartir puntuación con: ");

                startActivity(shareIntent);
            });

            btnMenu.setOnClickListener(v -> {
                finish();
            });

        }
}
