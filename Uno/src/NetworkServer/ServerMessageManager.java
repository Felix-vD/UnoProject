package NetworkServer;

import Client.Player.Factory.Player;
import Client.Player.Hand;
import NetworkServer.NetworkServer;
import NetworkServer.NetworkServerHandler.NetworkServerHandler;
import Server.Game.Controller.ModelControllers.GameLogic;
import Server.Game.Model.Card.Card;
import Server.Game.View.Contract.StateRepresentation;

import java.util.ArrayList;

public class ServerMessageManager implements StateRepresentation {
    // FIELD VARIABLES:
    NetworkServer server;
    // TODO: Will need to pass the ServerTUI into the game as it is created so that it can directly access the Server to send stuff to the clients.

    // CONSTRUCTOR:

    /**
     * This method returns the server that the ServerMessageManager is using.
     * @param server of type NetworkServer, representing the server.
     */
    private ServerMessageManager(NetworkServer server) {
        this.server = server;
    }

    // GETTER:

    /**
     * This method returns the server that the ServerMessageManager is managing.
     * @return of type <>NetworkServer<>, representing the server.
     */
    public NetworkServer getServer() {
        return this.server;
    }

    // METHODS:

    // TODO: Ignored Protocol Commands (which should be addressed by the server itself) are: AH, IAD, GST,

    /**
     * This method is used to gather the game-relevant information of a player joining to send to all the handlers.
     * @param player of type Player, representing the player.
     */
    public void playerJoined(Player player) {
        getServer().sendToHandlers(getServer().getHandlers(), "BPJ", player.getName());
    }

    /**
     * This method is used to inform when a round has started.
     */
    public void roundStarted() {
        getServer().sendToHandlers(getServer().getHandlers(), "RST");
    }

    public void gameInformation(Card topCard, ArrayList<Player> playersList) {
        // TODO: Needs to check the index of the player and see if it is their turn, otherwise it does not add true.
        for (NetworkServerHandler handler: getServer().getHandlers()) {
            // TODO: PERFORM VALIDATION IF IT IS THEIR TURN BY ACCESSING THE GAME-LOGIC.
            String yourTurn = "";
//            if (handler.getPlayerName().equals())
        }
        // Also needs to go through all and invoke the sendToHandler method for specifications.
        // Get the colored string from the card.
        String card = cardRepresentation(topCard);
        // Produce argument for the hand.
        Hand playerHand = playersList.get(0).getPlayerHand();
        String hand = "";
        for(int i = 0; i < playerHand.getCards().size(); i++) {
            if (i == (playerHand.getCards().size() - 1)) {
                hand += cardRepresentation(playerHand.getCards().get(i));
            }
        }

    }




}
