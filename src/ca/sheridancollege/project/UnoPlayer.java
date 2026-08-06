/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

import java.util.ArrayList;

/**
 * A player in a game of UNO. Extends the given {@link Player} base class,
 * adding the hand of cards a UNO player holds and the turn logic that
 * implements the "Take Turn" use case.
 */
public class UnoPlayer extends Player {

    private final GroupOfCards hand;
    private UnoGame game;

    public UnoPlayer(String name) {
        super(name);
        this.hand = new GroupOfCards(108);
    }

    /**
     * @return this player's current hand of cards
     */
    public GroupOfCards getHand() {
        return hand;
    }

    /**
     * Associates this player with the game they are playing in, so that
     * play() can reach the shared draw/discard piles and prompt via the
     * game's Scanner.
     *
     * @param game the UnoGame this player belongs to
     */
    public void setGame(UnoGame game) {
        this.game = game;
    }

    /**
     * @param topOfPile the card currently on top of the discard pile
     * @return true if at least one card in hand can legally be played on
     * topOfPile
     */
    public boolean hasValidCard(UnoCard topOfPile) {
        for (Card c : hand.getCards()) {
            if (((UnoCard) c).isPlayableOn(topOfPile)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return true if this player has emptied their hand and won the round
     */
    public boolean hasWon() {
        return hand.getCards().isEmpty();
    }

    /**
     * Implements the "Take Turn" use case for this player: shows the hand
     * and the top of the discard pile, lets the player pick a playable
     * card (or draws one for them if they have none), and hands off to
     * UnoGame for any special-card effect or wild-color choice.
     */
    @Override
    public void play() {
        UnoCard topOfPile = game.getTopCard();
        printHand();

        if (!hasValidCard(topOfPile)) {
            System.out.println(getName() + " has no playable card and must draw from the pile.");
            UnoCard drawn = game.drawCard();
            System.out.println(getName() + " drew: " + drawn);

            if (drawn.isPlayableOn(topOfPile)) {
                System.out.print("Play the drawn card now? (y/n): ");
                String answer = game.getScanner().nextLine().trim().toLowerCase();
                if (answer.startsWith("y")) {
                    playCard(drawn, topOfPile);
                    return;
                }
            }
            hand.getCards().add(drawn);
            System.out.println(getName() + "'s turn ends.");
            return;
        }

        UnoCard chosen = null;
        while (chosen == null) {
            System.out.print("Choose a card by index to play: ");
            String input = game.getScanner().nextLine().trim();
            int index;
            try {
                index = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }
            ArrayList<Card> cards = hand.getCards();
            if (index < 0 || index >= cards.size()) {
                System.out.println("Invalid index, try again.");
                continue;
            }
            UnoCard candidate = (UnoCard) cards.get(index);
            if (!candidate.isPlayableOn(topOfPile)) {
                System.out.println("That card can't be played on " + topOfPile + ". Try again.");
                continue;
            }
            chosen = candidate;
        }
        playCard(chosen, topOfPile);
    }

    /**
     * Removes card from hand, places it on the discard pile, and triggers
     * any Wild color choice / special card effect it causes.
     */
    private void playCard(UnoCard card, UnoCard topOfPile) {
        hand.getCards().remove(card);
        game.getDiscardPile().getCards().add(card);
        System.out.println(getName() + " played " + card);

        if (card instanceof WildCard) {
            game.chooseWildColor((WildCard) card, this);
        }
        if (card instanceof ActionCard || card instanceof WildCard) {
            game.applyCardEffect(card);
        }
    }

    private void printHand() {
        System.out.println(getName() + "'s hand:");
        ArrayList<Card> cards = hand.getCards();
        for (int i = 0; i < cards.size(); i++) {
            System.out.println("  [" + i + "] " + cards.get(i));
        }
    }
}
