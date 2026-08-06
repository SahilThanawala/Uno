/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

/**
 * Console entry point. Creates a new UnoGame and starts play, satisfying
 * the "Start New Game" use case's trigger (player launches the console
 * menu / application).
 */
public class Main {

    public static void main(String[] args) {
        UnoGame game = new UnoGame("UNO");
        game.play();
    }
}
