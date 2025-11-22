package com.example.m_hikeapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    private List<Hike> hikes;
    private Context context;

    public HikeAdapter(Context context, List<Hike> hikes) {
        this.context = context;
        this.hikes = hikes;
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.hike_item, parent, false);
        return new HikeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikes.get(position);
        holder.hikeNameTextView.setText(hike.getName());
        holder.hikeLocationTextView.setText(hike.getLocation());
        holder.hikeDateTextView.setText(hike.getDate());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, HikeDetailActivity.class);
                intent.putExtra("hike_id", hike.getId());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return hikes.size();
    }

    static class HikeViewHolder extends RecyclerView.ViewHolder {
        TextView hikeNameTextView;
        TextView hikeLocationTextView;
        TextView hikeDateTextView;

        HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            hikeNameTextView = itemView.findViewById(R.id.hikeNameTextView);
            hikeLocationTextView = itemView.findViewById(R.id.hikeLocationTextView);
            hikeDateTextView = itemView.findViewById(R.id.hikeDateTextView);
        }
    }
}
