package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        db = new DatabaseHelper(this);
        id = getIntent().getIntExtra("id", -1);

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        });

        findViewById(R.id.btnDelete).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete record")
                        .setMessage("Are you sure you want to delete this record?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            db.delete(id);
                            Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Bill b = db.get(id);
        if (b == null) {
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvDetail)).setText(
                "Month: " + b.month
                        + "\nUnits used: " + b.units + " kWh"
                        + "\nTotal charges: " + Bill.money(b.total)
                        + "\nRebate: " + b.rebate + "%"
                        + "\nFinal cost: " + Bill.money(b.finalCost));
    }
}