package NetworkServer;

import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Client.Player.Hand;
import NetworkServer.NetworkServerHandler.NetworkServerHandler;
import NetworkServer.ServerProtocol.ServerProtocol;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;
import Server.Game.Model.ColorSequences;
import Server.Game.Model.Game.GameType;
import Server.Game.Model.PlayerLists.PlayersList;
import Server.Game.View.Contract.StateRepresentation;

import java.util.ArrayList;

/**
 * This class is a mediator between the state of the game and the clients. Every piece of logic in gameLogic is somehow
 * linked to this class and informs the client about everything he needs to know to play a meaningful game of uno. That
 * includes informing about player picking up cards, playing cards, playing +2/+4, the list of active players, points each
 * player has collected, current top card, whose turn it is and all the game mode specific information such as which players
 * switch hand sin Seven-0 and so on.
 */
public class ServerMessageManager implements StateRepresentation {
    // FIELD VARIABLES:
    private NetworkServer server;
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
        System.out.println(PlayersList.getInstance().getList().size() + " players in the game...");
    }

    /**
     * This method will send the game information (specific to each player) corresponding to the player in question.
     * This includes the current top card of the playing stack, their respective hand of cards and a list of players
     * in order or play. Lastly this method is responsible for setting a players turn to true if it is his turn and to
     * false if it's not his turn.
     * @ensures turn is true is only sent to ONE player
     */
    public void gameInformation() {
        getServer().checkPlayers();
        Card tc = null;
        if(GameType.SEVEN_O == getServer ().getGameController ().getGameType () || GameType.NORMAL == getServer ().getGameController ().getGameType ()){
            tc = getServer().getGameController().getNetworkedGameLogic().getTopCard();
        }else{
            tc = getServer ().getGameController ().getNetworkedProgressiveGameLogic ().getTopCard ();
        }

        for (NetworkServerHandler handler: getServer().getHandlers()) {
            // arg[4] in GI:   YOUR TURN STATUS
            String yourTurn = "";
            Player playerFound = getServer().getGameController().findPlayerFromName(handler.getClientName());
            int index = PlayersList.getInstance().getList().indexOf(playerFound);
            if (getServer ().getGameController ().getGameType () == GameType.NORMAL) {
                if (index == getServer().getGameController().getNetworkedGameLogic().getCurrentIndex()) {
                    yourTurn = "true";
                } else {
                    yourTurn = "false";
                }
            } else if (getServer ().getGameController ().getGameType () == GameType.SEVEN_O) {
                if (index == getServer().getGameController().getNetworkedSeven0GameLogic ().getCurrentIndex()) {
                    yourTurn = "true";
                } else {
                    yourTurn = "false";
                }
            }else{
                if (index == getServer().getGameController().getNetworkedProgressiveGameLogic ().getCurrentIndex ()) {
                    yourTurn = "true";
                } else {
                    yourTurn = "false";
                }
            }
            //arg[1] in GI  TOP CARD OF PLAYING STACK
            String card = "";
            if (getServer ().getGameController ().getGameType () == GameType.NORMAL) {
                if (tc.getColor().equals(Color.SPECIAL)) {
                    card = getServer().getGameController().getNetworkedGameLogic().getTableController().getTable().getCurrentColor().toString() + " " + tc.getValue();
                } else {
                    card = cardRepresentation(tc);
                }
            }else if (getServer ().getGameController ().getGameType () == GameType.SEVEN_O) {
                if (tc.getColor().equals(Color.SPECIAL)) {
                    card = getServer().getGameController().getNetworkedSeven0GameLogic().getTableController().getTable().getCurrentColor().toString() + " " + tc.getValue();
                } else {
                    card = cardRepresentation(tc);
                }
            }else{
                if (tc.getColor().equals(Color.SPECIAL)) {
                    card = getServer().getGameController().getNetworkedProgressiveGameLogic().getTableController().getTable().getCurrentColor().toString() + " " + tc.getValue();
                } else {
                    card = cardRepresentation(tc);
                }
            }
            String handView = "";
            String playersInOrder = "";
            if (playerFound != null) {
                // arg[2] in GI  PLAYER HAND
                playerFound = getServer().getGameController().findPlayerFromName(handler.getClientName());
                Hand hand = playerFound.getPlayerHand();
                for (int i = 0; i < hand.getCards().size(); i++) { // TODO: can be made into a method.
                    Card currentCard = hand.getCards().get(i);
                    if (i == (hand.getCards().size() - 1)) {
                        handView += cardRepresentation(currentCard);
                    } else {
                        handView += cardRepresentation(currentCard) + ";";
                    }
                }
                // arg[3]    LIST OF PLAYERS
                ArrayList<Player> players = PlayersList.getInstance().getList();
                for (int i = 0; i < players.size(); i++) {
                    Player pl = players.get(i);
                    String piece;
                    piece =  pl.getName() + ":" + pl.getScore() + ":" + pl.getPlayerHand().getCards().size();
                    if (i == (players.size() - 1)) {
                        playersInOrder += piece;
                    } else {
                        playersInOrder += piece + ";";
                    }
                }
                getServer().sendToHandler(handler, "BGI", card, handView, playersInOrder, yourTurn);
            }
        }
    }

    /**
     * This method is used in the circumstance that the first card is a WILD.
     * @param playerName of type String, representing the name of the player.
     */
    public void firstCardWildCard(String playerName){
        getServer().sendToHandler(getServer().findHandlerFromName(playerName), "AC");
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
        getServer().sendToHandler(sH,"DPC", cardRepresentation(card));
    }
    /**
     * This method creates a string of all the +2/+4 cards in a players hand that he could play to respond to a
     * previously played +2/+4
     */
    public void createHandProgressive(String cardValue, Player player, int amountOfCards){
        String handView = "";
        ArrayList<Card> playerHand = player.getPlayerHand().getCards();
        if(cardValue.equals("+2")){
            for(int i = 0; i < playerHand.size(); i++){
                if (playerHand.get(i).getValue().equals(Value.DRAW_TWO) && i == (playerHand.size() - 1)) {
                    handView += cardRepresentation(playerHand.get(i));
                } else {
                    handView += cardRepresentation(playerHand.get(i)) + ";";
                }
            }
        }else if(cardValue.equals ("+4")){
            for(int i = 0; i < playerHand.size(); i++){
                if (playerHand.get(i).getValue().equals(Value.WILD_FOUR) && i == (playerHand.size() - 1)) {
                    handView += cardRepresentation(playerHand.get(i));
                } else {
                    handView += cardRepresentation(playerHand.get(i)) + ";";
                }
            }
        }
        NetworkServerHandler sh = getServer().findHandlerFromName(player.getName());
        getServer().sendToHandler(sh, "PH", handView, String.valueOf (amountOfCards));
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
        getServer().sendToHandlers(getServer().getHandlers(), "GE", winnerGame.getName());
    }
    /**
     * This method sends the information regarding which players swapped their Hands.
     * @param otherPLayer the player whose hand got switched with the hand of the player who played a seven
     * @param thisPlayer the player who played a seven to switch hands
     */
    public void handsSwapped(String otherPLayer, String thisPlayer){
        String message = "Player " + otherPLayer + " and " + thisPlayer + " swapped their hands.";
        getServer().sendToHandlers(getServer().getHandlers(), "BIM", message);
    }
    /**
     * This method sends the information regarding how many cards were picked up by a player during progressive game
     * mode.
     * @param cardsPickedUp amount of cards picked up
     * @param playerNameWhoPickedCards String name of player who picked up the cards
     */
    public void cardsPickedUp(int cardsPickedUp, String playerNameWhoPickedCards){
        String message = playerNameWhoPickedCards + " picked up " + cardsPickedUp + " Cards.";
        getServer().sendToHandlers(getServer().getHandlers(), "BIM", message);
    }

    public void canPlayDrawTwoWildFour(String onlyPossibleChoice, int amountOfCardToBePickedUp){
        String message = "You can play a " + onlyPossibleChoice + " otherwise you will have to pick up " + amountOfCardToBePickedUp + " cards.";
        getServer().sendToHandlers(getServer().getHandlers(), "BIM", message);
    }

    /**
     * This method will send the game type that was chosen to play.
     */
    public void gameStart(String gameType){
        getServer().sendToHandlers(getServer().getHandlers(), "GST", gameType);
    }

    public void playerDisconnected(Card topCard) {
        gameInformation();
    }

    /**
     * This method send the scoreboard after every completed round and the leaderboard at the end of a game.
     */
    public void sendScoreboard() {
        String message = scoreboardRepresentation(PlayersList.getInstance().getList());
        getServer().sendToHandlers(getServer().getHandlers(), ServerProtocol.ServerCommands.BIM.toString(), message);
    }

    /**
     * For Seven-0 uno this will inform the players that all player hands were passed on in direction of play once a 0 is
     * played
     */
    public void handsPassedOn() {
        getServer().sendToHandlers(getServer().getHandlers(), ServerProtocol.ServerCommands.BIM.toString(), "The hands of all players have been passed on in the direction of game's play. Best of luck!");
    }
}
