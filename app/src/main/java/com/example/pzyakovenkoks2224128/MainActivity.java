package com.example.pzyakovenkoks2224128;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GestureDetectorCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private List<String> names;
    private int currentIndex = 0;

    private RelativeLayout main_layout;
    private TextView tvTxt;

    private GestureDetectorCompat swipeDetector;

    private static final int SWIPE_MIN_DISTANCE = 130;
    private static final int SWIPE_MAX_DISTANCE = 300;
    private static final int SWIPE_MIN_VELOCITY = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        dbHelper.createDb();
        names = dbHelper.getAllNames();

        if (names.isEmpty()) {
            names.add("Нет данных в БД");
        }

        main_layout = findViewById(R.id.main_layout);
        tvTxt = findViewById(R.id.tvTxt);
        updateText();

        swipeDetector = new GestureDetectorCompat(this, new MyGestureListener());
        main_layout.setOnTouchListener((v, event) -> swipeDetector.onTouchEvent(event));
    }

    private void updateText() {
        String text = (currentIndex < names.size()) ? names.get(currentIndex) : "Конец списка";
        tvTxt.setText(text);
    }

    private class MyGestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {

            if (Math.abs(e1.getY() - e2.getY()) > SWIPE_MAX_DISTANCE) {
                return false;
            }

            if (e2.getX() - e1.getX() > SWIPE_MIN_DISTANCE && Math.abs(velocityX) > SWIPE_MIN_VELOCITY) {
                if (currentIndex > 0) {
                    currentIndex--;
                    updateText();
                }
                return true;
            }

            if (e1.getX() - e2.getX() > SWIPE_MIN_DISTANCE && Math.abs(velocityX) > SWIPE_MIN_VELOCITY) {
                if (currentIndex < names.size() - 1) {
                    currentIndex++;
                    updateText();
                }
                return true;
            }

            return false;
        }
    }
}