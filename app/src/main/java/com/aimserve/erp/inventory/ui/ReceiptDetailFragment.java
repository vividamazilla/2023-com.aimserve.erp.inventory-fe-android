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
import com.aimserve.erp.inventory.adapter.ReceiptDetailRecyclerAdapter;
import com.aimserve.erp.inventory.databinding.FragmentReceiptDetailBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.Receipt;
import com.aimserve.erp.inventory.model.ReceiptLine;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.ArrayList;
import java.util.List;

public class ReceiptDetailFragment extends Fragment {

    private FragmentReceiptDetailBinding binding;
    private ReceiptDetailRecyclerAdapter mAdapter;
    private Integer mReceiptId;
    private Receipt mReceipt;
    private List<ReceiptLine> mReceiptLines;
    private List<String> mReceiptLinesScanned;
    private EditText receiptDetailReceiptId, receiptDetailVendor, receiptDetailDate;
    private TextView receiptDetailCompleted;
    private Button buttonScan;
    private Integer scannedCnt = 0;
    private String scannedTxt, qtyTxt, locatorTxt;

    public ReceiptDetailFragment(Integer receiptId) {
        super();
        mReceiptId = receiptId;
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
//        ReceiptViewModel receiptViewModel = new ViewModelProvider(this).get(ReceiptViewModel.class);
        ((MainActivity)getActivity()).toggleFragment(this);
        binding = FragmentReceiptDetailBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        receiptDetailReceiptId = binding.alertDialogDocId;
        receiptDetailVendor = binding.receiptDetailVendor;
        receiptDetailDate = binding.receiptDetailDate;
        receiptDetailCompleted = binding.receiptDetailCompleted;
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
                        for (ReceiptLine line: mReceiptLines) {
                            if (line.getPolineid().toString().equalsIgnoreCase(scannedTxt)) {
                                if (!mReceiptLinesScanned.contains(scannedTxt)) {
                                    scannedCnt++;
                                    receiptDetailCompleted.setText("完成: " + scannedCnt + "/" + mReceiptLines.size());
                                    mReceiptLinesScanned.add(scannedTxt);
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
        getDateset(mReceiptId);
        mAdapter = new ReceiptDetailRecyclerAdapter(this, mReceiptLines, mReceiptLinesScanned);
        recyclerView.setAdapter(mAdapter);

        return root;
    }

    private void initDataset() {
        mReceiptLines = new ArrayList<>();
        mReceiptLinesScanned = new ArrayList<>();
    }

    private void getDateset(Integer receiptid) {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        api.getReceiptLines(receiptid, new APIManagerInterface.GetReceiptLinesLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess(Receipt receipt, List<ReceiptLine> receiptlines) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                receiptDetailReceiptId.setText(receipt.getReceiptid().toString());
                receiptDetailVendor.setText(receipt.getVendorname());
                receiptDetailDate.setText(receipt.getReceiptdate());
                receiptDetailCompleted.setText("完成: " + scannedCnt + "/" + mReceiptLines.size());
                mReceipt = receipt;
                mReceiptLines.addAll(receiptlines);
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
        api.postReceiptComplete(mReceiptId, new APIManagerInterface.PostReceiptCompleteLsn() {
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
            api.postReceipt(mReceipt, new APIManagerInterface.PostReceiptLsn() {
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

    public void toggleEdit(ReceiptLine line) {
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