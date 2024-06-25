package com.aimserve.erp.inventory.ui;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.aimserve.erp.inventory.MainActivity;
import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
//        HomeViewModel homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        ((MainActivity)getActivity()).toggleFragment(this);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
//        final TextView textView = binding.textHome;
//        homeViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);
        binding.buttonReceipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                transaction.add(R.id.nav_host_fragment, new ReceiptFragment(), "ReceiptFragment");
                transaction.addToBackStack("ReceiptFragment");
                transaction.commit();
//                Navigation.findNavController(view).navigate(R.id.nav_receipt);
            }
        });
        binding.buttonShipment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                transaction.add(R.id.nav_host_fragment, new ShipmentFragment(), "ShipmentFragment");
                transaction.addToBackStack("ShipmentFragment");
                transaction.commit();
//                Navigation.findNavController(view).navigate(R.id.nav_shipment);
            }
        });
        binding.buttonMovement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                transaction.add(R.id.nav_host_fragment, new MovementFragment(), "MovementFragment");
                transaction.addToBackStack("MovementFragment");
                transaction.commit();
//                Navigation.findNavController(view).navigate(R.id.nav_movement);
            }
        });
        binding.buttonStocktake.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                transaction.add(R.id.nav_host_fragment, new StockTakeFragment(), "StockTakeFragment");
                transaction.addToBackStack("StockTakeFragment");
                transaction.commit();
//                Navigation.findNavController(view).navigate(R.id.nav_stocktake);
            }
        });
        return root;
    }

    public void handleKeyEvent(KeyEvent event) {

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}