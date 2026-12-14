import java.io.*;
import java.util.*;

public class FreightWagonDispatch {
    static class FastScanner {
        private final InputStream in = System.in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0, len = 0;

        private int read() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
                if (len <= 0) return -1;
            }
            return buffer[ptr++];
        }

        String next() throws IOException {
            StringBuilder sb = new StringBuilder();
            int c;
            do {
                c = read();
            } while (c <= ' ' && c != -1);

            while (c > ' ') {
                sb.append((char) c);
                c = read();
            }
            return sb.toString();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }
    }

    static class FenwickTree {
        int[] tree;
        int n;

        FenwickTree(int n) {
            this.n = n;
            tree = new int[n + 1];
        }

        void update(int index, int value) {
            while (index <= n) {
                tree[index] += value;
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

        int total() {
            return query(n);
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner();

        int q = fs.nextInt();

        FenwickTree bit = new FenwickTree(q);
        Map<Integer, Deque<Integer>> positions = new HashMap<>();

        StringBuilder result = new StringBuilder();
        int currentPosition = 0;

        for (int i = 0; i < q; i++) {
            String operation = fs.next();
            int cargo = fs.nextInt();

            if (operation.equals("IN")) {
                currentPosition++;

                positions.putIfAbsent(cargo, new ArrayDeque<>());
                positions.get(cargo).push(currentPosition);

                bit.update(currentPosition, 1);
            } else {
                Deque<Integer> stack = positions.get(cargo);

                if (stack == null || stack.isEmpty()) {
                    result.append("MISSING\n");
                } else {
                    int position = stack.pop();
                    int effort = bit.total() - bit.query(position);

                    result.append(effort).append('\n');
                    bit.update(position, -1);
                }
            }
        }

        System.out.print(result);
    }
}
