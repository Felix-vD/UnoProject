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
                        int indexOfApplication = getGame().getTable().getCurrentIndex();
                        ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
                        Player player = getGame().getActivePlayers().get(indexOfApplication);
                        for (Card card : fourCards) {
                            player.getPlayerHand().getCards().add(card);
                        }
                        getGameTUI().pickedCards(4, player);
                        cyclePlayers();
                    } else {
                        applyWildFourProgressive();
                    }
                } else if (currentPlayer instanceof ComputerPlayer) {
                    computerPlayerApplyWild(currentPlayer);
                    int indexOfApplication = getGame().getTable().getCurrentIndex();
                    ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
                    Player player = getGame().getActivePlayers().get(indexOfApplication);
                    for (Card card : fourCards) {
                        player.getPlayerHand().getCards().add(card);
                    }
                    getGameTUI().pickedCards(4, player);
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
                if(getGame().getGameType()==GameType.PROGRESSIVE){
                    applyDrawTwoProgressive();
                }else {
                    applyDrawTwoProgressive();
                    //applyDrawTwo();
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
     * @requires
     * @ensures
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
     * This method will need to ensure that the next player (who needs to be skipped) is indeed skipped.
     * @requires
     * @ensures
     */
    public void applySkip() {
        cyclePlayers(); // now gets to the player that needs to be skipped.
        int indexOfApplication = getGame().getTable().getCurrentIndex();
        Player player = getGame().getActivePlayers().get(indexOfApplication);
        gameTUI.playerSkipped(player);
        cyclePlayers(); // turn given to this player now.
    }

    /**
     * This method will invert the direction of play and will then cycle through the players as needed.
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
        getTableController().applyWild(getGame().getTable().getCurrentIndex());
        cyclePlayers();
        int indexOfApplication = getGame().getTable().getCurrentIndex();
        ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
        Player player = getGame().getActivePlayers().get(indexOfApplication);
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
     * todo: ADD
     * @param currentPlayer
     */
    public void computerPlayerApplyWild(Player currentPlayer) {
        Color chosenColor = ((ComputerPlayer) currentPlayer).wildChoice();
        getGame().getTable().setCurrentColor(chosenColor);
        gameTUI.message("The color is now: " + getGame().getTable().getCurrentColor());
        cyclePlayers();
    }

    /**
     * This method is used for the Seven-0 Game Mode. Once a 0 is played it will pass on the Hand of cards of each person to the next person in
     * the direction of play.
     * @ensures That after a 0 has been played every player has the cards of the previous player in the game direction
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
     * @requires a number describing a player at the table as valid user input
     * @precondition The player who played the seven has to enter a valid input into the terminal
     * @postcondition Once a valid input has been entered the hands will be swapped in accordance to the rule described above
     */
    public void switchHandsSeven0(){
        Scanner scanner = new Scanner(System.in);

        System.out.println("You can now choose a player you want to swap your cards with by entering that players number/position at the table and pressing enter");

        String playerToSwitch = scanner.nextLine();

        int playerNumber = -1;
        try{
            playerNumber = Integer.parseInt(playerToSwitch);
        }catch(NumberFormatException e){
            System.out.println("You have to enter a valid player number.");
        }
        Hand temp = getGame().getActivePlayers().get(getGame().getTable().getCurrentIndex()).getPlayerHand();
        getGame().getActivePlayers().get(getGame().getTable().getCurrentIndex()).setHand(getGame().getActivePlayers().get(playerNumber-1).getPlayerHand());
        getGame().getActivePlayers().get(playerNumber-1).setHand(temp);
        cyclePlayers();
    }
    /**
     * This method will be used in the Progressive Uno Game mode. Once a Draw two is played, the method will wait for the
     * next player to either play another draw two, thereby pushing the act of drawing two cards further along the table.
     * This will happen until one player does not have a draw two. this player will have to draw two cards for every draw
     * two that has been played up to this point.
     */
    public void applyDrawTwoProgressive() {
        cyclePlayers();
        //Index of the player who's turn it is
        //int currentPlayerIndex = getCurrentIndex();
        //Variable holding the current Player
        //Player currentPlayer = getGame().getActivePlayers().get(getCurrentIndex());
        int amountOfCardsToPickUp = getCardsToPickUp() + 2;
        setCardsToPickUp(amountOfCardsToPickUp);

        playerTUI.displayCards(getCurrentPlayer());
        cardsToPickUp(2);

        ArrayList<Value> cardValues = new ArrayList<>();
        for (Card card : getCurrentPlayer().getPlayerHand().getCards()) {
            cardValues.add(card.getValue());
        }
        if (cardValues.contains(Value.DRAW_TWO)) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("You have a draw two card, which you can use to pass on the cards that need to be drawn to the next player, \n " +
                    "otherwise you can choose to pick up the " + getCardsToPickUp() + " cards and loose your turn. \n" +
                    "Enter the number for your draw two card and enter to play it or press 0 and enter to pick up the cards.");
            String cardOrPickUp = scanner.nextLine();
            int playerChoice = -1;
            try {
                playerChoice = Integer.parseInt(cardOrPickUp);
            } catch (NumberFormatException e) {
                System.out.println("You have to enter a valid player number.");
            }
            if (playerChoice == 0) {
                for (Card card1 : getCardsToPickUpList()) {
                getGame().getActivePlayers().get(getGame().getTable().getCurrentIndex()).getPlayerHand().getCards().add(card1);
            }
                getCardsToPickUpList().clear();
                cardValues.clear();
                gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
                setCardsToPickUp(0);
                cyclePlayers();
            } else if (getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1).getValue().equals(Value.DRAW_TWO)) {
                //Variable holding the Card chosen by the Player who's turn it is, in this case some type of DRAW_TWO
                Card chosenCard = getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1);

                applyChoice(getCurrentPlayer(), (playerChoice-1), chosenCard, getCurrentIndex());
                cardValues.clear();
                cyclePlayers();
            }
        } else {
            for (Card card2 : getCardsToPickUpList()) {
                getCurrentPlayer().getPlayerHand().getCards().add(card2);
            }
            getCardsToPickUpList().clear();
            gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
            setCardsToPickUp(0);
            cardValues.clear();
            cyclePlayers();
        }
    }

    /**
     * This method is used for Progressive Uno. Once a Wild Four or a Draw Two card is played, 4 or 2 cards are drawn from
     * the picking stack and added to CardsToPickUpList field.
     * @param amountOfCardsToPickUp
     */
    public void cardsToPickUp(int amountOfCardsToPickUp){
        ArrayList<Card> cardsToPickUp = getGame().getTable().getDeck().draw(amountOfCardsToPickUp);
        for (Card card : cardsToPickUp) {
            getCardsToPickUpList().add(card);
        }
        cardsToPickUp.clear();
    }

    public void applyWildFourProgressive() {
        cyclePlayers();
        int amountOfCards = getCardsToPickUp() + 4;
        setCardsToPickUp(amountOfCards);
        cardsToPickUp(4);
        //ArrayList with the card values of the next player,
        ArrayList<Value> cardValues = new ArrayList<>();
        for (Card card : getCurrentPlayer().getPlayerHand().getCards()) {
            cardValues.add(card.getValue());
        }
        //If next player cannot respond to WildFour or DrawTwo with another of this type, all the cards of field CardsToPickUpList
        //are added to the next players hand
        if (cardValues.contains(Value.WILD_FOUR)) {
            playerTUI.displayCards(getCurrentPlayer());
            Scanner scanner = new Scanner(System.in);
            System.out.println("You have a WILD_FOUR card, which you can use to pass on the cards that need to be drawn to the next player, \n " +
                    "otherwise you can choose to pick up the " + getCardsToPickUp() + " cards and loose your turn. \n" +
                    "Enter the number for a WILD_FOUR card and enter to play it or press 0 and enter to pick up the cards.");
            String cardOrPickUp = scanner.nextLine();
            int playerChoice = -1;
            try {
                playerChoice = Integer.parseInt(cardOrPickUp);
            } catch (NumberFormatException e) {
                System.out.println("You have to enter a valid player number.");
            }
            if (playerChoice == 0) {
                gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
                for (Card card1 : getCardsToPickUpList()) {
                    getGame().getActivePlayers().get(getCurrentIndex()).getPlayerHand().getCards().add(card1);
                }
                getCardsToPickUpList().clear();
                cardValues.clear();
                setCardsToPickUp(0);
                cyclePlayers();
            } else if (getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1).getValue().equals(Value.WILD_FOUR)) {
                //Variable holding the Card chosen by the Player who's turn it is, in this case some type of DRAW_TWO
                Card chosenCard = getCurrentPlayer().getPlayerHand().getCards().get(playerChoice - 1);

                applyChoice(getCurrentPlayer(), (playerChoice-1), chosenCard, getCurrentIndex());
                cardValues.clear();
            }
        } else {
            for (Card card2 : getCardsToPickUpList()) {
                getCurrentPlayer().getPlayerHand().getCards().add(card2);
            }
            getCardsToPickUpList().clear();
            gameTUI.pickedCards(getCardsToPickUp(), getCurrentPlayer());
            setCardsToPickUp(0);
            cardValues.clear();
            cyclePlayers();
        }
    }

}