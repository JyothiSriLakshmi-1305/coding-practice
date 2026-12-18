
import java.io.*;
import java.util.*;

public class GlassAtriumMuseum {

    static class FastScanner {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st;

        String next() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) return null;
                st = new StringTokenizer(line);
            }
            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }

    static class Exhibit {
        int code;
        long popularity;

        Exhibit(int code, long popularity) {
            this.code = code;
            this.popularity = popularity;
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner();

        String first = fs.next();
        if (first == null) return;

        int m = Integer.parseInt(first);

        Comparator<Exhibit> comparator = (a, b) -> {
            int cmp = Long.compare(b.popularity, a.popularity);
            if (cmp != 0) return cmp;
            return Integer.compare(a.code, b.code);
        };

        TreeSet<Exhibit> ranking = new TreeSet<>(comparator);
        HashMap<Integer, Exhibit> active = new HashMap<>();
        HashSet<Integer> withdrawn = new HashSet<>();

        StringBuilder ans = new StringBuilder();

        for (int i = 0; i < m; i++) {
            String op = fs.next();

            if (op.equals("V")) {
                int code = fs.nextInt();
                long delta = fs.nextLong();

                if (withdrawn.contains(code)) continue;

                Exhibit old = active.get(code);
                long popularity = 0;

                if (old != null) {
                    popularity = old.popularity;
                    ranking.remove(old);
                }

                Exhibit updated = new Exhibit(code, popularity + delta);
                active.put(code, updated);
                ranking.add(updated);

            } else if (op.equals("R")) {
                int code = fs.nextInt();

                withdrawn.add(code);

                Exhibit old = active.remove(code);
                if (old != null) ranking.remove(old);

            } else if (op.equals("Q")) {
                if (ranking.isEmpty()) {
                    ans.append("NONE\n");
                } else {
                    Exhibit best = ranking.first();
                    ans.append(best.code)
                       .append(" ")
                       .append(best.popularity)
                       .append('\n');
                }
            }
        }

        System.out.print(ans);
    }
}
