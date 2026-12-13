import java.io.*;
import java.util.*;

public class WildlifeCameraTrapStudy {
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

        int nextInt() throws IOException {
            int c;
            do {
                c = read();
            } while (c <= ' ' && c != -1);

            int num = 0;
            while (c > ' ') {
                num = num * 10 + c - '0';
                c = read();
            }
            return num;
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner();

        int n = fs.nextInt();
        long d = fs.nextInt();
        int m = fs.nextInt();

        int[] species = new int[n];
        long[] weight = new long[n];

        for (int i = 0; i < n; i++) {
            species[i] = fs.nextInt();
            weight[i] = fs.nextInt();
        }

        int[] freq = new int[100001];

        Deque<Integer> maxDeque = new ArrayDeque<>();
        Deque<Integer> minDeque = new ArrayDeque<>();

        int left = 0;
        int bestLen = 0;
        int bestStart = 1;

        for (int right = 0; right < n; right++) {
            while (!maxDeque.isEmpty() &&
                   weight[maxDeque.peekLast()] <= weight[right]) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            while (!minDeque.isEmpty() &&
                   weight[minDeque.peekLast()] >= weight[right]) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            freq[species[right]]++;

            while (weight[maxDeque.peekFirst()] -
                   weight[minDeque.peekFirst()] > d ||
                   freq[species[right]] > m) {

                freq[species[left]]--;

                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                if (minDeque.peekFirst() == left) {
                    minDeque.pollFirst();
                }

                left++;
            }

            int currentLen = right - left + 1;

            if (currentLen > bestLen) {
                bestLen = currentLen;
                bestStart = left + 1;
            }
        }

        System.out.println(bestLen + " " + bestStart);
    }
}
