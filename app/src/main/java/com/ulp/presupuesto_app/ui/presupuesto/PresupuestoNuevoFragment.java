package com.ulp.presupuesto_app.ui.presupuesto;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.databinding.FragmentPresupuestoNuevoBinding;
import com.ulp.presupuesto_app.ui.dialogs.ErroresHttpDialog;
import com.ulp.presupuesto_app.ui.dialogs.EsperaDialog;
import com.ulp.presupuesto_app.ui.dialogs.SelectorFechaDialog;

public class PresupuestoNuevoFragment extends Fragment {

    private PresupuestoNuevoViewModel vm;
    private FragmentPresupuestoNuevoBinding b;
    private String fechaInicioIso;
    private String fechaFinIso;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentPresupuestoNuevoBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(PresupuestoNuevoViewModel.class);

        b.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_presupuestoNuevoFragment_to_presupuestoFragment);
            }
        });

        b.etNombrePresupuesto.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    b.tvErrorNombre.setVisibility(View.INVISIBLE);
                }
            }
        });

        b.btnFechaInicio.setOnClickListener(v -> {
            b.tvErrorFecha.setVisibility(View.INVISIBLE);
            SelectorFechaDialog.mostrar(getContext(), b.tvFechaInicio, fechaIso -> fechaInicioIso = fechaIso);
        });

        b.btnFechaFin.setOnClickListener(v -> {
            b.tvErrorFecha.setVisibility(View.INVISIBLE);
            SelectorFechaDialog.mostrar(getContext(), b.tvFechaFin, fechaIso -> fechaFinIso = fechaIso);
        });

        b.btnGuardarPresupuesto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.crearPresupuesto(b.etNombrePresupuesto.getText().toString(), b.etDescripcionPresupuesto.getText().toString(), fechaInicioIso, fechaFinIso);
            }
        });

        vm.getCargandoMutable().observe(getViewLifecycleOwner(), cargando -> {
            EsperaDialog.adminDialog(cargando, getActivity());
        });

        vm.getPresupuestoCreado().observe(getViewLifecycleOwner(), exitoso -> {
            Navigation.findNavController(b.getRoot()).navigate(R.id.action_presupuestoNuevoFragment_to_presupuestoFragment);
        });

        vm.getAdvertenciaNombre().observe(getViewLifecycleOwner(), mensaje -> {
            b.tvErrorNombre.setVisibility(View.VISIBLE);
            b.tvErrorNombre.setText(mensaje);
        });

        vm.getAdvertenciaFecha().observe(getViewLifecycleOwner(), mensaje -> {
            b.tvErrorFecha.setVisibility(View.VISIBLE);
            b.tvErrorFecha.setText(mensaje);
        });

        vm.getCodigoErrorHttpCliente().observe(getViewLifecycleOwner(), mensaje -> {
            ErroresHttpDialog.mostarDialogCliente(requireActivity(), mensaje);
        });
        vm.getCodigoErrorHttpServidor().observe(getViewLifecycleOwner(), mensaje -> {
            ErroresHttpDialog.mostarDialogServidor(requireActivity(), mensaje);
        });

        vm.getMensajeErrorGenerico().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
            }
        });

        return b.getRoot();
    }

}
