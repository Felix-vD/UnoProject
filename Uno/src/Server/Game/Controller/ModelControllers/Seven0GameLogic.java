package Server.Game.Controller.ModelControllers;

import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Client.Player.Hand;
import Client.Player.Human;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Value;
import Server.Game.Model.Game.Game;
import Server.Game.Model.Game.GameType;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;

import java.util.ArrayList;
import java.util.Scanner;

public class Seven0GameLogic extends GameLogic{




    //CONSTRUCTOR/s
    /**
     * Creates an instance of GameLogic.
     *
     * @param game            of type <>Game<>, which represents the class game.
     * @param gameTUI         of type <>GameTUI<>, representing the gameTUI.
     * @param playerTUI
     * @param tableController
     */
    public Seven0GameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        super(game, gameTUI, playerTUI, tableController);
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
    public void giveTurnSeven0() {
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
            applyChoiceSeven0(currentPlayer, choice, cardChoice, currentIndex);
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
    public void applyChoiceSeven0(Player currentPlayer, int choice, Card cardChoice, int currentIndex) {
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
            case ZERO:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                passOnPlayerHand0();
                break;
            case SEVEN:
                getGame().getTable().setCurrentColor(cardChoice.getColor());
                switchHandsSeven0();
                cyclePlayers();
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
     * other scenario the person left of the dealer (player index 1) starts to play. For seven 0 game mode when a 0 is first
     * card, all players pass their cards to the player to their left. When a Seven is first card, the player left of the
     * dealer has to switch hands with one other player.
     * Note: Wild four is not a valid first card and will therefore be put back into the picking stack and replaced with
     * a new card (in                                                                                                               <------ADD HERE
     * For more comprehensive descriptions of the specific rules in these edge cases, look at rules attached as pdf
     * @ensures
     */
    public void firstTurnSeven0() {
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
        } else if (topCard.getValue().equals(Value.SEVEN)) {
            setColor(topCard.getColor());
            cyclePlayers();
            switchHandsSeven0();
        } else if (topCard.getValue().equals(Value.ZERO)) {
            setColor(topCard.getColor());
            passOnPlayerHand0();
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
                    applyChoiceSeven0(player, handSize - 1, pickedCard, currentIndex);
                    pickedOnly = false;
                } // otherwise they only picked
            }
        }else {
            if (getTableController().validMove(pickedCard)) {
                applyChoiceSeven0(getCurrentPlayer(), handSize - 1, pickedCard, getCurrentIndex());
            }
        }
        if (pickedOnly) {
            getGameTUI().pickedCards(1, player);
            cyclePlayers();
        }
    }

    /**
     * This method is used for the Seven-0 Game Mode. Once a 0 is played it will pass on the Hand of cards of each player
     * to the next player in the direction of play.
     * @ensures That after a 0 has been played every player has the cards of the previous player in relation to the Game direction
     * @precondition Valid 0 was played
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
        getPlayerTUI().choosePlayerToSwitchHandsWith();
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
        }
    }

    /**
     * This method is used in the Seven-0 Game Mode and asks the person who played a Seven for the Player number he wants
     * to swap hands with. This has to be another player, not himself.
     * @return number of the player for the switch of hands
     * @ensures that player does not "switch" with his own hand
     */
    public int choosePlayerToSwitchHandsWith(){
        int playerNumber = -1;
        if(getGame ().getActivePlayers ().size () == 2){
            if(getCurrentIndex () == 0){
                playerNumber = 2;
            }else{
                playerNumber = 1;
            }
        }else{
            boolean validInput = false;

            Scanner scanner = new Scanner(System.in);
            while(!validInput){
                String playerToSwitch = scanner.nextLine();
                try{
                    playerNumber = Integer.parseInt(playerToSwitch);

                    if(!((playerNumber-1) == getCurrentIndex()) && playerNumber <= getGame().getActivePlayers().size() && playerNumber > 0){
                        validInput = true;
                    }else{
                        System.out.println("You have to enter a valid player number and not yourself.?");
                    }
                }catch(NumberFormatException e){
                    System.out.println("You have to enter a valid player number and not yourself.???");
                }
            }

        }
        return playerNumber;
    }

    /**
     * This method is used for the Seven-0 GameMode, specifically for the computer player, in case a Seven is played.
     * This method finds the player with the least cards at the table and returns his index.
     * @return Index of player with the least cards
     */
    public int chooseHandToSwitchCP(){
        ArrayList<Player> playersCopy = new ArrayList<>();
        System.out.println(playersCopy.size());
        for(Player player : getGame().getActivePlayers()){
            playersCopy.add(player);

        }
        System.out.println(playersCopy.size());
        int leastCards = 121;
        int indexOfPlayerWithLeastCards = -1;
        for(int i = 0; i < playersCopy.size(); i++){
            if(playersCopy.get(i).getPlayerHand().getCards().size() < leastCards){
                leastCards = playersCopy.get(i).getPlayerHand().getCards().size();
                indexOfPlayerWithLeastCards = i;
            }
        }if(indexOfPlayerWithLeastCards == getCurrentIndex()){
            if(indexOfPlayerWithLeastCards == playersCopy.size()){
                indexOfPlayerWithLeastCards = (playersCopy.size()-1);
            }else if(indexOfPlayerWithLeastCards == 0){
                indexOfPlayerWithLeastCards = 1;
            }
        }
        return (indexOfPlayerWithLeastCards + 1);
    }


}
