package NetworkServer.Game.Model.PlayerLists;

import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.Game.Model.PlayerLists.Contract.PlayerListCommands;

import java.util.ArrayList;
import java.util.Collections;

public class PlayersList implements PlayerListCommands {
    // FIELD VARIABLE(S):
    private static PlayersList instance = null;
    private ArrayList<Player> activePlayers = new ArrayList<>();

    // CONSTRUCTOR(S):
    private PlayersList() {

    }

    // GETTER(S):

    /**
     * Method that provides the singleton for the PlayersList to account for a single global reference to players in the game.
     * @return of type <>PlayersList<>, representing the list of players.
     */
    public static PlayersList getInstance() {
        if (instance == null) {
            instance = new PlayersList();
        }
        return instance;
    }

    // METHOD(S):

    /**
     * After all players have been added, they need to be shuffled each round.
     */
    public void shufflePlayers() {
        if (getList() != null && !getList().isEmpty()) {
            Collections.shuffle(getList());
        }
    }

    // IMPLEMENTED METHOD(S):

    /**
     * Retrieves the contents of the list of players.
     *
     * @return of type List<Player> representing the list of players.
     */
    @Override
    public ArrayList<Player> getList() {
        return this.activePlayers;
    }

    /**
     * Adds a player to the list of players.
     *
     * @param player Represents the player to be added.
     */
    @Override
    public void addPlayer(Player player) {
        getInstance().getList().add(player);
    }

    /**
     * Removes the player from the list of players.
     *
     * @param player Represents the player to be removed.
     */
    @Override
    public void removePlayer(Player player) {
        getInstance().getList().remove(player);
    }
}
