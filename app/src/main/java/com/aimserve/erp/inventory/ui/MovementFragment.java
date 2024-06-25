package com.aimserve.erp.inventory.ui;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.icu.util.Calendar;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.MainActivity;
import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.adapter.MovementRecyclerAdapter;
import com.aimserve.erp.inventory.constants.KeyConstants;
import com.aimserve.erp.inventory.databinding.FragmentMovementBinding;
import com.aimserve.erp.inventory.lib.APIManagerImpl;
import com.aimserve.erp.inventory.lib.APIManagerInterface;
import com.aimserve.erp.inventory.model.Movement;
import com.aimserve.erp.inventory.model.StockTake;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MovementFragment extends Fragment {

    private FragmentMovementBinding binding;
    private MovementRecyclerAdapter mAdapter;
    private RecyclerView recyclerView;
    private List<Movement> mMovements;
    private String scannedTxt;
    private Button buttonScan, buttonFilter, actionFilter, actionClearFilter;
    private static EditText filterDocId, filterVendor, filterStartDate, filterEndDate;
    private AlertDialog mDialog;
    private boolean supressEdit = false;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        ((MainActivity)getActivity()).toggleFragment(this);

        binding = FragmentMovementBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        LinearLayout filterLayout = binding.filterLayout;
        recyclerView = binding.recyclerView;
        buttonScan = binding.buttonScan;
        buttonScan.setOnClickListener(view -> {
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
                if(keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP){
                    scannedTxt = et.getText().toString();
                    for (Movement movement: mMovements) {
                        if (movement.getDocumentno().equalsIgnoreCase(scannedTxt)) {
                            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                            transaction.add(R.id.nav_host_fragment, new MovementDetailFragment(movement), "MovementDetailFragment");
                            transaction.addToBackStack("MovementDetailFragment");
                            transaction.commit();
                            return true;
                        }
                    }
                    ((MainActivity)getActivity()).toggleDialog("找不到單號", false);
                    return true;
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
                    scannedTxt = et.getText().toString().replaceAll("\r", "").replaceAll("\n", "");
                    for (Movement movement: mMovements) {
                        if (movement.getDocumentno().equalsIgnoreCase(scannedTxt)) {
                            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                            transaction.add(R.id.nav_host_fragment, new StockTakeDetailFragment(movement.getMovementid()), "MovementDetailFragment");
                            transaction.addToBackStack("MovementDetailFragment");
                            transaction.commit();
                            mDialog.dismiss();
                            return;
                        }
                    }
                }
            });
            ad.setNegativeButton("確認", (dialog, whichButton) -> {
                scannedTxt = et.getText().toString();
                for (Movement movement: mMovements) {
                    if (movement.getDocumentno().equalsIgnoreCase(scannedTxt)) {
                        FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                        transaction.add(R.id.nav_host_fragment, new MovementDetailFragment(movement), "MovementDetailFragment");
                        transaction.addToBackStack("MovementDetailFragment");
                        transaction.commit();
                        return;
                    }
                }
                ((MainActivity)getActivity()).toggleDialog("找不到單號", false);
                return;
            });
            ad.setPositiveButton("取消", (dialog, whichButton) -> dialog.cancel());
            mDialog = ad.show();
            et.requestFocus();
        });
        buttonFilter = binding.buttonFilter;
        buttonFilter.setOnClickListener(view -> {
            filterLayout.setVisibility(filterLayout.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        });
        actionFilter = binding.actionFilter;
        actionFilter.setOnClickListener(view -> {
            InputMethodManager imm = (InputMethodManager)getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            getDateset(null);
        });
        filterDocId = binding.filterDocId;
        filterVendor = binding.filterVendor;
        filterStartDate = binding.filterStartDate;
        filterStartDate.setOnClickListener(view -> {
            DialogFragment newFragment = new MovementFragment.DatePickerFragment();
            newFragment.show(getActivity().getSupportFragmentManager(), "datePicker");
        });
        filterEndDate = binding.filterEndDate;
        filterEndDate.setOnClickListener(view -> {
            DialogFragment newFragment = new MovementFragment.DateToPickerFragment();
            newFragment.show(getActivity().getSupportFragmentManager(), "dateToPicker");
        });
        actionClearFilter = binding.actionClearFilter;
        actionClearFilter.setOnClickListener(view -> {
            filterDocId.getText().clear();
            filterVendor.getText().clear();
            filterStartDate.getText().clear();
            filterEndDate.getText().clear();
            getDateset(null);
        });
        recyclerView.addItemDecoration(new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));
        int scrollPosition = 0;
        if (recyclerView.getLayoutManager() != null) {
            scrollPosition = ((LinearLayoutManager) recyclerView.getLayoutManager()).findFirstCompletelyVisibleItemPosition();
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.scrollToPosition(scrollPosition);
        initDataset();
        getDateset(null);
        mAdapter = new MovementRecyclerAdapter(getActivity(), mMovements);
        recyclerView.setAdapter(mAdapter);

        return root;
    }

    private void initDataset() {
        mMovements = new ArrayList<>();
    }

    public void getDateset(Movement movement) {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        String filterDocIdStr = filterDocId.getText().toString().trim();
        String filterVendorStr = filterVendor.getText().toString().trim();
        String filterStartDateStr = filterStartDate.getText().toString().trim();
        String filterEndDateStr = filterEndDate.getText().toString().trim();
        api.getMovements(filterDocIdStr, filterVendorStr, filterStartDateStr,filterEndDateStr, new APIManagerInterface.GetMovementsLsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess(List<Movement> movements) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                mMovements.clear();
                mMovements.addAll(movements);
                mAdapter.notifyDataSetChanged();

                if (movement != null) {
                    for (Movement m: movements) {
                        if (m.getDocumentno().equals(movement.getDocumentno())) {
                            FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
                            transaction.add(R.id.nav_host_fragment, new MovementDetailFragment(m), "MovementDetailFragment");
                            transaction.addToBackStack("MovementDetailFragment");
                            transaction.commit();
                            break;
                        }
                    }
                }
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog(msg, false);
                Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    public void createDateset() {
        APIManagerImpl api = ((MainActivity)getActivity()).getAPIManager();
        LocalDateTime myDateObj = LocalDateTime.now();
        DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = myDateObj.format(myFormatObj);
        api.postMovement(formattedDate, new APIManagerInterface.PostMovement2Lsn() {
            @Override
            public void onStart() {
                ((MainActivity)getActivity()).toggleProgress(View.VISIBLE);
            }
            @Override
            public void onSuccess(Movement movement) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                mMovements.clear();
                getDateset(movement);
            }
            @Override
            public void onFailure(int statusCode, String msg) {
                ((MainActivity)getActivity()).toggleProgress(View.GONE);
                ((MainActivity)getActivity()).toggleDialog(msg, false);
                Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    public static class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {

        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);
            return new DatePickerDialog(requireContext(), this, year, month, day);
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
            filterStartDate.setText(String.format("%02d", day) + "/" + String.format("%02d", month+1) + "/" + String.format("%04d", year));
        }
    }

    public static class DateToPickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {

        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);
            return new DatePickerDialog(requireContext(), this, year, month, day);
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
            filterEndDate.setText(String.format("%02d", day) + "/" + String.format("%02d", month+1) + "/" + String.format("%04d", year));
        }
    }

    public boolean handleKeyEvent(KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyConstants.KEY_SCAN:
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    buttonScan.callOnClick();
                    return true;
                }
            case KeyConstants.KEY_P3:
            case KeyConstants.KEY_F3:
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    buttonFilter.callOnClick();
                    return true;
                }
            case KeyConstants.KEY_LEFT:
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
                return true;
            case KeyConstants.KEY_RIGHT:
            case KeyConstants.KEY_UP:
            case KeyConstants.KEY_DOWN:
                return mAdapter.tryHandleKeyEvent(recyclerView, event.getKeyCode(), event);
            case KeyConstants.KEY_ENT:
                actionFilter.callOnClick();
                return true;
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