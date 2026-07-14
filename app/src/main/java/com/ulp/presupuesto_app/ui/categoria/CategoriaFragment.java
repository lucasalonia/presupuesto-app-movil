package com.ulp.presupuesto_app.ui.categoria;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.ulp.presupuesto_app.R;
import com.ulp.presupuesto_app.databinding.FragmentCategoriaBinding;

public class CategoriaFragment extends Fragment {

    private CategoriaViewModel mViewModel;
    private FragmentCategoriaBinding b;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentCategoriaBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(CategoriaViewModel.class);

        return (b.getRoot());
    }



}