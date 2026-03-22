package com.aikido.breath;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.ViewHolder> {

    private final List<DatabaseHelper.SessionRecord> sessions;
    private final Context context;

    public SessionAdapter(Context context, List<DatabaseHelper.SessionRecord> sessions) {
        this.context  = context;
        this.sessions = sessions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_session, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DatabaseHelper.SessionRecord rec = sessions.get(position);

        // Date formatting
        String dateStr = new SimpleDateFormat("MMM d, yyyy  HH:mm", Locale.getDefault())
                .format(new Date(rec.startTime));
        holder.tvDate.setText(dateStr);

        // Counts
        holder.tvCorrect.setText(rec.correctCount + " correct");
        holder.tvIncorrect.setText(rec.incorrectCount + " needs work");

        // Accuracy
        if (rec.correctCount + rec.incorrectCount > 0) {
            holder.tvAccuracy.setText(String.format(Locale.getDefault(),
                    "%.0f%%", rec.accuracyPercent));
        } else {
            holder.tvAccuracy.setText("—");
        }

        // Status dot color
        boolean good = rec.accuracyPercent >= 70;
        holder.statusDot.setBackgroundResource(good ? R.drawable.dot_correct : R.drawable.dot_incorrect);
    }

    @Override
    public int getItemCount() {
        return sessions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvCorrect, tvIncorrect, tvAccuracy;
        View statusDot;

        ViewHolder(View v) {
            super(v);
            tvDate      = v.findViewById(R.id.tvSessionDate);
            tvCorrect   = v.findViewById(R.id.tvSessionCorrect);
            tvIncorrect = v.findViewById(R.id.tvSessionIncorrect);
            tvAccuracy  = v.findViewById(R.id.tvSessionAccuracy);
            statusDot   = v.findViewById(R.id.statusDot);
        }
    }
}
