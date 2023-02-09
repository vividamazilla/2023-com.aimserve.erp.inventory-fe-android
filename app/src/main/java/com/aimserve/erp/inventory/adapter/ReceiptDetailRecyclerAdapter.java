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
import com.aimserve.erp.inventory.model.ReceiptLine;
import com.aimserve.erp.inventory.ui.ReceiptDetailFragment;

import java.util.List;

public class ReceiptDetailRecyclerAdapter extends RecyclerView.Adapter<ReceiptDetailRecyclerAdapter.ViewHolder> {
    private static final String TAG = "ReceiptDetailRecyclerAdapter";
    private ReceiptDetailFragment mContext;
    private List<ReceiptLine> mReceiptLines;
    private List<String> mReceiptLinesScanned;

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
                    mContext.toggleEdit(mReceiptLines.get(row_index));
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
                    mContext.toggleEdit(mReceiptLines.get(row_index));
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

    public ReceiptDetailRecyclerAdapter(ReceiptDetailFragment context, List<ReceiptLine> receiptLInes, List<String> receiptLinesScanned) {
        mContext = context;
        mReceiptLines = receiptLInes;
        mReceiptLinesScanned = receiptLinesScanned;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.recycler_line_item, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        viewHolder.getRecyclerLineItemPolineId().setText("PO Line: " + mReceiptLines.get(position).getPolineid());
        viewHolder.getRecyclerLineItemProductvalue().setText("產品: " + mReceiptLines.get(position).getProductvalue());
        viewHolder.getRecyclerLineItemQty().setText("數量: " + mReceiptLines.get(position).getScanqty() + "/" + mReceiptLines.get(position).getExpectedqty());
        viewHolder.getRecyclerLineItemLocator().setText("位置: " + mReceiptLines.get(position).getLocatorid());
        viewHolder.getRecyclerLineItemFrameLayout().setBackgroundColor(mReceiptLinesScanned.contains(mReceiptLines.get(position).getPolineid().toString()) ? Color.parseColor("#dddddd") : Color.parseColor("#ffffff"));

    }

    @Override
    public int getItemCount() {
        return mReceiptLines.size();
    }
}
