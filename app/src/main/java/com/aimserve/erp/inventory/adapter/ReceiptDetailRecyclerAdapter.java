package com.aimserve.erp.inventory.adapter;

import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.constants.KeyConstants;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.ProductLine;
import com.aimserve.erp.inventory.model.ReceiptLine;
import com.aimserve.erp.inventory.ui.ReceiptDetailFragment;

import java.util.HashMap;
import java.util.List;

//public class ReceiptDetailRecyclerAdapter extends RecyclerView.Adapter<ReceiptDetailRecyclerAdapter.ViewHolder> {
public class ReceiptDetailRecyclerAdapter extends InputTrackingRecyclerViewAdapter<ReceiptDetailRecyclerAdapter.ViewHolder> {
    private static final String TAG = "ReceiptDetailRecyclerAdapter";
    private Fragment mContext;
    private List<ReceiptLine> mReceiptLines;
    private List<String> mReceiptLinesScanned;
    private HashMap<String, LocatorLine> mLocators;
    private HashMap<String, ProductLine> mProducts;
    private static int row_index = -1;
    public class ViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout recyclerLineItemFrameLayout;
        private final TextView recyclerLineItemProductName, recyclerLineItemProductvalue, recyclerLineItemQty, recyclerLineItemLocator;
        private final Button recyclerLineItemButton;

        public ViewHolder(View v) {
            super(v);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    row_index = getAbsoluteAdapterPosition();
                    ((ReceiptDetailFragment)mContext).toggleEdit(mReceiptLines.get(row_index), false);
                }
            });
            v.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (event.getAction() == KeyEvent.ACTION_UP)
                        if (keyCode == KeyConstants.KEY_ENT || keyCode == KeyConstants.KEY_RIGHT) {
                            row_index = getAbsoluteAdapterPosition();
                            ((ReceiptDetailFragment)mContext).toggleEdit(mReceiptLines.get(row_index), false);
                            return true;
                        }
                    return false;
                }
            });
            v.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    ColorDrawable selectedDrawable = new ColorDrawable(hasFocus ? 0xFFBDBDBD : 0X00000000);
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                        v.setBackground(selectedDrawable);
                    } else {
                        v.setBackgroundDrawable(selectedDrawable);
                    }
                }
            });
            recyclerLineItemFrameLayout = v.findViewById(R.id.recyclerLineItemFrameLayout);
            recyclerLineItemProductName = v.findViewById(R.id.recyclerLineItemProductName);
            recyclerLineItemProductvalue = v.findViewById(R.id.recyclerLineItemProductvalue);
            recyclerLineItemQty = v.findViewById(R.id.recyclerLineItemQty);
            recyclerLineItemLocator = v.findViewById(R.id.recyclerLineItemLocator);
            recyclerLineItemButton = v.findViewById(R.id.recyclerLineItemButton);
            recyclerLineItemButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int row_index = getAbsoluteAdapterPosition();
                    ((ReceiptDetailFragment)mContext).toggleEdit(mReceiptLines.get(row_index), false);
                }
            });
        }

        public TextView getRecyclerLineItemProductName() {
            return recyclerLineItemProductName;
        }

        public TextView getRecyclerLineItemProductvalue() {
            return recyclerLineItemProductvalue;
        }

        public TextView getRecyclerLineItemQty() {
            return recyclerLineItemQty;
        }

        public TextView getRecyclerLineItemLocator() {
            return recyclerLineItemLocator;
        }

        public FrameLayout getRecyclerLineItemFrameLayout() {
            return recyclerLineItemFrameLayout;
        }
    }

    public ReceiptDetailRecyclerAdapter(Fragment fragment, List<ReceiptLine> receiptLInes, List<String> receiptLinesScanned,
                                        HashMap<String, LocatorLine> locators, HashMap<String, ProductLine> products) {
        super(fragment.getContext());
        mContext = fragment;
        mReceiptLines = receiptLInes;
        mReceiptLinesScanned = receiptLinesScanned;
        mLocators = locators;
        mProducts = products;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.recycler_line_item, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        boolean isSelected = position == getSelectedItem();
        ColorDrawable selectedDrawable = new ColorDrawable(isSelected ? 0xFFBDBDBD : 0X00000000);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            viewHolder.itemView.setBackground(selectedDrawable);
        } else {
            viewHolder.itemView.setBackgroundDrawable(selectedDrawable);
        }
        viewHolder.itemView.setSelected(isSelected);
        viewHolder.getRecyclerLineItemProductName().setText("名稱: " + mReceiptLines.get(position).getProductname());
        viewHolder.getRecyclerLineItemProductvalue().setText("產品: " + mReceiptLines.get(position).getProductvalue());
        viewHolder.getRecyclerLineItemQty().setText("數量: " + mReceiptLines.get(position).getScanqty() + "/" + mReceiptLines.get(position).getExpectedqty());
        viewHolder.getRecyclerLineItemLocator().setText("位置: " + mLocators.get(mReceiptLines.get(position).getLocatorid().toString()).getLocatorvalue());
//        viewHolder.getRecyclerLineItemFrameLayout().setBackgroundColor(mReceiptLinesScanned.contains(mReceiptLines.get(position).getProductvalue().toLowerCase(Locale.ROOT)) ? Color.parseColor("#dddddd") : Color.parseColor("#ffffff"));
    }

    @Override
    public int getItemCount() {
        return mReceiptLines.size();
    }
}
