import java.util.ArrayList;
import java.util.Scanner;

public class Game {
    private ArrayList<Player> players;
    private Deck deck;
    private int rounds;
    private Scanner input;

    public Game() {
        players = new ArrayList<Player>();
        deck = new Deck();
        input = new Scanner(System.in);
    }

    public void start() {
        setupGame();
        playGame();
        replacementStage();
        showPlayerCards("Cards Before Bonus");
        calculateBonus();
        showFinalResult();
    }

    private void setupGame() {
        System.out.print("Enter number of players (2-5): ");
        int numberOfPlayers = input.nextInt();
        input.nextLine();

        while (numberOfPlayers < 2 || numberOfPlayers > 5) {
            System.out.print("Enter number of players (2-5): ");
            numberOfPlayers = input.nextInt();
            input.nextLine();
        }

        for (int i = 1; i <= numberOfPlayers; i++) {
            System.out.print("Enter name for player " + i + ": ");
            String name = input.nextLine();
            players.add(new Player(name));
        }

        System.out.print("Enter number of rounds (5-10): ");
        rounds = input.nextInt();
        input.nextLine();

        while (rounds < 5 || rounds > 10) {
            System.out.print("Enter number of rounds (5-10): ");
            rounds = input.nextInt();
            input.nextLine();
        }
    }

    private void playGame() {
        for (int i = 1; i <= rounds; i++) {
            System.out.println();
            System.out.println("===== ROUND " + i + " =====");
            playRound();
            showScores();
            showPlayerCards("Player Cards");
            pause();
        }
    }

    private void playRound() {
        ArrayList<Card> roundCards = new ArrayList<Card>();
        int highestValue = -1;

        for (Player player : players) {
            Card card = deck.deal();
            roundCards.add(card);

            System.out.println(player.getName() + " -> " + card);

            if (card.getRankValue() > highestValue) {
                highestValue = card.getRankValue();
            }
        }

        ArrayList<Integer> winners = new ArrayList<Integer>();

        for (int i = 0; i < roundCards.size(); i++) {
            if (roundCards.get(i).getRankValue() == highestValue) {
                winners.add(i);
            }
        }

        if (winners.size() == 1) {
            int winnerIndex = winners.get(0);
            Player winner = players.get(winnerIndex);

            winner.addScore(3);
            winner.addCard(roundCards.get(winnerIndex));

            System.out.println("Winner: " + winner.getName());
        } else {
            System.out.println("Tie round");

            for (int index : winners) {
                Player player = players.get(index);
                player.addScore(1);
                player.addCard(roundCards.get(index));
                System.out.println(player.getName() + " gets 1 point");
            }
        }

        for (int i = 0; i < roundCards.size(); i++) {
            if (!winners.contains(i)) {
                deck.returnCard(roundCards.get(i));
            }
        }
    }

    private void replacementStage() {
        System.out.println();
        System.out.println("=== REPLACEMENT STAGE ===");

        for (Player player : players) {
            System.out.println();
            System.out.println(player.getName() + "'s turn.");
            showOnePlayerCards(player);

            if (player.getCards().size() == 0) {
                System.out.println("No cards to replace.");
            } else {
                int maxReplace = player.getCards().size();

                if (maxReplace > 2) {
                    maxReplace = 2;
                }

                System.out.print("How many cards do you want to replace (0-" + maxReplace + "): ");
                int amount = input.nextInt();
                input.nextLine();

                while (amount < 0 || amount > maxReplace) {
                    System.out.print("How many cards do you want to replace (0-" + maxReplace + "): ");
                    amount = input.nextInt();
                    input.nextLine();
                }

                for (int i = 1; i <= amount; i++) {
                    showNumberedCards(player);

                    System.out.print("Enter card number to replace: ");
                    int cardNumber = input.nextInt();
                    input.nextLine();

                    Card newCard = deck.deal();
                    Card oldCard = player.replaceCard(cardNumber, newCard);

                    if (oldCard != null) {
                        deck.returnCard(oldCard);
                        System.out.println("Replaced with: " + newCard);
                    } else {
                        deck.returnCard(newCard);
                        System.out.println("Invalid card number.");
                    }
                }
            }
        }
    }

    private void calculateBonus() {
        BonusCalculator calculator = new BonusCalculator();

        for (Player player : players) {
            int bonus = calculator.totalBonus(player);
            player.addBonusScore(bonus);
        }
    }

    private void showScores() {
        System.out.println();
        System.out.println("Scores:");

        for (Player player : players) {
            System.out.println(player.getName() + ": " + player.getScore());
        }
    }

    private void showPlayerCards(String title) {
        System.out.println();
        System.out.println(title + ":");

        for (Player player : players) {
            System.out.println(player.getName() + ": " + player.getCards());
        }
    }

    private void showOnePlayerCards(Player player) {
        System.out.println(player.getName() + ": " + player.getCards());
    }

    private void showNumberedCards(Player player) {
        for (int i = 0; i < player.getCards().size(); i++) {
            System.out.println((i + 1) + " - " + player.getCards().get(i));
        }
    }

    private void showFinalResult() {
        System.out.println();
        System.out.println("=== FINAL RESULT ===");

        int highestScore = -1;

        for (Player player : players) {
            System.out.println(player.getName()
                    + " | Score: " + player.getScore()
                    + " | Bonus: " + player.getBonusScore()
                    + " | Total: " + player.getTotalScore());

            if (player.getTotalScore() > highestScore) {
                highestScore = player.getTotalScore();
            }
        }

        System.out.println();
        System.out.println("Winner:");

        for (Player player : players) {
            if (player.getTotalScore() == highestScore) {
                System.out.println(player.getName());
            }
        }
    }

    private void pause() {
        System.out.print("Press Enter...");
        input.nextLine();
    }
}