package arena;

import arena.game.Game;

import java.util.Scanner;

/** Starts the console version of Arena Battle. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new Game(scanner).run();
        }
    }
}

