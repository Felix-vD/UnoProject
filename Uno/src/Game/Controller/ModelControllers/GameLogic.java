package Game.Controller.ModelControllers;

import Game.Model.Game.Game;

public class GameLogic {

    private Game game;

    /**
     * Gets currentPlayer (the player whose turn it is), and invokes the method playTurn on this player.
     * It addresses the output of the method (either null, or a Card), and acts accordingly.
     * It will process the output and change the deck, and also change the currentPlayer to the nextPlayer after the turn.
     * However, this is subject to the conditions of the card that is placed.
     * @require field variable currentPlayer should be instantiated and an instance of Player. The same applies for the deck.
     * @ensure //ADD
     */

    // Draw-Four: put it back
    // Wild: guy next to dealer chooses it (left)
    // Draw_Two: player next to dealer(dealer is a player) (left draws two), and their turn is skipped
    // Skip: player left of dealer skips
    // Reverse: dealer goes first
    // Game normally starts from the left of the dealer.

    public void giveTurn(String inputFromView) { // could be in Controller, should invoke two different methods, and the scanner for which should be in the


    }
}
