package com.aimserve.erp.inventory.ui;

import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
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
import com.aimserve.erp.inventory.constants.AppConstants;
import com.aimserve.erp.inventory.databinding.FragmentShipmentDetailBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.Shipment;
import com.aimserve.erp.inventory.model.ShipmentLine;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ShipmentDetailFragment extends Fragment {

    private FragmentShipmentDetailBinding binding;
    private ShipmentDetailRecyclerAdapter mAdapter;
    private Integer mShipmentId;
    private Shipment mShipment;
    private List<ShipmentLine> mShipmentLines;
    private List<String> mShipmentLinesScanned;
    private HashMap<String, LocatorLine> mLocators;
    private EditText shipmentDetailShipmentId, shipmentDetailVendor, shipmentDetailDate;
    private TextView shipmentDetailCompleted;
    private Button buttonScan;
    private AlertDialog alertDialog;
    private Integer scannedCnt = 0, locatorId = 0;
    private String scannedTxt, qtyTxt;
    private boolean supressEdit = false;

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
        shipmentDetailShipmentId = binding.shipmentDetailDocId;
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
                            if (line.getProductvalue().equalsIgnoreCase(scannedTxt)) {
                                if (!mShipmentLinesScanned.contains(scannedTxt.toLowerCase(Locale.ROOT))) {
                                    scannedCnt++;
                                    shipmentDetailCompleted.setText("完成: " + scannedCnt + "/" + mShipmentLines.size());
                                    mShipmentLinesScanned.add(scannedTxt.toLowerCase(Locale.ROOT));
                                    mAdapter.notifyDataSetChanged();
                                }
                                toggleEdit(line);
                                return;
                            }
                        }
                        ((MainActivity)getActivity()).toggleDialog("找不到產品", false);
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
        mAdapter = new ShipmentDetailRecyclerAdapter(this, mShipmentLines, mShipmentLinesScanned, mLocators);
        recyclerView.setAdapter(mAdapter);

        return root;
    }

    private void initDataset() {
        mShipmentLines = new ArrayList<>();
        mShipmentLinesScanned = new ArrayList<>();
        mLocators = new HashMap<>();
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(AppConstants.APP_SHAREDPREF, getActivity().MODE_PRIVATE);
        String j = sharedPreferences.getString(AppConstants.APP_SHAREDPREF_LOCATORS_JSON, "[]");
        try {
            List<LocatorLine> _locators = new ObjectMapper().readValue(j, new TypeReference<List<LocatorLine>>(){});
            for (LocatorLine locator: _locators) {
                mLocators.put(locator.getLocatorvalue(), locator);
                mLocators.put(locator.getLocatorid().toString(), locator);
            }
        } catch (IOException e) {
            ((MainActivity)getActivity()).toggleDialog(e.getLocalizedMessage(), false);
            e.printStackTrace();
        }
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
                shipmentDetailShipmentId.setText(shipment.getDocumentno());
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
        locatorId = line.getLocatorid();
        AlertDialog.Builder ud = new AlertDialog.Builder(getActivity());
        ud.setTitle("修改產品");
        View inflated = getLayoutInflater().inflate(R.layout.layout_update_popup, null);
        inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        ud.setView(inflated);
        final TextView prodId = inflated.findViewById(R.id.updateDialogProductId);
        prodId.setText(line.getProductvalue());
        final TextView expectQty = inflated.findViewById(R.id.updateDialogExpectQty);
        expectQty.setText(line.getExpectedqty().toString());
        final EditText qty = inflated.findViewById(R.id.updateDialogQty);
        qty.setText(line.getScanqty().toString());
        final EditText locatorValue = inflated.findViewById(R.id.updateDialogLocatortValue);
        locatorValue.setText(mLocators.get(line.getLocatorid().toString()).getLocatorvalue());
        locatorValue.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL){
                supressEdit = true;
                locatorValue.setText("");
                supressEdit = false;
            }
            return false;
        });
        locatorValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }
            @Override
            public void afterTextChanged(Editable editable) {
                if (supressEdit) return;
                locatorId = 0;
                String locatorIdStr = editable.toString();
                if (locatorIdStr.length() != 0) {
                    try {
                        Integer.parseInt(editable.toString());
                    } catch (NumberFormatException e) {
                        return;
                    }
                    if (mLocators.containsKey(locatorIdStr)) {
                        locatorId =  Integer.parseInt(editable.toString());
                        supressEdit = true;
                        locatorValue.setText(mLocators.get(locatorIdStr).getLocatorvalue());
                        supressEdit = false;
                        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).requestFocus();
                    }
                } else {
                    ((MainActivity)getActivity()).toggleDialog("位置輸入錯誤", false);
                    locatorId = 0;
                    locatorValue.setText(mLocators.get(line.getLocatorid().toString()).getLocatorvalue());
                }
            }
        });
        ud.setPositiveButton("確認", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                if (locatorId != 0) {
                    line.setLocatorid(locatorId);
                } else {
                    ((MainActivity)getActivity()).toggleDialog("找不到該位置數據", false);
                    return;
                }
                qtyTxt = qty.getText().toString();
                line.setScanqty(Integer.parseInt(qtyTxt));
                mAdapter.notifyDataSetChanged();
            }
        });
        ud.setNegativeButton("取消", (dialog1, whichButton1) -> dialog1.cancel());
        alertDialog = ud.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}