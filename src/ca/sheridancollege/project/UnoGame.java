/**
 * SYST 17796 Project - UNO implementation.
 * @author Uno Team
 */
package ca.sheridancollege.project;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Models a full game of UNO. Extends the given {@link Game} base class and
 * implements the use cases from the Deliverable 2 use case diagram:
 * Start New Game, Deal Cards, Take Turn (delegated to UnoPlayer), Apply
 * Special Card Effect, Choose Wild Color, and Declare Winner.
 */
public class UnoGame extends Game {

    private static final int STARTING_HAND_SIZE = 7;
    private static final int DECK_SIZE = 108;

    private GroupOfCards drawPile;
    private GroupOfCards discardPile;
    private int currentPlayerIndex;
    private int direction; // +1 = clockwise/forward, -1 = reversed
    private UnoPlayer winner;
    private final Scanner scanner;

    public UnoGame(String name) {
        super(name);
        this.scanner = new Scanner(System.in);
        this.direction = 1;
        this.currentPlayerIndex = 0;
    }

    /**
     * @return the shared draw pile
     */
    public GroupOfCards getDrawPile() {
        return drawPile;
    }

    /**
     * @return the shared discard pile
     */
    public GroupOfCards getDiscardPile() {
        return discardPile;
    }

    /**
     * @return the current direction of play (+1 forward, -1 reversed)
     */
    public int getDirection() {
        return direction;
    }

    /**
     * @return the Scanner shared by the game and its players for console
     * input
     */
    public Scanner getScanner() {
        return scanner;
    }

    /**
     * @return the card currently on top of the discard pile
     */
    public UnoCard getTopCard() {
        ArrayList<Card> cards = discardPile.getCards();
        return (UnoCard) cards.get(cards.size() - 1);
    }

    /**
     * Draws the top card from the draw pile, reshuffling the discard pile
     * back into the draw pile first if the draw pile is empty.
     *
     * @return the card drawn
     */
    public UnoCard drawCard() {
        if (drawPile.getCards().isEmpty()) {
            reshuffleDiscardIntoDraw();
        }
        ArrayList<Card> cards = drawPile.getCards();
        return (UnoCard) cards.remove(cards.size() - 1);
    }

    /**
     * Advances currentPlayerIndex by one step in the current direction.
     */
    public void nextTurn() {
        int numPlayers = getPlayers().size();
        currentPlayerIndex = (currentPlayerIndex + direction + numPlayers) % numPlayers;
    }

    /**
     * Implements the "Apply Special Card Effect" use case: Skip, Reverse,
     * Draw Two, and Wild Draw Four all change turn order or force the next
     * player to draw. Plain Wild only requires a color choice, which is
     * handled separately by chooseWildColor.
     *
     * @param playedCard the special card that was just played
     */
    public void applyCardEffect(Card playedCard) {
        if (playedCard instanceof ActionCard) {
            ActionCard action = (ActionCard) playedCard;
            switch (action.getActionType()) {
                case SKIP:
                    System.out.println("Next player is skipped!");
                    nextTurn();
                    break;
                case REVERSE:
                    direction *= -1;
                    System.out.println("Direction of play is reversed!");
                    if (getPlayers().size() == 2) {
                        //with exactly two players, a reverse plays like a skip
                        nextTurn();
                    }
                    break;
                case DRAW_TWO:
                    forceNextPlayerToDraw(2);
                    nextTurn();
                    break;
                default:
                    break;
            }
        } else if (playedCard instanceof WildCard) {
            WildCard wild = (WildCard) playedCard;
            if (wild.getWildType() == WildType.WILD_DRAW_FOUR) {
                forceNextPlayerToDraw(4);
                nextTurn();
            }
        }
    }

    /**
     * Implements the "Choose Wild Color" use case: prompts the player who
     * played a Wild card to pick the color that becomes active.
     *
     * @param card the Wild card that needs a color
     * @param chooser the player who played it
     */
    public void chooseWildColor(WildCard card, UnoPlayer chooser) {
        CardColor chosen = null;
        while (chosen == null) {
            System.out.print(chooser.getName() + ", choose a color (RED, YELLOW, GREEN, BLUE): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                CardColor candidate = CardColor.valueOf(input);
                if (candidate == CardColor.WILD) {
                    System.out.println("Please choose RED, YELLOW, GREEN, or BLUE.");
                    continue;
                }
                chosen = candidate;
            } catch (IllegalArgumentException e) {
                System.out.println("Not a valid color, try again.");
            }
        }
        card.setChosenColor(chosen);
        System.out.println("Active color is now " + chosen + ".");
    }

    /**
     * Makes the next player in turn order draw the given number of cards
     * and lose their turn. Used by Draw Two and Wild Draw Four.
     */
    private void forceNextPlayerToDraw(int count) {
        int numPlayers = getPlayers().size();
        int nextIndex = (currentPlayerIndex + direction + numPlayers) % numPlayers;
        UnoPlayer next = (UnoPlayer) getPlayers().get(nextIndex);
        for (int i = 0; i < count; i++) {
            next.getHand().getCards().add(drawCard());
        }
        System.out.println(next.getName() + " draws " + count + " cards and loses their turn.");
    }

    /**
     * Moves every card from the discard pile except the top card back into
     * the draw pile and shuffles it. Used when the draw pile runs out.
     */
    private void reshuffleDiscardIntoDraw() {
        ArrayList<Card> discard = discardPile.getCards();
        Card top = discard.remove(discard.size() - 1);
        drawPile.getCards().addAll(discard);
        discard.clear();
        discard.add(top);
        drawPile.shuffle();
        System.out.println("Draw pile was empty - reshuffled the discard pile.");
    }

    /**
     * Implements the "Start New Game" use case: asks how many players
     * (2-4) and their (unique) names, then registers a UnoPlayer for each.
     */
    private void setupPlayers() {
        ArrayList<Player> players = new ArrayList<>();

        int numPlayers = -1;
        while (numPlayers < 2 || numPlayers > 4) {
            System.out.print("Enter number of players (2-4): ");
            String input = scanner.nextLine().trim();
            try {
                numPlayers = Integer.parseInt(input);
                if (numPlayers < 2 || numPlayers > 4) {
                    System.out.println("Number of players must be between 2 and 4.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }

        for (int i = 1; i <= numPlayers; i++) {
            String name = null;
            while (name == null) {
                System.out.print("Enter name for player " + i + ": ");
                String candidate = scanner.nextLine().trim();
                if (candidate.isEmpty()) {
                    System.out.println("Name cannot be empty.");
                    continue;
                }
                if (isNameTaken(players, candidate)) {
                    System.out.println("That name is already taken, please enter a different name.");
                    continue;
                }
                name = candidate;
            }
            UnoPlayer player = new UnoPlayer(name);
            player.setGame(this);
            players.add(player);
        }
        setPlayers(players);
    }

    private boolean isNameTaken(ArrayList<Player> players, String candidate) {
        for (Player p : players) {
            if (p.getName().equalsIgnoreCase(candidate)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds the standard 108-card UNO deck into the draw pile and
     * shuffles it.
     */
    private void buildDeck() {
        drawPile = new GroupOfCards(DECK_SIZE);
        discardPile = new GroupOfCards(DECK_SIZE);
        ArrayList<Card> deck = drawPile.getCards();

        CardColor[] colors = {CardColor.RED, CardColor.YELLOW, CardColor.GREEN, CardColor.BLUE};
        for (CardColor color : colors) {
            deck.add(new NumberCard(color, 0));
            for (int number = 1; number <= 9; number++) {
                deck.add(new NumberCard(color, number));
                deck.add(new NumberCard(color, number));
            }
            for (int i = 0; i < 2; i++) {
                deck.add(new ActionCard(color, ActionType.SKIP));
                deck.add(new ActionCard(color, ActionType.REVERSE));
                deck.add(new ActionCard(color, ActionType.DRAW_TWO));
            }
        }
        for (int i = 0; i < 4; i++) {
            deck.add(new WildCard(WildType.WILD));
            deck.add(new WildCard(WildType.WILD_DRAW_FOUR));
        }

        drawPile.shuffle();
    }

    /**
     * Implements the "Deal Cards" use case: gives each registered player a
     * starting hand of 7 cards.
     */
    private void dealCards() {
        for (Player p : getPlayers()) {
            UnoPlayer up = (UnoPlayer) p;
            for (int i = 0; i < STARTING_HAND_SIZE; i++) {
                up.getHand().getCards().add(drawCard());
            }
        }
    }

    /**
     * Turns the top card of the draw pile face-up to start the discard
     * pile. If it's a Wild card, a starting color is chosen at random; if
     * it's an action card, its effect is applied before play begins - both
     * are standard UNO house rules for the opening card.
     */
    private void startDiscardPile() {
        discardPile.getCards().add(drawCard());
        UnoCard topCard = getTopCard();

        if (topCard instanceof WildCard) {
            CardColor[] colors = {CardColor.RED, CardColor.YELLOW, CardColor.GREEN, CardColor.BLUE};
            CardColor randomColor = colors[new Random().nextInt(colors.length)];
            ((WildCard) topCard).setChosenColor(randomColor);
            System.out.println("First card is Wild - starting color is " + randomColor + ".");
        } else if (topCard instanceof ActionCard) {
            System.out.println("First card is " + topCard + " - applying its effect before play begins.");
            applyCardEffect(topCard);
        }
    }

    /**
     * Runs the full game loop: set up players and deck, then repeatedly
     * take turns (delegated to each UnoPlayer) until someone empties their
     * hand, at which point the winner is declared. Offers to start a new
     * game afterwards, per the Declare Winner use case's alternate flow.
     */
    @Override
    public void play() {
        boolean playAgain = true;
        while (playAgain) {
            setupPlayers();
            buildDeck();
            dealCards();
            startDiscardPile();
            direction = 1;
            currentPlayerIndex = 0;
            winner = null;

            while (winner == null) {
                UnoPlayer current = (UnoPlayer) getPlayers().get(currentPlayerIndex);
                System.out.println("\n=== " + current.getName() + "'s turn === (Top card: " + getTopCard() + ")");
                current.play();

                if (current.hasWon()) {
                    winner = current;
                } else {
                    nextTurn();
                }
            }
            declareWinner();

            System.out.print("\nPlay again? (y/n): ");
            playAgain = scanner.nextLine().trim().toLowerCase().startsWith("y");
        }
        System.out.println("Thanks for playing UNO!");
    }

    /**
     * Implements the "Declare Winner" use case: announces the winner and
     * the remaining hand sizes of the other players.
     */
    @Override
    public void declareWinner() {
        System.out.println("\n*** " + winner.getName() + " wins the game! ***");
        for (Player p : getPlayers()) {
            if (p != winner) {
                UnoPlayer up = (UnoPlayer) p;
                System.out.println(up.getName() + " finishes with " + up.getHand().getCards().size() + " card(s).");
            }
        }
    }
}
