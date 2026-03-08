package com.souapp76asd.restratiocheck;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWork, editTextRest;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWork = findViewById(R.id.editTextWork);
        editTextRest = findViewById(R.id.editTextRest);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Ratio will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRatio();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRatio() {
        String workStr = editTextWork.getText().toString().trim();
        String restStr = editTextRest.getText().toString().trim();

        if (workStr.isEmpty() || restStr.isEmpty()) {
            Toast.makeText(this, "Enter work and rest time.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double work = Double.parseDouble(workStr);
            double rest = Double.parseDouble(restStr);

            if (work < 0 || rest < 0) {
                resultText = "Both values must be ≥ 0.";
            } else if (work == 0 && rest == 0) {
                resultText = "Ratio is undefined for all zero input.";
            } else if (rest == 0) {
                resultText = "Work : Rest = ∞ : 0";
            } else {
                // Reduce ratio to simplest integer form if possible
                int gcd = gcd((int)Math.round(work), (int)Math.round(rest));
                int w = (int)Math.round(work);
                int r = (int)Math.round(rest);
                if (gcd > 0) {
                    w = w / gcd;
                    r = r / gcd;
                }
                resultText = String.format(Locale.US, "Work : Rest = %d : %d", w, r);
            }

            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Input valid numbers only.", Toast.LENGTH_SHORT).show();
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    // Euclidean algorithm
    private int gcd(int a, int b) {
        if (b == 0) return Math.abs(a);
        return gcd(b, a % b);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RestRatioCheck Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWork.setText("");
        editTextRest.setText("");
        resultText = "";
        textResult.setText("Ratio will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}