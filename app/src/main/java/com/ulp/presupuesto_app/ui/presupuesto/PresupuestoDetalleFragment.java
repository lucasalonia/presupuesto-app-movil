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

import com.ulp.presupuesto_app.databinding.FragmentPresupuestoDetalleBinding;

public class PresupuestoDetalleFragment extends Fragment {

    private PresupuestoDetalleViewModel vm;
    private FragmentPresupuestoDetalleBinding b;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentPresupuestoDetalleBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(PresupuestoDetalleViewModel.class);

        b.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).popBackStack();
            }
        });

        return b.getRoot();
    }

}