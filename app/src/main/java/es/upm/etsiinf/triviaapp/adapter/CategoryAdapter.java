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

public class CategoryAdapter extends BaseAdapter {

    private Context context;
    private List<Category> listaCategorias;

    public CategoryAdapter(Context context, List<Category> listaCategorias) {
        this.context = context;
        this.listaCategorias = listaCategorias;
    }

    public int getCount() { return listaCategorias.size(); }

    public Object getItem(int position) { return listaCategorias.get(position); }

    public long getItemId(int position) { return position; }
    static class ViewHolder {
        TextView txtNombre;
        TextView txtNumPreguntas;
        ImageView imgCategoria;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.item_category, null);

            holder = new ViewHolder();
            holder.txtNombre = convertView.findViewById(R.id.txtNombreCategoria);
            holder.txtNumPreguntas = convertView.findViewById(R.id.txtNumPreguntas);
            holder.imgCategoria = convertView.findViewById(R.id.imgCategoria);

            // guardamos las referencias dentro de la vista
            convertView.setTag(holder);
        } else {
            // si la vista ya existia la recuperamos
            holder = (ViewHolder) convertView.getTag();
        }

        // Pintamos los datos
        Category cat = listaCategorias.get(position);
        holder.txtNombre.setText(cat.getNombre());
        holder.txtNumPreguntas.setText(cat.getNumeroPreguntas() + " preguntas guardadas");
        convertView.setBackground(new ColorDrawable(cat.getColor()));

        holder.imgCategoria.setImageBitmap(cat.getImage());

        return convertView;
    }
}