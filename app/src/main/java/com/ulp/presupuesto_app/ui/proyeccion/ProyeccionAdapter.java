package com.ulp.presupuesto_app.ui.proyeccion;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.models.Proyeccion;

import java.util.List;

public class ProyeccionAdapter extends RecyclerView.Adapter<ProyeccionAdapter.ProyeccionAdapterViewHolder> {
    private List<Proyeccion> proyecciones;

    private Context context;
    private LayoutInflater layoutInflater;
    private EliminarClickListener listener;

    public ProyeccionAdapter(List<Proyeccion> proyecciones, Context context, LayoutInflater layoutInflater) {
        this.proyecciones = proyecciones;
        this.context = context;
        this.layoutInflater = layoutInflater;
    }

    @NonNull
    @Override
    public ProyeccionAdapter.ProyeccionAdapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = layoutInflater.inflate(R.layout.item_proyeccion, parent, false);
        return new ProyeccionAdapter.ProyeccionAdapterViewHolder(itemView);
    }
    @Override
    public void onBindViewHolder(@NonNull ProyeccionAdapter.ProyeccionAdapterViewHolder holder, int position) {
        Proyeccion proyeccion = proyecciones.get(position);
        holder.tvNombreItemProyeccion.setText(proyeccion.getNombre());
        if(proyeccion.isTipo()){
            holder.tvMontoItemProyeccion.setText("+" + proyeccion.getMonto());
            holder.tvSubinfo.setText(proyeccion.getDescripcion()+" · "+proyeccion.getTipoProyeccion());
            holder.tvMontoItemProyeccion.setTextColor(context.getResources().getColor(R.color.green));
            holder.iconBgImage.setImageResource(R.drawable.ic_door_back);

        }else {
            holder.tvMontoItemProyeccion.setText("-" + proyeccion.getMonto());
            holder.tvSubinfo.setText(proyeccion.getDescripcion()+" · "+proyeccion.getTipoProyeccion());
            holder.tvMontoItemProyeccion.setTextColor(context.getResources().getColor(R.color.red));
            holder.iconBgImage.setImageResource(R.drawable.ic_door_open);
        }
        // 3. Se ejecuta UNA VEZ POR CADA fila que RecyclerView dibuja/recicla.
        //    "proyeccion" es la variable de la línea 41 (proyecciones.get(position)): queda
        //    "atrapada" (capturada) dentro de esta lambda, por eso cada tacho de cada fila
        //    ya sabe a cuál Proyeccion pertenece sin comparar posiciones a mano.
        //    Acá TODAVÍA no se llama al listener del paso 0 — solo se abre el diálogo (paso 4).
        holder.btnEliminarProyeccion.setOnClickListener(v -> mostrarDialogoConfirmacion(proyeccion));
    }
    @Override
    public int getItemCount() {
        return proyecciones.size();
    }

    public void actualizarLista(List<Proyeccion> nuevasProyecciones) {
        this.proyecciones = nuevasProyecciones;
        notifyDataSetChanged();
    }

    // 2. Este método es el que RECIBE la lambda que el Fragment armó en el paso 0
    //    y la guarda en el campo "listener" (línea 25). Antes de este momento, "listener" es null.
    //    De acá en más, "listener" ES literalmente "proyeccion -> vm.eliminarProyeccion(proyeccion.getId())".
    public void setEliminarClickListener(EliminarClickListener listener) {
        this.listener = listener;
    }

    // 4. Se dispara al tocar el tacho (viene del paso 3). Solo pregunta, todavía no borra nada.
    //    Usa "context" (guardado desde el constructor) para poder mostrar el AlertDialog.
    private void mostrarDialogoConfirmacion(Proyeccion proyeccion) {
        new AlertDialog.Builder(context)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar \"" + proyeccion.getNombre() + "\"?")
                // 5. Recién ACÁ, si el usuario toca "Eliminar", se ejecuta el "listener" guardado en el paso 2.
                //    Esto es lo mismo que ejecutar la lambda original del paso 0:
                //    vm.eliminarProyeccion(proyeccion.getId())  <- esto es lo que termina corriendo.
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    if (listener != null) {
                        listener.onEliminarClick(proyeccion);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // 1. El "contrato": define la FORMA que tiene que tener cualquier lambda que le pasen
    //    a setEliminarClickListener (paso 2). Por eso la lambda del paso 0 (proyeccion -> ...)
    //    encaja acá: recibe una Proyeccion y no devuelve nada, igual que este método.
    public interface EliminarClickListener {
        void onEliminarClick(Proyeccion proyeccion);
    }

    public class ProyeccionAdapterViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreItemProyeccion;
        TextView tvSubinfo;
        TextView tvMontoItemProyeccion;
        ImageView iconBgImage;
        ImageButton btnEliminarProyeccion;

        public ProyeccionAdapterViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreItemProyeccion = itemView.findViewById(R.id.tvNombreItemProyeccion);
            tvSubinfo = itemView.findViewById(R.id.tvSubinfo);
            tvMontoItemProyeccion = itemView.findViewById(R.id.tvMontoItemProyeccion);
            iconBgImage = itemView.findViewById(R.id.iconBgImage);
            btnEliminarProyeccion = itemView.findViewById(R.id.btnEliminarProyeccion);
        }
    }
}
