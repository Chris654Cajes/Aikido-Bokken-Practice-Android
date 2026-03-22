package com.aikido.breath;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionAdapter adapter;
    private List<DatabaseHelper.SessionRecord> sessions;
    private RecyclerView recycler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = DatabaseHelper.getInstance(this);
        recycler = findViewById(R.id.recyclerHistory);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());

        Button btnClear = findViewById(R.id.btnClearAll);
        btnClear.setOnClickListener(v -> confirmClear());

        loadData();
    }

    private void loadData() {
        sessions = db.getAllSessions();
        TextView tvEmpty = findViewById(R.id.tvEmpty);

        if (sessions.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
            adapter = new SessionAdapter(this, sessions);
            recycler.setAdapter(adapter);
        }

        // Summary stats — manual loop instead of stream() for API 21 compat
        int totalSessions = sessions.size();
        int totalCorrect  = 0;
        int totalAll      = 0;
        for (DatabaseHelper.SessionRecord s : sessions) {
            totalCorrect += s.correctCount;
            totalAll     += s.correctCount + s.incorrectCount;
        }
        double overallAcc = totalAll > 0 ? (totalCorrect * 100.0 / totalAll) : 0;

        ((TextView) findViewById(R.id.tvTotalSessions)).setText(String.valueOf(totalSessions));
        ((TextView) findViewById(R.id.tvTotalCorrect)).setText(String.valueOf(totalCorrect));
        TextView tvAcc = findViewById(R.id.tvOverallAccuracy);
        tvAcc.setText(totalAll > 0
                ? String.format(Locale.getDefault(), "%.0f%%", overallAcc)
                : "—");
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Sessions?")
                .setMessage("This will permanently delete all breathing session records.")
                .setPositiveButton("Clear", (d, w) -> {
                    db.clearAll();
                    loadData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
