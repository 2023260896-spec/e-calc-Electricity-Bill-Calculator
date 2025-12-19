package com.example.e_calc;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    EditText etMonth, etUnit, etTotal, etFinal;
    RadioGroup radioGroupRebate;
    Button btnUpdate, btnDelete;
    DBHelper dbHelper;
    int recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);


        etMonth = findViewById(R.id.etMonth);
        etUnit = findViewById(R.id.etUnit);
        etTotal = findViewById(R.id.etTotal);
        etFinal = findViewById(R.id.etFinal);
        radioGroupRebate = findViewById(R.id.radioGroupRebate);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        dbHelper = new DBHelper(this);

        recordId = getIntent().getIntExtra("record_id", -1);

        loadData();

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateData();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteData();
            }
        });
    }


    private void loadData() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM bill WHERE id = " + recordId, null);

        if (cursor.moveToFirst()) {

            etMonth.setText(cursor.getString(1));
            etUnit.setText(String.valueOf(cursor.getDouble(2)));


            double rebateDecimal = cursor.getDouble(3);
            int rebatePercent = (int) (rebateDecimal * 100);

            switch (rebatePercent) {
                case 0: radioGroupRebate.check(R.id.r0); break;
                case 1: radioGroupRebate.check(R.id.r1); break;
                case 2: radioGroupRebate.check(R.id.r2); break;
                case 3: radioGroupRebate.check(R.id.r3); break;
                case 4: radioGroupRebate.check(R.id.r4); break;
                case 5: radioGroupRebate.check(R.id.r5); break;
            }

            etTotal.setText(String.format("%.2f", cursor.getDouble(4)));
            etFinal.setText(String.format("%.2f", cursor.getDouble(5)));
        }

        cursor.close();
    }


    private void updateData() {

        if (radioGroupRebate.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this,
                    "Please select rebate",
                    Toast.LENGTH_SHORT).show();
            return;
        }


        double unit = Double.parseDouble(etUnit.getText().toString());


        int selected = radioGroupRebate.getCheckedRadioButtonId();
        RadioButton rb = findViewById(selected);


        double rebate = Double.parseDouble(
                rb.getText().toString().replace("%", "")
        ) / 100;

        double total;


        if (unit <= 200)
            total = unit * 0.218;
        else if (unit <= 300)
            total = 200 * 0.218 + (unit - 200) * 0.334;
        else if (unit <= 600)
            total = 200 * 0.218 + 100 * 0.334 + (unit - 300) * 0.516;
        else
            total = 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (unit - 600) * 0.546;

        double finalCost = total - (total * rebate);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL(
                "UPDATE bill SET " +
                        "unit=" + unit + ", " +
                        "rebate=" + rebate + ", " +
                        "total=" + total + ", " +
                        "final_cost=" + finalCost +
                        " WHERE id=" + recordId
        );

        Toast.makeText(this,
                "Data updated successfully",
                Toast.LENGTH_SHORT).show();

        setResult(RESULT_OK);
        finish();

    }

    private void deleteData() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("DELETE FROM bill WHERE id=" + recordId);

        Toast.makeText(this,
                "Data deleted",
                Toast.LENGTH_SHORT).show();

        setResult(RESULT_OK);
        finish();
    }
}
