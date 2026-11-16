package es.upm.etsiinf.triviaapp.modelData;

public class Category {
    private int id;
    private String nombre;
    private int numeroPreguntas; // Para los datos de prueba
    private int color;           // Color de fondo de la tarjeta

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
}