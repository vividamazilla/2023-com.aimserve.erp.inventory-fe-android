package com.aimserve.erp.inventory.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.aimserve.erp.inventory.MainActivity;
import com.aimserve.erp.inventory.databinding.FragmentMovementBinding;

public class MovementFragment extends Fragment {

    private FragmentMovementBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
//        MovementViewModel movementViewModel = new ViewModelProvider(this).get(MovementViewModel.class);
        ((MainActivity)getActivity()).toggleFragment(this);

        binding = FragmentMovementBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textMovement;
//        movementViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}