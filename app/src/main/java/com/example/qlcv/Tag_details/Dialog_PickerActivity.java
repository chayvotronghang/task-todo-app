package com.example.qlcv.Tag_details;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import android.widget.TextView;

import com.example.qlcv.R;

public class Dialog_PickerActivity extends Activity {

    private View colorRed, colorPink, colorPurple, colorDeepPurple;
    private View colorIndigo, colorBlue, colorLightBlue, colorCyan;
    private View colorTeal, colorGreen, colorLightGreen, colorLime;
    private View colorYellow, colorAmber, colorOrange, colorDeepOrange;
    private View colorBrown, colorGrey, colorBlueGrey, colorBlack;
    private TextView btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_pick_color);

        // Ánh xạ view
        colorRed = findViewById(R.id.color_red);
        colorPink = findViewById(R.id.color_pink);
        colorPurple = findViewById(R.id.color_purple);
        colorDeepPurple = findViewById(R.id.color_deep_purple);

        colorIndigo = findViewById(R.id.color_indigo);
        colorBlue = findViewById(R.id.color_blue);
        colorLightBlue = findViewById(R.id.color_light_blue);
        colorCyan = findViewById(R.id.color_cyan);

        colorTeal = findViewById(R.id.color_teal);
        colorGreen = findViewById(R.id.color_green);
        colorLightGreen = findViewById(R.id.color_light_green);
        colorLime = findViewById(R.id.color_lime);

        colorYellow = findViewById(R.id.color_yellow);
        colorAmber = findViewById(R.id.color_amber);
        colorOrange = findViewById(R.id.color_orange);
        colorDeepOrange = findViewById(R.id.color_deep_orange);

        colorBrown = findViewById(R.id.color_brown);
        colorGrey = findViewById(R.id.color_grey);
        colorBlueGrey = findViewById(R.id.color_blue_grey);
        colorBlack = findViewById(R.id.color_black);

        btnCancel = findViewById(R.id.btn_cancel);

        // Set listener cho từng màu
        colorRed.setOnClickListener(v -> sendColor("#F44336"));
        colorPink.setOnClickListener(v -> sendColor("#E91E63"));
        colorPurple.setOnClickListener(v -> sendColor("#9C27B0"));
        colorDeepPurple.setOnClickListener(v -> sendColor("#673AB7"));

        colorIndigo.setOnClickListener(v -> sendColor("#3F51B5"));
        colorBlue.setOnClickListener(v -> sendColor("#2196F3"));
        colorLightBlue.setOnClickListener(v -> sendColor("#03A9F4"));
        colorCyan.setOnClickListener(v -> sendColor("#00BCD4"));

        colorTeal.setOnClickListener(v -> sendColor("#009688"));
        colorGreen.setOnClickListener(v -> sendColor("#4CAF50"));
        colorLightGreen.setOnClickListener(v -> sendColor("#8BC34A"));
        colorLime.setOnClickListener(v -> sendColor("#CDDC39"));

        colorYellow.setOnClickListener(v -> sendColor("#FFEB3B"));
        colorAmber.setOnClickListener(v -> sendColor("#FFC107"));
        colorOrange.setOnClickListener(v -> sendColor("#FF9800"));
        colorDeepOrange.setOnClickListener(v -> sendColor("#FF5722"));

        colorBrown.setOnClickListener(v -> sendColor("#795548"));
        colorGrey.setOnClickListener(v -> sendColor("#9E9E9E"));
        colorBlueGrey.setOnClickListener(v -> sendColor("#607D8B"));
        colorBlack.setOnClickListener(v -> sendColor("#000000"));

        btnCancel.setOnClickListener(v -> finish());
    }

    private void sendColor(String colorHex) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("tag_color", colorHex);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}