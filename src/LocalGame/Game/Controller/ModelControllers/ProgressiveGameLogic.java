package LocalGame.Game.Controller.ModelControllers;

import LocalGame.Game.Model.Player.ComputerPlayer;
import LocalGame.Game.Model.Player.Factory.Player;
import LocalGame.Game.Model.Player.Human;
import LocalGame.Game.Model.Card.Card;
import LocalGame.Game.Model.Card.Value;
import LocalGame.Game.Model.Game.Game;
import LocalGame.Game.View.GameTUI;
import LocalGame.Game.View.PlayerTUI;

import java.util.ArrayList;
import java.util.Scanner;

public class ProgressiveGameLogic extends GameLogic {

    // FIELD VARIABLES:>



    private int cardsToPickUp;
    private ArrayList<Card> cardsToPickUpList = new ArrayList<>();


    //CONSTRUCTOR/s:>

    /**
     * Creates an instance of ProgressiveGameLogic.
     * @param game of type <>Game<>, which represents the class game.
     * @param gameTUI of type <>GameTUI<>, representing the gameTUI.
     * @param playerTUI of type<>playerTUI<>, representing the playerTUI
     * @param tableController of type <>tableController<>, representing the tableController
     */
    public ProgressiveGameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        super(game, gameTUI, playerTUI, tableController);
    }

    //GETTERS/SETTERS:>


    /**
     * Setter for cardsToPickUp field variable. This variable will be a counter that is adjusted everytime a +2/+4 is
     * played. It will be reset once any player has to pick up the cads that accumulated according to the Progressive
     * Uno Game Rules up to this players turn.
     * @param cardsToPickUp
     */
    public void setCardsToPickUp(int cardsToPickUp) {
        this.cardsToPickUp = cardsToPickUp;
    }

    /**
     * Getter for cardsToPickUp field variable, gets the amount of cards that need to be picked up.
     * @return
     */
    public int getCardsToPickUp() {
        return cardsToPickUp;
    }

    /**
     * Getter for ArrayList getCardsToPickUpList field variable. This list represents the cards that will be picked up
     * by the person who cant play another +2/+4 on a previously played +2/+4
     * @return of type <>ArrayList<Card><>, return getCardsToPickUpList
     */
    public ArrayList<Card> getCardsToPickUpList() {
        return cardsToPickUpList;
    }

    //METHODS:>

    /**
     * This method is responsible for asking the current player for his choice of card. If current player is a computer player,
     * the choice will be made automatically and will adhere to the rules of Progressive Uno. If it's a human players choice, it will be
     * tested for validity and if the choice adheres to the rules, the method invokes the applyChoice method which is responsible
     * for playing the card that was chosen. Otherwise, the method invokes the Pick not Play method.
     * The same applies for the deck, table, and other elements. (Rewrite this)
     * @require current player, current player index, index of chosen card, instance of the chosen card
     * @ensure That the turn is given to the correct player and appropriate methods are called depending on user input
     */
    public void giveTurnProgressive() {
        // sets up the currentPlayer and their choice (null).
        Player currentPlayer = getGame().getActivePlayers().get(getCurrentIndex());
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
            applyChoiceProgressive(currentPlayer, choice, cardChoice, getCurrentIndex());
        } else {
            pickNotPlayProgressive(currentPlayer, getCurrentIndex());
        }
    }

    /**
     * The logic for a player who decided to play a turn. This method removes the card that was played and validated at
     * this point and adds it to the playing stack. Furthermore, it checks what value the played card has and invokes
     * the appropriate methods to deal with the card played. For Progressive Uno there is slightly changed functionality
     * in the methods called for handling a WildFour and DrawTwo.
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
     * If first card is a wild card, the player left of the dealer (index 0) gets to choose a color and play a turn. If a
     * skip is played, the person left of the dealer is skipped. When the first card is a reverse, the direction is turned
     * counter-clockwise, meaning after player index 0  comes player index playerList.size()-1 . In this case the first
     * turn goes to the dealer. In any other scenario the person left of the dealer (player index 1) starts to play.
     * If the first card is a draw two, this method will invoke the slightly changed functionality for handling a draw two
     * card in the Progressive Uno GameMode.
     * Note: Wild four is not a valid first
     * card and will therefore be put back into the picking stack and replaced with a new card (in setUpPlayingStack)                                          <------ADD HERE
     * For more comprehensive descriptions of the specific rules in these edge cases, look at the rules attached in
     * the report for this game.
     * @ensures Action cards as first cards are handled according to Progressive Rules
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
     * The card will then immediately be played: they cannot play a card different
     * from the one they picked.
     * A computer player will always play a card if he can.
     * @param player The player who decided to pick up a card.
     * @param currentIndex is the index of the player whose turn it is
     */
    public void pickNotPlayProgressive(Player player, int currentIndex) {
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
     * This method will be used in the Progressive Uno Game mode. Once a Draw two is played, checks if the next player has
     * a draw two card. If not, he will pick up the cards, if yes, he can choose to play it or not. If he does not play it,
     * he picks up the cards, if he plays it, the next player has to pick up 4 cards or play a draw two and so on.
     * A computer Player will always play a draw two card on top of another one if he can.
     * @requires User input deciding if a draw two should be played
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
     * @param amountOfCardsToPickUp the amount of cards that need to be picked up once the chain of +2/+4 cards ends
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
     * @requires Human user input to decide if a WildFour should be played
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
     * @ensures That the first instance of a wild four card in any players hand is played when the method is invoked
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
     * players hand in response to a previously played Draw Two card.
     * @ensures That the first instance of a draw two card in a CPs hand is played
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
     * as parameter and returns true if that value is present in the current players hand and false if it's not present.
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
     * @return index of card the player chose or 0 if he wants to pick up the cards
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
     * @ensures a choice between "Y" or "N"
     * @return of type <>String<>, either "Y" or "N"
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
                System.out.println("\nChoose either Y to play your wild four or N to pick up the cards.");
            }
        }
        return playerChoice;
    }
}
