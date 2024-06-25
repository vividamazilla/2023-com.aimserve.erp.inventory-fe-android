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
import com.aimserve.erp.inventory.constants.KeyConstants;
import com.aimserve.erp.inventory.databinding.FragmentShipmentDetailBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.ProductLine;
import com.aimserve.erp.inventory.model.ReceiptLine;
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
    private RecyclerView recyclerView;
    private Integer mShipmentId;
    private Shipment mShipment;
    private List<ShipmentLine> mShipmentLines;
    private List<String> mShipmentLinesScanned;
    private HashMap<String, LocatorLine> mLocators;
    private HashMap<String, ProductLine> mProducts;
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
                et.setOnKeyListener(new View.OnKeyListener() {
                    @Override
                    public boolean onKey(View v, int keyCode, KeyEvent event) {
                        if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                            supressEdit = true;
                            et.setText("");
                            supressEdit = false;
                        }
                        if(keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP){
                            scannedTxt = et.getText().toString();
                            for (ShipmentLine line: mShipmentLines) {
                                if (line.getProductvalue().equalsIgnoreCase(scannedTxt)) {
                                    if (!mShipmentLinesScanned.contains(scannedTxt.toLowerCase(Locale.ROOT))) {
                                        scannedCnt++;
                                        shipmentDetailCompleted.setText("完成: " + scannedCnt + "/" + mShipmentLines.size());
                                        mShipmentLinesScanned.add(scannedTxt.toLowerCase(Locale.ROOT));
                                        mAdapter.notifyDataSetChanged();
                                    }
                                    toggleEdit(line, false);
                                    return true;
                                }
                            }
                            ((MainActivity)getActivity()).toggleDialog("找不到產品", false);
                        }
                        return false;
                    }
                });
                ad.setNegativeButton("確認", new DialogInterface.OnClickListener() {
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
                                toggleEdit(line, false);
                                return;
                            }
                        }
                        ((MainActivity)getActivity()).toggleDialog("找不到產品", false);
                    }
                });
                ad.setPositiveButton("取消", (dialog, whichButton) -> dialog.cancel());
                ad.show();
                et.requestFocus();
            }
        });
        recyclerView = binding.recyclerViewDetail;
        recyclerView.addItemDecoration(new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));
        int scrollPosition = 0;
        if (recyclerView.getLayoutManager() != null) {
            scrollPosition = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.scrollToPosition(scrollPosition);
        initDataset();
        getDateset(mShipmentId);
        mAdapter = new ShipmentDetailRecyclerAdapter(this, mShipmentLines, mShipmentLinesScanned, mLocators, mProducts);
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
        mProducts = new HashMap<>();
        j = sharedPreferences.getString(AppConstants.APP_SHAREDPREF_PRODYCTS_JSON, "[]");
        try {
            List<ProductLine> _products = new ObjectMapper().readValue(j, new TypeReference<List<ProductLine>>(){});
            for (ProductLine product: _products) {
                mProducts.put(product.getProductvalue(), product);
                mProducts.put(product.getProductid().toString(), product);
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
                mShipmentLines.clear();
                mShipmentLines.addAll(shipmentlines);
                mAdapter.notifyDataSetChanged();
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog(msg, false);
                Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG).show();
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
                ShipmentFragment sf = (ShipmentFragment) getActivity().getSupportFragmentManager().findFragmentByTag("ShipmentFragment");
                sf.getDateset();
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog("完成", true);
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                getDateset(mShipmentId);
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog(msg, false);
            }
        });
    }

    public void submitDateset() {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        try {
            mShipment.setLines(mShipmentLines);
            api.postShipment(mShipment, new APIManagerInterface.PostShipmentLsn() {
                @Override
                public void onStart() {
                    ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
                }
                @Override
                public void onSuccess() {
                    ((MainActivity)getActivity()).toggleProgress(View.GONE);
//                    ((MainActivity)getActivity()).toggleDialog("完成", true);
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
            ((MainActivity)getActivity()).toggleDialog("Exception", false);
            Toast.makeText(getActivity(), "Exception", Toast.LENGTH_LONG).show();
        }
    }

    public void toggleEdit(ShipmentLine line, boolean isAdd) {
        locatorId = line.getLocatorid();
        AlertDialog.Builder ud = new AlertDialog.Builder(getActivity());
        ud.setTitle(isAdd ? "新建明細" : "修改明細");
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
        if (line.getLocatorid().intValue() != 0)
            locatorValue.setText(mLocators.get(line.getLocatorid().toString()).getLocatorvalue());
        locatorValue.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN){
                supressEdit = true;
                locatorId = 0;
                locatorValue.setText("");
                supressEdit = false;
            }
            if(keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP){
                if (isAdd) {
                    for (ShipmentLine l: mShipmentLines) {
                        if (l.getLocatorid().intValue() == line.getLocatorid().intValue()
                                && l.getProductid().intValue() == line.getProductid().intValue()) {
                            if (l != line) ((MainActivity)getActivity()).toggleDialog("目標位置已有該產品，無法新建", false);
                            return true;
                        }
                    }
                }
                if (locatorId != 0) {
                    line.setLocatorid(locatorId);
                } else {
                    ((MainActivity)getActivity()).toggleDialog("找不到該位置數據", false);
                    return true;
                }
                qtyTxt = qty.getText().toString();
                line.setScanqty(Integer.parseInt(qtyTxt));
                if (isAdd) {
                    mShipmentLines.add(line);
                }
                mAdapter.notifyDataSetChanged();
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
                String locatorIdStr = editable.toString().replaceAll("\r", "").replaceAll("\n", "");
                if (locatorIdStr.length() != 0) {
//                    try {
//                        Integer.parseInt(locatorIdStr);
//                    } catch (NumberFormatException e) {
//                        return;
//                    }
                    if (mLocators.containsKey(locatorIdStr)) {
                        locatorId =  mLocators.get(locatorIdStr).getLocatorid();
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
        ud.setNegativeButton("確認", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                if (isAdd) {
                    for (ShipmentLine l: mShipmentLines) {
                        if (l.getLocatorid().intValue() == line.getLocatorid().intValue()
                                && l.getProductid().intValue() == line.getProductid().intValue()) {
                            if (l != line) ((MainActivity)getActivity()).toggleDialog("目標位置已有該產品，無法新建", false);
                            return;
                        }
                    }
                }
                if (locatorId != 0) {
                    line.setLocatorid(locatorId);
                } else {
                    ((MainActivity)getActivity()).toggleDialog("找不到該位置數據", false);
                    return;
                }
                qtyTxt = qty.getText().toString();
                line.setScanqty(Integer.parseInt(qtyTxt));
                if (isAdd) {
                    mShipmentLines.add(line);
                }
                mAdapter.notifyDataSetChanged();
            }
        });
        ud.setPositiveButton("取消", (dialog1, whichButton1) -> dialog1.cancel());
        if (!isAdd) ud.setNeutralButton("新建", (dialog1, whichButton) -> {
            if (locatorId != 0) {
                line.setLocatorid(locatorId);
            } else {
                ((MainActivity)getActivity()).toggleDialog("找不到該位置數據", false);
                return;
            }
            qtyTxt = qty.getText().toString();
            line.setScanqty(Integer.parseInt(qtyTxt));
            mAdapter.notifyDataSetChanged();
            dialog1.cancel();
            ShipmentLine newLine = new ShipmentLine();
            newLine.setExpectedqty(0);
            newLine.setProductvalue(line.getProductvalue());
            newLine.setProductname(line.getProductname());
            newLine.setLocatorid(0);
            newLine.setProductid(line.getProductid());
            newLine.setLineno(line.getLineno());
            newLine.setSolineid(0);
            newLine.setShipmentlineid(0);
            newLine.setScanqty(0);
            toggleEdit(newLine, true);
        });
        alertDialog = ud.show();
    }

    public boolean handleKeyEvent(KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyConstants.KEY_SCAN:
//                if (locatorId != 0) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        buttonScan.callOnClick();
                        return true;
                    }
//                }
            case KeyConstants.KEY_LEFT:
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
                return true;
            case KeyConstants.KEY_RIGHT:
            case KeyConstants.KEY_UP:
            case KeyConstants.KEY_DOWN:
            case KeyConstants.KEY_ENT:
                return mAdapter.tryHandleKeyEvent(recyclerView, event.getKeyCode(), event);
            case KeyConstants.KEY_P3:
            case KeyConstants.KEY_F3:
            case KeyConstants.KEY_DOT:
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}