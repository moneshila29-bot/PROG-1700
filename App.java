import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        ArrayList<String> lines = new ArrayList<>();
        Scanner sc = new Scanner(new File("map.txt"));
        while (sc.hasNextLine()) lines.add(sc.nextLine());
        sc.close();

        ArrayList<String> monsters = new ArrayList<>();
        Scanner mSc = new Scanner(new File("monsters.csv"));
        if (mSc.hasNextLine()) mSc.nextLine();
        while (mSc.hasNextLine()) monsters.add(mSc.nextLine().trim());
        mSc.close();

        int rows = lines.size(), cols = lines.get(0).length(), hp = 100, r = 0, c = 0;
        char[][] map = new char[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                map[i][j] = lines.get(i).charAt(j);
                if (map[i][j] == 'P') { r = i; c = j; }
            }
        }

        Scanner in = new Scanner(System.in);
        while (hp > 0) {
            for (char[] row : map) System.out.println(new String(row));
            System.out.print("Move (W/A/S/D/Q): ");
            String move = in.nextLine().trim().toUpperCase();
            if (move.equals("Q")) break;

            int nr = r, nc = c;
            if (move.equals("W")) nr--;
            else if (move.equals("S")) nr++;
            else if (move.equals("A")) nc--;
            else if (move.equals("D")) nc++;
            else { System.out.println("Invalid!"); continue; }

            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols || map[nr][nc] == '#') {
                System.out.println("Blocked!"); continue;
            }

            if (map[nr][nc] == 'M') {
                int idx = findMonster(monsters, nr, nc);
                hp = fight(monsters.get(idx), hp);
                if (hp <= 0) { System.out.println("Game Over!"); break; }
            }

            map[r][c] = '.';
            r = nr; c = nc;
            map[r][c] = 'P';
            System.out.println("Moved! HP: " + hp);
        }
        in.close();
    }

    static int findMonster(ArrayList<String> m, int r, int c) {
        for (int i = 0; i < m.size(); i++) {
            String[] p = m.get(i).split(",");
            if (Integer.parseInt(p[4].trim()) == r && Integer.parseInt(p[5].trim()) == c) return i;
        }
        return 0;
    }

    static int fight(String data, int hp) {
        String[] p = data.split(",");
        int dmg = Integer.parseInt(p[2].trim()), mHp = Integer.parseInt(p[3].trim());
        while (hp > 0 && mHp > 0) {
            mHp = Math.max(0, mHp - 20);
            System.out.println("Hit " + p[0] + " for 20. Monster HP: " + mHp);
            if (mHp > 0) {
                hp = Math.max(0, hp - dmg);
                System.out.println(p[0] + " used " + p[1] + " for " + dmg + ". Your HP: " + hp);
            }
        }
        return hp;
    }
}