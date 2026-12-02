package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Spinner spMonth;
    private EditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvResult;
    private Button btnSave;
    private DatabaseHelper db;
    private Bill current;   // last calculated result
    private int editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        spMonth = findViewById(R.id.spMonth);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvResult = findViewById(R.id.tvResult);
        btnSave = findViewById(R.id.btnSave);

        // Edit mode: fill the form with the saved record
        editId = getIntent().getIntExtra("id", -1);
        if (editId != -1) {
            Bill b = db.get(editId);
            if (b != null) {
                spMonth.setSelection(b.monthIndex);
                etUnits.setText(String.valueOf(b.units));
                sbRebate.setProgress(b.rebate);
                tvRebate.setText("Rebate: " + b.rebate + "%");
                btnSave.setText("Update");
            }
        }

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                tvRebate.setText("Rebate: " + value + "%");
                if (fromUser) clearResult();
            }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });

        etUnits.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { clearResult(); }
            public void afterTextChanged(Editable s) { }
        });

        spMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int position, long id) {
                if (current != null && current.monthIndex != position) clearResult();
            }
            public void onNothingSelected(AdapterView<?> p) { }
        });

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    // Stops an outdated result from being saved after an input changes
    private void clearResult() {
        current = null;
        btnSave.setEnabled(false);
        tvResult.setText("Total charges: -\nFinal cost: -");
    }

    private void calculate() {
        if (spMonth.getSelectedItemPosition() == 0) {
            toast("Please select a month");
            return;
        }
        String text = etUnits.getText().toString().trim();
        if (text.isEmpty()) {
            etUnits.setError("Please enter the units used");
            etUnits.requestFocus();
            return;
        }
        int units;
        try {
            units = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a whole number");
            return;
        }
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            etUnits.requestFocus();
            return;
        }

        current = new Bill();
        current.id = editId;
        current.monthIndex = spMonth.getSelectedItemPosition();
        current.month = spMonth.getSelectedItem().toString();
        current.units = units;
        current.rebate = sbRebate.getProgress();
        current.total = Bill.calculateTotal(units);
        current.finalCost = Bill.calculateFinal(current.total, current.rebate);

        tvResult.setText("Total charges: " + Bill.money(current.total)
                + "\nFinal cost: " + Bill.money(current.finalCost));
        btnSave.setEnabled(true);
    }

    private void save() {
        if (current == null) return;
        boolean ok = editId == -1 ? db.insert(current) : db.update(current);
        if (!ok) {
            toast("Could not save the record");
            return;
        }
        toast(editId == -1 ? "Record saved" : "Record updated");
        btnSave.setEnabled(false);
        if (editId != -1) finish();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}