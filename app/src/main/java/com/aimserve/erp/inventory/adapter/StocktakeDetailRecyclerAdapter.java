package com.aimserve.erp.inventory.adapter;

import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.constants.KeyConstants;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.ProductLine;
import com.aimserve.erp.inventory.model.StockTakeLine;
import com.aimserve.erp.inventory.ui.StockTakeDetailFragment;

import java.util.HashMap;
import java.util.List;

// public class StocktakeDetailRecyclerAdapter extends RecyclerView.Adapter<StocktakeDetailRecyclerAdapter.ViewHolder> {
public class StocktakeDetailRecyclerAdapter extends InputTrackingRecyclerViewAdapter<StocktakeDetailRecyclerAdapter.ViewHolder> {
    private static final String TAG = "StockTakeDetailRecyclerAdapter";
    private StockTakeDetailFragment mContext;
    private List<StockTakeLine> mStockTakeLines;
    private HashMap<String, LocatorLine> mLocators;
    private HashMap<String, ProductLine> mProducts;
    private static int row_index = -1;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout recyclerLineItemFrameLayout;
        private final TextView recyclerLineItemProductName, recyclerLineItemProductvalue, recyclerLineItemQty, recyclerLineItemLocator;
        private final Button recyclerLineItemButton;

        public ViewHolder(View v) {
            super(v);
            v.setOnClickListener(v1 -> {
                row_index = getAbsoluteAdapterPosition();
                mContext.toggleEdit(mStockTakeLines.get(row_index));
            });
            v.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (event.getAction() == KeyEvent.ACTION_UP)
                        if (keyCode == KeyConstants.KEY_ENT || keyCode == KeyConstants.KEY_RIGHT) {
                            row_index = getAbsoluteAdapterPosition();
                            mContext.toggleEdit(mStockTakeLines.get(row_index));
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
            recyclerLineItemButton.setOnClickListener(view -> {
                int row_index = getAbsoluteAdapterPosition();
                mContext.toggleEdit(mStockTakeLines.get(row_index));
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

    public StocktakeDetailRecyclerAdapter(StockTakeDetailFragment context, List<StockTakeLine> stockTakeLines,
                                          HashMap<String, LocatorLine> locators, HashMap<String, ProductLine> products) {
        super(context.getContext());
        mContext = context;
        this.mStockTakeLines = stockTakeLines;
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
        StockTakeLine st = mStockTakeLines.get(position);
        viewHolder.getRecyclerLineItemProductName().setText("名稱: " +
                (mProducts.containsKey(st.getProductid().toString()) ? mProducts.get(st.getProductid().toString()).getProductname_cn() : st.getProductid().toString()));
        viewHolder.getRecyclerLineItemProductvalue().setText("產品: " + (mProducts.containsKey(st.getProductid().toString()) ? mProducts.get(st.getProductid().toString()).getProductvalue() : ""));
        viewHolder.getRecyclerLineItemQty().setText("數量: " + st.getScanqty());
        viewHolder.getRecyclerLineItemLocator().setText("位置: " + mLocators.get(st.getLocatorid().toString()).getLocatorvalue());
    }

    @Override
    public int getItemCount() {
        return mStockTakeLines.size();
    }
}
