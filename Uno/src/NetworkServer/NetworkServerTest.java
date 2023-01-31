package NetworkServer;

import Server.Game.View.GameTUI;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

class NetworkServerTest {
    private final InputStream systemIn = System.in;
    private static NetworkServer server;
    private static GameTUI gameTUI;
    private ByteArrayInputStream inputTextBytes;
    private ByteArrayOutputStream outputTextBytes;
    private static TestingClient tc;

    @BeforeAll
    static void initializeServer() {
        // Create Server:
        gameTUI = new GameTUI();
        server = new NetworkServer(gameTUI);
        Thread sThread = new Thread(server);
        sThread.start();
        // Creating Client:
        tc = new TestingClient();
    }

    @BeforeEach
    private void initializeOutput() {
        outputTextBytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputTextBytes));
    }

    private String getResponse() {
        return outputTextBytes.toString();
    }

    private void typedInput(String input) {
        inputTextBytes = new ByteArrayInputStream(input.getBytes());
        System.setIn(inputTextBytes);
    }

    @Test
    public void testFirstClientJoined() {
        tc.makeHandshake();
        assertEquals("AH", tc.messagesReceived.get(0));
        System.out.println("First client received: " + tc.handshakeAcceptedReceived);
    }


}