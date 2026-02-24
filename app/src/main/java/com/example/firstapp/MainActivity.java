package com.example.firstapp;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private SensorEventListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btn = findViewById(R.id.button);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TextView tv = findViewById(R.id.textView10);
                tv.setText("Alors, c'est pas beau ça ? :D");
            }
        });

        listener= new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent sensorEvent) {
                switch (sensorEvent.sensor.getType()) {
                    case Sensor.TYPE_ACCELEROMETER:
                        TextView tv1 = findViewById(R.id.textView9);
                        TextView tv2 = findViewById(R.id.textView10);
                        TextView tv3 = findViewById(R.id.textView11);

                        tv1.setText(String.valueOf(sensorEvent.values[0]));
                        tv2.setText(String.valueOf(sensorEvent.values[1]));
                        tv3.setText(String.valueOf(sensorEvent.values[2]));
                        break;
                    case Sensor.TYPE_PROXIMITY:
                        TextView tvViewProximity = findViewById(R.id.textViewProximity);
                        tvViewProximity.setText(String.valueOf(sensorEvent.values[0]));
                        break;
                }
            }
            @Override
            public void onAccuracyChanged(Sensor sensor, int i) {}
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        SensorManager manager= (SensorManager) getSystemService(SENSOR_SERVICE);
        Sensor sensorAccelerometer= manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        Sensor sensorProximity = manager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        if (sensorAccelerometer != null) {
            manager.registerListener(listener, sensorAccelerometer, SensorManager.SENSOR_DELAY_UI);
        }
        if (sensorProximity != null) {
            manager.registerListener(listener, sensorProximity, SensorManager.SENSOR_DELAY_UI);
        };
    }
    @Override
    protected void onPause() {
        super.onPause();
        SensorManager manager= (SensorManager) getSystemService(SENSOR_SERVICE);
        manager.unregisterListener(listener);
    }
}