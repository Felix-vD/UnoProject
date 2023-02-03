package NetworkServer.Game.Model.PlayerLists.Contract;

import NetworkServer.Game.Model.Player.Factory.Player;

import java.util.ArrayList;

public interface PlayerListCommands {
    /**
     * Retrieves the contents of the list of players.
     * @return of type List<Player> representing the list of players.
     */
    ArrayList<Player> getList();

    /**
     * Adds a player to the list of players.
     * @param player Represents the player to be added.
     */
    void addPlayer(Player player);

    /**
     * Removes the player from the list of players.
     * @param player Represents the player to be removed.
     */
    void removePlayer(Player player);

}
