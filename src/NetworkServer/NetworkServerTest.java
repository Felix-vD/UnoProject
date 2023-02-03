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
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

class NetworkServerTest {
    private static NetworkServer server;
    private static GameTUI gameTUI;
    private static TestingClient admin;
    private static TestingClient client;
    static byte[] input = "N".getBytes();



    /**
     * This method will set up the conditions for testing the server.
     */
    @BeforeAll
    static void initializeServer() {
        System.setIn(new ByteArrayInputStream(input));
        // Create Server:
        gameTUI = new GameTUI();
        server = new NetworkServer(gameTUI);
        Thread sThread = new Thread(server);
        sThread.start();
        // Creating Client:
        admin = new TestingClient("CLIENT1");
    }

    /**
     * This method will just test if the Server is sending the random requests, testing the sending capabilities.
     */
    @Test
    public void testServerSendingRandom() {
        // Creating handshake to test if connection is made successfully:
        admin.makeHandshake();
        assertEquals("AH", admin.messagesReceived.get(0));
        // Sending arbitrary input to see if the handler receives it:
        server.sendToHandlers(server.getHandlers(), "IAD");
        assertEquals("IAD", admin.readInput());
        server.sendToHandlers(server.getHandlers(), "RST");
        assertEquals("RST", admin.readInput());
        server.sendToHandlers(server.getHandlers(), "BGI", "RANDOM", "RANDOM", "RANDOM", "RANDOM");
        assertTrue(admin.readInput().contains("BGI"));
    }

    /**
     * This method is used to test the Server's response intelligence; whether it is sufficiently capable of responding with the correct (predicted) commands.
     * You may notice that some sections of the test are left commented out: this is because of the inconsistency in the Network request sending: sometimes
     * the broadcast of a player joining happens before the broadcast of the game starting. In other cases, the first card may be a special case (such as a SKIP), so
     * it will broadcast the turn skipping instead of the player's hand. Sometimes, the test would not run sufficiently either, as the client would send the request
     * before the server was ready to take the request. All of this means that the sections left uncommented are the most consistent ones. If the method does not run properly,
     * it may require re-running.
     */
    @Test
    public void testServerSendingGameExecutionToAdmin() {
        // Creating list of already held arguments to avoid duplication by Server.
        ArrayList<String> receivedArgumentsAdmin = new ArrayList<>();
        admin.makeHandshake();
        client = new TestingClient("CLIENT2");
        client.makeHandshake();// Testing if Admin received IAD command o
        String input;
        // Should witness Player Joining Duplication:
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (!receivedArgumentsAdmin.contains(input)) {
            assertEquals("BPJ", input.split("\\|")[0]); // means that ServerHandler's doBroadcastPlayerJoined() works although it duplicates the output.
        }
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (!receivedArgumentsAdmin.contains(input)) {
            assertEquals("BIM", input.split("\\|")[0]);
        } else {
            input = admin.readInput();
            updateArguments(receivedArgumentsAdmin, input);
            String firstCommand = input.split("\\|")[0];
            assertTrue(firstCommand.equals("IAD")); // means that ServerHandler's doInformAdmin().
        }
        admin.start();
        // Should receive round start information:
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (!receivedArgumentsAdmin.contains(input)) {
            assertEquals("RST", input.split("\\|")[0]); // means that ServerHandler's doBroadcastRoundStart() works.
        }
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        String[] inputSplit = input.split("\\|");
        if (!receivedArgumentsAdmin.contains(input)) {
            assertTrue(inputSplit[0].equals("BGI") || inputSplit[0].equals("BTS") || inputSplit[0].equals("BRS"));
        }
    }

    private void updateArguments(ArrayList<String> list, String argument) {
        if (!list.contains(argument)) {
            list.add(argument);
        } else {
            System.out.println("ALREADY HAVE IT:" + argument);
        }
    }

}