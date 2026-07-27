package com.ulp.presupuesto_app.ui.presupuesto;

import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.databinding.FragmentPresupuestoDetalleBinding;
import com.ulp.presupuesto_app.models.Presupuesto;
import com.ulp.presupuesto_app.ui.dialogs.EditarDescripcionDialog;
import com.ulp.presupuesto_app.ui.dialogs.ErroresHttpDialog;
import com.ulp.presupuesto_app.ui.dialogs.EsperaDialog;
import com.ulp.presupuesto_app.ui.proyeccion.ProyeccionAdapter;

import java.util.ArrayList;

public class PresupuestoDetalleFragment extends Fragment {

    private PresupuestoDetalleViewModel vm;
    private FragmentPresupuestoDetalleBinding b;
    private ProyeccionAdapter adapterProyeccionIngresos;
    private ProyeccionAdapter adapterProyeccionEgresos;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentPresupuestoDetalleBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(PresupuestoDetalleViewModel.class);
        adapterProyeccionIngresos = new ProyeccionAdapter(new ArrayList<>(), getContext(), getLayoutInflater());
        adapterProyeccionEgresos = new ProyeccionAdapter(new ArrayList<>(), getContext(), getLayoutInflater());
        GridLayoutManager glmIngreso = new GridLayoutManager(getContext(), 1, GridLayoutManager.VERTICAL, false);
        GridLayoutManager glmEgreso = new GridLayoutManager(getContext(), 1, GridLayoutManager.VERTICAL, false);

        b.rvIngresos.setLayoutManager(glmIngreso);
        b.rvIngresos.setAdapter(adapterProyeccionIngresos);
        b.rvEgresos.setLayoutManager(glmEgreso);
        b.rvEgresos.setAdapter(adapterProyeccionEgresos);

        // 0. Setup, antes de cualquier click: le paso al Adapter QUÉ hacer cuando confirme un borrado.
        //    Esta lambda todavía no se ejecuta acá, solo queda GUARDADA en el campo "listener" del Adapter
        //    (ver paso 2 en ProyeccionAdapter). El Fragment es el único que sabe que "confirmar" = "vm.eliminarProyeccion(...)".
        adapterProyeccionIngresos.setEliminarClickListener(proyeccion -> vm.eliminarProyeccion(proyeccion.getId()));
        adapterProyeccionEgresos.setEliminarClickListener(proyeccion -> vm.eliminarProyeccion(proyeccion.getId()));


        b.btnAgregarProyeccion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Bundle bundleIdPresupuesto = new Bundle();
                bundleIdPresupuesto.putInt("idPresupuesto", Integer.parseInt(b.tvIdPresupuestoDetalle.getText().toString()));
                Navigation.findNavController(v).navigate(R.id.action_presupuestoDetalleFragment_to_proyeccionNuevoFragment, bundleIdPresupuesto);
            }
        });

        b.btnBack.setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        b.btnDescripcionDetalle.setOnClickListener(v -> mostrarDialogoEditarDescripcion());
        b.btnEliminarPresupuesto.setOnClickListener(v -> mostrarDialogoConfirmacionEliminarPresupuesto());

        vm.getCargandoMutable().observe(getViewLifecycleOwner(), cargando -> EsperaDialog.adminDialog(cargando, getActivity()));
        vm.getMensajeErrorGenerico().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
            }
        });
        vm.getCodigoErrorHttpCliente().observe(getViewLifecycleOwner(), mensaje ->
                ErroresHttpDialog.mostarDialogCliente(requireActivity(), mensaje));
        vm.getCodigoErrorHttpServidor().observe(getViewLifecycleOwner(), mensaje ->
                ErroresHttpDialog.mostarDialogServidor(requireActivity(), mensaje));

        vm.getPresupuestoMutable().observe(getViewLifecycleOwner(), presupuesto -> {
            b.tvNombrePDetalle.setText(presupuesto.getNombre());
            b.tvCuentaPPDetalle.setText(presupuesto.getProyecciones().size() + " proyecciones");
            b.tvFechaInicioDetalle.setText(presupuesto.getFechaInicio());
            b.tvFechaFinDetalle.setText(presupuesto.getFechaFin());
            b.tvDescripcionDetalle.setText(presupuesto.getDescripcion());
            b.tvIdPresupuestoDetalle.setText(presupuesto.getId()+"");
        });
        vm.getBalanceMutable().observe(getViewLifecycleOwner(), balance -> b.tvBalancePDetalle.setText(balance));
        vm.getTotalIngresosMutable().observe(getViewLifecycleOwner(), total -> b.tvIngresos.setText(total));
        vm.getTotalEgresosMutable().observe(getViewLifecycleOwner(), total -> b.tvEgresos.setText(total));
        vm.getEstadoMutable().observe(getViewLifecycleOwner(), estado -> b.tvEstado.setText(estado));
        vm.getColorBalanceMutable().observe(getViewLifecycleOwner(), color -> b.tvBalancePDetalle.setTextColor(getResources().getColor(color)));
        vm.getColorEstadoMutable().observe(getViewLifecycleOwner(), color -> b.tvEstado.setTextColor(getResources().getColor(color)));
        vm.getBgEstadoDrawableMutable().observe(getViewLifecycleOwner(), drawable -> b.tvEstado.setBackgroundResource(drawable));

        vm.getProyeccionIngresoMutable().observe(getViewLifecycleOwner(), proyeccion -> {
            adapterProyeccionIngresos.actualizarLista(proyeccion);
        });
        vm.getProyeccionEgresoMutable().observe(getViewLifecycleOwner(), proyeccion -> {
            adapterProyeccionEgresos.actualizarLista(proyeccion);
        });
        vm.getPresupuestoEliminado().observe(getViewLifecycleOwner(), eliminado ->
                Navigation.findNavController(b.getRoot()).navigate(R.id.action_presupuestoDetalleFragment_to_presupuestoFragment));


        vm.cargarPresupuestoBundle(getArguments());

        return b.getRoot();
    }

    private void mostrarDialogoEditarDescripcion() {
        Presupuesto presupuesto = vm.getPresupuestoMutable().getValue();
        if (presupuesto == null) {
            return;
        }

        EditarDescripcionDialog.mostrar(requireContext(), getLayoutInflater(), presupuesto.getDescripcion(), nuevaDescripcion -> vm.actualizarDescripcion(nuevaDescripcion));
    }

    private void mostrarDialogoConfirmacionEliminarPresupuesto() {
        Presupuesto presupuesto = vm.getPresupuestoMutable().getValue();
        if (presupuesto == null) {
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar el presupuesto \"" + presupuesto.getNombre() + "\"? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> vm.eliminarPresupuesto())
                .setNegativeButton("Cancelar", null)
                .show();
    }

}