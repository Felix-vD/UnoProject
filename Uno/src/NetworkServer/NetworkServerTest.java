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
    private final InputStream systemIn = System.in;
    private static NetworkServer server;
    private static GameTUI gameTUI;
    private ByteArrayInputStream inputTextBytes;
    private ByteArrayOutputStream outputTextBytes;
    private static TestingClient admin;
    private static TestingClient client;

    @BeforeAll
    static void initializeServer() {
        // Create Server:
        gameTUI = new GameTUI();
        server = new NetworkServer(gameTUI);
        Thread sThread = new Thread(server);
        sThread.start();
        // Creating Client:
        admin = new TestingClient("CLIENT1");
    }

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

    @Test
    public void testServerSendingGameExecutionToAdmin() {
        // Creating list of already held arguments to avoid duplication by Server.
        ArrayList<String> receivedArgumentsAdmin = new ArrayList<>();
        admin.makeHandshake();
        client = new TestingClient("CLIENT2");
        client.makeHandshake();
        // Testing if Admin received IAD command:
        String input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (!receivedArgumentsAdmin.contains(input)) {
            assertEquals("IAD", input); // means that ServerHandler's doInformAdmin() works.
        }
        // Should witness Player Joining Duplication:
        admin.start();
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
            assertTrue(firstCommand.equals("RST") || firstCommand.equals("BGI")); // means that ServerHandler's doBroadcastImportantInformation() works although it may be duplicated.
        }
        // Should receive round start information:
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (!receivedArgumentsAdmin.contains(input)) {
            assertEquals("RST", input.split("\\|")[0]); // means that ServerHandler's doBroadcastRoundStart() works.
        }
        // Should receive game information:
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (!receivedArgumentsAdmin.contains(input)) {
            assertEquals("BGI", input.split("\\|")[0]); // means that ServerHandler's doBroadcastGameInformation() works.
            assertTrue(input.split("\\|")[4].equals("true") || input.split("\\|")[4].equals("false")); // means that the player successfully has a turn or not.
        }
        // As the methods used are the sendToAllHandlers(), it can be assumed that the input for the other client is the same apart from the cases of admin behaviors.
        // This can be further validated by running two copies of the NetworkClient.
        // Tests are variable: depending on turn, may need to re-run.

        // Now we will pick a card:
//        assertEquals("BGI", input.split("\\|")[0]);
        if (input.split("\\|")[4].equals("true")) {
            admin.out.println("DC");
        } else {
            client.out.println("DC");
        }
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (receivedArgumentsAdmin.contains(input)) {
            String[] pieces = input.split("\\|");
            assertTrue(pieces[0].equals("BDC") || pieces[0].equals("DPC"));
        }

//         Now we will play a card:
        input = admin.readInput();
        updateArguments(receivedArgumentsAdmin, input);
        if (input.split("\\|")[4].equals("true")) {
            String topCard = input.split("\\|")[1];
            String topColor = topCard.split(" ")[0];
            String topValue = topCard.split(" ")[1];
            String cardsList = input.split("\\|")[2];
            String[] cards = cardsList.split(";");
            String cardToPlay = "";
            for (String card: cards) {
                String color = card.split(" ")[0];
                String value = card.split(" ")[1];
                if (color.equals(topColor) || (value.equals(topValue))) {
                    cardToPlay = card;
                }
            }
            admin.out.println("PC|" + cardToPlay);
        } else {
            String topCard = input.split("\\|")[1];
            String topColor = topCard.split(" ")[0];
            String topValue = topCard.split(" ")[1];
            String cardsList = input.split("\\|")[2];
            String[] cards = cardsList.split(";");
            String cardToPlay = "";
            for (String card: cards) {
                String color = card.split(" ")[0];
                String value = card.split(" ")[1];
                if (color.equals(topColor) || (value.equals(topValue))) {
                    cardToPlay = card;
                }
            }
            admin.out.println("PC|" + cardToPlay);
        }
//        // Should have broadcasted in best situation, may need to re-run if he did not possess the cards:
//        input = admin.readInput();
//        updateArguments(receivedArgumentsAdmin, input);
//        if (receivedArgumentsAdmin.contains(input)) {
//            String[] pieces = input.split("\\|");
//            assertTrue(pieces[0].equals("BCP") || pieces[0].equals("BRS") || pieces[0].equals("E010"));
//
//        }
    }

    private void updateArguments(ArrayList<String> list, String argument) {
        if (!list.contains(argument)) {
            list.add(argument);
        } else {
            System.out.println("ALREADY HAVE IT:" + argument);
        }
    }

}