package es.upm.etsiinf.triviaapp.adapter;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import android.widget.ImageView;

import java.util.List;

import es.upm.etsiinf.triviaapp.R;
import es.upm.etsiinf.triviaapp.modelData.Category;

/**
 * Adapatador que funciona como puente entre lista de objetos y el listviw
 * de la pantalla principal

 * Extiende de BaseAdapter e implementa ViewHolder para optimizar el rendimiento
 * y reciclar las vistas durante el scroll
 */
public class CategoryAdapter extends BaseAdapter {

    //Contexto de la aplicacion para inflar layouts
    private Context context;
    //Lista de categorias que se mostrarán en el ListView
    private List<Category> listaCategorias;

    /**
     *  Constructor del adaptador:
     *
     * @param context  Contexto desde el que se instacia el adaptador
     * @param listaCategorias Colección de categorías con sus datos
     */

    public CategoryAdapter(Context context, List<Category> listaCategorias) {
        this.context = context;
        this.listaCategorias = listaCategorias;
    }

    /**
     * Indica el ListView el numero total de elementos a representar
     * @return Tamaño de la lista de categorías
     */
    public int getCount() { return listaCategorias.size(); }

    /**
     * Devuekve ek objeto asociado a una posición concreta de la lista
     * @param position índíce de la fila seleccionada
     * @return Objeto correspondiente a esa posición
     */
    public Object getItem(int position) { return listaCategorias.get(position); }

    /**
     * Devuelve el identificador único de fila para el ListView
     * @param position  Indice de la fila
     * @return La propia posicion como identificador
     */
    public long getItemId(int position) { return position; }


    /**
     * Clase auxiñiar ViewHolder que alamcena las referencias a las vistas internas de cada fila
     * evitando llamadas repetidas
     */
    static class ViewHolder {
        TextView txtNombre;
        TextView txtNumPreguntas;
        ImageView imgCategoria;
    }

    /**
     * Construye o reusa la vista de una fila y rellena con datos de la categoria
     * @param position Posicion del elemento dentro de la lsita
     * @param convertView Vista reciclada de una fila que salió de la pantalala
     * @param parent Contenedor padre al que pertenece la fila
     * @return Vista ya configurada lista para dibujarse en pantalla
     */
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        //Si no existe vista reciclable, inflamos el layout desde XMl e inicializamos el ViewHolder
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.item_category, null);

            holder = new ViewHolder();
            holder.txtNombre = convertView.findViewById(R.id.txtNombreCategoria);
            holder.txtNumPreguntas = convertView.findViewById(R.id.txtNumPreguntas);
            holder.imgCategoria = convertView.findViewById(R.id.imgCategoria);

            // Guardamos las referencias dentro de la vista
            convertView.setTag(holder);
        } else {
            // Si la vista ya existia la recuperamos
            holder = (ViewHolder) convertView.getTag();
        }

        // Obtenemos la categoria correspondiente y volcamos sus datos en la interfaz
        Category cat = listaCategorias.get(position);
        holder.txtNombre.setText(cat.getNombre());
        holder.txtNumPreguntas.setText(cat.getNumeroPreguntas() + " preguntas guardadas");
        convertView.setBackground(new ColorDrawable(cat.getColor()));
        holder.imgCategoria.setImageBitmap(cat.getImage());

        return convertView;
    }
}