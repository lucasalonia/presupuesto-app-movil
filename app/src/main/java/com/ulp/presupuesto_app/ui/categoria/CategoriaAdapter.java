package com.ulp.presupuesto_app.ui.categoria;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.models.Categoria;

import java.util.List;

public class CategoriaAdapter  extends RecyclerView.Adapter<CategoriaAdapter.CategoriaViewHolder> {
    private List<Categoria> categorias;
    private Context context;
    private LayoutInflater layoutInflater;
    private OnEliminarClickListener listener;

    public CategoriaAdapter(List<Categoria> categorias, Context context, LayoutInflater layoutInflater) {
        this.categorias = categorias;
        this.context = context;
        this.layoutInflater = layoutInflater;
    }

    @NonNull
    @Override
    public CategoriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = layoutInflater.inflate(R.layout.item_categoria, parent, false);
        return new CategoriaViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoriaViewHolder holder, int position) {
        Categoria categoria = categorias.get(position);
        holder.tvNombreCategoria.setText(categoria.getNombre());
        String descripcion = categoria.getDescripcion();
        if (categoria.getDescripcion() == null || categoria.getDescripcion().isEmpty()) {
            descripcion = "Sin Descripción";
        }
        holder.tvDescripcion.setText(descripcion);
        holder.btnEliminar.setOnClickListener(v -> {
            mostrarDialogoConfirmacion(categoria);
        });
    }
    private void mostrarDialogoConfirmacion(Categoria categoria) {
        new AlertDialog.Builder(context)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar la categoría \"" + categoria.getNombre() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    if (listener != null) {
                        listener.onEliminarClick(categoria);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    public void setOnEliminarClickListener(OnEliminarClickListener listener) {
        this.listener = listener;
    }
    public void actualizarLista(List<Categoria> nuevasCategorias) {
        this.categorias = nuevasCategorias;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return categorias.size();
    }
    public interface OnEliminarClickListener {
        void onEliminarClick(Categoria categoria);
    }
    public class CategoriaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreCategoria;
        TextView tvDescripcion;
        ImageButton btnEliminar;

        public CategoriaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreCategoria = itemView.findViewById(R.id.tvNombreCategoria);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);

        }
    }
}
