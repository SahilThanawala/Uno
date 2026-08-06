/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

/**
 * The abstract base for every card that can appear in a game of UNO.
 * Extends the given {@link Card} base class and adds the behaviour that is
 * common to all UNO cards: a color and a point value, plus the rule used to
 * decide whether this card may legally be played on top of another card.
 *
 * NumberCard, ActionCard and WildCard are the three concrete subclasses.
 */
public abstract class UnoCard extends Card {

    private CardColor color;
    private final int pointValue;

    public UnoCard(CardColor color, int pointValue) {
        this.color = color;
        this.pointValue = pointValue;
    }

    /**
     * @return the color currently associated with this card. For a WildCard
     * this is CardColor.WILD until a player chooses a color, after which it
     * reflects the chosen color.
     */
    public CardColor getColor() {
        return color;
    }

    /**
     * @param color the color to assign to this card
     */
    public void setColor(CardColor color) {
        this.color = color;
    }

    /**
     * @return the point value of this card, used for scoring when a round
     * ends (UNO's standard scoring rules).
     */
    public int getPointValue() {
        return pointValue;
    }

    /**
     * Decides whether this card can legally be placed on top of topOfPile
     * during a turn. The default UNO rule is: same color, OR (for number
     * cards) same number, OR this card is a Wild card (wild cards are
     * always playable). Subclasses override this to add their own matching
     * rule (e.g. ActionCard also matches by action type).
     *
     * @param topOfPile the card currently on top of the discard pile
     * @return true if this card may be played on top of topOfPile
     */
    public boolean isPlayableOn(UnoCard topOfPile) {
        if (this.color == CardColor.WILD) {
            return true;
        }
        return this.color == topOfPile.getColor();
    }

    @Override
    public abstract String toString();
}
