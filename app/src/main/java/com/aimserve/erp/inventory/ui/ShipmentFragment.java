package com.aimserve.erp.inventory.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.MainActivity;
import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.adapter.ShipmentRecyclerAdapter;
import com.aimserve.erp.inventory.databinding.FragmentShipmentBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.Shipment;

import java.util.ArrayList;
import java.util.List;

public class ShipmentFragment extends Fragment {

    private FragmentShipmentBinding binding;
    private ShipmentRecyclerAdapter mAdapter;
    private List<Shipment> mShipments;
    private String scannedTxt;
    private AlertDialog mDialog;
    private boolean supressEdit = false;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        ((MainActivity)getActivity()).toggleFragment(this);
        binding = FragmentShipmentBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        RecyclerView recyclerView = binding.recyclerView;
        Button buttonScan = binding.buttonScan;
        buttonScan.setOnClickListener(view -> {
            AlertDialog.Builder ad = new AlertDialog.Builder(getActivity());
            ad.setTitle("輸入 / 掃描條碼");
            View inflated = getLayoutInflater().inflate(R.layout.layout_scan_popup, null);
            inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            ad.setView(inflated);
            final EditText et = inflated.findViewById(R.id.fragmentDetailDocId);
            et.setOnKeyListener((view1, keyCode, event) -> {
                if(keyCode == KeyEvent.KEYCODE_DEL){
                    supressEdit = true;
                    et.setText("");
                    supressEdit = false;
                }
                return false;
            });
            et.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
                @Override
                public void afterTextChanged(Editable editable) {
                    if (supressEdit) return;
                    scannedTxt = et.getText().toString();
                    for (Shipment shipment: mShipments) {
                        if (shipment.getDocumentno().equalsIgnoreCase(scannedTxt)) {
                            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                            transaction.replace(R.id.nav_host_fragment, new ShipmentDetailFragment(shipment.getShipmentid()));
                            transaction.commit();
                            mDialog.dismiss();
                            return;
                        }
                    }
                }
            });
            ad.setPositiveButton("確認", (dialog, whichButton) -> {
                scannedTxt = et.getText().toString();
                for (Shipment shipment: mShipments) {
                    if (shipment.getDocumentno().equalsIgnoreCase(scannedTxt)) {
                        FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                        transaction.replace(R.id.nav_host_fragment, new ShipmentDetailFragment(shipment.getShipmentid()));
                        transaction.commit();
                        return;
                    } else {
                        ((MainActivity)getActivity()).toggleDialog("找不到單號", false);
                    }
                }
                ((MainActivity)getActivity()).toggleDialog("找不到單號", false);
            });
            ad.setNegativeButton("取消", (dialog, whichButton) -> dialog.cancel());
            mDialog = ad.show();
        });
        recyclerView.addItemDecoration(new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));
        int scrollPosition = 0;
        if (recyclerView.getLayoutManager() != null) {
            scrollPosition = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.scrollToPosition(scrollPosition);
        initDataset();
        getDateset();
        mAdapter = new ShipmentRecyclerAdapter(getActivity(), mShipments);
        recyclerView.setAdapter(mAdapter);

        return root;
    }

    private void initDataset() {
        mShipments = new ArrayList<>();
    }

    private void getDateset() {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        api.getShipments(new APIManagerInterface.GetShipmentsLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess(List<Shipment> shipments) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                mShipments.addAll(shipments);
                mAdapter.notifyDataSetChanged();
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}