package LocalGame.Game.Controller.ModelControllers;

import LocalGame.Game.Model.Player.ComputerPlayer;
import LocalGame.Game.Model.Player.Factory.Player;
import LocalGame.Game.Model.Player.Hand;
import LocalGame.Game.Model.Player.Human;
import LocalGame.Game.Model.Card.Card;
import LocalGame.Game.Model.Card.Value;
import LocalGame.Game.Model.Game.Game;
import LocalGame.Game.View.GameTUI;
import LocalGame.Game.View.PlayerTUI;

import java.util.ArrayList;
import java.util.Scanner;

public class Seven0GameLogic extends GameLogic{




    //CONSTRUCTOR/s
    /**
     * Creates an instance of Seven0GameLogic
     * @param game of type <>Game<>, which represents the class game.
     * @param gameTUI of type <>GameTUI<>, representing the gameTUI.
     * @param playerTUI of type<>PlayerTUI</> representing the PlayerTUI
     * @param tableController of type<>TableController</> representing the TableController
     */
    public Seven0GameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        super(game, gameTUI, playerTUI, tableController);
    }

    //METHODS:>


    /**
     * This method is responsible for asking the current player for his choice of card. If current player is a computer player,
     * the choice will be made automatically and will adhere to the rules of uno. If it's a human players choice, it will be
     * tested for validity and if the choice adheres to the rules, the method invokes the applyChoice method which is responsible
     * for playing the card that was chosen. Otherwise, the method invokes the Pick not Play method.
     * @require current player, current player index, index of chosen card, instance of the chosen card
     * @ensure Card choice is adhering to Uno rules
     * @postcondition Card choice is removed from player hand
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
            pickNotPlaySeven0(currentPlayer, currentIndex);
        }
    }

    /**
     * The logic for a player who decided to play a turn. This method removes the card that was played and validated at
     * this point and adds it to the playing stack. Furthermore, it checks what value the played card has and invokes
     * the appropriate methods to deal with the card played, for Seven0 that includes all the action cards from a
     * regular Uno game plus Seven and Zero.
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
     * meaning after player index 0  comes player index playerList.size()-1 . In this case the first turn goes to the dealer.
     * In any other scenario the person left of the dealer (player index 1) starts to play. Additionally, in Seven0 Uno a
     * Zero will lead to every player passing on his cards(Hand) to the next player in direction of play. Furthermore, a
     * Seven will lead to the player who played it choosing one other person to switch cards(Hands) with.
     * Note: Wild four is not a valid first card and will therefore be put back into the picking stack and replaced with
     * a new card (in setUpPlayingStack).For more comprehensive descriptions of the specific rules in these edge cases,
     * look at the rules attached in the report for this game.
     * @ensures All action cards appearing at the start of a game are handled according to Seven0 Uno rules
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
     * A computer player will always play a card if he can.
     * @param player The player who decided to pick up a card.
     * @param currentIndex is the index of the player whose turn it is
     */
    public void pickNotPlaySeven0(Player player, int currentIndex) {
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
     * @precondition A 0 was played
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
     * at the table to switch hands with. A Computer player will Pick another player with the least cards. When it's a Game
     * of only two players, a Seven will automatically switch the Hands of both players without the decision-making process
     * @requires a number describing a player at the table as valid user input
     * @precondition The player who played the seven has to enter a valid input into the terminal
     * @postcondition Once a valid input has been entered the hands will be swapped in accordance to the rule described above
     */
    public void switchHandsSeven0(){
        getPlayerTUI().choosePlayerToSwitchHandsWith();
        int playerNumber;
        if(getGame().getActivePlayers().size() == 2){
            Hand temp = getGame().getActivePlayers().get(0).getPlayerHand();
            getGame().getActivePlayers().get(0).setHand(getGame().getActivePlayers().get(1).getPlayerHand());
            getGame().getActivePlayers().get(1).setHand(temp);
        }else if(getCurrentPlayer().getPlayerHand().getCards().size() == 1){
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
     * to switch hands with. This has to be another player, not himself.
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
                if(!((playerNumber-1) == getCurrentIndex()) && playerNumber <= getGame().getActivePlayers().size() && playerNumber > 0){
                    validInput = true;
                }else{
                    System.out.println("You have to enter a valid player number and not yourself.?");
                }
            }catch(NumberFormatException e){
                System.out.println("You have to enter a valid player number and not yourself.???");
            }
        }
        return playerNumber;
    }

    /**
     * This method is used for the Seven-0 GameMode, specifically for the computer player, in case a Seven is played.
     * This method finds the other player, not himself, with the least cards at the table and returns his index.
     * @return Index of player with the least cards
     */
    public int chooseHandToSwitchCP(){
        ArrayList<Player> playersCopy = new ArrayList<>();
        System.out.println(playersCopy.size());
        for(Player player : getGame().getActivePlayers()){
            playersCopy.add(player);
        }
        playersCopy.remove(getCurrentPlayer());
        int leastCards = 121;
        Player playerWithLeastCards = playersCopy.get(0);
        for(Player player : playersCopy){
            if(player.getPlayerHand().getCards().size() < leastCards){
                leastCards = player.getPlayerHand().getCards().size();
                playerWithLeastCards = player;
            }
        }
        return (getGame().getActivePlayers().indexOf(playerWithLeastCards) + 1);
    }
}
