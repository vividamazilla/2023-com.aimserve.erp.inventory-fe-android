package com.aimserve.erp.inventory.adapter;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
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
import com.aimserve.erp.inventory.model.ShipmentLine;
import com.aimserve.erp.inventory.ui.ShipmentDetailFragment;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;

//public class ShipmentDetailRecyclerAdapter extends RecyclerView.Adapter<ShipmentDetailRecyclerAdapter.ViewHolder> {
public class ShipmentDetailRecyclerAdapter extends InputTrackingRecyclerViewAdapter<ShipmentDetailRecyclerAdapter.ViewHolder> {
    private static final String TAG = "ShipmentDetailRecyclerAdapter";
    private ShipmentDetailFragment mContext;
    private List<ShipmentLine> mShipmentLines;
    private List<String> mShipmentLinesScanned;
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
                    mContext.toggleEdit(mShipmentLines.get(row_index), false);
                }
            });
            v.setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (event.getAction() == KeyEvent.ACTION_UP)
                        if (keyCode == KeyConstants.KEY_ENT || keyCode == KeyConstants.KEY_RIGHT) {
                            row_index = getAbsoluteAdapterPosition();
                            mContext.toggleEdit(mShipmentLines.get(row_index), false);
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
                    mContext.toggleEdit(mShipmentLines.get(row_index), false);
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

    public ShipmentDetailRecyclerAdapter(ShipmentDetailFragment context, List<ShipmentLine> shipmentLines, List<String> shipmentLinesScanned,
                                         HashMap<String, LocatorLine> locators, HashMap<String, ProductLine> products) {
        super(context.getContext());
        mContext = context;
        mShipmentLines = shipmentLines;
        mShipmentLinesScanned = shipmentLinesScanned;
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
        viewHolder.getRecyclerLineItemProductName().setText("名稱: " + mShipmentLines.get(position).getProductname());
        viewHolder.getRecyclerLineItemProductvalue().setText("產品: " + mShipmentLines.get(position).getProductvalue());
        viewHolder.getRecyclerLineItemQty().setText("數量: " + mShipmentLines.get(position).getScanqty() + "/" + mShipmentLines.get(position).getExpectedqty());
        viewHolder.getRecyclerLineItemLocator().setText("位置: " + mLocators.get(mShipmentLines.get(position).getLocatorid().toString()).getLocatorvalue());
//        viewHolder.getRecyclerLineItemFrameLayout().setBackgroundColor(mShipmentLinesScanned.contains(mShipmentLines.get(position).getProductvalue().toLowerCase(Locale.ROOT)) ? Color.parseColor("#dddddd") : Color.parseColor("#ffffff"));
    }

    @Override
    public int getItemCount() {
        return mShipmentLines.size();
    }
}
