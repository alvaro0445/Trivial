package es.upm.etsiinf.triviaapp.modelData;

import android.graphics.Bitmap;

public class Category {
    private int id;
    private String nombre;
    private int numeroPreguntas; // Para los datos de prueba
    private int color;           // Color de fondo de la tarjeta

    private Bitmap image;   // para las imagenes
    private int imageId;

    public Category(int id, String nombre, int numeroPreguntas, int color) {
        this.id = id;
        this.nombre = nombre;
        this.numeroPreguntas = numeroPreguntas;
        this.color = color;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public int getNumeroPreguntas() { return numeroPreguntas; }
    public int getColor() { return color; }
    public void setNumeroPreguntas(int n){
        numeroPreguntas=n;
    }

    public Bitmap getImage() {
        return image;
    }
    public int getImageId() { return imageId; }

    public void setImage(Bitmap image) {
        this.image = image;
    }
}