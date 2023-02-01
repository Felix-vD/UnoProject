package NetworkClient;

import NetworkClient.NetworkClientHandler.NetworkClientHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

class NetworkClientTest {
    private ByteArrayInputStream inStream;
    private ByteArrayOutputStream outStream;
    private NetworkClient client;
    private TestingServer ts;
    private Socket socket;
    private NetworkClientHandler nCH;
    @BeforeEach
    void setUp() {
        // Set Up Testing Server:
        ts = new TestingServer();
        // Set Up Client:
        client = new NetworkClient();
        Thread cThread = new Thread(client);
        cThread.start();
        // Create Socket:
        try {
            socket = new Socket("localhost", 7000);
        } catch (IOException e) {

        }
        nCH = new NetworkClientHandler("CLIENT", socket, client);
    }

    private void handleInput(String input) {
        inStream = new ByteArrayInputStream(input.getBytes());
        System.setIn(inStream);
    }

    @Test
    public void testHandshake() {
        String name = "CLIENT";
        String IP = "localhost";
        String port = "7000";
        NetworkClient.main(new String[0]);
        handleInput(name);
        handleInput(IP);
        handleInput(port);
        String input = ts.readInput();
        assertEquals("MH|CLIENT|human_player", input);
    }

    @Test
    public void handlerFunctions() {
        String read = ts.readInput();
        assertEquals("MH|CLIENT|human_player", read);
    }
}