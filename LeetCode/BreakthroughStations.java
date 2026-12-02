/*
 * Problem: Breakthrough Stations
 *
 * Approach:
 * 1. Build the rooted tree using parent-child relationships.
 * 2. Use Heavy-Light Decomposition (HLD) for path updates.
 * 3. Use Binary Lifting to find the nearest ancestor
 *    whose reading is greater than or equal to the current node.
 * 4. Sort stations and queries by reading/ceiling.
 * 5. Process queries offline using a Fenwick Tree.
 * 6. Store answers using original query indices.
 *
 * A station t is a breakthrough from s when:
 * reading[t] is strictly greater than every reading
 * on the path from s to the parent of t.
 *
 * Time Complexity: O((N + Q) log^2 N)
 * Space Complexity: O(N log N)
 */

import java.io.*;
import java.util.*;

public class BreakthroughStations {

    static int[] parent, depth, head, pos, heavy;
    static int[] fenwick;

    static void update(int index, int value) {
        while(index < fenwick.length) {
            fenwick[index] += value;
            index += index & -index;
        }
    }

    static void rangeAdd(int l, int r) {
        if(l > r) return;

        update(l, 1);
        update(r + 1, -1);
    }

    static int pointQuery(int index) {
        int sum = 0;

        while(index > 0) {
            sum += fenwick[index];
            index -= index & -index;
        }

        return sum;
    }

    static void pathUpdate(int v, int blocker) {

        while(v != 0) {

            if(blocker != 0 && head[v] == head[blocker]) {
                rangeAdd(pos[blocker] + 1, pos[v]);
                break;
            }

            rangeAdd(pos[head[v]], pos[v]);
            v = parent[head[v]];
        }
    }

    public static void main(String[] args) throws Exception {

        FastScanner fs = new FastScanner(System.in);

        int n = fs.nextInt();
        int q = fs.nextInt();

        parent = new int[n + 1];
        int[] value = new int[n + 1];

        int[] first = new int[n + 1];
        int[] next = new int[n + 1];

        int root = 0;

        for(int i = 1; i <= n; i++) {

            parent[i] = fs.nextInt();
            value[i] = fs.nextInt();

            if(parent[i] == 0) {
                root = i;
            } else {
                next[i] = first[parent[i]];
                first[parent[i]] = i;
            }
        }

        int[] queryNode = new int[q];
        long[] queries = new long[q];

        for(int i = 0; i < q; i++) {

            queryNode[i] = fs.nextInt();
            int x = fs.nextInt();

            queries[i] = ((long)x << 32) | i;
        }

        // Build traversal order.
        int[] order = new int[n];
        int[] stack = new int[n];

        int top = 0;
        int count = 0;

        stack[top++] = root;

        depth = new int[n + 1];

        while(top > 0) {

            int u = stack[--top];
            order[count++] = u;

            for(int c = first[u]; c != 0; c = next[c]) {
                depth[c] = depth[u] + 1;
                stack[top++] = c;
            }
        }

        // Calculate subtree sizes and heavy children.
        int[] subtree = new int[n + 1];
        heavy = new int[n + 1];

        Arrays.fill(subtree, 1);

        for(int i = n - 1; i > 0; i--) {

            int u = order[i];
            int p = parent[u];

            subtree[p] += subtree[u];

            if(heavy[p] == 0 ||
                    subtree[u] > subtree[heavy[p]]) {
                heavy[p] = u;
            }
        }

        // Heavy-Light Decomposition.
        head = new int[n + 1];
        pos = new int[n + 1];

        int[] chainNode = new int[n];
        int[] chainHead = new int[n];

        top = 0;
        int timer = 0;

        chainNode[top] = root;
        chainHead[top] = root;
        top++;

        while(top > 0) {

            top--;

            int start = chainNode[top];
            int h = chainHead[top];

            for(int u = start; u != 0; u = heavy[u]) {

                head[u] = h;
                pos[u] = ++timer;

                for(int c = first[u]; c != 0; c = next[c]) {

                    if(c != heavy[u]) {
                        chainNode[top] = c;
                        chainHead[top] = c;
                        top++;
                    }
                }
            }
        }

        // Binary lifting for nearest blocking ancestor.
        int LOG = 1;

        while((1 << LOG) <= n) {
            LOG++;
        }

        int[][] up = new int[LOG][n + 1];
        int[][] maxVal = new int[LOG][n + 1];

        for(int i = 1; i <= n; i++) {
            up[0][i] = parent[i];
            maxVal[0][i] = value[i];
        }

        for(int k = 1; k < LOG; k++) {

            for(int i = 1; i <= n; i++) {

                int mid = up[k - 1][i];

                up[k][i] = up[k - 1][mid];

                maxVal[k][i] = Math.max(
                    maxVal[k - 1][i],
                    maxVal[k - 1][mid]
                );
            }
        }

        int[] blocker = new int[n + 1];

        for(int i = 1; i <= n; i++) {

            int cur = parent[i];

            for(int k = LOG - 1; k >= 0; k--) {

                if(cur != 0 && maxVal[k][cur] < value[i]) {
                    cur = up[k][cur];
                }
            }

            blocker[i] = cur;
        }

        // Sort stations by reading.
        long[] stations = new long[n];

        for(int i = 1; i <= n; i++) {
            stations[i - 1] =
                ((long)value[i] << 32) | i;
        }

        Arrays.sort(stations);
        Arrays.sort(queries);

        // Process queries offline.
        fenwick = new int[n + 2];

        int stationIndex = 0;
        int[] answers = new int[q];

        for(int i = 0; i < q; i++) {

            int queryIndex = (int)queries[i];
            int x = (int)(queries[i] >>> 32);

            while(stationIndex < n) {

                int u = (int)stations[stationIndex];

                if(value[u] > x) {
                    break;
                }

                pathUpdate(u, blocker[u]);
                stationIndex++;
            }

            int s = queryNode[queryIndex];

            answers[queryIndex] = pointQuery(pos[s]);
        }

        // Print answers in original query order.
        StringBuilder result = new StringBuilder();

        for(int i = 0; i < q; i++) {
            if(i > 0) result.append(' ');
            result.append(answers[i]);
        }

        System.out.println(result);
    }

    static class FastScanner {

        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];

        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int read() throws IOException {

            if(ptr >= len) {
                len = in.read(buffer);
                ptr = 0;

                if(len <= 0) return -1;
            }

            return buffer[ptr++];
        }

        int nextInt() throws IOException {

            int c;

            do {
                c = read();
            } while(c <= ' ');

            int num = 0;

            while(c > ' ') {
                num = num * 10 + c - '0';
                c = read();
            }

            return num;
        }
    }
}
