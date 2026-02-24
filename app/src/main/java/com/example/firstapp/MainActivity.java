package com.example.firstapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;

public class MainActivity extends AppCompatActivity {

    private final String IP = "192.168.1.100"; // Remplacez par l'IP de votre interlocuteur
    private final int PORT = 10000;
    private InetAddress address;
    private DatagramSocket UDPSocket;
    private MyThread receptionThread;

    private TextView textViewExo3;
    private EditText editTextExo3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewExo3 = findViewById(R.id.textViewExo3);
        editTextExo3 = findViewById(R.id.editTextExo3);
        Button button = findViewById(R.id.button);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage(editTextExo3.getText().toString());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            UDPSocket = new DatagramSocket(PORT);
            address = InetAddress.getByName(IP);

            receptionThread = new MyThread(UDPSocket, new MyThread.MyThreadEventListener() {
                @Override
                public void onEventInMyThread(final String data) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            textViewExo3.setText(data);
                        }
                    });
                }
            });
            receptionThread.start();

        } catch (SocketException | UnknownHostException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (receptionThread != null) {
            receptionThread.interrupt();
        }
        if (UDPSocket != null) {
            UDPSocket.close();
        }
    }

    private void sendMessage(final String message) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    byte[] data = message.getBytes();
                    DatagramPacket packet = new DatagramPacket(data, data.length, address, PORT);
                    if (UDPSocket != null) {
                        UDPSocket.send(packet);
                        Log.d("UDP", "Message sent: " + message);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}
