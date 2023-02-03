package NetworkServer.Game.Model.PlayerLists;

import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.Game.Model.PlayerLists.Contract.PlayerListCommands;

import java.util.ArrayList;

public class ForfeitedList implements PlayerListCommands {
    // FIELD VARIABLE(S):
    private static ForfeitedList instance = null;

    private ArrayList<Player> fPlayers = new ArrayList<>();

    // CONSTRUCTOR(S):
    private ForfeitedList() {

    }

    // GETTER(S):

    /**
     * Method that provides the singleton for the PlayersList to account for a single global reference to players in the game.
     * @return of type <>ForfeitedList<>, representing the list of players.
     */
    public static ForfeitedList getInstance() {
        if (instance == null) {
            instance = new ForfeitedList();
        }
        return instance;
    }

    // IMPLEMENTED METHOD(S):

    /**
     * Retrieves the contents of the list of players.
     *
     * @return of type List<Player> representing the list of players.
     */
    @Override
    public ArrayList<Player> getList() {
        return this.fPlayers;
    }

    /**
     * Adds a player to the list of forfeited players. The method automatically removes the player from the list of active players.
     *
     * @param player Represents the player to be added.
     */
    @Override
    public void addPlayer(Player player) {
        if (PlayersList.getInstance().getList().contains(player)) {
            PlayersList.getInstance().getList().remove(player);
        }
        getInstance().getList().add(player);
    }

    /**
     * Removes the player from the list of forfeited players.
     *
     * @param player Represents the player to be removed.
     */
    @Override
    public void removePlayer(Player player) {
        getInstance().getList().remove(player);
    }
}
