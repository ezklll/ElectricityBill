package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
    }

    // Reloads the list every time the page is shown
    @Override
    protected void onResume() {
        super.onResume();
        ArrayList<Bill> bills = new DatabaseHelper(this).getAll();
        ListView list = findViewById(R.id.listBills);
        list.setEmptyView(findViewById(R.id.tvEmpty));
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bills));
        list.setOnItemClickListener((parent, view, position, rowId) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("id", bills.get(position).id);
            startActivity(intent);
        });
    }
}