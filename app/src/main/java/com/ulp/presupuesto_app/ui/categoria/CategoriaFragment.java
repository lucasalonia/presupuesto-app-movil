package com.ulp.presupuesto_app.ui.categoria;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.ulp.presupuesto_app.databinding.FragmentCategoriaBinding;
import com.ulp.presupuesto_app.ui.dialogs.ErroresHttpDialog;
import com.ulp.presupuesto_app.ui.dialogs.EsperaDialog;

import java.util.ArrayList;

public class CategoriaFragment extends Fragment {

    private CategoriaViewModel vm;
    private FragmentCategoriaBinding b;
    private CategoriaAdapter categoriaAdapter;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentCategoriaBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(CategoriaViewModel.class);
        categoriaAdapter = new CategoriaAdapter(new ArrayList<>(), getContext(), getLayoutInflater());

        categoriaAdapter.setEliminarClickListener(categoria -> {
            vm.eliminarCategoria(categoria.getId());
        });

        GridLayoutManager glm = new GridLayoutManager(getContext(), 1, GridLayoutManager.VERTICAL, false);
        b.rvCategorias.setLayoutManager(glm);
        b.rvCategorias.setAdapter(categoriaAdapter);

        b.etNombreCategoria.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                b.tvErrorNombre.setVisibility(View.INVISIBLE);
            }
        });

        b.btnGuardarCategoria.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.crearCategoria(b.etNombreCategoria.getText().toString(), b.etDescripcionCategoria.getText().toString());
            }
        });

        vm.getCategorias().observe(getViewLifecycleOwner(), categorias -> {
            categoriaAdapter.actualizarLista(categorias);
        });
        vm.getCargandoMutable().observe(getViewLifecycleOwner(), cargando -> {
            EsperaDialog.adminDialog(cargando,getActivity());
        });
        vm.getCategoriaCreada().observe(getViewLifecycleOwner(), exitoso -> {
            b.etNombreCategoria.setText("");
            b.etDescripcionCategoria.setText("");
            b.tvErrorNombre.setVisibility(View.INVISIBLE);
            vm.listarCategorias();
        });
        vm.getAdvertenciaNombre().observe(getViewLifecycleOwner(), mensaje -> {
            b.tvErrorNombre.setVisibility(View.VISIBLE);
            b.tvErrorNombre.setText(mensaje);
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
        vm.listarCategorias();
        return (b.getRoot());
    }

}