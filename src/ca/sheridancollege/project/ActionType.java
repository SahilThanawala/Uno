/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

/**
 * The three colored action cards in UNO. (WILD and WILD_DRAW_FOUR are
 * modeled separately by WildType since they are colorless action cards.)
 */
public enum ActionType {
    SKIP,
    REVERSE,
    DRAW_TWO;
}
