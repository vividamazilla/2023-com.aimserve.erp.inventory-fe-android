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
import com.aimserve.erp.inventory.model.StockTake;
import com.aimserve.erp.inventory.ui.StockTakeDetailFragment;

import java.util.List;

public class StockTakeRecyclerAdapter extends RecyclerView.Adapter<StockTakeRecyclerAdapter.ViewHolder> {
    private static final String TAG = "StockTakeRecyclerAdapter";
    private Context mContext;
    private List<StockTake> mStockTakes;
    private static int row_index = -1;

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout recyclerListItemFrameLayout;
        private final TextView textViewDocId, textViewProvider, textViewQty, textViewDate;

        public ViewHolder(View v) {
            super(v);
            v.setOnClickListener(v1 -> {
                row_index = getAbsoluteAdapterPosition();
                StockTakeRecyclerAdapter.this.notifyDataSetChanged();
                FragmentTransaction transaction = ((FragmentActivity)mContext).getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.nav_host_fragment, new StockTakeDetailFragment(mStockTakes.get(row_index).getStocktakeid()));
                transaction.commit();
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

    public StockTakeRecyclerAdapter(Context context, List<StockTake> StockTakes) {
        mContext = context;
        mStockTakes = StockTakes;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.recycler_list_item, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        viewHolder.getTextViewDocId().setText(mStockTakes.get(position).getDocumentno());
        viewHolder.getTextViewProvider().setText("位置: " + mStockTakes.get(position).getWarehousename());
        viewHolder.getTextViewQty().setText("件數: " + mStockTakes.get(position).getLinecount().toString());
        viewHolder.getTextViewDate().setText("盤點日期: " + mStockTakes.get(position).getStocktakedate());
    }

    @Override
    public int getItemCount() {
        return mStockTakes.size();
    }
}
