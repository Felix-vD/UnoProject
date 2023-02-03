package NetworkServer;

import NetworkServer.Contract.PackageActions;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class TestingClient implements PackageActions {
    public static final int PORT = 7010;
    public static final String IP = "localhost";
    public  String name;
    public static final String TYPE = "human_player";
    public ArrayList<String> messagesReceived = new ArrayList<>();
    public BufferedReader in;
    public PrintWriter out;
    public Socket socket;

    public TestingClient(String name) {
        this.name = name;
        try {
            this.socket = new Socket(IP, PORT);
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        } catch (IOException e) {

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

    public void makeHandshake() {
        String message = dataPackager("MH", name, TYPE);
        out.println(message);
        String read = readInput();
        if (read.contains("AH")) {
            messagesReceived.add(read);
        } else {
            System.out.println("INVALID READ, GOT: " + read);
        }
    }

    public void keepReading() {
        String input = readInput();
        while (input != null) {
            messagesReceived.add(input);
        }
    }

    public void start() {
        out.println("SG|NORMAL");
    }



}
