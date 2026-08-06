/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

/**
 * A standard numbered UNO card (0-9) in one of the four colors. Point value
 * for scoring equals the face number, as per UNO's official rules.
 */
public class NumberCard extends UnoCard {

    private final int number;

    public NumberCard(CardColor color, int number) {
        super(color, number);
        this.number = number;
    }

    /**
     * @return the face number (0-9) of this card
     */
    public int getNumber() {
        return number;
    }

    @Override
    public boolean isPlayableOn(UnoCard topOfPile) {
        if (super.isPlayableOn(topOfPile)) {
            return true;
        }
        //also playable if the numbers match, regardless of color
        if (topOfPile instanceof NumberCard) {
            return this.number == ((NumberCard) topOfPile).getNumber();
        }
        return false;
    }

    @Override
    public String toString() {
        return getColor() + " " + number;
    }
}
