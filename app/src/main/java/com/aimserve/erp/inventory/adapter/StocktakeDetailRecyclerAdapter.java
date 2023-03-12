package com.aimserve.erp.inventory.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.model.LocatorLine;
import com.aimserve.erp.inventory.model.ProductLine;
import com.aimserve.erp.inventory.model.StockTakeLine;
import com.aimserve.erp.inventory.ui.StockTakeDetailFragment;

import java.util.HashMap;
import java.util.List;

public class StocktakeDetailRecyclerAdapter extends RecyclerView.Adapter<StocktakeDetailRecyclerAdapter.ViewHolder> {
    private static final String TAG = "ReceiptDetailRecyclerAdapter";
    private StockTakeDetailFragment mContext;
    private List<StockTakeLine> mStockTakeLines;
    private HashMap<String, LocatorLine> mLocators;
    private HashMap<String, ProductLine> mProducts;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout recyclerLineItemFrameLayout;
        private final TextView recyclerLineItemProductName, recyclerLineItemProductvalue, recyclerLineItemQty, recyclerLineItemLocator;
        private final Button recyclerLineItemButton;

        public ViewHolder(View v) {
            super(v);
            v.setOnClickListener(v1 -> {
                int row_index = getAbsoluteAdapterPosition();
                mContext.toggleEdit(mStockTakeLines.get(row_index));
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
        StockTakeLine st = mStockTakeLines.get(position);
        viewHolder.getRecyclerLineItemProductName().setText("名稱: " +
                (mProducts.containsKey(st.getProductid().toString()) ? mProducts.get(st.getProductValue()).getProductname_cn() : st.getProductid().toString()));
        viewHolder.getRecyclerLineItemProductvalue().setText("產品: " + st.getProductValue());
        viewHolder.getRecyclerLineItemQty().setText("數量: " + st.getScanqty());
        viewHolder.getRecyclerLineItemLocator().setText("位置: " + mLocators.get(st.getLocatorid().toString()).getLocatorvalue());
    }

    @Override
    public int getItemCount() {
        return mStockTakeLines.size();
    }
}
