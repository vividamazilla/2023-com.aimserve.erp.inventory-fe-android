package com.aimserve.erp.inventory.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.model.ShipmentLine;
import com.aimserve.erp.inventory.ui.ShipmentDetailFragment;

import java.util.List;

public class ShipmentDetailRecyclerAdapter extends RecyclerView.Adapter<ShipmentDetailRecyclerAdapter.ViewHolder> {
    private static final String TAG = "ShipmentDetailRecyclerAdapter";
    private ShipmentDetailFragment mContext;
    private List<ShipmentLine> mShipmentLines;
    private List<String> mShipmentLinesScanned;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout recyclerLineItemFrameLayout;
        private final TextView recyclerLineItemPolineId, recyclerLineItemProductvalue, recyclerLineItemQty, recyclerLineItemLocator;
        private final Button recyclerLineItemButton;

        public ViewHolder(View v) {
            super(v);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int row_index = getAbsoluteAdapterPosition();
                    mContext.toggleEdit(mShipmentLines.get(row_index));
                }
            });
            recyclerLineItemFrameLayout = v.findViewById(R.id.recyclerLineItemFrameLayout);
            recyclerLineItemPolineId = v.findViewById(R.id.recyclerLineItemPolineId);
            recyclerLineItemProductvalue = v.findViewById(R.id.recyclerLineItemProductvalue);
            recyclerLineItemQty = v.findViewById(R.id.recyclerLineItemQty);
            recyclerLineItemLocator = v.findViewById(R.id.recyclerLineItemLocator);
            recyclerLineItemButton = v.findViewById(R.id.recyclerLineItemButton);
            recyclerLineItemButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int row_index = getAbsoluteAdapterPosition();
                    mContext.toggleEdit(mShipmentLines.get(row_index));
                }
            });
        }

        public TextView getRecyclerLineItemPolineId() {
            return recyclerLineItemPolineId;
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

    public ShipmentDetailRecyclerAdapter(ShipmentDetailFragment context, List<ShipmentLine> shipmentLines, List<String> shipmentLinesScanned) {
        mContext = context;
        mShipmentLines = shipmentLines;
        mShipmentLinesScanned = shipmentLinesScanned;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.recycler_line_item, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        viewHolder.getRecyclerLineItemPolineId().setText("SHIP Line: " + mShipmentLines.get(position).getShipmentlineid());
        viewHolder.getRecyclerLineItemProductvalue().setText("產品: " + mShipmentLines.get(position).getProductvalue());
        viewHolder.getRecyclerLineItemQty().setText("數量: " + mShipmentLines.get(position).getScanqty() + "/" + mShipmentLines.get(position).getExpectedqty());
        viewHolder.getRecyclerLineItemLocator().setText("位置: " + mShipmentLines.get(position).getLocatorid());
        viewHolder.getRecyclerLineItemFrameLayout().setBackgroundColor(mShipmentLinesScanned.contains(mShipmentLines.get(position).getShipmentlineid().toString()) ? Color.parseColor("#dddddd") : Color.parseColor("#ffffff"));

    }

    @Override
    public int getItemCount() {
        return mShipmentLines.size();
    }
}
