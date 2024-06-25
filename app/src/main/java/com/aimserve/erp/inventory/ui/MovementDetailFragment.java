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
import com.aimserve.erp.inventory.adapter.MovementDetailRecyclerAdapter;
import com.aimserve.erp.inventory.constants.AppConstants;
import com.aimserve.erp.inventory.constants.KeyConstants;
import com.aimserve.erp.inventory.databinding.FragmentMovementDetailBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.Movement;
import com.aimserve.erp.inventory.model.MovementLine;
import com.aimserve.erp.inventory.model.ProductLine;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

public class MovementDetailFragment extends Fragment {

    private FragmentMovementDetailBinding binding;
    private MovementDetailRecyclerAdapter mAdapter;
    private RecyclerView recyclerView;
    private Integer mMovementId;
    private Movement mMovementHeader, mMovement;
    private List<MovementLine> mMovementOutLines, mMovementInLines;
    private List<String> mMovementLinesScanned;
    private HashMap<String, LocatorLine> mLocators;
    private HashMap<String, ProductLine> mProducts;
    private EditText movementDetailMovementId, movementDetailCurrentLocatorValue, movementDetailDate;
    private TextView movementDetailCompleted;
    private Button buttonScan;
    private AlertDialog alertDialog;
    private Integer dialogEditLocatorId = 0, currentLocatorId = 0;
    private String scannedTxt, qtyTxt;
    private boolean supressEdit = false;
    private boolean supressDialog = false;
    private boolean stateMoveIn = false;

    public MovementDetailFragment(Movement movementHeader) {
        super();
        mMovementHeader = movementHeader;
        mMovementId = movementHeader.getMovementid();
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        ((MainActivity)getActivity()).toggleFragment(this);
        binding = FragmentMovementDetailBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        movementDetailMovementId = binding.movementDetailDocId;
        movementDetailMovementId.setText(mMovementHeader.getDocumentno());
        movementDetailCurrentLocatorValue = binding.movementDetailCurrentLocatorValue;
        movementDetailCurrentLocatorValue.setSelectAllOnFocus(true);
        movementDetailCurrentLocatorValue.setOnKeyListener((view, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN){
                supressEdit = true;
                currentLocatorId = 0;
                movementDetailCurrentLocatorValue.setText("");
                supressEdit = false;
            }
            return false;
        });
        movementDetailCurrentLocatorValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable editable) {
                if (supressEdit) return;
                supressEdit = true;
                currentLocatorId = 0;
                String locatorIdStr = editable. toString().replaceAll("\r", "").replaceAll("\n", "");
                if (locatorIdStr.length() != 0) {
                    if (mLocators.containsKey(locatorIdStr)) {
                        currentLocatorId = mLocators.get(locatorIdStr).getLocatorid();
                        supressEdit = true;
                        movementDetailCurrentLocatorValue.setText(mLocators.get(locatorIdStr).getLocatorvalue());
                        supressEdit = false;
                        movementDetailCurrentLocatorValue.clearFocus();
                        toggleDialogScan();
                    }
                } else {
                    ((MainActivity)getActivity()).toggleDialog("位置輸入錯誤", false);
                    currentLocatorId = 0;
                    movementDetailCurrentLocatorValue.setText("");
                }
                supressEdit = false;
            }
        });
        movementDetailCurrentLocatorValue.requestFocus();
        movementDetailDate = binding.movementDetailDate;
        movementDetailDate.setText(mMovementHeader.getMovementdate());
        movementDetailCompleted = binding.movementDetailCompleted;
        buttonScan = binding.buttonScan;
        buttonScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleDialogScan();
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
        getDateset(mMovementId);
        mAdapter = new MovementDetailRecyclerAdapter(this, mMovementOutLines, mMovementInLines, mMovementLinesScanned, mLocators, mProducts);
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
        ad.setTitle("輸入 / 掃描條碼 " + (stateMoveIn ? "(移入)" : "(移出)"));
        View inflated = getLayoutInflater().inflate(R.layout.layout_scan_popup, null);
        inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        ad.setView(inflated);
        final EditText et = inflated.findViewById(R.id.fragmentDetailDocId);
        et.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN){
                supressEdit = true;
                currentLocatorId = 0;
                et.setText("");
                supressEdit = false;
            }
            if(keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP){
                processScannedText(et);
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
                processScannedText(et);
            }
        });
        ad.setNegativeButton("取消", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int whichButton) {
                dialog.cancel();
                movementDetailCurrentLocatorValue.requestFocus();
            }
        });
        ad.setNeutralButton(stateMoveIn ? "移出" : "移入", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                stateMoveIn = !stateMoveIn;
                dialog.dismiss();
                toggleDialogScan();
            }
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

    private void processScannedText(EditText et) {
        scannedTxt = et.getText().toString().replaceAll("\r", "").replaceAll("\n", "");
        if (scannedTxt.length() != 0) {
            if (mProducts.containsKey(scannedTxt)) {
                if (stateMoveIn) {
                    boolean has = false;
                    for (MovementLine line: mMovementInLines) {
                        if (line.getProductvalue().equalsIgnoreCase(mProducts.get(scannedTxt).getProductvalue()) && line.getLocatorid().intValue() == currentLocatorId.intValue()) {
                            line.setMoveinqty(line.getMoveinqty()+1);
                            line.setMovementqty(line.getMoveinqty());
                            mAdapter.notifyDataSetChanged();
                            notifyMovementLinesItemChanged();
                            has = true;
                        }
                    }
                    if (!has) {
                        MovementLine m = new MovementLine(mProducts.get(scannedTxt).getProductid(), mProducts.get(scannedTxt).getProductvalue());
                        m.setMoveinqty(1);
                        m.setMovementqty(m.getMoveinqty());
                        m.setLocatorid(currentLocatorId);
//                                m.setLocatortoid(currentLocatorId);
                        if (mLocators.containsKey(currentLocatorId.toString())) {
                            m.setLocatorvalue(mLocators.get(currentLocatorId.toString()).getLocatorvalue());
//                                    m.setLocatortovalue(mLocators.get(currentLocatorId.toString()).getLocatorvalue());
                        }
                        mMovementInLines.add(m);
                        mAdapter.notifyDataSetChanged();
                        notifyMovementLinesItemChanged();
                    }
                } else {
                    boolean has = false;
                    for (MovementLine line: mMovementOutLines) {
                        if (line.getProductvalue().equalsIgnoreCase(mProducts.get(scannedTxt).getProductvalue()) && line.getLocatorid().intValue() == currentLocatorId.intValue()) {
                            line.setMoveoutqty(line.getMoveoutqty()+1);
                            line.setMovementqty(line.getMoveoutqty());
                            mAdapter.notifyDataSetChanged();
                            notifyMovementLinesItemChanged();
                            has = true;
                        }
                    }
                    if (!has) {
                        MovementLine m = new MovementLine(mProducts.get(scannedTxt).getProductid(), mProducts.get(scannedTxt).getProductvalue());
                        m.setMoveoutqty(1);
                        m.setMovementqty(m.getMoveoutqty());
                        m.setLocatorid(currentLocatorId);
                        if (mLocators.containsKey(currentLocatorId.toString())) {
                            m.setLocatorvalue(mLocators.get(currentLocatorId.toString()).getLocatorvalue());
                        }
                        mMovementOutLines.add(m);
                        mAdapter.notifyDataSetChanged();
                        notifyMovementLinesItemChanged();
                    }
                }
                et.setText("");
                ((MainActivity)getActivity()).toggleToast("成功");
            }
        }
    }

    private void initDataset() {
        mMovementOutLines = new ArrayList<>();
        mMovementInLines = new ArrayList<>();
        mMovementLinesScanned = new ArrayList<>();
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

    private void getDateset(Integer movementId) {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        api.getMovementLines(movementId, new APIManagerInterface.GetMovementLinesLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess(Movement movement, List<MovementLine> outLines, List<MovementLine> inLines) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                mMovement = movement;
                mMovementOutLines.addAll(outLines);
                mMovementInLines.addAll(inLines);
                mAdapter.notifyDataSetChanged();
                movementDetailCompleted.setText("完成: " + getMovementInLinesItemCount() + "/" + getMovementOutLinesItemCount());
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog(msg, false);
                Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private Integer getMovementOutLinesItemCount() {
        int x = 0;
        for (MovementLine m: mMovementOutLines) {
            x += m.getMovementqty();
        }
        return x;
    }

    private Integer getMovementInLinesItemCount() {
        int x = 0;
        for (MovementLine m: mMovementInLines) {
            x += m.getMovementqty();
        }
        return x;
    }

    private boolean checkDataset() {
        if (getMovementInLinesItemCount().intValue() != getMovementOutLinesItemCount().intValue()) {
            ((MainActivity)getActivity()).toggleDialog("移倉出入物品數量不一致", false);
            return false;
        }
        HashMap<String, Integer> out = new HashMap<>();
        for (MovementLine line: mMovementOutLines) {
            String pid = line.getProductid().toString();
            out.put(pid, out.containsKey(pid) ? out.get(pid) + line.getMovementqty() : line.getMovementqty());
        }
        HashMap<String, Integer> in = new HashMap<>();
        for (MovementLine line: mMovementInLines) {
            String pid = line.getProductid().toString();
            in.put(pid, in.containsKey(pid) ? in.get(pid) + line.getMovementqty() : line.getMovementqty());
        }
        Iterator<String> it = out.keySet().iterator();
        while (it.hasNext()) {
            String pid = it.next();
            if (!in.containsKey(pid) || in.get(pid).intValue() != out.get(pid).intValue()) {
                return false;
            }
        }
        mMovement.setOutLines(mMovementOutLines);
        mMovement.setInLines(mMovementInLines);
        return true;
    }

    private void notifyMovementLinesItemChanged() {
        movementDetailCompleted.setText("完成: " + getMovementInLinesItemCount() + "/" + getMovementOutLinesItemCount());
    }

    private void completeDateset() {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        api.postMovementComplete(mMovementId, new APIManagerInterface.PostMovementCompleteLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess() {
                MovementFragment mf = (MovementFragment) getActivity().getSupportFragmentManager().findFragmentByTag("MovementFragment");
                mf.getDateset(null);
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog("完成", true);
                getActivity().getSupportFragmentManager().popBackStackImmediate();
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog(msg, false);
            }
        });
    }

    public void submitDateset() {
        if (!checkDataset()) {
            return;
        }
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        try {
            api.postMovement(mMovement, new APIManagerInterface.PostMovementLsn() {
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
            ((MainActivity)getActivity()).toggleDialog("Exception", false);
            Toast.makeText(getActivity(), "Exception", Toast.LENGTH_LONG).show();
        }
    }

    public void toggleEdit(MovementLine line) {
        dialogEditLocatorId = line.getLocatorid();
        AlertDialog.Builder ud = new AlertDialog.Builder(getActivity());
        ud.setTitle("修改明細");
        View inflated = getLayoutInflater().inflate(R.layout.layout_update_popup_smuggled, null);
        inflated.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        ud.setView(inflated);
        final TextView prodId = inflated.findViewById(R.id.updateDialogProductId);
        prodId.setText(line.getProductvalue());
        final EditText qty = inflated.findViewById(R.id.updateDialogQty);
        qty.setText(line.getMovementqty().toString());
        final EditText locatorValue = inflated.findViewById(R.id.updateDialogLocatortValue);
        locatorValue.setText(mLocators.get(line.getLocatorid().toString()).getLocatorvalue());
        locatorValue.setOnKeyListener((view1, keyCode, event) -> {
            if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN){
                supressEdit = true;
                dialogEditLocatorId = 0;
                locatorValue.setText("");
                supressEdit = false;
            }
            if(keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP){
                if (dialogEditLocatorId != 0) {
                    line.setLocatorid(dialogEditLocatorId);
                } else {
                    ((MainActivity)getActivity()).toggleDialog("找不到該位置數據", false);
                    return true;
                }
                qtyTxt = qty.getText().toString();
                line.setMovementqty(Integer.parseInt(qtyTxt));
                mAdapter.notifyDataSetChanged();
                notifyMovementLinesItemChanged();
            }
            return false;
        });
        locatorValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }
            @Override
            public void afterTextChanged(Editable editable) {
                if (supressEdit) return;
                dialogEditLocatorId = 0;
                String locatorIdStr = editable.toString().replaceAll("\r", "").replaceAll("\n", "");
                if (locatorIdStr.length() != 0) {
//                    try {
//                        Integer.parseInt(locatorIdStr);
//                    } catch (NumberFormatException e) {
//                        return;
//                    }
                    if (mLocators.containsKey(locatorIdStr)) {
                        dialogEditLocatorId = mLocators.get(locatorIdStr).getLocatorid();
                        supressEdit = true;
                        locatorValue.setText(mLocators.get(locatorIdStr).getLocatorvalue());
                        supressEdit = false;
                        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).requestFocus();
                    }
                } else {
                    ((MainActivity)getActivity()).toggleDialog("位置輸入錯誤", false);
                    dialogEditLocatorId = 0;
                    locatorValue.setText(mLocators.get(line.getLocatorid().toString()).getLocatorvalue());
                }
            }
        });
        ud.setNegativeButton("確認", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                if (dialogEditLocatorId != 0) {
                    line.setLocatorid(dialogEditLocatorId);
                    line.setLocatorvalue(mLocators.get(line.getLocatorid().toString()).getLocatorvalue());
                } else {
                    ((MainActivity)getActivity()).toggleDialog("找不到該位置數據", false);
                    return;
                }
                qtyTxt = qty.getText().toString();
                line.setMovementqty(Integer.parseInt(qtyTxt));
                mAdapter.notifyDataSetChanged();
                notifyMovementLinesItemChanged();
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