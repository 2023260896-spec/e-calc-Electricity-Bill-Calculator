package com.example.e_calc;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnit;
    RadioGroup radioGroup;
    TextView tvTotal, tvFinal;
    Button btnCalculate, btnHistory, btnAbout;
    DBHelper dbHelper;

    double total = 0, finalCost = 0, rebate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        radioGroup = findViewById(R.id.radioGroupRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        dbHelper = new DBHelper(this);

        String[] months = {
                "January","February","March","April","May","June",
                "July","August","September","October","November","December"
        };
        spinnerMonth.setAdapter(
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        months
                )
        );

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAndSave();
            }
        });

        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(
                        new Intent(MainActivity.this, HistoryActivity.class)
                );
            }
        });

        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(
                        new Intent(MainActivity.this, AboutActivity.class)
                );
            }
        });
    }

    private void calculateAndSave() {

        if (etUnit.getText().toString().isEmpty()) {
            Toast.makeText(this,
                    "Please enter electricity unit",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double unit = Double.parseDouble(etUnit.getText().toString());

        if (unit < 1 || unit > 1000) {
            Toast.makeText(this,
                    "Unit must be between 1 and 1000",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int selected = radioGroup.getCheckedRadioButtonId();
        if (selected == -1) {
            Toast.makeText(this,
                    "Please select rebate",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rb = findViewById(selected);
        rebate = Double.parseDouble(
                rb.getText().toString().replace("%", "")
        ) / 100;

        if (unit <= 200)
            total = unit * 0.218;
        else if (unit <= 300)
            total = 200 * 0.218 + (unit - 200) * 0.334;
        else if (unit <= 600)
            total = 200 * 0.218 + 100 * 0.334 + (unit - 300) * 0.516;
        else
            total = 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (unit - 600) * 0.546;

        finalCost = total - (total * rebate);

        tvTotal.setText(String.format("Total Charges (RM): %.2f", total));
        tvFinal.setText(String.format("Final Cost (RM): %.2f", finalCost));

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String month = spinnerMonth.getSelectedItem().toString();

        db.execSQL(
                "INSERT INTO bill (month, unit, rebate, total, final_cost) VALUES (" +
                        "'" + month + "', " +
                        unit + ", " +
                        rebate + ", " +
                        total + ", " +
                        finalCost + ")"
        );

        Toast.makeText(this,
                "Calculated and saved successfully",
                Toast.LENGTH_SHORT).show();
    }
}
