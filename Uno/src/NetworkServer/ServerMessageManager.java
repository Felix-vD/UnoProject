package NetworkServer;

import Client.Player.Factory.Player;
import Client.Player.Hand;
import NetworkServer.NetworkServerHandler.NetworkServerHandler;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.ColorSequences;
import Server.Game.Model.PlayerLists.PlayersList;
import Server.Game.View.Contract.StateRepresentation;

import java.util.ArrayList;

public class ServerMessageManager implements StateRepresentation {
    // FIELD VARIABLES:
    private NetworkServer server;
    // TODO: Will need to pass the ServerTUI into the game as it is created so that it can directly access the Server to send stuff to the clients.

    private static ServerMessageManager instance;

    // CONSTRUCTOR:

    /**
     * This method returns the server that the ServerMessageManager is using.
     * @param server of type NetworkServer, representing the server.
     */
    private ServerMessageManager(NetworkServer server) {
        this.server = server;
    }

    /**
     * This method is used to return the static instance of the ServerMessageManager. A new one cannot be instantiated as it is created once by the server in the same package.
     * @return of type ServerMessageManager, representing the instance.
     */
    public static ServerMessageManager getInstance() {
        return instance;
    }

    /**
     * This method involves the server creating the new ServerMessageManager.
     * @param server of type NetworkServer, representing the server.
     */
    protected static void setInstance(NetworkServer server) {
        instance = new ServerMessageManager(server);
    }

    // GETTER:

    /**
     * This method returns the server that the ServerMessageManager is managing.
     * @return of type <>NetworkServer<>, representing the server.
     */
    private NetworkServer getServer() {
        return this.server;
    }

    // METHODS:

    // TODO: Ignored Protocol Commands (which should be addressed by the server itself) are: AH, IAD, GST, RP, Error

    /**
     * This method is used to gather the game-relevant information of a player joining to send to all the handlers.
     * @param player of type Player, representing the player.
     */
    public void playerJoined(Player player) {
        getServer().sendToHandlers(getServer().getHandlers(), "BPJ", player.getName());
    }

    // TESTING ONLY:
    public void printToServer(String input) {
        getServer().printToMain(input);
    }

    /**
     * This method is used to inform when a round has started.
     */
    public void roundStarted() {
        getServer().sendToHandlers(getServer().getHandlers(), "RST");
    }

    /**
     * This method will send the game information (specific to each player) corresponding to the player in question.
     * @param topCard of type <>Card<>, representing the top card.
     * @param playersList of type ArrayList<Player>, representing the list of players.
     */
    public void gameInformation(Card topCard, ArrayList<Player> playersList) {
        // TODO: Needs to check the index of the player and see if it is their turn, otherwise it does not add true.
        getServer().checkPlayers(); // TODO: check if the sockets are alive and ! null. SHOULD BE MOVED EARLIER.
        for (NetworkServerHandler handler: getServer().getHandlers()) {
            // TODO: PERFORM VALIDATION IF IT IS THEIR TURN BY ACCESSING THE GAME-LOGIC. // Redundant checking.
            // arg[4] in GI:
            String yourTurn = "";
            Player playerFound = getServer().getGameController().findPlayerFromName(handler.getClientName());
            int index = PlayersList.getInstance().getList().indexOf(playerFound);
            if (getServer().getGameController().getNetworkedGameLogic() == null) {
//                getServer().sendToHandlers(getServer().getHandlers(), "CHINESE");
            }
            if (index == getServer().getGameController().getNetworkedGameLogic().getCurrentIndex()) {
                yourTurn = "true";
            } else {
                yourTurn = "false";
            }
            // arg[1] in GI
            String card = "";
            if (topCard.getColor().equals(Color.SPECIAL)) {
                card = getServer().getNetworkedGameLogic().getTableController().getTable().getCurrentColor().toString() + topCard.getValue();
            } else {
                card = cardRepresentation(topCard);
            }
            String handView = "";
            String playersInOrder = ""; // TODO: Can be null at some point
            if (playerFound != null) { // TODO: COLORIZE THE CURRENT PLAYER! See if the colorization affects the .equals().
                // arg[2] in GI
                playerFound = getServer().getGameController().findPlayerFromName(handler.getClientName());
                Hand hand = playerFound.getPlayerHand();
                for (int i = 0; i < hand.getCards().size(); i++) { // TODO: can be made into a method.
                    Card currentCard = hand.getCards().get(i);
                    if (i == (hand.getCards().size() - 1)) {
                        handView += cardRepresentation(currentCard);
                    } else {
                        handView += cardRepresentation(currentCard) + ":";
                    }
                }
                // arg[3]
                ArrayList<Player> players = PlayersList.getInstance().getList();
                for (int i = 0; i < players.size(); i++) {
                    Player pl = players.get(i);
                    String piece;
                    piece =  pl.getName() + ":" + pl.getPlayerHand().getCards().size() + ":" + pl.getScore();
                    if (i == (players.size() - 1)) {
                        playersInOrder += piece;
                    } else {
                        playersInOrder += piece + ";";
                    }
                }
                getServer().sendToHandler(handler, "BGI", card, handView, playersInOrder, yourTurn);
            } // TODO: Check if the player exists, if the socket disconnected, we need the appropriate validation here.
        }
    }

    /**
     * This method sends the information regarding a card that was played to all NetworkServerHandlers.
     * @param player of type <>Player<>, representing the player who played the card.
     * @param card of type <>Card<>, representing the card.
     */
    public void cardPlayed(Player player, Card card) {
        getServer().sendToHandlers(getServer().getHandlers(), "BCP", player.getName(), cardRepresentation(card));
    }

    /**
     * This method sends the information regarding a card being drawn to all NetworkServerHandlers.
     * @param player of type <>Player<>, representing the player who drew a card.
     */
    public void cardDrawn(Player player) {
        getServer().sendToHandlers(getServer().getHandlers(), "BDC", player.getName());
    }

    /**
     * This method sends the information regarding a playable card being picked.
     * @param card of type <>Card<>, representing the card.
     */
    public void playableCardPicked(Card card, Player player) {
        NetworkServerHandler sH = getServer().findHandlerFromName(player.getName());
        // TODO: Implement one-way methods for the case where the player picked up a valid card.
        getServer().sendToHandler(sH, card.toString(), player.getName());
    }

    /**
     * This method sends the information regarding a player being skipped to all NetworkServerHandlers.
     * @param playerSkipped of type <>Player<>, representing the player who was skipped.
     */
    public void turnSkipped(Player playerSkipped) {
        getServer().sendToHandlers(getServer().getHandlers(), "BTS", playerSkipped.getName());
    }

    /**
     * This method sends the information regarding the direction being changed to all NetworkServerHandlers.
     * @param direction of type boolean, representing the direction.
     */
    public void reversePlayed(boolean direction) {
        String dir;
        if (direction) {
            dir = "clockwise -->";
        } else {
            dir = "<-- counter-clockwise";
        }
        getServer().sendToHandlers(getServer().getHandlers(), "BRS", dir);
    }

    /**
     * This method sends the information regarding whether not a player left the game.
     * @param player of type <>Player<>.
     */
    public void leftGame(Player player) {
        getServer().sendToHandlers(getServer().getHandlers(), "BLG", player.getName());
    }

    /**
     * This method sends the information regarding whether a player won the round.
     * @param winnerRound of type <>Player<>, representing the player.
     */
    public void roundEnded(Player winnerRound) {
        getServer().sendToHandlers(getServer().getHandlers(), "RE", winnerRound.getName());
    }

    /**
     * This method sends the information regarding whether a player won the game.
     * @param winnerGame of type <>Player<>, representing the player.
     */
    public void gameEnded(Player winnerGame) {
        getServer().sendToHandlers(getServer().getHandlers(), "BPJ", winnerGame.getName());
    }
}
