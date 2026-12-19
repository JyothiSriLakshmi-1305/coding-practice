import java.io.*;
import java.util.*;

public class StormObservatoryEclipseReport {

    static class Bulletin {
        String label;
        int temperature;
        int pressure;
        int index;
        int rank;

        Bulletin(String label, int temperature, int pressure, int index) {
            this.label = label;
            this.temperature = temperature;
            this.pressure = pressure;
            this.index = index;
        }
    }

    static class FenwickTree {
        int[] tree;
        int n;

        FenwickTree(int n) {
            this.n = n;
            tree = new int[n + 1];
        }

        void update(int index) {
            while (index <= n) {
                tree[index]++;
                index += index & -index;
            }
        }

        int query(int index) {
            int sum = 0;

            while (index > 0) {
                sum += tree[index];
                index -= index & -index;
            }

            return sum;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        int n = Integer.parseInt(br.readLine().trim());

        Bulletin[] bulletins = new Bulletin[n];
        int[] pressures = new int[n];

        for (int i = 0; i < n; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());

            String label = st.nextToken();
            int temperature = Integer.parseInt(st.nextToken());
            int pressure = Integer.parseInt(st.nextToken());

            bulletins[i] = new Bulletin(label, temperature, pressure, i);
            pressures[i] = pressure;
        }

        Arrays.sort(pressures);

        int unique = 0;

        for (int i = 0; i < n; i++) {
            if (i == 0 || pressures[i] != pressures[i - 1]) {
                pressures[unique++] = pressures[i];
            }
        }

        for (Bulletin b : bulletins) {
            b.rank = Arrays.binarySearch(pressures, 0, unique, b.pressure) + 1;
        }

        Arrays.sort(bulletins, (a, b) ->
            Integer.compare(b.temperature, a.temperature)
        );

        FenwickTree bit = new FenwickTree(unique);
        int[] counts = new int[n];

        int i = 0;

        while (i < n) {
            int j = i;

            while (j < n && bulletins[j].temperature == bulletins[i].temperature) {
                j++;
            }

            for (int k = i; k < j; k++) {
                Bulletin b = bulletins[k];
                counts[b.index] = bit.query(b.rank - 1);
            }

            for (int k = i; k < j; k++) {
                bit.update(bulletins[k].rank);
            }

            i = j;
        }

        int maxCount = -1;
        int bestIndex = 0;

        StringBuilder output = new StringBuilder();

        for (int k = 0; k < n; k++) {
            if (k > 0) {
                output.append(" ");
            }

            output.append(counts[k]);

            if (counts[k] > maxCount) {
                maxCount = counts[k];
                bestIndex = k;
            }
        }

        output.append("\n");
        output.append("Most eclipsed: ")
              .append(bulletins[0].label);

        for (Bulletin b : bulletins) {
            if (b.index == bestIndex) {
                output.setLength(output.length() - bulletins[0].label.length());
                output.append(b.label);
                break;
            }
        }

        output.append(" ").append(maxCount);

        System.out.print(output);
    }
}
