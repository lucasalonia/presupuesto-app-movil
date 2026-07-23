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
import com.ulp.presupuesto_app.models.Presupuesto;
import com.ulp.presupuesto_app.models.Proyeccion;

import java.util.List;

public class PresupuestoInactivoAdapter extends RecyclerView.Adapter<PresupuestoInactivoAdapter.PresupuestoInactivoViewHolder> {
    private List<Presupuesto> presupuestosInactivos;
    private Context context;
    private LayoutInflater layoutInflater;
    private OnActivarClickListener listener;

    public PresupuestoInactivoAdapter(List<Presupuesto> presupuestosActivos, Context context, LayoutInflater layoutInflater) {
        this.presupuestosInactivos = presupuestosActivos;
        this.context = context;
        this.layoutInflater = layoutInflater;
    }

    @NonNull
    @Override
    public PresupuestoInactivoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = layoutInflater.inflate(R.layout.item_presupuesto_historico, parent, false);
        return new PresupuestoInactivoAdapter.PresupuestoInactivoViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PresupuestoInactivoViewHolder holder, int position) {
        Presupuesto presupuesto = presupuestosInactivos.get(position);
        holder.tvNombrePresupuestoHis.setText(presupuesto.getNombre());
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
                holder.tvBalance.setTextColor(context.getResources().getColor(R.color.white));
                holder.tvEstadoAhorro.setText("Ahorro");
                holder.tvEstadoAhorro.setBackgroundResource(R.drawable.bg_status_pill_ahorro);
            }else {
                holder.tvBalance.setText("-"+balance);
                holder.tvBalance.setTextColor(context.getResources().getColor(R.color.orange));
                holder.tvEstadoAhorro.setText("Desahorro");
                holder.tvEstadoAhorro.setBackgroundResource(R.drawable.bg_status_pill_desahorro);
                holder.tvEstadoAhorro.setTextColor(context.getResources().getColor(R.color.white));
            }

        }

        holder.btnActivar.setOnClickListener(v -> {
            mostrarDialogoConfirmacion(presupuesto);
        });
    }

    private void mostrarDialogoConfirmacion(Presupuesto presupuesto) {
        new AlertDialog.Builder(context)
                .setTitle("Confirmar activación")
                .setMessage("¿Estás seguro de que deseas activar el presupuesto \"" + presupuesto.getNombre() + "\"?")
                .setPositiveButton("Activar", (dialog, which) -> {
                    if (listener != null) {
                        listener.onActivarClick(presupuesto);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return presupuestosInactivos.size();
    }
    public void actualizarLista(List<Presupuesto> nuevosPresupuestos) {
        this.presupuestosInactivos = nuevosPresupuestos;
        notifyDataSetChanged();
    }
    public void setOnActivarClickListener(OnActivarClickListener listener) {
        this.listener = listener;
    }

    public interface OnActivarClickListener {
        void onActivarClick(Presupuesto presupuesto);
    }

    public class PresupuestoInactivoViewHolder extends RecyclerView.ViewHolder{
        TextView tvNombrePresupuestoHis;
        TextView tvCantidadProyecciones;
        TextView tvBalance;
        TextView tvEstadoAhorro;
        ImageButton btnActivar;


        public PresupuestoInactivoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombrePresupuestoHis = itemView.findViewById(R.id.tvNombrePresupuestoHis);
            tvCantidadProyecciones = itemView.findViewById(R.id.tvCuentaProyecciones);
            tvBalance = itemView.findViewById(R.id.tvBalanceIn);
            tvEstadoAhorro = itemView.findViewById(R.id.tvEstadoAhorroIn);
            btnActivar = itemView.findViewById(R.id.btnActivar);

        }
    }
}
