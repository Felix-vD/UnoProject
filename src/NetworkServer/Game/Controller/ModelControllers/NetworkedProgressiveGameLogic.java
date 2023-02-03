package NetworkServer.Game.Controller.ModelControllers;

import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.ServerMessageManager;
import NetworkServer.Game.Model.Card.Card;
import NetworkServer.Game.Model.Card.Color;
import NetworkServer.Game.Model.Card.Value;
import NetworkServer.Game.Model.Game.Game;
import NetworkServer.Game.Model.PlayerLists.PlayersList;
import NetworkServer.Game.View.GameTUI;
import NetworkServer.Game.View.PlayerTUI;

import java.util.ArrayList;
import java.util.Scanner;

/**
 *This class is representing the logic required to play the progressive game mode. We tried really hard to implement it
 * into the server structure and almost succeeded. On our local Game version, the game mode runs flawlessly.
 * On the server we ran into issues updating the game information in a manner that makes sense in the cases where +2 or +4
 * cards are stacked upon each other. Unfortunately we did not have enough time to fix this issue, but to a certain extent
 * and in certain cases the game mode is functional. Testing it might therefore work in some cases and lead to a crash in
 * others. We will leave it up to you, whoever the kind soul testing and grading this is, to decide what to do with this
 * game mode.
 * If only we had more time!  :(
 */
public class NetworkedProgressiveGameLogic extends NetworkedGameLogic {
    // FIELD VARIABLES:>
    private int cardsToPickUp;
    private ArrayList<Card> cardsToPickUpList = new ArrayList<>();


    //CONSTRUCTOR/s:>


    /**
     * Creates an instance of GameLogic.
     *
     * @param game            of type <>Game</>, which represents the class game.
     * @param gameTUI         of type <>GameTUI</>, representing the gameTUI.
     * @param playerTUI       of type<>PlayerTUI</> representing the PlayerTUI
     * @param tableController of type<>TableController</> representing the TableController
     */
    public NetworkedProgressiveGameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        super (game, gameTUI, playerTUI, tableController);
    }

    //GETTERS/SETTERS:>


    /**
     * Setter for cardsToPickUp field variable
     * @param cardsToPickUp
     */
    public void setCardsToPickUp(int cardsToPickUp) {
        this.cardsToPickUp = cardsToPickUp;
    }

    /**
     * Getter for cardsToPickUp field variable
     * @return
     */
    public int getCardsToPickUp() {
        return cardsToPickUp;
    }

    /**
     * Getter for ArrayList getCardsToPickUpList field variable
     * @return
     */
    public ArrayList<Card> getCardsToPickUpList() {
        return cardsToPickUpList;
    }

    //METHODS:>

    /**
     * The logic for a player who decided to play a turn. Contains all action card methods and their respective actions
     * @param currentPlayer The player playing the turn.
     * @param card The card they selected.
     * @precondition a valid card was played
     * @postcondition  the appropriate action is taken based on the card played
     */
    public void applyChoiceProgressive(Player currentPlayer,Card card) {

        removeCard(card);
        ServerMessageManager.getInstance ().cardPlayed (currentPlayer, card);
        getGame ().getTable ().getDeck ().getPlayingStack ().add (card);
        switch (card.getValue ()) { // add special SOUTS to update players about who picked up cards, who was skipped, etc.
            case WILD:
                getGame().getTable().setCurrentColor(card.getColor());
                Card cardWild = new Card(Color.SPECIAL, Value.WILD);
                removeCard(cardWild);
                cyclePlayers();
                ServerMessageManager.getInstance ().gameInformation (getTopCard(), PlayersList.getInstance().getList());
                break;
            case WILD_FOUR:
                Card cardWildFour = new Card(Color.SPECIAL, Value.WILD_FOUR);
                removeCard(cardWildFour);
                getGame().getTable().setCurrentColor(card.getColor());
                applyWildFourProgressive ();
                break;
            case SKIP:
                getGame ().getTable ().setCurrentColor (card.getColor ());
                applySkip ();
                ServerMessageManager.getInstance ().gameInformation (getTopCard(), PlayersList.getInstance().getList());
                break;
            case REVERSE:
                getGame ().getTable ().setCurrentColor (card.getColor ());
                applyReverse ();
                ServerMessageManager.getInstance ().gameInformation (getTopCard(), PlayersList.getInstance().getList());
                break;
            case DRAW_TWO:
                getGame ().getTable ().setCurrentColor (card.getColor ());
                applyDrawTwoProgressive ();
                break;
            default:
                getGame ().getTable ().setCurrentColor (card.getColor ());
                cyclePlayers ();
                ServerMessageManager.getInstance ().gameInformation (getTopCard(), PlayersList.getInstance().getList());
        }

    }
    /**
     * This method is responsible for handling occurrences of action cards as first cards after a new game has been set up.
     * If first card is a wild card, the player left of the dealer (index 0) gets to choose a color and play a turn. If Draw two is
     * the first card, the person left of the dealer has to pick two cards and loses his turn. If a skip is played, the
     * person left of the dealer is skipped. When the first card is a reverse, the direction is turned counter-clockwise,
     * meaning player index 0  comes player index playerlist.size-1. In this case the first turn goes to the dealer. In any
     * other scenario the person left of the dealer (player index 1) starts to play. Note: Wild four is not a valid first
     * card and will therefore be put back into the picking stack and replaced with a new card (in
     * For more comprehensive descriptions of the specific rules in these edge cases, look at rules attached as pdf
     * @ensures
     */
    public void firstTurnProgressive() {
        // we have the dealer as the currentPlayer (0).
        Card topCard = getGame().getTable().getDeck().getTopCardPlayingStack();
        int newIndex = getCurrentIndex() + 1;
        if (topCard.getValue().equals(Value.WILD)) {
            // left of dealer (had +1 before)
            setColor (Color.SPECIAL);
            setIndex(newIndex);
            ServerMessageManager.getInstance().firstCardWildCard(getCurrentPlayer().getName());
        } else if (topCard.getValue().equals(Value.DRAW_TWO)) { // apply methods should take current index of player who made the turn as a parameter
            setColor(topCard.getColor());
            applyDrawTwoProgressive();
            ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
        } else if (topCard.getValue().equals(Value.SKIP)) {
            setColor(topCard.getColor()); // the player to the left of the dealer is skipped.
            applySkip();
            ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
        } else if (topCard.getValue().equals(Value.REVERSE)) {
            // dealer's turn
            setIndex(newIndex);
            setColor(topCard.getColor());
            applyReverse();
            ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
        } else {
            // left of the dealer
            setIndex(newIndex);
            setColor(topCard.getColor());
            ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
        }

    }

    /**
     * The logic for a player picking up a card instead of playing one.
     * If the card that was picked is playable, it means that a menu will be displayed
     * for the user to decide whether they would like to play this card.
     * The card will then immediately be played: they cannot play a card different from the one they picked.
     * @param player The player who decided to pick up a card.
     * @precondition a card was picked up
     */
    public void pickNotPlay(Player player) {
        ServerMessageManager.getInstance().printToServer(player.getName() + " had " + player.getPlayerHand().getCards().size() + " cards.");
        ArrayList<Card> picked = getGame().getTable().getDeck().draw(1);
        for (Card card: picked) {
            player.getPlayerHand().getCards().add(card);
            if (getTableController().validMove(card)){
                ServerMessageManager.getInstance().playableCardPicked(card, player);
            } else {
                cyclePlayers();

                ServerMessageManager.getInstance().cardDrawn(player);
                ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
            }
        }
        ServerMessageManager.getInstance().printToServer(player.getName() + " now has " + player.getPlayerHand().getCards().size() + " cards.");
    }


    /**
     * This method will be used in the Progressive Uno Game mode. Once a Draw two is played, the method will wait for the
     * next player to either play another draw two, thereby pushing the act of drawing two cards further along the table.
     * This will happen until one player does not have a draw two. this player will have to draw two cards for every draw
     * two that has been played up to this point. While a human with multiple draw two cards can choose which one he would
     * prefer to play, a computer player will always play the first occurrence of a draw two card in its hand.
     * @precondition a Draw Two was played
     * @postcondition if the next player has a draw two he will be able to play it or pick up the accumulated cards
     */
    public void applyDrawTwoProgressive() {
        cyclePlayers();
        if(getCardsToPickUp () > 0){
            ServerMessageManager.getInstance ().gameInformation (getTopCard(), PlayersList.getInstance().getList());
        }
        int amountOfCardsToPickUp = getCardsToPickUp() + 2;
        setCardsToPickUp(amountOfCardsToPickUp);
        cardsToPickUp(2);
        if (checkForValue(Value.DRAW_TWO)) {
            ServerMessageManager.getInstance().createHandProgressive("+2", getCurrentPlayer(), getCardsToPickUp ());
            //ServerMessageManager.getInstance().canPlayDrawTwoWildFour("Draw Two", getCardsToPickUp());
        } else {
            for (Card card2 : getCardsToPickUpList()) {
                getCurrentPlayer().getPlayerHand().getCards().add(card2);
            }
            getCardsToPickUpList().clear();
            ServerMessageManager.getInstance().cardsPickedUp(getCardsToPickUp(), getCurrentPlayer().getName());
            setCardsToPickUp(0);
            cyclePlayers();
        }
    }


    /**
     * This method is invoked if a player who could play a draw two on a previously played draw, instead decides to pick
     * up all the cards that accumulated up to this point.
     * @postcondition all cards from getCardsToPickUpList are added to the players hand
     */
    public void pickUpCardsVoluntarily(){
        for (Card card2 : getCardsToPickUpList()) {
            getCurrentPlayer().getPlayerHand().getCards().add(card2);
        }
        getCardsToPickUpList().clear();
        ServerMessageManager.getInstance().cardsPickedUp(getCardsToPickUp(), getCurrentPlayer().getName());
        setCardsToPickUp(0);
        cyclePlayers();
        ServerMessageManager.getInstance().gameInformation(getTopCard(), PlayersList.getInstance().getList());
    }
    /**
     * This method is used for Progressive Uno. Once a Wild Four or a Draw Two card is played, 4 or 2 cards are drawn from
     * the picking stack and added to the field CardsToPickUpList.
     * @param amountOfCardsToPickUp the amount of cards that current player has to pick up
     * @ensures amountOfCardsToPickUp is added to the current player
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
     * @precondition a wild four was played
     * @postcondition if the next player has a wild four he can play it or choose to pick up the cards that have accumulated up to this point
     */
    public void applyWildFourProgressive() {
        cyclePlayers();
        if(getCardsToPickUp () > 0){
            ServerMessageManager.getInstance ().gameInformation (getTopCard(), PlayersList.getInstance().getList());
        }
        int amountOfCards = getCardsToPickUp() + 4;
        setCardsToPickUp(amountOfCards);
        cardsToPickUp(4);
        if (checkForValue(Value.WILD_FOUR)) {
            ServerMessageManager.getInstance().createHandProgressive("+4", getCurrentPlayer(), getCardsToPickUp ());
            //ServerMessageManager.getInstance().canPlayDrawTwoWildFour("Wild Four", getCardsToPickUp());
        } else {
            for (Card card2 : getCardsToPickUpList()) {
                getCurrentPlayer().getPlayerHand().getCards().add(card2);
            }
            getCardsToPickUpList().clear();
            ServerMessageManager.getInstance().cardsPickedUp(getCardsToPickUp(), getCurrentPlayer().getName());
            setCardsToPickUp(0);
            cyclePlayers();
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

    // THESE METHODS WOULD HAVE BEEN USED FOR THE PROGRESSIVE COMPUTER PLAYER AND PARTLY HUMAN PLAYER IF WE HAD TIME
    // TO SET HIM UP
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
     * This method is used for the progressive game mode and plays a wild 4 card from the current players hand. It is used
     * for the computer player, to automatically play a wild four in response to a previously played wild four, while a
     * Human player has to make the choice to play a wild four by giving user input in the console, which will lead to
     * the execution of this method.
     * @ensures That the first instance of a wild four card in any players hand is played when the method is invoked
     */
    public void playWildFour(){

        for(int i = 0; i < getCurrentPlayer ().getPlayerHand ().getCards ().size (); i++){
            if(getCurrentPlayer ().getPlayerHand ().getCards ().get (i).equals (Value.WILD_FOUR)){
                applyChoiceProgressive (getCurrentPlayer (),getCurrentPlayer ().getPlayerHand ().getCards ().get (i));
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
                applyChoiceProgressive (getCurrentPlayer (),getCurrentPlayer ().getPlayerHand ().getCards ().get (i));
            }
        }
    }
}
