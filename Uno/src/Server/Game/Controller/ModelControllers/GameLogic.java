package Server.Game.Controller.ModelControllers;

import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;
import Server.Game.Model.Game.Game;
import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Server.Game.View.GameTUI;

import java.util.ArrayList;
import java.util.Scanner;

public class GameLogic { // update the file to incorporate GameTUI methods.

    private Game game;

    private GameTUI gameTUI;

    public GameLogic(Game game, GameTUI gameTUI) {
        this.game = game;
        this.gameTUI = gameTUI;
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

    public void giveTurn() { // could be in Controller, should invoke two different methods, and the scanner for which should be in the
        // cards must be shown before this method is called by the TUI, will have a while loop to check if the move is valid.
        // type p for pick, else type a valid number
        int currentIndex = getGame().getTable().getCurrentIndex();
        Player currentPlayer = getGame().getActivePlayers().get(currentIndex);
        Card cardChoice = null;

        if (currentPlayer instanceof ComputerPlayer) {
            int index = canPlayMove((ComputerPlayer) currentPlayer);
            if (index != -1) {
                cardChoice = currentPlayer.playCard(index);
            }
        }

        System.out.println("Please type the number of the card that you would like to play: \n");
        Scanner scanner = new Scanner(System.in);
        int input = 0;
        boolean validInput = false;
        boolean playingTurn = false;
        int choice = 0;

        while (!validInput) {
            System.out.println("Please type 'p' if you would like to pick up a card, " +
                    "or type the number of the card that you would like to play: \n");
            String userChoice = scanner.nextLine();

            if (userChoice.equals("p")) {
                validInput = true;
            } else {
                try {
                    choice = Integer.parseInt(userChoice);
                } catch(NumberFormatException e) {
                    System.out.println("Please make sure that you have a valid input: \n");
                }
                if ((1 <= choice) && (choice <= currentPlayer.getPlayerHand().getCards().size())) {
                    cardChoice = currentPlayer.playCard(choice);
                    if (validMove(cardChoice)) {
                        validInput = true;
                        playingTurn = true;
                    } else {
                        System.out.println("The card you selected was invalid.");
                    }
                } else {
                    System.out.println("Please make sure that you are typing a valid number in your list of cards. \n");
                }
            }
        }
        if (playingTurn) {
            currentPlayer.getPlayerHand().getCards().remove(choice - 1);
            getGame().getTable().getDeck().getPlayingStack().add(cardChoice);
            switch (cardChoice.getValue()) { // add special SOUTS to update players about who picked up cards, who was skipped, etc.
                case WILD:
                    if (currentPlayer instanceof ComputerPlayer) {
                        computerPlayerApplyWild(currentPlayer);
                    } else {
                        applyWild(currentIndex);
                    }
                    break;
                case WILD_FOUR:
                    if (currentPlayer instanceof ComputerPlayer) {
                        computerPlayerApplyWild(currentPlayer);
                        int indexOfApplication = getGame().getTable().getCurrentIndex();
                        ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
                        for(Card card: fourCards) {
                            getGame().getActivePlayers().get(indexOfApplication).getPlayerHand().getCards().add(card);
                        }
                        cyclePlayers();
                    } else {
                        applyDrawFour();
                    }
                    break;
                case SKIP:
                    applySkip();
                    break;
                case REVERSE:
                    applyReverse();
                    break;
                case DRAW_TWO:
                    applyDrawTwo();
                    break;
            }
        } else {
            ArrayList<Card> picked = getGame().getTable().getDeck().draw(1);
            for (Card card: picked) {
                currentPlayer.getPlayerHand().getCards().add(card);
            }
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
     */
    public void firstTurn() {
        game.setup(); // we have the dealer as the currentPlayer.
        Card topCard = getGame().getTable().getDeck().getTopCardPlayingStack();
        if (topCard.getValue().equals(Value.WILD)) {
            int newIndex = getGame().getTable().getCurrentIndex() + 1; // left of dealer
            getGame().getTable().setCurrentIndex(newIndex);
            int turnOfPlayer = getGame().getTable().getCurrentIndex();
            applyWild(getGame().getTable().getCurrentIndex());
            getGame().getTable().setCurrentIndex(turnOfPlayer);
        } else if (topCard.getValue().equals(Value.DRAW_TWO)) { // apply methods should take current index of player who made the turn as a parameter
            applyDrawTwo();
        } else if (topCard.getValue().equals(Value.SKIP)) {
            applySkip();
        } else if (topCard.getValue().equals(Value.REVERSE)) {
            applyReverse();
        }
    }

    /**
     * This method will apply the properties of the WILD card ot the game. This means changing the color to the choice by the player
     * whose index position is passed to the method.
     * @param playerIndex The playerIndex represents the index of the player that will make the decision for the color.
     * @ensure (Write method)
     */
    public void applyWild(int playerIndex) { // no need for applyWildFour(), it will just call the applyWild and add the 4 cards before/after the decision to the next player,
        // and also apply the skip.
        System.out.println("A wild has been played. What color would you like to set?\nType:\nB for BLUE\nG for GREEN\n Y for YELLOW\nR for RED\n");
        ArrayList<String> possibilities = new ArrayList<>();
        possibilities.add("B");
        possibilities.add("G");
        possibilities.add("Y");
        possibilities.add("R");

        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        while (!possibilities.contains(input)) {
            System.out.println("Please type: \nB for BLUE\nG for GREEN\n Y for YELLOW\nR for RED\n");
            scanner.nextLine();
        }
        String output = "The color is now: ";
        switch (input) {
            case "B":
                getGame().getTable().setCurrentColor(Color.BLUE);
                output += "BLUE";
                break;
            case "G":
                getGame().getTable().setCurrentColor(Color.GREEN);
                output += "GREEN";
                break;
            case "Y":
                getGame().getTable().setCurrentColor(Color.YELLOW);
                output += "YELLOW";
                break;
            case "R":
                getGame().getTable().setCurrentColor(Color.RED);
                output += "RED";
                break;
        }
        cyclePlayers();
        System.out.println(output);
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
        for (Card card: twoCards) {
            getGame().getActivePlayers().get(indexOfApplication).getPlayerHand().getCards().add(card);
        }
        cyclePlayers(); // as turn is skipped.
    }

    /**
     * This method will need to ensure that the next player (who needs to be skipped) is indeed skipped.
     * @requires
     * @ensures
     */
    public void applySkip() {
        cyclePlayers(); // now gets to the player that needs to be skipped.
        cyclePlayers(); // turn given to this player now.
    }

    /**
     * This method will invert the direction of play and will then cycle through the players as needed.
     * @requires
     * @ensures
     */
    public void applyReverse() { // what happens if two players: same applies for other methods.
        getGame().flipDirection();
        cyclePlayers();
    }

    /**
     * This method invokes the method applyWild and ensures that the player who needs to pick up the cards does so.
     * Appropriate messages can be displayed later.
     * @requires
     * @ensures
     */
    public void applyDrawFour() {
        applyWild(getGame().getTable().getCurrentIndex());
        int indexOfApplication = getGame().getTable().getCurrentIndex();
        ArrayList<Card> fourCards = getGame().getTable().getDeck().draw(4);
        for(Card card: fourCards) {
            getGame().getActivePlayers().get(indexOfApplication).getPlayerHand().getCards().add(card);
        }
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

    public void computerPlayerApplyWild(Player currentPlayer) {
        Color chosenColor = ((ComputerPlayer) currentPlayer).wildChoice();
        getGame().getTable().setCurrentColor(chosenColor);
        gameTUI.message("The color is now: " + getGame().getTable().getCurrentColor());
        cyclePlayers();
    }

    /**
     * Method checks if a card that is potentially being played by a player (not put down yet) is a valid card given the circumstances.
     * @param card The card that is being attempted to be played, by a HUMAN player.
     * @return of type boolean, true if the card can be played, false if it is invalid.
     */
    public boolean validMove(Card card) { // if player.playCard() is valid... , the controller will catch and basically repeat request if not.
        Card topCard = getGame().getTable().getDeck().getTopCardPlayingStack();
        if (!card.getColor().equals(Color.SPECIAL)) { // not special, means we go into normal colored.
            if (card.getColor().equals(topCard.getColor())) {
                return true;
            }
            if (card.getValue().equals(topCard.getValue())) {
                return true;
            }
            return false;
        }
        return true;
    }

    /**
     * The computerPlayer needs to know if it can play a card in the given circumstances given the cards that it possesses.
     * This method will return an int representing the index position of the card that it deems to be a valid play.
     * @param player Of type <>ComputerPlayer<> representing the computerPlayer that needs to know if it can play a method.
     * @return of type int, representing the index position of the card in the player's hand that can be played. Returns -1 if no available card, which needs to be processed
     * by the game or the table controller to tell the player to pick up a card.
     */
    public int canPlayMove(ComputerPlayer player) {
        Card topCard = getGame().getTable().getDeck().getTopCardPlayingStack();
        for (int i = 0; i < player.getPlayerHand().getCards().size(); i++) {
            Card currentCard = player.getPlayerHand().getCards().get(i);
            if (validMove(currentCard)) {
                return i;
            }
        }
        return -1;
    }



}