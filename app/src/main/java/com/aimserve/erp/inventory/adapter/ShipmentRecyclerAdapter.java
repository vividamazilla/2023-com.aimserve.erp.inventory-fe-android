package com.aimserve.erp.inventory.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.model.Shipment;
import com.aimserve.erp.inventory.ui.ShipmentDetailFragment;

import java.util.List;

public class ShipmentRecyclerAdapter extends RecyclerView.Adapter<ShipmentRecyclerAdapter.ViewHolder> {
    private static final String TAG = "ShipmentRecyclerAdapter";
    private Context mContext;
    private List<Shipment> mShipments;
    private static int row_index = -1;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout recyclerListItemFrameLayout;
        private final TextView textViewDocId, textViewProvider, textViewQty, textViewDate;

        public ViewHolder(View v) {
            super(v);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    row_index = getAbsoluteAdapterPosition();
                    ShipmentRecyclerAdapter.this.notifyDataSetChanged();
                    FragmentTransaction transaction = ((FragmentActivity)mContext).getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.nav_host_fragment, new ShipmentDetailFragment(mShipments.get(row_index).getShipmentid()));
                    transaction.commit();
                }
            });
            recyclerListItemFrameLayout = v.findViewById(R.id.recyclerListItemFrameLayout);
            textViewDocId = v.findViewById(R.id.textViewDocId);
            textViewProvider = v.findViewById(R.id.textViewVendor);
            textViewQty = v.findViewById(R.id.textViewQty);
            textViewDate = v.findViewById(R.id.textViewDate);
        }

        public TextView getTextViewDocId() {
            return textViewDocId;
        }

        public TextView getTextViewProvider() {
            return textViewProvider;
        }

        public TextView getTextViewQty() {
            return textViewQty;
        }

        public TextView getTextViewDate() {
            return textViewDate;
        }

        public FrameLayout getRecyclerListItemFrameLayout() {
            return recyclerListItemFrameLayout;
        }
    }

    public ShipmentRecyclerAdapter(Context context, List<Shipment> shipments) {
        mContext = context;
        mShipments = shipments;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.recycler_list_item, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        viewHolder.getTextViewDocId().setText(mShipments.get(position).getShipmentid().toString());
        viewHolder.getTextViewProvider().setText("客戶: " + mShipments.get(position).getCustomername());
        viewHolder.getTextViewQty().setText("件數: " + mShipments.get(position).getLinecount().toString());
        viewHolder.getTextViewDate().setText("出貨日期: " + mShipments.get(position).getShipmentdate());
        viewHolder.getRecyclerListItemFrameLayout().setBackgroundColor(row_index == position ? Color.parseColor("#dddddd") : Color.parseColor("#ffffff"));
    }

    @Override
    public int getItemCount() {
        return mShipments.size();
    }
}
