import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.print("Enter your name: ");
        String name = in.nextLine().trim();
        if (name.isEmpty()) name = "Player";

        boolean playAgain = true;
        while (playAgain) {
            printHighScore("scores.csv");

            ArrayList<String> lines = new ArrayList<>();
            ArrayList<String> monsters = new ArrayList<>();

            try {
                Scanner sc = new Scanner(new File("map.txt"));
                while (sc.hasNextLine()) lines.add(sc.nextLine());
                sc.close();

                Scanner mSc = new Scanner(new File("monsters.csv"));
                if (mSc.hasNextLine()) mSc.nextLine(); // header skip
                while (mSc.hasNextLine()) {
                    String mLine = mSc.nextLine().trim();
                    if (!mLine.isEmpty()) monsters.add(mLine);
                }
                mSc.close();
            } catch (IOException e) {
                System.out.println("Error loading map.txt or monsters.csv!");
                break;
            }

            if (lines.isEmpty()) {
                System.out.println("map.txt is empty!");
                break;
            }

            int rows = lines.size();
            int cols = lines.get(0).length();
            int startHp = 100, hp = startHp, beaten = 0, r = 0, c = 0;
            char[][] map = new char[rows][cols];

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    map[i][j] = (j < lines.get(i).length()) ? lines.get(i).charAt(j) : '#';
                    if (map[i][j] == 'P') {
                        r = i;
                        c = j;
                    }
                }
            }

            boolean quit = false;
            boolean gameOver = false;

            while (!gameOver) {
                for (char[] row : map) System.out.println(new String(row));
                System.out.println("HP: " + hp + " | Beaten: " + beaten);
                System.out.print("Move (W/A/S/D/Q): ");
                String move = in.nextLine().trim().toUpperCase();

                if (move.equals("Q")) {
                    quit = true;
                    break;
                }

                int nr = r, nc = c;
                if (move.equals("W")) nr--;
                else if (move.equals("S")) nr++;
                else if (move.equals("A")) nc--;
                else if (move.equals("D")) nc++;
                else {
                    System.out.println("Invalid!");
                    continue;
                }

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols || map[nr][nc] == '#') {
                    System.out.println("Blocked!");
                    continue;
                }

                char target = map[nr][nc];

                if (target == 'M') {
                    String mData = findMonster(monsters, nr, nc);
                    hp = fight(mData, hp);
                    if (hp <= 0) {
                        hp = 0;
                        movePlayer(map, r, c, nr, nc);
                        System.out.println("You reached 0 HP! You lose!");
                        gameOver = true;
                        continue;
                    }
                    beaten++;
                } else if (target == 'H') {
                    hp = drinkPotion(hp, startHp);
                    System.out.println("Drank potion! HP: " + hp);
                }

                movePlayer(map, r, c, nr, nc);
                r = nr;
                c = nc;
                System.out.println("Moved! HP: " + hp);

                if (target == 'E') {
                    System.out.println("You reached the exit! You win!");
                    gameOver = true;
                }
            }

            if (!quit) {
                int score = hp + 25 * beaten;
                System.out.println("Score: " + score);
                saveScore(name, score);
            }

            System.out.print("Play again? (y/n): ");
            String again = in.nextLine().trim().toLowerCase();
            playAgain = again.equals("y") || again.equals("yes");
        }

        in.close();
    }

    static void movePlayer(char[][] map, int r, int c, int nr, int nc) {
        map[r][c] = '.';
        map[nr][nc] = 'P';
    }

    static int drinkPotion(int hp, int startHp) {
        return Math.min(startHp, hp + 50);
    }

    static String findMonster(ArrayList<String> monsters, int r, int c) {
        for (String m : monsters) {
            String[] p = m.split(",");
            if (p.length >= 6 && Integer.parseInt(p[4].trim()) == r && Integer.parseInt(p[5].trim()) == c) {
                return m;
            }
        }
        return monsters.isEmpty() ? "Slime,Bite,10,20,0,0" : monsters.get(0);
    }

    static int fight(String data, int hp) {
        String[] p = data.split(",");
        String mName = p[0].trim();
        String attack = p[1].trim();
        int dmg = Integer.parseInt(p[2].trim());
        int mHp = Integer.parseInt(p[3].trim());

        while (hp > 0 && mHp > 0) {
            mHp = Math.max(0, mHp - 20);
            System.out.println("Hit " + mName + " for 20. Monster HP: " + mHp);
            if (mHp > 0) {
                hp = Math.max(0, hp - dmg);
                System.out.println(mName + " used " + attack + " for " + dmg + ". Your HP: " + hp);
            }
        }
        return hp;
    }

    static void saveScore(String name, int score) {
        File f = new File("scores.csv");
        boolean needsHeader = !f.exists() || f.length() == 0;
        try (PrintWriter out = new PrintWriter(new FileWriter(f, true))) {
            if (needsHeader) out.println("name,score");
            out.println(name + "," + score);
        } catch (IOException e) {
            System.out.println("Score not saved.");
        }
    }

    static void printHighScore(String filename) {
        File f = new File(filename);
        if (!f.exists()) {
            System.out.println("No high score yet.");
            return;
        }

        int best = -1;
        String bestName = "";

        try (Scanner sc = new Scanner(f)) {
            if (sc.hasNextLine()) sc.nextLine(); // header skip
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    int score = Integer.parseInt(parts[1].trim());
                    if (score > best) {
                        best = score;
                        bestName = parts[0].trim();
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("No high score yet.");
            return;
        }

        System.out.println(best < 0 ? "No high score yet." : "High score: " + bestName + " (" + best + ")");
    }
}