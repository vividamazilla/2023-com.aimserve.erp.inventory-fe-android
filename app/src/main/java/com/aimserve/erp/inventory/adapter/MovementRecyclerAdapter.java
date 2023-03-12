package com.aimserve.erp.inventory.adapter;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.aimserve.erp.inventory.R;
import com.aimserve.erp.inventory.model.Movement;
import com.aimserve.erp.inventory.ui.MovementDetailFragment;

import java.util.List;

public class MovementRecyclerAdapter extends RecyclerView.Adapter<MovementRecyclerAdapter.ViewHolder> {
    private static final String TAG = "MovementRecyclerAdapter";
    private Context mContext;
    private List<Movement> mMovements;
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
                    MovementRecyclerAdapter.this.notifyDataSetChanged();
                    FragmentTransaction transaction = ((FragmentActivity)mContext).getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.nav_host_fragment, new MovementDetailFragment(mMovements.get(row_index)));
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

    public MovementRecyclerAdapter(Context context, List<Movement> movements) {
        mContext = context;
        mMovements = movements;

    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.recycler_list_item, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        viewHolder.getTextViewDocId().setText(mMovements.get(position).getDocumentno());
        viewHolder.getTextViewProvider().setVisibility(View.GONE);
//        viewHolder.getTextViewProvider().setText("目的地: " + mMovements.get(position).getMovementdate());
        viewHolder.getTextViewQty().setText("件數: " + mMovements.get(position).getLinecount());
        viewHolder.getTextViewDate().setText("移倉日期: " + mMovements.get(position).getMovementdate());
        viewHolder.getRecyclerListItemFrameLayout().setBackgroundColor(row_index == position ? Color.parseColor("#dddddd") : Color.parseColor("#ffffff"));
    }

    @Override
    public int getItemCount() {
        return mMovements.size();
    }
}
