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
import com.aimserve.erp.inventory.adapter.StocktakeDetailRecyclerAdapter;
import com.aimserve.erp.inventory.constants.AppConstants;
import com.aimserve.erp.inventory.constants.KeyConstants;
import com.aimserve.erp.inventory.databinding.FragmentStocktakeDetailBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.Movement;
import com.aimserve.erp.inventory.model.MovementLine;
import com.aimserve.erp.inventory.model.ProductLine;
import com.aimserve.erp.inventory.model.ReceiptLine;
import com.aimserve.erp.inventory.model.StockTake;
import com.aimserve.erp.inventory.model.StockTakeLine;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class StockTakeDetailFragment extends Fragment {

    private FragmentStocktakeDetailBinding binding;
    private StocktakeDetailRecyclerAdapter mAdapter;
    private RecyclerView recyclerView;
    private Integer mStockTakeId;
    private StockTake mStockTake;
    private List<StockTakeLine> mStockTakeLines;
    private HashMap<String, LocatorLine> mLocators;
    private HashMap<String, ProductLine> mProducts;
    private EditText stockTakeDetailDocId, stockTakeDetailCurrentLocatorValue, stockTakeDetailDate;
    private TextView stockTakeDetailCompleted;
    private Button buttonScan;
    private AlertDialog alertDialog;
    private Integer scannedCnt = 0, locatorId = 0;
    private Integer dialogEditLocatorId = 0, currentLocatorId = 0;
    private String scannedTxt, qtyTxt;
    private boolean supressEdit = false;
    private boolean supressDialog = false;

    public StockTakeDetailFragment(Integer stockTakeId) {
        super();
        mStockTakeId = stockTakeId;
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        ((MainActivity)getActivity()).toggleFragment(this);
        binding = FragmentStocktakeDetailBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        stockTakeDetailDocId = binding.stockTakeDetailDocId;
        stockTakeDetailCurrentLocatorValue = binding.stockTakeDetailCurrentLocatorValue;
        stockTakeDetailCurrentLocatorValue.setSelectAllOnFocus(true);
        stockTakeDetailCurrentLocatorValue.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN){
                supressEdit = true;
                currentLocatorId = 0;
                stockTakeDetailCurrentLocatorValue.setText("");
                supressEdit = false;
            }
            return false;
        });
        stockTakeDetailCurrentLocatorValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable editable) {
                if (supressEdit) return;
                currentLocatorId = 0;
                String locatorIdStr = editable.toString().replaceAll("\r", "").replaceAll("\n", "");
                if (locatorIdStr.length() != 0) {
//                    try {
//                        Integer.parseInt(locatorIdStr);
//                    } catch (NumberFormatException e) {
//                        return;
//                    }
                    if (mLocators.containsKey(locatorIdStr)) {
                        currentLocatorId = mLocators.get(locatorIdStr).getLocatorid();
                        supressEdit = true;
                        stockTakeDetailCurrentLocatorValue.setText(mLocators.get(locatorIdStr).getLocatorvalue());
                        supressEdit = false;
                        stockTakeDetailCurrentLocatorValue.clearFocus();
                        toggleDialogScan();
                    }
                } else {
                    ((MainActivity)getActivity()).toggleDialog("位置輸入錯誤", false);
                    currentLocatorId = 0;
                    stockTakeDetailCurrentLocatorValue.setText("");
                }
            }
        });
        stockTakeDetailCurrentLocatorValue.requestFocus();
        stockTakeDetailDate = binding.stockTakeDetailDate;
        stockTakeDetailCompleted = binding.stockTakeDetailCompleted;
        buttonScan = binding.buttonScan;
        buttonScan.setOnClickListener(view -> {
            toggleDialogScan();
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
        getDateset(mStockTakeId);
        mAdapter = new StocktakeDetailRecyclerAdapter(this, mStockTakeLines, mLocators, mProducts);
        recyclerView.setAdapter(mAdapter);

        return root;
    }

    private void toggleDialogScan() {
        if (supressDialog) {
            return;
        }
        if (currentLocatorId == 0) {
            ((MainActivity)getActivity()).toggleDialog("請先輸入當前位置", false);
            return;
        }
        supressDialog = true;
        AlertDialog.Builder ad = new AlertDialog.Builder(getActivity());
        ad.setTitle("輸入 / 掃描條碼");
        View inflated = getLayoutInflater().inflate(R.layout.layout_scan_popup, null);
        inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        ad.setView(inflated);
        final EditText et = inflated.findViewById(R.id.fragmentDetailDocId);
        et.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN){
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
                scannedTxt = editable.toString().replaceAll("\r", "").replaceAll("\n", "");
                if (scannedTxt.length() != 0) {
                    if (mProducts.containsKey(scannedTxt)) {
                        boolean has = false;
                        for (StockTakeLine line: mStockTakeLines) {
                            if (line.getProductValue().equalsIgnoreCase(scannedTxt) && line.getLocatorid().intValue() == currentLocatorId.intValue()) {
                                line.setScanqty(line.getScanqty()+1);
                                mAdapter.notifyDataSetChanged();
                                notifyStockTakeLinesItemChanged();
                                has = true;
                            } else if (line.getProductid().intValue() == mProducts.get(scannedTxt).getProductid().intValue() && line.getLocatorid().intValue() == currentLocatorId.intValue()) {
                                line.setScanqty(line.getScanqty()+1);
                                mAdapter.notifyDataSetChanged();
                                notifyStockTakeLinesItemChanged();
                                has = true;
                            }
                        }
                        if (!has) {
                            StockTakeLine st = new StockTakeLine(currentLocatorId, mProducts.get(scannedTxt).getProductid(), mProducts.get(scannedTxt).getProductvalue(), 1);
                            mStockTakeLines.add(st);
                            mAdapter.notifyDataSetChanged();
                            notifyStockTakeLinesItemChanged();
                        }
                        et.setText("");
                        ((MainActivity)getActivity()).toggleToast("成功");
                    }
                }
            }
        });
        ad.setNegativeButton("取消", (dialog, whichButton) -> {
            dialog.dismiss();
            stockTakeDetailCurrentLocatorValue.requestFocus();
        });
        AlertDialog dialog= ad.show();
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                supressDialog = false;
            }
        });
        et.requestFocus();
    }

    private void initDataset() {
        mStockTakeLines = new ArrayList<>();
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

    private void getDateset(Integer stockTakeid) {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        api.getStockTakeLines(stockTakeid, new APIManagerInterface.GetStockTakeLinesLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess(StockTake stockTake, List<StockTakeLine> stockTakelines) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                stockTakeDetailDocId.setText(stockTake.getDocumentno());
                stockTakeDetailDate.setText(stockTake.getStocktakedate());
                stockTakeDetailCompleted.setText("完成: " + scannedCnt); // + "/" + mStockTakeLines.size());
                mStockTake = stockTake;
                mStockTakeLines.addAll(stockTakelines);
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

    private Integer getStockTakeLinesItemCount() {
        int x = 0;
        for (StockTakeLine st: mStockTakeLines) {
            x += st.getScanqty();
        }
        return x;
    }

    private void notifyStockTakeLinesItemChanged() {
        stockTakeDetailCompleted.setText("完成: " + getStockTakeLinesItemCount());
    }

    public void submitDateset() {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        try {
            mStockTake.setLines(mStockTakeLines);
            api.postStockTake(mStockTake, new APIManagerInterface.PostStockTakeLsn() {
                @Override
                public void onStart() {
                    ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
                }
                @Override
                public void onSuccess() {
                    StockTakeFragment stf = (StockTakeFragment) getActivity().getSupportFragmentManager().findFragmentByTag("StockTakeFragment");
                    stf.getDateset(null);
                    ((MainActivity)getActivity()).toggleProgress(View.GONE);
//                    ((MainActivity)getActivity()).toggleDialog("完成", true);
                    getActivity().getSupportFragmentManager().popBackStackImmediate();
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

    public void toggleEdit(StockTakeLine line) {
        locatorId = line.getLocatorid();
        AlertDialog.Builder ud = new AlertDialog.Builder(getActivity());
        ud.setTitle("修改明細");
        View inflated = getLayoutInflater().inflate(R.layout.layout_update_popup_smuggled, null);
        inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        ud.setView(inflated);
        final TextView prodId = inflated.findViewById(R.id.updateDialogProductId);
        prodId.setText(line.getProductValue());
        final EditText qty = inflated.findViewById(R.id.updateDialogQty);
        qty.setText(line.getScanqty().toString());
        final EditText locatorValue = inflated.findViewById(R.id.updateDialogLocatortValue);
        locatorValue.setText(mLocators.get(line.getLocatorid().toString()).getLocatorvalue());
        locatorValue.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN){
                supressEdit = true;
                locatorId = 0;
                locatorValue.setText("");
                supressEdit = false;
            }
            if(keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP){
                if (locatorId != 0) {
                    line.setLocatorid(locatorId);
                } else {
                    ((MainActivity)getActivity()).toggleDialog("找不到該位置數據", false);
                    return true;
                }
                qtyTxt = qty.getText().toString();
                line.setScanqty(Integer.parseInt(qtyTxt));
                mAdapter.notifyDataSetChanged();
            }
            return false;
        });
        locatorValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable editable) {
                if (supressEdit) return;
                locatorId = 0;
                String locatorIdStr = editable.toString().replaceAll("\r", "").replaceAll("\n", "");
                if (locatorIdStr.length() != 0) {
                    if (mLocators.containsKey(locatorIdStr)) {
                        locatorId = mLocators.get(locatorIdStr).getLocatorid();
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
        ud.setPositiveButton("取消", (dialog1, whichButton1) -> dialog1.cancel());
        alertDialog = ud.show();
    }

    public boolean handleKeyEvent(KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyConstants.KEY_SCAN:
//                if (currentLocatorId != 0) {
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