package NetworkClient;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class TestingServer {
    public static final int PORT = 7000;
    public static final String IP = "localhost";
    public ArrayList<String> messagesReceived = new ArrayList<>();
    public BufferedReader in;
    public PrintWriter out;
    public Socket client;
    public ServerSocket serverSocket;

    public TestingServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            client = serverSocket.accept();
            this.in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            this.out = new PrintWriter(new OutputStreamWriter(client.getOutputStream()), true);
        } catch (IOException e) {
            System.out.println("Could not make streams.");
        }
    }

    public String readInput() {
        String input = "NONE";
        try {
            input = in.readLine();
        } catch (IOException e) {

        }
        return input;
    }
}
