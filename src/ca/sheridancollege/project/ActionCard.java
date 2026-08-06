/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

/**
 * A colored action card: Skip, Reverse, or Draw Two. Each carries a fixed
 * point value of 20, as per UNO's official scoring rules.
 */
public class ActionCard extends UnoCard {

    private static final int ACTION_CARD_POINT_VALUE = 20;

    private final ActionType actionType;

    public ActionCard(CardColor color, ActionType actionType) {
        super(color, ACTION_CARD_POINT_VALUE);
        this.actionType = actionType;
    }

    /**
     * @return the specific action this card performs (SKIP, REVERSE, or
     * DRAW_TWO)
     */
    public ActionType getActionType() {
        return actionType;
    }

    @Override
    public boolean isPlayableOn(UnoCard topOfPile) {
        if (super.isPlayableOn(topOfPile)) {
            return true;
        }
        //also playable if the action type matches, regardless of color
        //(e.g. a Red Skip can be played on a Blue Skip)
        if (topOfPile instanceof ActionCard) {
            return this.actionType == ((ActionCard) topOfPile).getActionType();
        }
        return false;
    }

    @Override
    public String toString() {
        return getColor() + " " + actionType;
    }
}
