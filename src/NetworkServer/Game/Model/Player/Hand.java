package NetworkServer.Game.Model.Player;

import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.Game.Model.Card.Card;

import java.util.ArrayList;

public class Hand {
        private ArrayList<Card> playerCards;
        private Player player;

        /**
         * Creates an instance of Hand, requiring the parameter of a player.
         * @param player The player who is related to this hand.
         */
        public Hand(Player player) {
            this.player = player;
            this.playerCards = new ArrayList<>();
        }

        /**
         * Returns the player associated with this hand.
         */
        public Player getPlayer() {
            return this.player;
        }

        /**
         * Changes the player of this hand to a player passed as a parameter.
         * @param player of type <>Player<>, representing the new owner (player) that has this hand.
         */
        public void setPlayer(Player player) {
            this.player = player;
        }

        /**
         * Returns the cards inside this hand.
         * @return of type ArrayList<Card>, representing the cards that the player (associated to this hand) currently possesses.
         */
        public ArrayList<Card> getCards() {
            return this.playerCards;
        }

        /**
         * This method is required so that upon the first distribution, we can immediately set the player's hand to this ArrayList<Card>.
         * @param distributedCards is the ArrayList<Card> that is returned by the distribute() method in the Table class.
         */
        public void setCards(ArrayList<Card> distributedCards) {
            this.playerCards = distributedCards;
        }
    }
