package es.upm.etsiinf.triviaapp.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import es.upm.etsiinf.triviaapp.adapter.CategoryAdapter;
import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.modelData.Category;
import es.upm.etsiinf.triviaapp.modelData.Question;
import es.upm.etsiinf.triviaapp.util.QuestionDownloader;
import es.upm.etsiinf.triviaapp.util.SesionManager;

public class MainActivity extends AppCompatActivity {

    private TextView miLives;
    private SesionManager sessionManager;
    private ProgressBar progressBar;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SesionManager(this);
        miLives = findViewById(R.id.miLives);
        ListView miList = findViewById(R.id.miListaTrivia);
        Button btnCreate = findViewById(R.id.btnCrearPregunta);
        progressBar = findViewById(R.id.progressBar);

        // prueba
        List<Category> categories = new ArrayList<>();
        categories.add(new Category(9, "Ciencia", 50, Color.parseColor("#4285F4"))); // Azul
        categories.add(new Category(21, "Deportes", 32, Color.parseColor("#34A853"))); // Verde
        categories.add(new Category(11, "Cine", 50, Color.parseColor("#A142F4"))); // Morado
        categories.add(new Category(22, "Geografía", 40, Color.parseColor("#FBBC05"))); // Amarillo
        categories.add(new Category(0, "Mis preguntas", 3, Color.parseColor("#EA4335"))); // Rojo

        // conectamos el adaptador
        CategoryAdapter adapter = new CategoryAdapter(this, categories);
        miList.setAdapter(adapter);

        // al pulsar alguna categoria
        miList.setOnItemClickListener((parent, view, position, id) -> {
            Category category = categories.get(position);

            if(sessionManager.getLives() <= 0){
                Toast.makeText(this,"No te quedan vidas", Toast.LENGTH_SHORT).show();
                return;
            }
            //Por ahora preguntas usuario no se hacen
            if (category.getId() == Question.OWN_CATEGORY) {
                return;
            }

            QuestionDownloader.download(this, category.getId(), progressBar, new QuestionDownloader.OnDownloadListener() {

                @Override
                public void onSuccess(List<Question> questions) {
                    GameActivity.questionsDownloaded = questions;
                    //Intent para gameactivity
                    Intent intent = new Intent(MainActivity.this, GameActivity.class);
                    intent.putExtra("categoria_id", category.getId());
                    //le damos el nomrbe de la categoria
                    intent.putExtra("nombre_categoria", category.getNombre());
                    // y vamos a esa pantalla

                    startActivity(intent);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, "No se pudieron cargar las preguntas: " + error, Toast.LENGTH_SHORT).show();
                }
            });


        });

        // Boton crear
        btnCreate.setOnClickListener(v -> {
            Toast.makeText(this, "se abrira la pantalla para crear", Toast.LENGTH_SHORT).show();
        });
    }

    protected void onResume(){
        super.onResume();
        updateLives();
    }

    private void updateLives(){
        miLives.setText("Vidas: " + sessionManager.getLives() + "/" + SesionManager.MAX_LIVES);
    }
}