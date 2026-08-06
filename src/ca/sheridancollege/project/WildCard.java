/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

/**
 * A colorless Wild card: WILD or WILD_DRAW_FOUR. Wild cards are always
 * playable and carry a fixed point value of 50, as per UNO's official
 * scoring rules. The color starts as CardColor.WILD and is set to the
 * color chosen by the player once played (see UnoGame's Choose Wild Color
 * use case).
 */
public class WildCard extends UnoCard {

    private static final int WILD_CARD_POINT_VALUE = 50;

    private final WildType wildType;
    private CardColor chosenColor;

    public WildCard(WildType wildType) {
        super(CardColor.WILD, WILD_CARD_POINT_VALUE);
        this.wildType = wildType;
        this.chosenColor = null;
    }

    /**
     * @return which wild card this is (WILD or WILD_DRAW_FOUR)
     */
    public WildType getWildType() {
        return wildType;
    }

    /**
     * @return the color the current player chose for this card, or null if
     * no color has been chosen yet
     */
    public CardColor getChosenColor() {
        return chosenColor;
    }

    /**
     * Records the color chosen for this Wild card and updates the card's
     * active color to match, so future isPlayableOn checks use it.
     *
     * @param chosenColor the color chosen by the player (must not be WILD)
     */
    public void setChosenColor(CardColor chosenColor) {
        this.chosenColor = chosenColor;
        setColor(chosenColor);
    }

    @Override
    public boolean isPlayableOn(UnoCard topOfPile) {
        //Wild cards may always be played, regardless of the color/number/
        //action on top of the pile.
        return true;
    }

    @Override
    public String toString() {
        if (chosenColor != null) {
            return wildType + " (" + chosenColor + ")";
        }
        return wildType.toString();
    }
}
