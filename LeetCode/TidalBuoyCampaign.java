
/*
 * Problem: Tidal Buoy Campaign
 *
 * Approach:
 * 1. Use prefix sums to calculate subarray yield efficiently.
 * 2. Use monotonic stacks to maintain maximum and minimum
 *    turbulence values for all possible starting positions.
 * 3. Use a lazy segment tree to maintain:
 *
 *       prefix[start] + K * (maximum - minimum)
 *
 * 4. Query the minimum value among valid starting positions.
 * 5. Calculate the campaign score:
 *
 *       score = prefix[end] - minimum
 *
 * Tie-breaking:
 * - Prefer the smaller ending index.
 * - If ending indices are equal, prefer the smaller starting index.
 *
 * Complexity:
 * Time: O(n log n)
 * Space: O(n)
 *
 * Data types:
 * long is used to prevent integer overflow.
 */

import java.io.*;
import java.util.*;

public class TidalBuoyCampaign {

    static final long INF = 4_000_000_000_000_000_000L;

    static class FastScanner {
        BufferedReader br = new BufferedReader(
            new InputStreamReader(System.in)
        );
        StringTokenizer st;

        String next() throws IOException {
            while(st == null || !st.hasMoreTokens()) {
                st = new StringTokenizer(br.readLine());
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

    static class Block {
        int left, right;
        long value;

        Block(int left, int right, long value) {
            this.left = left;
            this.right = right;
            this.value = value;
        }
    }

    static class SegmentTree {
        int n;
        long[] min;
        long[] lazy;
        int[] index;

        SegmentTree(int n) {
            this.n = n;
            min = new long[4 * n];
            lazy = new long[4 * n];
            index = new int[4 * n];
            build(1, 0, n - 1);
        }

        void build(int node, int left, int right) {
            min[node] = INF;

            if(left == right) {
                index[node] = left;
                return;
            }

            int mid = (left + right) / 2;

            build(node * 2, left, mid);
            build(node * 2 + 1, mid + 1, right);
            pull(node);
        }

        void apply(int node, long value) {
            min[node] += value;
            lazy[node] += value;
        }

        void push(int node) {
            if(lazy[node] != 0) {
                apply(node * 2, lazy[node]);
                apply(node * 2 + 1, lazy[node]);
                lazy[node] = 0;
            }
        }

        void pull(int node) {
            int a = node * 2;
            int b = a + 1;

            if(min[a] <= min[b]) {
                min[node] = min[a];
                index[node] = index[a];
            } else {
                min[node] = min[b];
                index[node] = index[b];
            }
        }

        void update(int node, int left, int right,
                    int ql, int qr, long value) {

            if(ql > right || qr < left) {
                return;
            }

            if(ql <= left && right <= qr) {
                apply(node, value);
                return;
            }

            push(node);

            int mid = (left + right) / 2;

            update(node * 2, left, mid, ql, qr, value);
            update(node * 2 + 1, mid + 1, right,
                   ql, qr, value);

            pull(node);
        }

        void rangeAdd(int left, int right, long value) {
            if(left <= right && value != 0) {
                update(1, 0, n - 1, left, right, value);
            }
        }

        void setPoint(int node, int left, int right,
                      int position, long value) {

            if(left == right) {
                min[node] = value;
                lazy[node] = 0;
                index[node] = left;
                return;
            }

            push(node);

            int mid = (left + right) / 2;

            if(position <= mid) {
                setPoint(node * 2, left, mid, position, value);
            } else {
                setPoint(node * 2 + 1, mid + 1, right,
                         position, value);
            }

            pull(node);
        }

        void setPoint(int position, long value) {
            setPoint(1, 0, n - 1, position, value);
        }

        long queryMin(int node, int left, int right,
                      int ql, int qr) {

            if(ql > right || qr < left) {
                return INF;
            }

            if(ql <= left && right <= qr) {
                return min[node];
            }

            push(node);

            int mid = (left + right) / 2;

            long a = queryMin(node * 2, left, mid, ql, qr);
            long b = queryMin(node * 2 + 1, mid + 1, right,
                              ql, qr);

            return Math.min(a, b);
        }

        long queryMin(int left, int right) {
            return queryMin(1, 0, n - 1, left, right);
        }

        int queryIndex(int node, int left, int right,
                       int ql, int qr, long target) {

            if(ql > right || qr < left || min[node] > target) {
                return -1;
            }

            if(left == right) {
                return left;
            }

            push(node);

            int mid = (left + right) / 2;

            int result = queryIndex(
                node * 2, left, mid, ql, qr, target
            );

            if(result != -1) {
                return result;
            }

            return queryIndex(
                node * 2 + 1, mid + 1, right,
                ql, qr, target
            );
        }

        int queryIndex(int left, int right, long target) {
            return queryIndex(1, 0, n - 1,
                              left, right, target);
        }
    }

    public static void main(String[] args) throws IOException {

        FastScanner fs = new FastScanner();

        int n = fs.nextInt();
        int L = fs.nextInt();
        long K = fs.nextLong();

        long[] prefix = new long[n + 1];
        long[] turbulence = new long[n + 1];

        for(int i = 1; i <= n; i++) {
            long g = fs.nextLong();
            turbulence[i] = fs.nextLong();
            prefix[i] = prefix[i - 1] + g;
        }

        SegmentTree seg = new SegmentTree(n);

        ArrayDeque<Block> maxStack = new ArrayDeque<>();
        ArrayDeque<Block> minStack = new ArrayDeque<>();

        long bestScore = Long.MIN_VALUE;
        int bestStart = 1;
        int bestEnd = 1;

        for(int j = 1; j <= n; j++) {

            int newStart = j - 1;

            seg.setPoint(newStart, prefix[newStart]);

            int expired = j - L - 1;

            if(expired >= 0) {
                seg.setPoint(expired, INF);
            }

            int left = newStart;

            while(!maxStack.isEmpty()
                    && maxStack.peekLast().value <= turbulence[j]) {

                Block block = maxStack.removeLast();

                seg.rangeAdd(
                    block.left,
                    block.right,
                    K * (turbulence[j] - block.value)
                );

                left = block.left;
            }

            maxStack.addLast(
                new Block(left, newStart, turbulence[j])
            );

            left = newStart;

            while(!minStack.isEmpty()
                    && minStack.peekLast().value >= turbulence[j]) {

                Block block = minStack.removeLast();

                seg.rangeAdd(
                    block.left,
                    block.right,
                    K * (block.value - turbulence[j])
                );

                left = block.left;
            }

            minStack.addLast(
                new Block(left, newStart, turbulence[j])
            );

            int validLeft = Math.max(0, j - L);

            long minimum = seg.queryMin(validLeft, j - 1);

            int startIndex = seg.queryIndex(
                validLeft, j - 1, minimum
            );

            long score = prefix[j] - minimum;
            int campaignStart = startIndex + 1;

            if(score > bestScore) {
                bestScore = score;
                bestStart = campaignStart;
                bestEnd = j;
            }
        }

        System.out.println(bestScore);
        System.out.println(bestStart + " " + bestEnd);
    }
}
