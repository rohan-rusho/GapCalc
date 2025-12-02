package com.examples.gapcalc;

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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTimeA, editTextTimeB;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textGapResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTimeA = findViewById(R.id.editTextTimeA);
        editTextTimeB = findViewById(R.id.editTextTimeB);
        btnCalc = findViewById(R.id.btnCalculateGap);
        btnCopy = findViewById(R.id.btnCopyGap);
        btnShare = findViewById(R.id.btnShareGap);
        btnReset = findViewById(R.id.btnResetGap);
        resultCard = findViewById(R.id.resultCardGapCalc);
        textGapResult = findViewById(R.id.textGapResult);

        resultCard.setVisibility(View.VISIBLE);
        textGapResult.setText("The gap will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateGap();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateGap() {
        String timeAStr = editTextTimeA.getText().toString().trim();
        String timeBStr = editTextTimeB.getText().toString().trim();

        if (timeAStr.isEmpty() || timeBStr.isEmpty()) {
            Toast.makeText(this, "Enter both times in HH:MM.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SimpleDateFormat fmt = new SimpleDateFormat("HH:mm", Locale.US);
            Date timeA = fmt.parse(timeAStr);
            Date timeB = fmt.parse(timeBStr);

            long diffMs = Math.abs(timeB.getTime() - timeA.getTime());
            long diffMins = diffMs / (60 * 1000);

            long hour = diffMins / 60;
            long min = diffMins % 60;
            resultText = String.format(Locale.US, "Gap: %02d:%02d (HH:MM)", hour, min);
            textGapResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            // Do not clear input!
        } catch (Exception e) {
            Toast.makeText(this, "Enter times as HH:MM (24h).", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("GapCalc Result", resultText);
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
        editTextTimeA.setText("");
        editTextTimeB.setText("");
        resultText = "";
        textGapResult.setText("The gap will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}