package Server.Game.Controller.ModelControllers;

import Client.Player.Hand;
import Client.Player.Human;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;
import Server.Game.Model.Game.Game;
import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Server.Game.Model.Game.GameType;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;

import java.util.ArrayList;
import java.util.Scanner;

public class GameLogic { // update the file to incorporate GameTUI methods.

    private Game game;
    private GameTUI gameTUI;
    private PlayerTUI playerTUI;
    private TableController tableController;

    private int cardsToPickUp;
    private ArrayList<Card> cardsToPickUpList = new ArrayList<>();

    /**
     * Creates an instance of GameLogic.
     * @param game of type <>Game<>, which represents the class game.
     * @param gameTUI of type <>GameTUI<>, representing the gameTUI.
     */
    public GameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        this.game = game;
        this.gameTUI = gameTUI;
        this.playerTUI = playerTUI;
        this.tableController = tableController;
    }

    /**
     * Return the game that the GameLogic is managing.
     * @return of type <>Server.Game<>, returns the game that the GameLogic is managing.
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Return the GameTUI that the game is managing.
     * @return of type <>GameTUI<>, returns the game that the GameTUI that is being managed.
     */
    public GameTUI getGameTUI() {
        return this.gameTUI;
    }

    public TableController getTableController() {
        return this.tableController;
    }

    public PlayerTUI getPlayerTUI() {
        return playerTUI;
    }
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

    /**
     * Micro method for returning the Index of the current player, the index of the player who's turn it is.
     * @return
     */
    public int getCurrentIndex(){
        return getGame().getTable().getCurrentIndex();
    }
    /**
     * Micro method for returning the current player.
     */
    public Player getCurrentPlayer(){
        return getGame().getActivePlayers().get(getCurrentIndex());
    }

    /**
     * This method acts as a type of buffer: if the player is a computerPlayer, it initializes the card.
     * Otherwise, it keeps the cardChoice, as seen in the giveTurn method, as null.
     * @param player The current player whose turn it is.
     * @return of type <>Card<>, representing the card of play (can be null).
     */
    public Card computerPlayerSelection(ComputerPlayer player) {
        // if the currentPlayer is an instance of ComputerPlayer, it plays the card:
        // todo: IMPLEMENT DRAWING OVER HERE AS WELL, IN A DIFFERENT METHOD!
        Card cardChoice = null;
        int index = getTableController().canPlayMove((ComputerPlayer) player);
        if (index != -1) {
            cardChoice = ((ComputerPlayer) player).playCard(index);
        }
        return cardChoice;
    }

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

    // Execution steps for each card type:
    // Draw-Four: put it back
    // Wild: guy next to dealer chooses it (left)
    // Draw_Two: player next to dealer(dealer is a player) (left draws two), and their turn is skipped
    // Skip: player left of dealer skips
    // Reverse: dealer goes first
    // Server.Game normally starts from the left of the dealer.
    // Left of dealer is chosen as iterating forwards (same as clockwise). Anti-clockwise is iterating backwards.
    // could be in Controller, should invoke two different methods, and the scanner for which should be in the
    // cards must be shown before this method is called by the TUI, will have a while loop to check if the move is valid.
    // type p for pick, else type a valid number

    public void giveTurn() {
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
            applyChoice(currentPlayer, choice, cardChoice, currentIndex);
        } else {
            pickNotPlay(currentPlayer, currentIndex);
        }
    }

    /**
     * The logic for a player picking up a card instead of playing one.
     * If the card that was picked is playable, it means that a menu will be displayed
     * for the user to decide whether they would like to play this card.
     * The card will then immediately be played: they cannot play a card different
     * from the one they picked.
     * @param player The player who decided to pick up a card.
     */
    public void pickNotPlay(Player player, int currentIndex) {
        ArrayList<Card> picked = getGame().getTable().getDeck().draw(1);
        for (Card card: picked) {
            player.getPlayerHand().getCards().add(card);
        }
        boolean pickedOnly = true;
        if (!(player instanceof ComputerPlayer)) {
            int handSize = player.getPlayerHand().getCards().size();
            Card pickedCard = player.getPlayerHand().getCards().get(handSize - 1);
            if (getTableController().validMove(pickedCard)) {
                boolean result = getTableController().playPickedCard(pickedCard);
                if (result) {
                    applyChoice(player, handSize - 1, pickedCard, currentIndex);
                    pickedOnly = false;
                } // otherwise they only picked
            }
        }
        if (pickedOnly) {
            getGameTUI().pickedCards(1, player);
            cyclePlayers();
        }
    }

    /**
     * The logic for a player who decided to play a turn.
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
                if(getGame().getGameType().equals(GameType.PROGRESSIVE)){
                    if (currentPlayer instanceof ComputerPlayer) {
                        computerPlayerApplyWild(currentPlayer);
                    }
                    getTableController().applyWild(getCurrentIndex());
                    applyWildFourProgressive();
                } else if (currentPlayer instanceof ComputerPlayer) {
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
                if(getGame().getGameType().equals(GameType.PROGRESSIVE)){
                    applyDrawTwoProgressive();
                }else {
                    applyDrawTwo();
                }
                break;
            case ZERO:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                if(getGame().getGameType() == GameType.SEVEN_O){
                    passOnPlayerHand0();
                }else{
                    cyclePlayers();
                }
                break;
            case SEVEN:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                if(getGame().getGameType()==GameType.SEVEN_O){
                    switchHandsSeven0();
                }else{
                    cyclePlayers();
                }
                break;
            default:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                cyclePlayers();
        }
    }

    /**
     * The method firstTurn will be called whenever the game is initialized for the first time.
     * This is because there are special cases when the first card is placed in the playingStack. They are highlighted below:
     * Draw-Four: put it back (this was already dealt with in the Deck.setUpPlayingStack() method.
     * Wild: The person to the left of the dealer starts (in our implementation, this is simple iteration through an array is seen as LEFT)
     * Draw_Two: The player to the left of the dealer draws two, and their turn is skipped.
     * Skip: The player to the left of the dealer has their turn skipped.
     * Reverse: The dealer plays the first turn, and the direction of the game is changed to false.
     * Upon initialization, it is important to note that the currentIndex of the game is 0 (this is also the dealer). Moving left means adding 1 to the index (clockwise).
     * Consequently, moving right would mean subtracting 1 (counter-clockwise).
     * TODO: MAKE LATEST VERSION
     */
    public void firstTurn() {
        // we have the dealer as the currentPlayer (0).
        Card topCard = getGame().getTable().getDeck().getTopCardPlayingStack();
        if (topCard.getValue().equals(Value.WILD)) {
            int newIndex = getGame().getTable().getCurrentIndex() + 1; // left of dealer (had +1 before)
            getGame().getTable().setCurrentIndex(newIndex);
            getTableController().applyWild(getGame().getTable().getCurrentIndex());
            getGame().getTable().setCurrentIndex(newIndex); // it is still this player's turn after they choose a color.
        } else if (topCard.getValue().equals(Value.DRAW_TWO)) { // apply methods should take current index of player who made the turn as a parameter
            getGame().getTable().setCurrentColor(topCard.getColor());
            applyDrawTwo();
        } else if (topCard.getValue().equals(Value.SKIP)) {
            getGame().getTable().setCurrentColor(topCard.getColor()); // the player to the left of the dealer is skipped.
            applySkip();
        } else if (topCard.getValue().equals(Value.REVERSE)) {
            int newIndex = getGame().getTable().getCurrentIndex() + 1; // dealer's turn
            getGame().getTable().setCurrentIndex(newIndex);
            getGame().getTable().setCurrentColor(topCard.getColor());
            applyReverse();
        } else {
            int newIndex = getGame().getTable().getCurrentIndex() + 1; // left of the dealer
            getGame().getTable().setCurrentIndex(newIndex);
            getGame().getTable().setCurrentColor(topCard.getColor());
        }
    }

    /**
     * The assumption for the implementation of the method is that it is called upon the index position of the player who played the card.
     * For example, we have Player 1 who plays the Draw Two, the index that is passed to this method will be of Player 1.
     * The giveTurn method will need to account for iterating through the list to the next player (the player who this card applies to is skipped).
     * This also means that once a player selects to play a drawTwo, all that needs to be done is that this method is called, as it determines the cycling.
     * After a DrawTwo card has been played, the applyDrawTwo method is called. It will cycle to the next player, draw
     * two cards from the draw pile, add them to the current player (the one who comes after the person who played the card)
     * and cycles to the next player, thus "skipping" the player who picked up two cards.
     * @requires
     * @ensures the next player after the the person who played draw two picks up two cards and does not play a turn
     */
    public void applyDrawTwo() {
        cyclePlayers();
        int indexOfApplication = getGame().getTable().getCurrentIndex();
        ArrayList<Card> twoCards = getGame().getTable().getDeck().draw(2);
        Player player = getGame().getActivePlayers().get(indexOfApplication);
        for (Card card: twoCards) {
            player.getPlayerHand().getCards().add(card);
        }
        gameTUI.pickedCards(2, player);
        cyclePlayers(); // as turn is skipped.
    }

    /**
     * This method skips the player after the person who played this card
     * @requires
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
     * This method inverts the direction of play and will then cycle through the players as needed.
     * todo: CHECK IMPLEMENTATION/FUNCTIONALTY (2 PLAYERS)
     * @requires
     * @ensures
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
     * This method invokes the method applyWild and ensures that the player who needs to pick up the cards does so.
     * Appropriate messages can be displayed later.
     * @requires
     * @ensures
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
     * This method takes no arguments, and instead checks the current direction of the game to apply the cyclic routine.
     * As a result, it can be guaranteed that after this method, the next player (whose turn it should be) is called.
     * This means that the implementation of the apply methods will take the index of the current player (the player who should be affected by these changes).
     * The currentIndex of the game is updated to the player who now has to make a turn.
     * @requires
     * @ensures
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
     * todo: UPDATE GAME WITH GLOBAL WINNER PORTION: SHOULD END
     * @requires winner != null, and that the round has ended.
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
     */
    public void computerPlayerApplyWild(Player currentPlayer) {
        Color chosenColor = ((ComputerPlayer) currentPlayer).wildChoice();
        getGame().getTable().setCurrentColor(chosenColor);
        gameTUI.message("The color is now: " + getGame().getTable().getCurrentColor());
        cyclePlayers();
    }

    /**
     * This method is used for the Seven-0 Game Mode. Once a 0 is played it will pass on the Hand of cards of each player
     * to the next player in the direction of play.
     * @ensures That after a 0 has been played every player has the cards of the previous player of Game direction
     * @precondition the method is only invoked when a 0 is played
     * @postcondition Every player has the hand of the player before him/her.
     */
    public void passOnPlayerHand0(){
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
        }else{
            ArrayList<Hand> playerHandsAntiClockWise = new ArrayList<>();
            Hand firstHand = getGame().getActivePlayers().get(0).getPlayerHand();
            for(int i = 1; i < numberOfPlayers; i++){
                playerHandsAntiClockWise.add(getGame().getActivePlayers().get(i).getPlayerHand());
            }
            playerHandsAntiClockWise.add(firstHand);
            for(int i = 0; i < numberOfPlayers; i++){
                getGame().getActivePlayers().get(i).setHand(playerHandsAntiClockWise.get(i));
            }
        }
        cyclePlayers();
    }

    /**
     * This method is used for the Seven-0 Game mode. Once a Seven is played, the player who played it can choose one other player
     * at the table to switch hands with.
     * ADD FUNCTIONALITY FOR COMPUTER PLAYER TO CHOOSE THE PLAYER WITH THE LEAST CARDS.
     * @requires a number describing a player at the table as valid user input
     * @precondition The player who played the seven has to enter a valid input into the terminal
     * @postcondition Once a valid input has been entered the hands will be swapped in accordance to the rule described above
     */
    public void switchHandsSeven0(){
        playerTUI.choosePlayerToSwitchHandsWith();
        int playerNumber;
        if(getCurrentPlayer().getPlayerHand().getCards().size() == 1){
            cyclePlayers();
        }else {
            if (getCurrentPlayer() instanceof ComputerPlayer) {
                playerNumber = chooseHandToSwitchCP();
            } else {
                playerNumber = choosePlayerToSwitchHandsWith();
            }
            Hand temp = getCurrentPlayer().getPlayerHand();
            getCurrentPlayer().setHand(getGame().getActivePlayers().get(playerNumber - 1).getPlayerHand());
            getGame().getActivePlayers().get(playerNumber - 1).setHand(temp);
            cyclePlayers();
        }
    }

    /**
     * This method is used in the Seven-0 Game Mode and asks the person who played a Seven for the Player number he wants
     * to swap hands with. This has to be another player, not himself
     * @return number of the player for the switch of hands
     * @ensures that player does not "switch" with his own hand
     */
    public int choosePlayerToSwitchHandsWith(){
        boolean validInput = false;
        int playerNumber = -1;
        Scanner scanner = new Scanner(System.in);

        while(!validInput){
            String playerToSwitch = scanner.nextLine();
            try{
                playerNumber = Integer.parseInt(playerToSwitch);
                if(!((playerNumber-1) == getCurrentIndex()) && playerNumber <= getGame().getActivePlayers().size() && playerNumber >= 0){
                    validInput = true;
                }else{
                    System.out.println("You have to enter a valid player number and not yourself.");
                }
            }catch(NumberFormatException e){
                System.out.println("You have to enter a valid player number and not yourself.");
            }
        }
        return playerNumber;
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
        playerTUI.displayCards(getCurrentPlayer());
        cardsToPickUp(2);
        if (checkForValue(Value.DRAW_TWO)) {
            if(getCurrentPlayer () instanceof ComputerPlayer){
                playDrawTwoCP ();
            }else{
                playerTUI.progressiveDrawTwoChoice(getCardsToPickUp());

                int playerChoice = drawTwoHumanChoice();
                if (playerChoice == 0) {
                    for (Card card1 : getCardsToPickUpList()) {
                        getCurrentPlayer().getPlayerHand().getCards().add(card1);
                    }
                    getCardsToPickUpList().clear();
                    gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
                    setCardsToPickUp(0);
                    cyclePlayers();
                } else if (getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1).getValue().equals(Value.DRAW_TWO)) {
                    Card chosenCard = getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1);
                    applyChoice(getCurrentPlayer(), (playerChoice-1), chosenCard, getCurrentIndex());
                    cyclePlayers();
                }
            }
        } else {
            for (Card card2 : getCardsToPickUpList()) {
                getCurrentPlayer().getPlayerHand().getCards().add(card2);
            }
            getCardsToPickUpList().clear();
            gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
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
                playerTUI.displayCards(getCurrentPlayer());
                playerTUI.playWildFourHumanChoice();
                String choice = wildFourHumanChoice();
                if (choice.equals ("N")) {
                    gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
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
            getCardsToPickUpList().clear();
            gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
            setCardsToPickUp(0);
            cyclePlayers();
        }
    }

    /**
     * This method draws 4 cards from the picking stack and adds them to the current players hand.
     *
     */
    public void pickFourCards(){
        ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
        for (Card card : fourCards) {
            getCurrentPlayer ().getPlayerHand().getCards().add(card);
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
                applyChoice (getCurrentPlayer (), i, getCurrentPlayer ().getPlayerHand ().getCards ().get (i),getCurrentIndex ());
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
                applyChoice (getCurrentPlayer (), i, getCurrentPlayer ().getPlayerHand ().getCards ().get (i),getCurrentIndex ());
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
                    if (getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1).getValue().equals(Value.DRAW_TWO)) {
                        validInput = true;
                        return playerChoice;
                    } else if (playerChoice == 0) {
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

    /**
     * This method is used for the Seven-0 GameMode, specifically for the computer player, in case a Seven is played.
     * This method finds the player with the least cards at the table and returns his index.
     * @return Index of player with least cards
     */
    public int chooseHandToSwitchCP(){
        ArrayList<Player> playersCopy = getGame().getActivePlayers();
        int leastCards = 100;
        int indexOfPlayerWithLeastCards = -1;
        for(int i = 0; i < playersCopy.size(); i++){
            if(playersCopy.get(i).getPlayerHand().getCards().size() < leastCards){
                leastCards = playersCopy.get(i).getPlayerHand().getCards().size();
                indexOfPlayerWithLeastCards = i;
            }
        }if(indexOfPlayerWithLeastCards == getCurrentIndex() && indexOfPlayerWithLeastCards == playersCopy.size()){
            indexOfPlayerWithLeastCards = (playersCopy.size()-1);
        }
        return indexOfPlayerWithLeastCards;
    }

}