package es.upm.etsiinf.triviaapp.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import es.upm.etsiinf.triviaapp.adapter.CategoryAdapter;
import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.modelData.Category;

public class MainActivity extends AppCompatActivity {

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView miLista = findViewById(R.id.miListaTrivia);
        Button btnCrear = findViewById(R.id.btnCrearPregunta);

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

        // Boton crear
        btnCrear.setOnClickListener(v -> {
            Toast.makeText(this, "se abrira la pantalla para crear", Toast.LENGTH_SHORT).show();
        });
    }
}