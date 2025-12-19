package com.example.e_calc;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewHistory;
    DBHelper dbHelper;
    String[] displayData;
    int[] recordIds;


    private static final int REQUEST_DETAIL = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewHistory = findViewById(R.id.listViewHistory);
        dbHelper = new DBHelper(this);

        loadData();
    }

    private void loadData() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, month, final_cost FROM bill",
                null
        );

        displayData = new String[cursor.getCount()];
        recordIds = new int[cursor.getCount()];

        int i = 0;
        while (cursor.moveToNext()) {
            recordIds[i] = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(2);

            displayData[i] = month + " - RM " + String.format("%.2f", finalCost);
            i++;
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayData
        );

        listViewHistory.setAdapter(adapter);

        listViewHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Intent intent = new Intent(
                        HistoryActivity.this,
                        DetailActivity.class
                );
                intent.putExtra("record_id", recordIds[position]);

                startActivityForResult(intent, REQUEST_DETAIL);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_DETAIL && resultCode == RESULT_OK) {
            loadData(); // refresh ListView instantly
        }
    }
}
