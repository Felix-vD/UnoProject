package Server.Game.Controller.ModelControllers;

import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Client.Player.Human;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Value;
import Server.Game.Model.Game.Game;
import Server.Game.Model.Game.GameType;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Scanner;

public class ProgressiveGameLogic extends GameLogic {

    // FIELD VARIABLES:>



    private int cardsToPickUp;
    private ArrayList<Card> cardsToPickUpList = new ArrayList<>();


    //CONSTRUCTOR/s:>

    /**
     * Creates an instance of GameLogic.
     *
     * @param game            of type <>Game<>, which represents the class game.
     * @param gameTUI         of type <>GameTUI<>, representing the gameTUI.
     * @param playerTUI
     * @param tableController
     */
    public ProgressiveGameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        super(game, gameTUI, playerTUI, tableController);
    }

    //GETTERS/SETTERS:>


    /**
     * Setter for cardsToPickUp field variable
     *
     * @param cardsToPickUp
     */
    public void setCardsToPickUp(int cardsToPickUp) {
        this.cardsToPickUp = cardsToPickUp;
    }

    /**
     * Getter for cardsToPickUp field variable
     *
     * @return
     */
    public int getCardsToPickUp() {
        return cardsToPickUp;
    }

    /**
     * Getter for ArrayList getCardsToPickUpList field variable
     *
     * @return
     */
    public ArrayList<Card> getCardsToPickUpList() {
        return cardsToPickUpList;
    }

    //METHODS:>

    /**
     * Gets currentPlayer (the player whose turn it is), and invokes the method playTurn on this player.
     * Requests user input (this piece should be moved to the GameTUI part of the game) and then executes the desired functionality.
     * 'p' for picking up a card, meaning no card played.
     * The input from the user should be within the range of the list of cards that the user has. More clarification on this below:
     * The user will see all the cards that they possess like --> 1. BLUE EIGHT \n 2. GREEN DRAW_TWO \n 3. BLUE NINE, etc.
     * Because the indexing is offset in Java, the method playTurn in the Human class (for Computer Player, it is yet to be developed)
     * will subtract one from the input.
     * @require field variable currentPlayer should be instantiated and an instance of Player. The same applies for the deck, table, and other elements. (Rewrite this)
     * @ensure //ADD
     */
    public void giveTurnProgressive() {
        // sets up the currentPlayer and their choice (null).
        int currentIndex = getGame().getTable().getCurrentIndex();
        Player currentPlayer = getGame().getActivePlayers().get(currentIndex);
        Card cardChoice = null;
        int choice = -1;
        if (currentPlayer instanceof ComputerPlayer) {
            choice = getTableController().canPlayMove((ComputerPlayer) currentPlayer); // -1 or index
            cardChoice = computerPlayerSelection((ComputerPlayer) currentPlayer); // null or possible value if compPlayer.
        } else {
            choice = getTableController().humanPlayerSelection(currentPlayer); // -1or index
            if (choice != -1) {
                cardChoice = ((Human) currentPlayer).playCard(choice);
            }
        }
        if (choice != -1 && getTableController().validMove(cardChoice)) {
            applyChoiceProgressive(currentPlayer, choice, cardChoice, currentIndex);
        } else {
            pickNotPlay(currentPlayer, currentIndex);
        }
    }

    /**
     * The logic for a player who decided to play a turn.
     * @param currentPlayer The player playing the turn.
     * @param choice The index position of their card.
     * @param cardChoice The card they selected.
     * @param currentIndex The current index of this player in the list of players.
     */
    public void applyChoiceProgressive(Player currentPlayer, int choice, Card cardChoice, int currentIndex) {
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
                }else{
                    getTableController().applyWild(getCurrentIndex());
                }
                applyWildFourProgressive();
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
                applyDrawTwoProgressive();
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
     * meaning player index 0  comes player index playerlist.size-1. In this case the first turn goes to the dealer. In any
     * other scenario the person left of the dealer (player index 1) starts to play. Note: Wild four is not a valid first
     * card and will therefore be put back into the picking stack and replaced with a new card (in                                          <------ADD HERE
     * For more comprehensive descriptions of the specific rules in these edge cases, look at rules attached as pdf
     * @ensures
     */
    public void firstTurnProgressive() {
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
            applyDrawTwoProgressive();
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
     * The logic for a player picking up a card instead of playing one.
     * If the card that was picked is playable, it means that a menu will be displayed
     * for the user to decide whether they would like to play this card.
     * The card will then immediately be played: they cannot play a card different from the one they picked.
     * @param player The player who decided to pick up a card.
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
                    applyChoiceProgressive(player, handSize - 1, pickedCard, currentIndex);
                    pickedOnly = false;
                } // otherwise they only picked
            }
        }else{
            if(getTableController().validMove(pickedCard)){
                applyChoiceProgressive(getCurrentPlayer(), handSize-1, pickedCard, getCurrentIndex());
            }
        }
        if (pickedOnly) {
            getGameTUI().pickedCards(1, player);
            cyclePlayers();
        }
    }

    /**
     * This method will be used in the Progressive Uno Game mode. Once a Draw two is played, the method will wait for the
     * next player to either play another draw two, thereby pushing the act of drawing two cards further along the table.
     * This will happen until one player does not have a draw two. this player will have to draw two cards for every draw
     * two that has been played up to this point. While a human with multiple draw two cards can choose which one he would
     * prefer to play, a computer player will always play the first occurrence of a draw two card in its hand.
     */
    public void applyDrawTwoProgressive() {
        cyclePlayers();
        int amountOfCardsToPickUp = getCardsToPickUp() + 2;
        setCardsToPickUp(amountOfCardsToPickUp);
        getPlayerTUI().displayCards(getCurrentPlayer());
        cardsToPickUp(2);
        if (checkForValue(Value.DRAW_TWO)) {
            if(getCurrentPlayer () instanceof ComputerPlayer){
                playDrawTwoCP ();
            }else{
                getPlayerTUI().progressiveDrawTwoChoice(getCardsToPickUp());

                int playerChoice = drawTwoHumanChoice();
                if (playerChoice == 0) {
                    for (Card card1 : getCardsToPickUpList()) {
                        getCurrentPlayer().getPlayerHand().getCards().add(card1);
                    }
                    getCardsToPickUpList().clear();
                    getGameTUI().pickedCards(getCardsToPickUp(), getCurrentPlayer());
                    setCardsToPickUp(0);
                    cyclePlayers();
                } else if (getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1).getValue().equals(Value.DRAW_TWO)) {
                    Card chosenCard = getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1);
                    applyChoiceProgressive(getCurrentPlayer(), (playerChoice-1), chosenCard, getCurrentIndex());
                    cyclePlayers();
                }
            }
        } else {
            for (Card card2 : getCardsToPickUpList()) {
                getCurrentPlayer().getPlayerHand().getCards().add(card2);
            }
            if(getCardsToPickUp() >= 8){
                System.out.println("Damn son, looks like it's not your day, you're screwed!");
            }
            getCardsToPickUpList().clear();
            getGameTUI().pickedCards(getCardsToPickUp(), getCurrentPlayer());
            setCardsToPickUp(0);
            cyclePlayers();
        }
    }

    /**
     * This method is used for Progressive Uno. Once a Wild Four or a Draw Two card is played, 4 or 2 cards are drawn from
     * the picking stack and added to the field CardsToPickUpList.
     * @param amountOfCardsToPickUp the amount of cards that current player has to pick up
     */
    public void cardsToPickUp(int amountOfCardsToPickUp){
        ArrayList<Card> cardsToPickUp = getGame().getTable().getDeck().draw(amountOfCardsToPickUp);
        for (Card card : cardsToPickUp) {
            getCardsToPickUpList().add(card);
        }
        cardsToPickUp.clear();
    }

    /**
     * This method is used for the progressive Game Mode. If a wild four is played during a progressive game, this method
     * will be invoked. It automatically draws four cards and adds them to the field CardsToPickUpList. If the next player
     * does not have a wild four to pass on the "Draw 4" to the next person, the cards from CardsToPickUpList will be
     * added to the current players hand, and he loses his turn. If he has a Wild four, he will be asked if he wants to
     * play it or not. If he chooses not to play it, the same thing happens as if he does not have a wild four. If he
     * chooses to play a wild four, the method cycles to the next player and starts execution again, with the only difference
     * that now there will be 8 Cards in the CardsToPickUpList. A computer player will always play a wild four if he has one.
     */
    public void applyWildFourProgressive() {
        cyclePlayers();
        int amountOfCards = getCardsToPickUp() + 4;
        setCardsToPickUp(amountOfCards);
        cardsToPickUp(4);
        if (checkForValue(Value.WILD_FOUR)) {
            if(getCurrentPlayer () instanceof ComputerPlayer){
                playWildFour ();
            }else{
                getPlayerTUI().displayCards(getCurrentPlayer());
                getPlayerTUI().playWildFourHumanChoice();
                String choice = wildFourHumanChoice();
                if (choice.equals ("N")) {
                    getGameTUI().pickedCards(getCardsToPickUp(), getCurrentPlayer());
                    for (Card card1 : getCardsToPickUpList()) {
                        getCurrentPlayer ().getPlayerHand().getCards().add(card1);
                    }
                    getCardsToPickUpList().clear();
                    setCardsToPickUp(0);
                    cyclePlayers();
                } else if (choice.equals ("Y")) {
                    getTableController().applyWild(getCurrentIndex());
                    playWildFour ();
                }
            }
        } else {
            for (Card card2 : getCardsToPickUpList()) {
                getCurrentPlayer().getPlayerHand().getCards().add(card2);
            }
            if(getCardsToPickUp() >= 8){
                System.out.println("You mad bro? Well you shouldn't be, it's just a game...");
            }
            getCardsToPickUpList().clear();
            getGameTUI().pickedCards(getCardsToPickUp(), getCurrentPlayer());
            setCardsToPickUp(0);
            cyclePlayers();
        }
    }

    /**
     * This method is used for the progressive game mode and plays a wild 4 card from the current players hand. It is used
     * for the computer player, to automatically play a wild four in response to a previously played wild four, while a
     * Human player has to make the choice to play a wild four by giving user input in the console, which will lead to
     * the execution of this method.
     * @ensures That the first insntance of a wild four card in any players hand is played when the method is invoked
     */
    public void playWildFour(){

        for(int i = 0; i < getCurrentPlayer ().getPlayerHand ().getCards ().size (); i++){
            if(getCurrentPlayer ().getPlayerHand ().getCards ().get (i).equals (Value.WILD_FOUR)){
                applyChoiceProgressive (getCurrentPlayer (), i, getCurrentPlayer ().getPlayerHand ().getCards ().get (i),getCurrentIndex ());
            }
        }
    }

    /**
     * This method is used for the progressive game mode and will automatically play the first Draw Two card in a computer
     * players hand in response to a previously played Draw Two card
     */
    public void playDrawTwoCP(){
        for(int i = 0; i < getCurrentPlayer ().getPlayerHand ().getCards ().size (); i++){
            if(getCurrentPlayer ().getPlayerHand ().getCards ().get (i).equals (Value.DRAW_TWO)){
                applyChoiceProgressive (getCurrentPlayer (), i, getCurrentPlayer ().getPlayerHand ().getCards ().get (i),getCurrentIndex ());
            }
        }
    }

    /**
     * This method can Check a players Hand for a certain Card Value. It is used for progressive Uno to determine if the
     * next player can respond to either a wild four or a draw two with another card of the same value. It takes a value
     * as parameter and returns true if that value is present in the current players hand and false if its not present.
     * @param value you want to check for in the current players hand
     * @return true if value is present in player hand and false if not
     */
    public boolean checkForValue(Value value){
        ArrayList<Value> cardValues = new ArrayList<>();
        for (Card card : getCurrentPlayer().getPlayerHand().getCards()) {
            cardValues.add(card.getValue());
        }
        if(cardValues.contains(value)){
            cardValues.clear();
            return true;
        }
        cardValues.clear();
        return false;
    }

    /**
     * This method is used in applyDrawTwoProgressive. When a Draw Two is played and the next player in rotation has one
     * or more Draw Two cards to push on the act of drawing two cards to the next person, this method gathers the index
     * of the Draw Two card the player wants to play, or 0 if the player chooses to pick up the cards.
     * @return index of card the player chose or 0 if he pick up the cards
     */
    public int drawTwoHumanChoice() {
        boolean validInput = false;
        Scanner scanner = new Scanner(System.in);
        int playerChoice = -1;
        while (!validInput) {
            String cardOrPickUp = scanner.nextLine();
            try {
                playerChoice = Integer.parseInt(cardOrPickUp);
                if (playerChoice <= getCurrentPlayer().getPlayerHand().getCards().size() && playerChoice >= 0) {
                    if(playerChoice == 0){
                        validInput = true;
                    }else if (getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1).getValue().equals(Value.DRAW_TWO)) {
                        validInput = true;
                    }
                }

            } catch (NumberFormatException e) {
                System.out.println("You have to enter a valid Card number and it has to be a DrawTwo Card of any Color!");
            }
        }
        return playerChoice;
    }

    /**
     * This method is used in the Progressive Game Mode. When a Wild Four is played, if the next human player has a wild four
     * as well, this method asks if the player wants to play that wild four or not.
     * @return Y or N
     */
    public String wildFourHumanChoice(){
        boolean validInput = false;
        Scanner scanner = new Scanner(System.in);
        String playerChoice = "";
        while(!validInput){
            playerChoice = scanner.nextLine();
            try{
                if(playerChoice.equals("Y") || playerChoice.equals("N")){
                    validInput = true;
                }
            }catch (IllegalArgumentException e){
                System.out.println("Choose either Y to play your wild four or N to pick up the cards.");
            }
        }
        return playerChoice;
    }
}
