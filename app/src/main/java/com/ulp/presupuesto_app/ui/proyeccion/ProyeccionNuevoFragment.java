package com.ulp.presupuesto_app.ui.proyeccion;

import androidx.lifecycle.Observer;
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

import com.google.android.material.chip.Chip;
import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.databinding.FragmentProyeccionNuevoBinding;
import com.ulp.presupuesto_app.models.Categoria;
import com.ulp.presupuesto_app.ui.dialogs.ErroresHttpDialog;
import com.ulp.presupuesto_app.ui.dialogs.EsperaDialog;

public class ProyeccionNuevoFragment extends Fragment {

    private ProyeccionNuevoViewModel vm;
    private FragmentProyeccionNuevoBinding b;

    public static ProyeccionNuevoFragment newInstance() {
        return new ProyeccionNuevoFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(ProyeccionNuevoViewModel.class);
        b = FragmentProyeccionNuevoBinding.inflate(inflater, container, false);

        b.btnBack.setOnClickListener(v -> Navigation.findNavController(v).popBackStack());
        b.btnTipoIngreso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.seleccionDeTipo(true);

            }
        });
        b.btnTipoEgreso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.seleccionDeTipo(false);
            }
        });
        b.btnGuardarProyeccion.setOnClickListener(v -> {
            String nombre = b.etNombreProyeccion.getText().toString();
            String descripcion = b.etDescripcionProyeccion.getText().toString();
            String montoTexto = b.etMontoProyeccion.getText().toString();
            int categoriaId = b.chipGroupCategorias.getCheckedChipId();
            double monto= b.etMontoProyeccion.getText().toString().isEmpty() ? 0 : Double.parseDouble(montoTexto);

            vm.crearProyeccion(nombre, monto, categoriaId, descripcion);
        });

        vm.getBgTipoIngresoMutable().observe(getViewLifecycleOwner(), bg -> b.btnTipoIngreso.setBackgroundResource(bg));
        vm.getBgTipoEgresoMutable().observe(getViewLifecycleOwner(), bg -> b.btnTipoEgreso.setBackgroundResource(bg));
        vm.getColorTipoIngresoMutable().observe(getViewLifecycleOwner(), color -> b.btnTipoIngreso.setTextColor(getResources().getColor(color)));
        vm.getColorTipoEgresoMutable().observe(getViewLifecycleOwner(), color -> b.btnTipoEgreso.setTextColor(getResources().getColor(color)));

        vm.getCargandoMutable().observe(getViewLifecycleOwner(), cargando -> EsperaDialog.adminDialog(cargando, getActivity()));
        vm.getCodigoErrorHttpCliente().observe(getViewLifecycleOwner(), mensaje -> ErroresHttpDialog.mostarDialogCliente(requireActivity(), mensaje));
        vm.getCodigoErrorHttpServidor().observe(getViewLifecycleOwner(), mensaje -> ErroresHttpDialog.mostarDialogServidor(requireActivity(), mensaje));
        vm.getMensajeErrorGenerico().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
            }
        });
        vm.getAdvertenciaNombre().observe(getViewLifecycleOwner(), mensaje -> {
            b.tvErrorNombre.setVisibility(View.VISIBLE);
            b.tvErrorNombre.setText(mensaje);
        });
        vm.getAdvertenciaMonto().observe(getViewLifecycleOwner(), mensaje -> {
            b.tvErrorMonto.setVisibility(View.VISIBLE);
            b.tvErrorMonto.setText(mensaje);
        });
        vm.getProyeccionCreada().observe(getViewLifecycleOwner(), exitosa -> Navigation.findNavController(b.getRoot()).popBackStack());

        cargarChipsCategorias();
        vm.listarCategorias();
        vm.captarIdPresupuesto(getArguments());
        return b.getRoot();
    }


    public void cargarChipsCategorias(){
        vm.getCategoriasMutable().observe(getViewLifecycleOwner(), categorias -> {
            b.chipGroupCategorias.removeAllViews();
            for (Categoria categoria : categorias) {
                Chip chip = new Chip(requireContext());
                chip.setText(categoria.getNombre());
                chip.setChipStrokeWidth(4f);
                chip.setChipStrokeColorResource(R.color.brand);
                chip.setChipBackgroundColorResource(R.color.white);
                chip.setTextColor(getResources().getColor(R.color.brand));
                chip.setId(categoria.getId());
                chip.setCheckable(true);
                b.chipGroupCategorias.addView(chip);
            }
        });
    }


}
