package LocalGame.Game.Controller.ModelControllers;

import LocalGame.Game.Model.Player.Human;
import LocalGame.Game.Model.Card.Card;
import LocalGame.Game.Model.Card.Color;
import LocalGame.Game.Model.Card.Value;
import LocalGame.Game.Model.Game.Game;
import LocalGame.Game.Model.Player.ComputerPlayer;
import LocalGame.Game.Model.Player.Factory.Player;
import LocalGame.Game.View.GameTUI;
import LocalGame.Game.View.PlayerTUI;

import java.util.ArrayList;

public class GameLogic { // update the file to incorporate GameTUI methods.
    // FIELDS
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
    public GameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        this.game = game;
        this.gameTUI = gameTUI;
        this.playerTUI = playerTUI;
        this.tableController = tableController;
    }

    //GETTERS
    /**
     * Return the game that the GameLogic is managing.
     * @return of type <>LocalGame.Game</>, returns the game that the GameLogic is managing.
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
        return getGame().getActivePlayers().get(getCurrentIndex());
    }

    //SETTERS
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

    //METHODS

    /**
     * This method is invoked by computer players only. It will find a valid card to play in the CPs hand or return null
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
     * This method is responsible for asking the current player for his choice of card. If current player is a computer player,
     * the choice will be made automatically and will adhere to the rules of uno. If it's a human players choice, it will be
     * tested for validity and if the choice adheres to the rules, the method invokes the applyChoice method which is responsible
     * for playing the card that was chosen. Otherwise, the method invokes the Pick not Play method.
     * @require current player, current player index, index of chosen card, instance of the chosen card
     * @ensure Card choice is adhering to Uno rules
     * @postcondition Card choice is removed from player hand
     */

    public void giveTurn() {
        Card cardChoice = null;
        int choice;
        if (getCurrentPlayer() instanceof ComputerPlayer) {
            choice = getTableController().canPlayMove((ComputerPlayer) getCurrentPlayer()); // -1 or index
            cardChoice = computerPlayerSelection((ComputerPlayer) getCurrentPlayer()); // null or possible value if compPlayer.
        } else {
            choice = getTableController().humanPlayerSelection(getCurrentPlayer()); // -1or index
            if (choice != -1) {
                cardChoice = ((Human) getCurrentPlayer()).playCard(choice);
            }
        }
        if (choice != -1 && getTableController().validMove(cardChoice)) {
            applyChoice(getCurrentPlayer(), choice, cardChoice, getCurrentIndex());
        } else {
            pickNotPlay(getCurrentPlayer(), getCurrentIndex());
        }
    }

    /**
     * The logic for a player picking up a card instead of playing one.
     * If the card that was picked is playable, it means that a menu will be displayed
     * for the user to decide whether they would like to play this card.
     * The card will then immediately be played: they cannot play a card different
     * from the one they picked.
     * A computer player will always play a card if he can.
     * @param player The player who decided to pick up a card.
     * @param currentIndex is the index of the player whose turn it is
     */
    public void pickNotPlay(Player player, int currentIndex) {
        ArrayList<Card> picked = getGame().getTable().getDeck().draw(1);
        for (Card card: picked) {
            player.getPlayerHand().getCards().add(card);
        }
        boolean pickedOnly = true;
        int handSize = player.getPlayerHand().getCards().size();
        Card pickedCard = player.getPlayerHand().getCards().get(handSize - 1);
        if (!(player instanceof ComputerPlayer)) {
            if (getTableController().validMove(pickedCard)) {
                boolean result = getTableController().playPickedCard(pickedCard);
                if (result) {
                    applyChoice(player, handSize - 1, pickedCard, currentIndex);
                    pickedOnly = false;
                } // otherwise they only picked
            }
        }else{
            if(getTableController().validMove(pickedCard)){
                applyChoice(getCurrentPlayer(), handSize-1, pickedCard, getCurrentIndex());
            }
        }
        if (pickedOnly) {
            getGameTUI().pickedCards(1, player);
            cyclePlayers();
        }
    }

    /**
     * The logic for a player who decided to play a turn. This method removes the card that was played and validated at
     * this point and adds it to the playing stack. Furthermore, it checks what value the played card has and invokes
     * the appropriate methods to deal with the card played(for Regular Uno that includes action cards).
     * @param currentPlayer The player playing the turn.
     * @param choice The index position of their card.
     * @param cardChoice The card they selected.
     * @param currentIndex The current index of this player in the list of players.
     */
    public void applyChoice(Player currentPlayer, int choice, Card cardChoice, int currentIndex) {
        currentPlayer.getPlayerHand().getCards().remove(choice);
        getGame().getTable().getDeck().getPlayingStack().add(cardChoice);
        switch (cardChoice.getValue()) { // add special SOUTS to update players about who picked up cards, who was skipped, etc.
            case WILD:
                if (currentPlayer instanceof ComputerPlayer) {
                    computerPlayerApplyWild(currentPlayer);
                } else {
                    getTableController().applyWild(currentIndex);
                    cyclePlayers();
                }
                break;
            case WILD_FOUR:
                if (currentPlayer instanceof ComputerPlayer) {
                    computerPlayerApplyWild(currentPlayer);
                    pickFourCards ();
                    getGameTUI().pickedCards(4, getCurrentPlayer ());
                    cyclePlayers();
                } else {
                    applyDrawFour();
                }
                break;
            case SKIP:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                applySkip();
                break;
            case REVERSE:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                applyReverse();
                break;
            case DRAW_TWO:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                applyDrawTwo();
                break;
            default:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                cyclePlayers();
        }
    }

    /**
     * This method is responsible for handling occurrences of action cards as first cards after a new game has been set up.
     * If first card is a wild card, the player left of the dealer (index 0) gets to choose a color and play a turn. If Draw two is
     * the first card, the person left of the dealer has to pick two cards and loses his turn. If a skip is played, the
     * person left of the dealer is skipped. When the first card is a reverse, the direction is turned counter-clockwise,
     * meaning after player index 0  comes player index playerList.size()-1 . In this case the first turn goes to the dealer.
     * In any other scenario the person left of the dealer (player index 1) starts to play. Note: Wild four is not a valid first
     * card and will therefore be put back into the picking stack and replaced with a new card (in setUpPlayingStack)                                          <------ADD HERE
     * For more comprehensive descriptions of the specific rules in these edge cases, look at the rules attached in
     * the report for this game.
     * @ensures All action cards appearing at the start of a game are handled according to Regular Uno rules
     */
    public void firstTurn() {
        // we have the dealer as the currentPlayer (0).
        Card topCard = getGame().getTable().getDeck().getTopCardPlayingStack();
        int newIndex = getCurrentIndex() + 1;
        if (topCard.getValue().equals(Value.WILD)) {
            // left of dealer (had +1 before)
            setIndex(newIndex);
            getTableController().applyWild(getCurrentIndex());
            setIndex(newIndex);
        } else if (topCard.getValue().equals(Value.DRAW_TWO)) { // apply methods should take current index of player who made the turn as a parameter
            setColor(topCard.getColor());
            applyDrawTwo();
        } else if (topCard.getValue().equals(Value.SKIP)) {
            setColor(topCard.getColor()); // the player to the left of the dealer is skipped.
            applySkip();
        } else if (topCard.getValue().equals(Value.REVERSE)) {
             // dealer's turn
            setIndex(newIndex);
            setColor(topCard.getColor());
            applyReverse();
        } else {
            // left of the dealer
            setIndex(newIndex);
            setColor(topCard.getColor());
        }
    }

    /**
     *This method is called when a draw two card is played. The person after the one who played the card has to draw two
     * cards and loses his turn.
     * @ensures the next player after the person who played draw two picks up two cards and does not play a turn
     */
    public void applyDrawTwo() {
        cyclePlayers();
        ArrayList<Card> twoCards = getGame().getTable().getDeck().draw(2);
        for (Card card: twoCards) {
            getCurrentPlayer().getPlayerHand().getCards().add(card);
        }
        gameTUI.pickedCards(2, getCurrentPlayer());
        cyclePlayers(); // as turn is skipped.
    }

    /**
     * This method skips the player after the person who played this card.
     * @ensures The next player loses his turn
     */
    public void applySkip() {
        cyclePlayers(); // now gets to the player that needs to be skipped.
        int indexOfApplication = getGame().getTable().getCurrentIndex();
        Player player = getGame().getActivePlayers().get(indexOfApplication);
        gameTUI.playerSkipped(player);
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
     *This method is called when a WildFour is played. First it gives the player of the WildFour card the opportunity to
     * change the color of the playing stack. Afterwards it cycles to the next player, draws 4 cards from the picking stack,
     * adds them to this players hand, and cycles to the next player, thereby effectively skipping the player who picks
     * up the 4 cards.
     * @ensures That a color is picked and the next player is skipped and draws 4 cards from the picking stack.
     */
    public void applyDrawFour() {
        getTableController().applyWild(getCurrentIndex());
        cyclePlayers();
        ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
        Player player = getGame().getActivePlayers().get(getCurrentIndex());
        for(Card card: fourCards) {
            player.getPlayerHand().getCards().add(card);
        }
        gameTUI.pickedCards(4, player);
        cyclePlayers();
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
     * This method invokes the wild choice method and lets a computer player pick a color after having played a wild card.
     * This color will be the color the CP has the most cards of.
     * @param currentPlayer the computer player who played a Wild card
     * @ensures Color of which CP has most cards of is picked
     */
    public void computerPlayerApplyWild(Player currentPlayer) {
        Color chosenColor = ((ComputerPlayer) currentPlayer).wildChoice();
        getGame().getTable().setCurrentColor(chosenColor);
        gameTUI.message("The color is now: " + getGame().getTable().getCurrentColor());
        cyclePlayers();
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
}