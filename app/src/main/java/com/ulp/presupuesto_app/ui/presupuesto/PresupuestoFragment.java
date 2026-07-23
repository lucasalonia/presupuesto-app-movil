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

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.databinding.FragmentPresupuestoBinding;
import com.ulp.presupuesto_app.ui.dialogs.ErroresHttpDialog;
import com.ulp.presupuesto_app.ui.dialogs.EsperaDialog;

import java.util.ArrayList;

public class PresupuestoFragment extends Fragment {

    private PresupuestoViewModel vm;
    private FragmentPresupuestoBinding b;
    private PresupuestoActivoAdapter adapterPresupuestoActivo;
    private PresupuestoInactivoAdapter adapterPresupuestoInactivo;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentPresupuestoBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(PresupuestoViewModel.class);

        adapterPresupuestoActivo = new PresupuestoActivoAdapter(new ArrayList<>(), getContext(), getLayoutInflater());
        adapterPresupuestoInactivo = new PresupuestoInactivoAdapter(new ArrayList<>(), getContext(), getLayoutInflater());

        GridLayoutManager glm = new GridLayoutManager(getContext(), 1, GridLayoutManager.VERTICAL, false);
        GridLayoutManager glmInactivo = new GridLayoutManager(getContext(), 1, GridLayoutManager.VERTICAL, false);

        adapterPresupuestoActivo.setOnDesacativarClickListener(presupuesto -> {
            vm.desactivarPresupuesto(presupuesto.getId());
        });
        adapterPresupuestoInactivo.setOnActivarClickListener(presupuesto -> {
            vm.activarPresupuesto(presupuesto.getId());
        });
        adapterPresupuestoActivo.setOnDetalleClickListener(presupuesto -> {
            Navigation.findNavController(b.getRoot()).navigate(R.id.action_presupuestoFragment_to_presupuestoDetalleFragment);
        });



        b.rvAnteriores.setLayoutManager(glmInactivo);
        b.rvAnteriores.setAdapter(adapterPresupuestoInactivo);
        b.rvActivos.setLayoutManager(glm);
        b.rvActivos.setAdapter(adapterPresupuestoActivo);



        b.btnNuevoPresupuesto.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_presupuestoFragment_to_presupuestoNuevoFragment));

        vm.getPresupuestosMutable().observe(getViewLifecycleOwner(), presupuestos -> {
            b.tvActivosCount.setText(""+presupuestos.size());
            adapterPresupuestoActivo.actualizarLista(presupuestos);
        });
        vm.getPresupuestosInactivosMutable().observe(getViewLifecycleOwner(), presupuestos -> {
            adapterPresupuestoInactivo.actualizarLista(presupuestos);
        });
        vm.getCargandoMutable().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean cargando) {
                EsperaDialog.adminDialog(cargando,getActivity());
            }
        });
        vm.getMensajeErrorGenerico().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String s) {
                Toast.makeText(getContext(), s, Toast.LENGTH_SHORT).show();
            }
        });
        vm.getCodigoErrorHttpCliente().observe(getViewLifecycleOwner(), mensaje -> {
            ErroresHttpDialog.mostarDialogCliente(requireActivity(), mensaje);
        });
        vm.getCodigoErrorHttpServidor().observe(getViewLifecycleOwner(), mensaje -> {
            ErroresHttpDialog.mostarDialogServidor(requireActivity(), mensaje);
        });

        vm.listarPresupuestosActivos();
        vm.listarPresupuestosInactivos();


        return b.getRoot();
    }



}