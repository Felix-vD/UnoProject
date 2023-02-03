package NetworkServer.Game.Controller.ModelControllers;

import NetworkServer.Game.Model.Player.ComputerPlayer;
import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.Game.Model.Player.Hand;
import NetworkServer.Game.Model.Player.Human;
import NetworkServer.ServerMessageManager;
import NetworkServer.Game.Model.Card.Card;
import NetworkServer.Game.Model.Card.Color;
import NetworkServer.Game.Model.Card.Value;
import NetworkServer.Game.Model.Game.Game;
import NetworkServer.Game.Model.Game.GameType;
import NetworkServer.Game.Model.PlayerLists.PlayersList;
import NetworkServer.Game.View.GameTUI;
import NetworkServer.Game.View.PlayerTUI;
import java.util.ArrayList;

public class NetworkedGameLogic {
    private Game game;
    private GameTUI gameTUI;
    private PlayerTUI playerTUI;
    private TableController tableController;

    //CONSTRUCTOR/s
    /**
     * Creates an instance of GameLogic.
     * @param game of type <>Game</>, which represents the class game.
     * @param gameTUI of type <>GameTUI</>, representing the gameTUI.
     * @param playerTUI of type<>PlayerTUI</> representing the PlayerTUI
     * @param tableController of type<>TableController</> representing the TableController
     */
    public NetworkedGameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        this.game = game;
        this.gameTUI = gameTUI;
        this.playerTUI = playerTUI;
        this.tableController = tableController;
    }

    //GETTERS
    /**
     * Return the game that the GameLogic is managing.
     * @return of type <>NetworkServer.Game</>, returns the game that the GameLogic is managing.
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Return the GameTUI that the GameLogic is managing.
     * @return of type <>GameTUI</>, returns this GameTUI
     */
    public GameTUI getGameTUI() {
        return this.gameTUI;
    }

    /**
     * Return the TableController that the GameLogic is managing.
     * @return of type<>TableController</> returns this TableController
     */
    public TableController getTableController() {
        return this.tableController;
    }

    /**
     * Return the PlayerTUI that the GameLogic is managing.
     * @return of type <>PlayerTUI</> returns this PlayerTUI
     */
    public PlayerTUI getPlayerTUI() {
        return playerTUI;
    }

    /**
     * Micro method for returning the Index of the current player, the index of the player whose turn it is.
     * @return of type <>int</> index of the current player
     */
    public int getCurrentIndex(){
        return getGame().getTable().getCurrentIndex();
    }
    /**
     * Micro method for returning the current player.
     * @return of type <>Player</> return current player
     */
    public Player getCurrentPlayer(){
        return PlayersList.getInstance().getList().get(getCurrentIndex());
    }

    //SETTERS ---------------------------------------------------------------------------------------------------------

    /**
     * Micro method for setting the color of the playing stack.
     * @param color is either YELLOW, BLUE, RED, GREEN or SPECIAL
     * @ensures table color (PlayingStack) is set to parameter color
     */
    public void setColor(Color color){
        getGame().getTable().setCurrentColor(color);
    }

    /**
     * Micro method for setting the index current player whose turn it is.
     * @param index number representing a player at the table
     * @ensures that index >= 0 && index < activePlayers.size();
     */
    public void setIndex(int index){
        getGame().getTable().setCurrentIndex(index);
    }

    // METHODS -------------------------------------------------------------------------------------------------------

    /**
     * This method searches for whether a computer player has already won (as SMM focuses more on the players), and if not,
     * it continues with the turn of the player.
     */
    public void computerPlayerTurnChecker() {
        searchForComputerWinner();
        if (getCurrentPlayer() instanceof ComputerPlayer && getGame().findWinnerInGame() == null) {
            computerPlayerTurn((ComputerPlayer) getCurrentPlayer());
        }
    }

    /**
     * This method searches for a winner in the event that a computer player plays the winning move.
     * @precondition a game which can produce a winner has been setup
     * @postcondition the first person with 0 cards is declared round winner, the first person with points >= 500 is declared global winner
     */
    private synchronized void searchForComputerWinner() {
        if (getGame().findWinnerInGame() != null) {
            if (getGame().getGlobalWinner() != null) {
                ServerMessageManager.getInstance().gameEnded(getGame().getGlobalWinner());
                ServerMessageManager.getInstance().sendScoreboard();
                String sbr = ServerMessageManager.getInstance().scoreboardRepresentation(PlayersList.getInstance().getList());
                String result = sbr.replaceAll("<>", "\n");
                System.out.println(result);
                System.exit(0);
            } else if (getGame().getRoundWinner() != null) {
                ServerMessageManager.getInstance().roundEnded(getGame().getRoundWinner());
                ServerMessageManager.getInstance().sendScoreboard();
                String sbr = ServerMessageManager.getInstance().scoreboardRepresentation(PlayersList.getInstance().getList());
                String result = sbr.replaceAll("<>", "\n");
                System.out.println(result);
                getGame().setRoundWinner(null);
                getGame().setup();
                ServerMessageManager.getInstance().roundStarted();
                firstTurn();
            }
        }
    }

    /**
     * The logic for a player picking up a card instead of playing one.
     * If the card that was picked is playable, it means that a menu will be displayed
     * for the user to decide whether they would like to play this card.
     * The card will then immediately be played: they cannot play a card different
     * from the one they picked.
     * @param player The player who decided to pick up a card.
     * @precondition a card was picked
     * @poscondition if the picked card is playable the player has the choice to play it or keep it
     */
    public void pickNotPlay(Player player) {
        // TESTING CODE:
        ServerMessageManager.getInstance().printToServer(player.getName() + " had " + player.getPlayerHand().getCards().size() + " cards.");
        ArrayList<Card> picked = getGame().getTable().getDeck().draw(1);
        for (Card card: picked) {
            player.getPlayerHand().getCards().add(card);
            System.out.println(player.getName() + " picked up the card: " + getGameTUI().cardRepresentation(card));
            if (getTableController().validMove(card)){
                ServerMessageManager.getInstance().playableCardPicked(card, player);
                computerPlayerTurnChecker();
            } else {
                cyclePlayers();
                ServerMessageManager.getInstance().cardDrawn(player);
                ServerMessageManager.getInstance().gameInformation(getGame().getTable().getDeck().getTopCardPlayingStack(), PlayersList.getInstance().getList());
                computerPlayerTurnChecker();
            }
        }
        ServerMessageManager.getInstance().printToServer(player.getName() + " now has " + player.getPlayerHand().getCards().size() + " cards.");
    }

    /**
     * This method acts as a type of buffer: if the player is a computerPlayer, it initializes the card.
     * Otherwise, it keeps the cardChoice, as seen in the giveTurn method, as null.
     * This method is responsible for choosing a valid card for a Computer Player (CP) to play and returns this card.
     * If the CP does not have any valid cards, the method returns null.
     * @param player computer player whose turn it is.
     * @return of type <>Card<>, representing the card of play (can be null if no valid card available).
     */
    public Card computerPlayerSelection(ComputerPlayer player) {
        Card cardChoice = null;
        int index = getTableController().canPlayMove(player);
        if (index != -1) {
            cardChoice = (player).playCard(index);
        }
        return cardChoice;
    }

    /**
     * The logic for a player who decided to play a turn. This method checks what value the played card has and invokes
     * the appropriate methods to deal with the card played. This method contains the actions for both human and computer
     * players for two game modes, regular uno and Seven-0 Uno.
     * @param card the card that Client chose to play
     * @param player the player who played the card
     * @precondition a valid card is played in accordance to uno rules
     * @postcondition the card is added to the playing stack and the appropriate functionality is applied
     * @ensure color of playing stack is set to card color
     */
    public void applyChoice(Player player, Card card) {
        System.out.println(player.getName() + " about to play: " + getGameTUI().cardRepresentation(card));
        if (player instanceof ComputerPlayer) {
            if (card.getValue().equals(Value.WILD) || card.getValue().equals(Value.WILD_FOUR)) {
                Color colorChoice = ((ComputerPlayer) player).wildChoice();
                Card newTop = new Card(colorChoice, card.getValue());
                getGame().getTable().getDeck().getPlayingStack().add(newTop);
                getGame().getTable().setCurrentColor(colorChoice);
                ServerMessageManager.getInstance().cardPlayed(player, newTop);
            } else {
                getGame().getTable().getDeck().getPlayingStack().add(card);
            }
            removeCard(card);
        } else { // HUMAN
            if (getGame().getGameType().equals(GameType.SEVEN_O) && !card.getValue().equals(Value.SEVEN)) { // If Seven-0 Game-Mode, but card is not a 7, remove it here.
                if (!card.getValue().equals(Value.WILD) && !card.getValue().equals(Value.WILD_FOUR)) {
                    removeCard(card);
                }
            } else if (getGame().getGameType().equals(GameType.NORMAL)) { // In the regular version, we know that if it is a WILD/WILD_FOUR, the cases deal with removal.
                if (!card.getValue().equals(Value.WILD) && !card.getValue().equals(Value.WILD_FOUR)) {
                    removeCard(card);
                }
            }
            getGame().getTable().getDeck().getPlayingStack().add(card);
        }
        switch (card.getValue()) {
            case WILD:
                if (player instanceof Human) {
                    getGame().getTable().setCurrentColor(card.getColor());
                    Card cardWild = new Card(Color.SPECIAL, Value.WILD);
                    removeCard(cardWild);
                }
                cyclePlayers();
                break;
            case WILD_FOUR:
                if (player instanceof Human) {
                    Card cardWildFour = new Card(Color.SPECIAL, Value.WILD_FOUR);
                    removeCard(cardWildFour);
                    getGame().getTable().setCurrentColor(card.getColor());
                }
                cyclePlayers();
                pickFourCards();
                cyclePlayers();
                break;
            case SKIP:
                getGame().getTable().setCurrentColor(card.getColor());
                applySkip();
                break;
            case REVERSE:
                getGame().getTable().setCurrentColor(card.getColor());
                applyReverse();
                ServerMessageManager.getInstance().cardPlayed(player, card);
                ServerMessageManager.getInstance().reversePlayed(getGame().getDirection());
                break;
            case DRAW_TWO:
                getGame().getTable().setCurrentColor(card.getColor()); // you me someone
                ServerMessageManager.getInstance().cardPlayed(player, card);
                applyDrawTwo();
                break;
            case SEVEN:
                if (player instanceof ComputerPlayer && getGame().getGameType().equals(GameType.SEVEN_O)) {
                    removeCard(card);
                    int index = chooseHandToSwitchCP();
                    Player playerToSwitch = PlayersList.getInstance().getList().get(index);
                    ServerMessageManager.getInstance().cardPlayed(player, card);
                    Hand temp = getCurrentPlayer().getPlayerHand();
                    switchHandsSeven0(playerToSwitch, temp);
                } else if (getGame().getGameType().equals(GameType.NORMAL)) {
                    getGame().getTable().setCurrentColor(card.getColor());
                    cyclePlayers();
                    ServerMessageManager.getInstance().cardPlayed(player, card);
                }
                break;
            case ZERO:
                getGame().getTable().setCurrentColor(card.getColor());
                if(getGame().getGameType().equals(GameType.SEVEN_O)){
                    passOnPlayerHand0();
                }else{
                    cyclePlayers();
                }
            default:
                getGame().getTable().setCurrentColor(card.getColor());
                cyclePlayers();
                ServerMessageManager.getInstance().cardPlayed(player, card);
        }
        ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
        System.out.println(player.getName() + " played the card: " + getGameTUI().cardRepresentation(card) + ", COLOR: " + getGame().getTable().getCurrentColor());
        computerPlayerTurnChecker();
    }

    /**
     * This method is used for the Computer Player to perform the turn.
     * @param player of type <>ComputerPlayer<>.
     * @ensures the computer player plays a valid move or picks a card
     */
    public void computerPlayerTurn(ComputerPlayer player) {
        for (Player playerInList: PlayersList.getInstance().getList()) {
            // Initial checks:
            int index = PlayersList.getInstance().getList().indexOf(player);
            boolean isTurn = false;
            // Check if it is this player's turn based on the type of game:
            if (getCurrentIndex() == index) {
                isTurn = true;
            }
            if (isTurn) {
                System.out.println();
                String handRepresented = ServerMessageManager.getInstance().handRepresentation(player);
                System.out.println(handRepresented);
                Card cardToPlay = computerPlayerSelection(player);
                if (cardToPlay != null) {
                    System.out.println("The current top card is: " + getGameTUI().cardRepresentation(getTopCard()));
                    applyChoice(player, cardToPlay);
                } else {
                    System.out.println("The current top card is: " + getGameTUI().cardRepresentation(getTopCard()));
                    pickNotPlay(player);
                }
            }
        }
    }

    /**
     * This method is responsible for handling occurrences of action cards as first cards after a new game has been set up.
     * If first card is a wild card, the player left of the dealer (index 0) gets to choose a color and play a turn. If Draw two is
     * the first card, the person left of the dealer has to pick two cards and loses his turn. If a skip is played, the
     * person left of the dealer is skipped. When the first card is a reverse, the direction is turned counter-clockwise,
     * meaning player index 0  comes player index playerList.size-1. In this case the first turn goes to the dealer. In any
     * other scenario the person left of the dealer (player index 1) starts to play. Note: Wild four is not a valid first
     * card and will therefore be put back into the picking stack and replaced with a new card (in setUpPlayingStack)                                          <------ADD HERE
     * For more comprehensive descriptions of the specific rules in these edge cases, look at rules attached as pdf
     * @precondition the method is only called on the first turn
     * @ensures All action cards appearing at the start of a game are handled according to UNO rules
     */
    public void firstTurn() {
        // we have the dealer as the currentPlayer (0).
        Card topCard = getGame().getTable().getDeck().getTopCardPlayingStack();
        int newIndex = getCurrentIndex() + 1;
        if (topCard.getValue().equals(Value.WILD)) {
            // left of dealer (had +1 before)
            setColor(Color.SPECIAL);
            setIndex(newIndex);
            if (getCurrentPlayer() instanceof ComputerPlayer) {
                Color wildColor = ((ComputerPlayer) getCurrentPlayer()).wildChoice();
                setColor(wildColor);
                computerPlayerTurnChecker();
            } else {
                ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
            }
        } else if (topCard.getValue().equals(Value.DRAW_TWO)) { // apply methods should take current index of player who made the turn as a parameter
            setColor(topCard.getColor());
            applyDrawTwo();
            if (getCurrentPlayer() instanceof ComputerPlayer) {
                computerPlayerTurnChecker();
            } else {
                ServerMessageManager.getInstance().gameInformation(getTopCard(), getGame().getActivePlayers());
                System.out.println("First Turn");
            }
        } else if (topCard.getValue().equals(Value.SKIP)) {
            setColor(topCard.getColor()); // the player to the left of the dealer is skipped.
            applySkip();
            if (getCurrentPlayer() instanceof ComputerPlayer) {
                computerPlayerTurnChecker();
            } else {
                ServerMessageManager.getInstance().gameInformation(getTopCard(), getGame().getActivePlayers());
                System.out.println("First Turn");
            }
        } else if (topCard.getValue().equals(Value.REVERSE)) {
            // dealer's turn
            setIndex(newIndex);
            setColor(topCard.getColor());
            applyReverse();
            if (getCurrentPlayer() instanceof ComputerPlayer) {
                computerPlayerTurnChecker();
            } else {
                ServerMessageManager.getInstance().gameInformation(getTopCard(), getGame().getActivePlayers());
                System.out.println("First Turn");
            }
        } else if (topCard.getValue().equals(Value.ZERO) && getGame().getGameType().equals(GameType.SEVEN_O)) {
            passOnPlayerHand0();
        } else {
            // left of the dealer
            setIndex(newIndex);
            setColor(topCard.getColor());
            if (getCurrentPlayer() instanceof ComputerPlayer) {
                computerPlayerTurnChecker();
            } else {
                ServerMessageManager.getInstance().gameInformation(getTopCard(), getGame().getActivePlayers());
                System.out.println("First Turn");
            }
        }
    }

    /**
     *This method represents the functionality of a draw two card, namely picks up to cards and adds them to the next players
     * hand after a draw two card has been played. Furthermore, once the next player picked up two cards, the method will
     * cycle to the next player, thereby "Skipping" the player who picked up the two cards.
     * @ensures the next player after the person who played draw two picks up two cards and does not play a turn, and that the picking stack is decreased by two.
     */
    public void applyDrawTwo() {
        cyclePlayers();
        ArrayList<Card> twoCards = getGame().getTable().getDeck().draw(2);
        Player player = getGame().getActivePlayers().get(getCurrentIndex());
        for (Card card: twoCards) {
            player.getPlayerHand().getCards().add(card);
        }
        ServerMessageManager.getInstance().cardsPickedUp(2, getCurrentPlayer().getName());
        cyclePlayers(); // as turn is skipped.
    }

    /**
     * This method skips the player after the person who played this card.
     * @ensures The next player loses his turn.
     */
    public void applySkip() {
        ServerMessageManager.getInstance().cardPlayed(getCurrentPlayer(), getTopCard());
        cyclePlayers(); // now gets to the player that needs to be skipped.
        ServerMessageManager.getInstance().turnSkipped(getCurrentPlayer());
        cyclePlayers(); // turn given to this player now.
    }

    /**
     * This method inverts the direction of play and will then cycle through the players as needed. If a game consists
     * of only two players, this card takes up the functionality of a skip card.
     * @ensures Direction of play is changed, if activePlayers.size() == 2 it applies skip functionality.
     */
    public void applyReverse() { // what happens if two players: same applies for other methods.
        getGame().flipDirection();
        if (getGame().getTable().getPlayers().size() == 2) {
            applySkip();
        } else {
            cyclePlayers();
        }
    }

    /**
     * This method sets the index of the current player to the next player according to the direction of play.
     * @ensures getCurrentIndex is set to the next player in direction of play
     */
    public void cyclePlayers() {
        boolean gameDirection = getGame().getDirection();
        int currentPlayerIndex = getGame().getTable().getCurrentIndex();
        if (gameDirection) {
            if (currentPlayerIndex == getGame().getActivePlayers().size() - 1) {
                getGame().getTable().setCurrentIndex(0);
            } else {
                getGame().getTable().setCurrentIndex(currentPlayerIndex + 1);
            }
        } else {
            if (currentPlayerIndex == 0) {
                getGame().getTable().setCurrentIndex(getGame().getActivePlayers().size() - 1);
            } else {
                getGame().getTable().setCurrentIndex(currentPlayerIndex - 1);
            }
        }
    }

    /**
     * This method will calculate the score of the player who has won the round of the game.
     * Hence, it requires that there is already a winner.
     * Therefore, the method accepts no parameter, and instead checks if there is indeed a winner through the
     * invocation of the findWinnerInGame method.
     * @requires winner != null, and that the round has ended.
     * @ensures Winner of the round gets points accordingly, announces global winner if playerScore >= 500
     */
    public void applyWinnerScore() {
        Player possibleWinner = getGame().findWinnerInGame();
        int totalScore = 0;
        if (possibleWinner != null) {
            for (Player player: game.getActivePlayers()) {
                for (Card card: player.getPlayerHand().getCards()) {
                    totalScore += card.getFaceValue();
                }
            }
            possibleWinner.updateScore(totalScore);
            if (possibleWinner.getScore() >= 500) {
                game.setGlobalWinner(possibleWinner);
            }
        }
    }

    /**
     * This method draws 4 cards from the picking stack and adds them to the current players hand.
     * @ensures 4 cards are added to currentPlayerHand
     */
    public void pickFourCards(){
        ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
        for (Card card : fourCards) {
            getCurrentPlayer ().getPlayerHand().getCards().add(card);
        }
    }
    /**
     * Micro method for getting the top card of the playing stack
     * @return is of type<>Card</>Top card of playing stack
     */
    public Card getTopCard(){
        return getTableController ().getTable ().getDeck ().getTopCardPlayingStack ();
    }

    /**
     * This method is used to remove a card from the hand of the player.
     * @precondition  a valid card is entered as parameter
     * @postcondition the card entered as a parameter is removed from the players hand
     */
    public void removeCard(Card card) {
        String color = card.getColor().toString();
        String value = card.getValue().toString();
        ArrayList<Card> cards = getCurrentPlayer().getPlayerHand().getCards();
        for (Card cardInHand : cards) {
            if (cardInHand.getValue().toString().equals(value) && cardInHand.getColor().toString().equals(color)) {
                getCurrentPlayer().getPlayerHand().getCards().remove(cardInHand);
                return;
            }
        }
    }

    /**
     * This method is used for the Seven-0 Game Mode. Once a 0 is played it will pass on the Hand of cards of each player
     * to the next player in the direction of play.
     * @ensures That after a 0 has been played every player has the cards of the previous player in relation to the Game direction
     * @precondition Valid 0 was played
     */
    public void passOnPlayerHand0(){
        System.out.println("Hands have been passed on!");
        int numberOfPlayers = getGame().getActivePlayers().size();
        if(getGame().getDirection()) {
            ArrayList<Hand> playerHandsClockwise = new ArrayList<>();
            playerHandsClockwise.add(getGame().getActivePlayers().get(numberOfPlayers - 1).getPlayerHand());
            for (int i = 0; i < numberOfPlayers - 1; i++) {
                playerHandsClockwise.add(getGame().getActivePlayers().get(i).getPlayerHand());
            }
            for (int i = 0; i < numberOfPlayers; i++) {
                getGame().getActivePlayers().get(i).setHand(playerHandsClockwise.get(i));
            }
        } else {
            ArrayList<Hand> playerHandsAntiClockWise = new ArrayList<>();
            Hand firstHand = getGame().getActivePlayers().get(0).getPlayerHand();
            for (int i = 1; i < numberOfPlayers; i++) {
                playerHandsAntiClockWise.add(getGame().getActivePlayers().get(i).getPlayerHand());
            }
            playerHandsAntiClockWise.add(firstHand);
            for (int i = 0; i < numberOfPlayers; i++) {
                getGame().getActivePlayers().get(i).setHand(playerHandsAntiClockWise.get(i));
            }
        }
        ServerMessageManager.getInstance().handsPassedOn();
        cyclePlayers();
        ServerMessageManager.getInstance().gameInformation(getTopCard(), getGame().getActivePlayers());
    }

    /**
     * This method is used for the Seven-0 Game mode. Once a Seven is played, the player who played it can choose one other player
     * at the table to switch hands with.
     * @requires a number describing a player at the table as valid user input
     * @precondition The player who played the seven has to enter a valid input into the terminal
     * @postcondition Once a valid input has been entered the hands will be swapped in accordance to the rule described above
     */
    public void switchHandsSeven0(Player otherPlayer, Hand temp){
        getCurrentPlayer().setHand(otherPlayer.getPlayerHand());
        otherPlayer.setHand(temp);
        System.out.println(getCurrentPlayer().getName() + " switched hands with " + otherPlayer.getName() + ".");
        cyclePlayers();
    }

    /**
     * This method is used for the Seven-0 GameMode, specifically for the computer player, in case a Seven is played.
     * This method finds the player with the least cards at the table and returns his index.
     * @postcondition a valid player has been chosen by the CP according to Seven-0 rules
     * @return Index of player with the least cards
     */
    public int chooseHandToSwitchCP(){
        int leastCards = 112;
        int indexOfPlayerWithLeastCards = -1;
        // Iterating over the indices.
        for (int i = 0; i < PlayersList.getInstance().getList().size(); i++) {
            int handSize = PlayersList.getInstance().getList().get(i).getPlayerHand().getCards().size();
            if (handSize < leastCards) {
                if (!PlayersList.getInstance().getList().get(i).equals(getCurrentPlayer())) {
                    leastCards = handSize;
                    indexOfPlayerWithLeastCards = i;
                }
            }
        }
        return indexOfPlayerWithLeastCards;
    }

    /**
     * Method will remove the card from the hand of the current player.
     * @param cardRepresentation of type String, representing the card string.
     * @precondition a card that exists in a players hand was entered as parameter
     * @postcondition the card entered as parameter was removed.
     */
    public void removeCardString(String cardRepresentation){
        String[] cardComponents = cardRepresentation.split(" ");
        Card card = new Card(cardComponents[0],cardComponents[1]);
        removeCard(card);
    }

}
