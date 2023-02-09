package com.aimserve.erp.inventory.ui;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.MainActivity;
import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.adapter.ShipmentDetailRecyclerAdapter;
import com.aimserve.erp.inventory.adapter.ShipmentDetailRecyclerAdapter;
import com.aimserve.erp.inventory.databinding.FragmentShipmentDetailBinding;
import com.aimserve.erp.inventory.databinding.FragmentShipmentDetailBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.Shipment;
import com.aimserve.erp.inventory.model.ShipmentLine;
import com.aimserve.erp.inventory.model.Shipment;
import com.aimserve.erp.inventory.model.ShipmentLine;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.ArrayList;
import java.util.List;

public class ShipmentDetailFragment extends Fragment {

    private FragmentShipmentDetailBinding binding;
    private ShipmentDetailRecyclerAdapter mAdapter;
    private Integer mShipmentId;
    private Shipment mShipment;
    private List<ShipmentLine> mShipmentLines;
    private List<String> mShipmentLinesScanned;
    private EditText shipmentDetailShipmentId, shipmentDetailVendor, shipmentDetailDate;
    private TextView shipmentDetailCompleted;
    private Button buttonScan;
    private Integer scannedCnt = 0;
    private String scannedTxt, qtyTxt, locatorTxt;

    public ShipmentDetailFragment(Integer documentId) {
        super();
        mShipmentId = documentId;
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
//        ShipmentViewModel shipmentViewModel = new ViewModelProvider(this).get(ShipmentViewModel.class);
        ((MainActivity)getActivity()).toggleFragment(this);
        binding = FragmentShipmentDetailBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        shipmentDetailShipmentId = binding.alertDialogDocId;
        shipmentDetailVendor = binding.shipmentDetailVendor;
        shipmentDetailDate = binding.shipmentDetailDate;
        shipmentDetailCompleted = binding.shipmentDetailCompleted;
        buttonScan = binding.buttonScan;
        buttonScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder ad = new AlertDialog.Builder(getActivity());
                ad.setTitle("輸入 / 掃描條碼");
                View inflated = getLayoutInflater().inflate(R.layout.layout_scan_popup, null);
                inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                ad.setView(inflated);
                final EditText et = inflated.findViewById(R.id.fragmentDetailDocId);
                ad.setPositiveButton("確認", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        scannedTxt = et.getText().toString();
                        for (ShipmentLine line: mShipmentLines) {
                            if (line.getShipmentlineid().toString().equalsIgnoreCase(scannedTxt)) {
                                if (!mShipmentLinesScanned.contains(scannedTxt)) {
                                    scannedCnt++;
                                    shipmentDetailCompleted.setText("完成: " + scannedCnt + "/" + mShipmentLines.size());
                                    mShipmentLinesScanned.add(scannedTxt);
                                    mAdapter.notifyDataSetChanged();
                                }
                                toggleEdit(line);
                            }
                        }
                    }
                });
                ad.setNegativeButton("取消", (dialog, whichButton) -> dialog.cancel());
                ad.show();
            }
        });
        RecyclerView recyclerView = binding.recyclerViewDetail;
        recyclerView.addItemDecoration(new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));
        int scrollPosition = 0;
        if (recyclerView.getLayoutManager() != null) {
            scrollPosition = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.scrollToPosition(scrollPosition);
        initDataset();
        getDateset(mShipmentId);
        mAdapter = new ShipmentDetailRecyclerAdapter(this, mShipmentLines, mShipmentLinesScanned);
        recyclerView.setAdapter(mAdapter);

        return root;
    }

    private void initDataset() {
        mShipmentLines = new ArrayList<>();
        mShipmentLinesScanned = new ArrayList<>();
    }

    private void getDateset(Integer shipmentid) {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        api.getShipmentLines(shipmentid, new APIManagerInterface.GetShipmentLinesLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess(Shipment shipment, List<ShipmentLine> shipmentlines) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                shipmentDetailShipmentId.setText(shipment.getShipmentid().toString());
                shipmentDetailVendor.setText(shipment.getCustomername());
                shipmentDetailDate.setText(shipment.getShipmentdate());
                shipmentDetailCompleted.setText("完成: " + scannedCnt + "/" + mShipmentLines.size());
                mShipment = shipment;
                mShipmentLines.addAll(shipmentlines);
                mAdapter.notifyDataSetChanged();
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG);
            }
        });
    }

    private void completeDateset() {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        api.postShipmentComplete(mShipmentId, new APIManagerInterface.PostShipmentCompleteLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess() {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog("完成", true);
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog(msg, false);
            }
        });
    }

    public void submitDateset() {
        Log.d("Tree", "submitDateset");
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        try {
            api.postShipment(mShipment, new APIManagerInterface.PostShipmentLsn() {
                @Override
                public void onStart() {
                    ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
                }
                @Override
                public void onSuccess() {
                    ((MainActivity)getActivity()).toggleProgress(View.GONE);
                    completeDateset();
                }
                @Override
                public void onFailure(int statusCode, String msg) {
                    ((MainActivity)getActivity()).toggleProgress(View.GONE);
                    ((MainActivity)getActivity()).toggleDialog(msg, false);
                }
            });
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), "Exception", Toast.LENGTH_LONG).show();
        }
    }

    public void toggleEdit(ShipmentLine line) {
        AlertDialog.Builder ud = new AlertDialog.Builder(getActivity());
        ud.setTitle("修改產品");
        View inflated = getLayoutInflater().inflate(R.layout.layout_update_popup, null);
        inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        ud.setView(inflated);
        final TextView prodId = inflated.findViewById(R.id.updateDialogProductId);
        prodId.setText(line.getProductvalue().toString());
        final TextView expectQty = inflated.findViewById(R.id.updateDialogExpectQty);
        expectQty.setText(line.getExpectedqty().toString());
        final EditText qty = inflated.findViewById(R.id.updateDialogQty);
        qty.setText(line.getScanqty().toString());
        final EditText locatorId = inflated.findViewById(R.id.updateDialogLocatortId);
        locatorId.setText(line.getLocatorid().toString());
        ud.setPositiveButton("確認", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                qtyTxt = qty.getText().toString();
                locatorTxt = locatorId.getText().toString();
                line.setScanqty(Integer.parseInt(qtyTxt));
                line.setLocatorid(Integer.parseInt(locatorTxt));
                mAdapter.notifyDataSetChanged();
            }
        });
        ud.setNegativeButton("取消", (dialog1, whichButton1) -> dialog1.cancel());
        ud.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}