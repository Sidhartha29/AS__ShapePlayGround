package com.example.assignment1;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.assignment1.databinding.ActivityMainBinding;
import com.example.assignment1.databinding.ContentMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ContentMainBinding contentBinding;
    private View selectedShape = null;

    private float dX, dY;

    private static final String KEY_SELECTED_ID = "selected_id";
    private static final String KEY_X_PREFIX = "x_";
    private static final String KEY_Y_PREFIX = "y_";
    private static final String KEY_WIDTH_PREFIX = "w_";
    private static final String KEY_HEIGHT_PREFIX = "h_";

    private final int[] shapeIds = {
            R.id.shapeCircle,
            R.id.shapeSquare,
            R.id.shapeTriangle,
            R.id.shapeRectangle,
            R.id.shapeStar
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        contentBinding = ContentMainBinding.bind(binding.contentMainLayout.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Shape Playground");
        }

        updateOrientationLabel();
        setupShapes();
        setupSlider();
        setupResetButton();

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }
    }

    private void updateOrientationLabel() {
        int orientation = getResources().getConfiguration().orientation;
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            contentBinding.orientationIndicator.setText("Landscape Mode");
        } else {
            contentBinding.orientationIndicator.setText("Portrait Mode");
        }
    }

    private void setupShapes() {
        View.OnTouchListener touchListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        selectShape(view);
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        // Lift effect
                        view.animate().translationZ(20f).scaleX(1.1f).scaleY(1.1f).setDuration(100).start();
                        
                        dX = view.getX() - event.getRawX();
                        dY = view.getY() - event.getRawY();
                        break;
                        
                    case MotionEvent.ACTION_MOVE:
                        float newX = event.getRawX() + dX;
                        float newY = event.getRawY() + dY;
                        
                        // Boundary checks (optional, but makes it feel more "solid")
                        newX = Math.max(0, Math.min(newX, contentBinding.canvas.getWidth() - view.getWidth()));
                        newY = Math.max(0, Math.min(newY, contentBinding.canvas.getHeight() - view.getHeight()));
                        
                        view.setX(newX);
                        view.setY(newY);
                        break;
                        
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        // Drop effect
                        view.animate().translationZ(0f).scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                        break;
                }
                return true;
            }
        };

        for (int id : shapeIds) {
            findViewById(id).setOnTouchListener(touchListener);
        }
    }

    private void selectShape(View view) {
        if (selectedShape != null) {
            selectedShape.setSelected(false);
            selectedShape.animate().alpha(1.0f).setDuration(200).start();
        }
        
        selectedShape = view;
        selectedShape.setSelected(true);
        selectedShape.bringToFront(); // Z-ordering
        selectedShape.animate().alpha(0.8f).setDuration(200).start();

        // Sync slider
        contentBinding.resizeSlider.setValue(selectedShape.getLayoutParams().width);
    }

    private void setupSlider() {
        contentBinding.resizeSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (selectedShape != null && fromUser) {
                ViewGroup.LayoutParams params = selectedShape.getLayoutParams();
                float ratio = (float) params.height / params.width;
                params.width = (int) value;
                params.height = (int) (value * ratio);
                selectedShape.setLayoutParams(params);
            }
        });
    }

    private void setupResetButton() {
        contentBinding.btnReset.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            Intent intent = getIntent();
            finish();
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedShape != null) {
            outState.putInt(KEY_SELECTED_ID, selectedShape.getId());
        }

        for (int id : shapeIds) {
            View v = findViewById(id);
            outState.putFloat(KEY_X_PREFIX + id, v.getX());
            outState.putFloat(KEY_Y_PREFIX + id, v.getY());
            outState.putInt(KEY_WIDTH_PREFIX + id, v.getLayoutParams().width);
            outState.putInt(KEY_HEIGHT_PREFIX + id, v.getLayoutParams().height);
        }
    }

    private void restoreState(Bundle savedInstanceState) {
        contentBinding.canvas.post(() -> {
            for (int id : shapeIds) {
                View v = findViewById(id);
                if (savedInstanceState.containsKey(KEY_X_PREFIX + id)) {
                    v.setX(savedInstanceState.getFloat(KEY_X_PREFIX + id));
                    v.setY(savedInstanceState.getFloat(KEY_Y_PREFIX + id));
                    
                    ViewGroup.LayoutParams params = v.getLayoutParams();
                    params.width = savedInstanceState.getInt(KEY_WIDTH_PREFIX + id);
                    params.height = savedInstanceState.getInt(KEY_HEIGHT_PREFIX + id);
                    v.setLayoutParams(params);
                }
            }

            int selectedId = savedInstanceState.getInt(KEY_SELECTED_ID, -1);
            if (selectedId != -1) {
                selectShape(findViewById(selectedId));
            }
        });
    }
}
