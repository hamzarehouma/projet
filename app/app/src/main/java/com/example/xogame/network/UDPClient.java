package com.example.xogame.network;

import android.util.Log;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDPClient {
    private static final String TAG = "UDPClient";
    private static final int BUFFER_SIZE = 1024;

    private DatagramSocket socket;
    private InetAddress serverAddress;
    private int serverPort;
    private boolean connected = false;

    public interface UDPCallback {
        void onMessageReceived(String message);
        void onError(String error);
    }

    public void connect(String serverIp, int port) throws IOException {
        serverAddress = InetAddress.getByName(serverIp);
        serverPort = port;
        socket = new DatagramSocket();
        connected = true;
        Log.d(TAG, "UDP client connected to " + serverIp + ":" + port);
    }

    public void sendMessage(String message) throws IOException {
        if (!connected || socket == null) {
            throw new IOException("UDP client not connected");
        }

        byte[] sendData = message.getBytes();
        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, serverPort);
        socket.send(sendPacket);
        Log.d(TAG, "UDP message sent: " + message);
    }

    public String receiveMessage() throws IOException {
        if (!connected || socket == null) {
            throw new IOException("UDP client not connected");
        }

        byte[] receiveData = new byte[BUFFER_SIZE];
        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
        socket.receive(receivePacket);
        String message = new String(receivePacket.getData(), 0, receivePacket.getLength());
        Log.d(TAG, "UDP message received: " + message);
        return message;
    }

    public void disconnect() {
        connected = false;
        if (socket != null) {
            socket.close();
            socket = null;
        }
        Log.d(TAG, "UDP client disconnected");
    }

    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
}