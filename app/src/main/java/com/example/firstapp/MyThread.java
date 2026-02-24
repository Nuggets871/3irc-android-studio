package com.example.firstapp;

import android.util.Log;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

public class MyThread extends Thread {
    private MyThreadEventListener listener;
    private DatagramSocket socket;

    public MyThread(DatagramSocket socket, MyThreadEventListener listener) {
        this.socket = socket;
        this.listener = listener;
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                if (socket == null || socket.isClosed()) {
                    break;
                }
                byte[] data = new byte[1024];
                DatagramPacket packet = new DatagramPacket(data, data.length);
                socket.receive(packet); // Blocking call
                String message = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                Log.d("UDP", "Message received: " + message);
                if (listener != null) {
                    listener.onEventInMyThread(message);
                }
            } catch (IOException e) {
                if (socket != null && !socket.isClosed()) {
                    Log.e("UDP", "Error receiving UDP packet", e);
                }
                break;
            }
        }
    }

    public interface MyThreadEventListener {
        void onEventInMyThread(String data);
    }
}
