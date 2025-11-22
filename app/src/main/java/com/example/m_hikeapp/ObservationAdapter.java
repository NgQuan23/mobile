package com.example.m_hikeapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder> {

    private List<Observation> observations;

    public ObservationAdapter(List<Observation> observations) {
        this.observations = observations;
    }

    @NonNull
    @Override
    public ObservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.observation_item, parent, false);
        return new ObservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObservationViewHolder holder, int position) {
        Observation observation = observations.get(position);
        holder.observationTextView.setText(observation.getObservation());
        holder.timeTextView.setText(observation.getTime());
        holder.commentsTextView.setText(observation.getComments());
    }

    @Override
    public int getItemCount() {
        return observations.size();
    }

    static class ObservationViewHolder extends RecyclerView.ViewHolder {
        TextView observationTextView;
        TextView timeTextView;
        TextView commentsTextView;

        ObservationViewHolder(@NonNull View itemView) {
            super(itemView);
            observationTextView = itemView.findViewById(R.id.observationTextView);
            timeTextView = itemView.findViewById(R.id.timeTextView);
            commentsTextView = itemView.findViewById(R.id.commentsTextView);
        }
    }
}
