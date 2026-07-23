package com.ulp.presupuesto_app.ui.presupuesto;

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
import com.ulp.presupuesto_app.models.Presupuesto;
import com.ulp.presupuesto_app.models.Proyeccion;

import java.util.List;

public class PresupuestoActivoAdapter extends RecyclerView.Adapter<PresupuestoActivoAdapter.PresupuestoActivoViewHolder> {
    private List<Presupuesto> presupuestosActivos;
    private Context context;
    private LayoutInflater layoutInflater;
    private OnDesactivarClickListener listener;
    private OnDetalleClickListener listenerDetalle;

    public PresupuestoActivoAdapter(List<Presupuesto> presupuestosActivos, Context context, LayoutInflater layoutInflater) {
        this.presupuestosActivos = presupuestosActivos;
        this.context = context;
        this.layoutInflater = layoutInflater;
    }

    @NonNull
    @Override
    public PresupuestoActivoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = layoutInflater.inflate(R.layout.item_presupuesto_activo, parent, false);
        return new PresupuestoActivoViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PresupuestoActivoViewHolder holder, int position) {
        Presupuesto presupuesto = presupuestosActivos.get(position);
        holder.tvNombrePresupuesto.setText(presupuesto.getNombre());

        if(presupuesto.getFechaFin() == null){
            holder.tvFechaFinActivo.setText("Sin Fecha de Fin");
        }else {
            try {

                java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault());
                java.util.Date date = inputFormat.parse(presupuesto.getFechaFin());
                java.text.SimpleDateFormat outputFormat = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
                if (date != null) {
                    holder.tvFechaFinActivo.setText("Fin: "+outputFormat.format(date));
                } else {
                    holder.tvFechaFinActivo.setText(presupuesto.getFechaFin());
                }
            } catch (Exception e) {
                holder.tvFechaFinActivo.setText(presupuesto.getFechaFin());
            }
        }
        if(presupuesto.getProyecciones().size() == 0){
            holder.tvCantidadProyecciones.setText("Sin Proyecciones");
            holder.tvBalance.setText("0");
            holder.tvEstadoAhorro.setText("Sin Estado");
            holder.tvEstadoAhorro.setBackgroundResource(R.drawable.bg_status_pill_sin_estado);
            holder.tvEstadoAhorro.setTextColor(context.getResources().getColor(R.color.white));;
        }else {
            holder.tvCantidadProyecciones.setText(presupuesto.getProyecciones().size() + " Proyecciones");
            double balance = 0.0;

            for (Proyeccion proyeccion : presupuesto.getProyecciones()) {

                if (proyeccion.isTipo()) {
                    balance += proyeccion.getMonto();
                } else {
                    balance -= proyeccion.getMonto();
                }
            }
            if(balance > 0){
                holder.tvBalance.setText("+" + balance);
                holder.tvEstadoAhorro.setText("Ahorro");
                holder.tvBalance.setTextColor(context.getResources().getColor(R.color.white));
                holder.tvEstadoAhorro.setBackgroundResource(R.drawable.bg_status_pill_ahorro);
            }else {
                holder.tvBalance.setText("-"+balance);
                holder.tvBalance.setTextColor(context.getResources().getColor(R.color.orange));
                holder.tvEstadoAhorro.setText("Desahorro");
                holder.tvEstadoAhorro.setBackgroundResource(R.drawable.bg_status_pill_desahorro);
            }

        }
        holder.btnDesactivar.setOnClickListener(v -> {
            mostrarDialogoConfirmacion(presupuesto);
        });
        holder.btnExpand.setOnClickListener(v -> {
            if (listenerDetalle != null) {
                listenerDetalle.onDetalleClick(presupuesto);
            }
        });
    }

    private void mostrarDialogoConfirmacion(Presupuesto presupuesto) {
        new AlertDialog.Builder(context)
                .setTitle("Confirmar desactivación")
                .setMessage("¿Estás seguro de que deseas desactivar el presupuesto \"" + presupuesto.getNombre() + "\"?")
                .setPositiveButton("Desactivar", (dialog, which) -> {
                    if (listener != null) {
                        listener.onDesactivarClick(presupuesto);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return presupuestosActivos.size();
    }

    public void actualizarLista(List<Presupuesto> nuevosPresupuestos) {
        this.presupuestosActivos = nuevosPresupuestos;
        notifyDataSetChanged();
    }
    public void setOnDesacativarClickListener(OnDesactivarClickListener listener) {
        this.listener = listener;
    }
    public void setOnDetalleClickListener(OnDetalleClickListener listenerDetalle) {
        this.listenerDetalle = listenerDetalle;
    }

    public interface OnDesactivarClickListener {
        //Metodos
        void onDesactivarClick(Presupuesto presupuesto);
    }

    public interface OnDetalleClickListener {
        void onDetalleClick(Presupuesto presupuesto);
    }

    public class PresupuestoActivoViewHolder extends RecyclerView.ViewHolder{
        TextView tvNombrePresupuesto;
        TextView tvFechaFinActivo;
        TextView tvCantidadProyecciones;
        TextView tvBalance;
        TextView tvEstadoAhorro;
        TextView tvDesactivar;
        ImageButton btnDesactivar;
        ImageButton btnExpand;

        public PresupuestoActivoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombrePresupuesto = itemView.findViewById(R.id.tvNombrePresupuesto);
            tvFechaFinActivo = itemView.findViewById(R.id.tvFechaFinActivo);
            tvCantidadProyecciones = itemView.findViewById(R.id.tvCantidadProyecciones);
            tvBalance = itemView.findViewById(R.id.tvBalanceIn);
            tvEstadoAhorro = itemView.findViewById(R.id.tvEstadoAhorroIn);
            tvDesactivar = itemView.findViewById(R.id.tvDesactivar);
            btnDesactivar = itemView.findViewById(R.id.btnDesactivar);
            btnExpand = itemView.findViewById(R.id.btnExpand);
        }
    }
}
