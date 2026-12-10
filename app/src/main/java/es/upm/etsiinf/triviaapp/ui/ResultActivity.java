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
            respuestasCor.setText("Correct answers: " + respuestasCorAct);
            record.setText(esNuevoRecord ? "New record!: " + recordActual :
                    "Current record: " + recordActual);

            final int recordfinal=recordActual;
            final boolean nuevoRecordFinal = esNuevoRecord;


            btnCompartir.setOnClickListener(v->{
                String estadoCompartir;
                if(nuevoRecordFinal){
                    estadoCompartir = "I'm on fire, NEW RECORD!";
                }else if ( respuestasCorAct==0){
                    estadoCompartir = "Not my day, completely jinxed!";
                }else if(respuestasCorAct >= 10){
                    estadoCompartir="Crushed it, what a streak!";
                }else{
                    estadoCompartir="Just played a round of CS2";
                }

                String textoCompartir= estadoCompartir + "\n\n" +
                        "Score this game: " +  respuestasCorAct + "\n"+
                        "My record: "+ recordfinal + "\n\n" +
                        "Bet you can't beat me!";

                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, textoCompartir);
                sendIntent.setType("text/plain");
                Intent shareIntent = Intent.createChooser(sendIntent, "Share score with: ");

                startActivity(shareIntent);
            });

            btnMenu.setOnClickListener(v -> {
                finish();
            });

        }
}
