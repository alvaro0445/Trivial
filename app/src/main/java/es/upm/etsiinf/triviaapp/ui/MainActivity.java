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
        ListView miLista = findViewById(R.id.miListaTrivia);
        Button btnCrear = findViewById(R.id.btnCrearPregunta);
        progressBar = findViewById(R.id.progressBar);

        // prueba
        List<Category> categorias = new ArrayList<>();
        categorias.add(new Category(9, "Ciencia", 50, Color.parseColor("#4285F4"))); // Azul
        categorias.add(new Category(21, "Deportes", 32, Color.parseColor("#34A853"))); // Verde
        categorias.add(new Category(11, "Cine", 50, Color.parseColor("#A142F4"))); // Morado
        categorias.add(new Category(22, "Geografía", 40, Color.parseColor("#FBBC05"))); // Amarillo
        categorias.add(new Category(0, "Mis preguntas", 3, Color.parseColor("#EA4335"))); // Rojo

        // conectamos el adaptador
        CategoryAdapter adapter = new CategoryAdapter(this, categorias);
        miLista.setAdapter(adapter);

        // al pulsar alguna categoria
        miLista.setOnItemClickListener((parent, view, position, id) -> {
            Category categoriaSeleccionada = categorias.get(position);

            //Intent para gameactivity
            Intent intent = new Intent(MainActivity.this, GameActivity.class);

            //le damos el nomrbe de la categoria
            intent.putExtra("nombre_categoria", categoriaSeleccionada.getNombre());

            // y vamos a esa pantalla
            startActivity(intent);
        });

        // Boton crear
        btnCrear.setOnClickListener(v -> {
            //sessionManager.loseLife();
            //updateLives();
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