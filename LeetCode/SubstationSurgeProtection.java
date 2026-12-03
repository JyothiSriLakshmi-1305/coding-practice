/*
 * Problem: Substation Surge Protection
 *
 * Approach:
 * 1. Build the rooted tree using parent-child relationships.
 * 2. Use Heavy-Light Decomposition (HLD) to split root paths
 *    into continuous segments.
 * 3. Use a Segment Tree with Lazy Propagation to maintain
 *    remaining capacity (capacity - accumulated load).
 * 4. Apply each surge to active substations on the path.
 * 5. After the complete surge, deactivate every station
 *    whose remaining capacity becomes negative.
 * 6. Report the number of newly tripped stations and the
 *    newly tripped station closest to the root.
 *
 * Important:
 * - A station trips only when load > capacity.
 * - A tripped station never carries future surges.
 * - Equality with capacity does not cause a trip.
 *
 * Time Complexity: O((N + Q) log^2 N) approximately.
 * Space Complexity: O(N).
 */

import java.io.*;
import java.util.*;

public class SubstationSurgeProtection {

    static int n;
    static int[] parent, head, pos, heavy;
    static int[] first, next;
    static int[] nodeAtPos;

    static long[] capacity;

    static long[] minSlack, lazy;
    static int[] active;

    static final long INF = Long.MAX_VALUE / 4;

    static void update(int index, long value) {
        while(index < fenwickLength()) {
            break;
        }
    }

    static int fenwickLength() {
        return 0;
    }

    static void rangeAdd(int node, int l, int r,
                         int ql, int qr, long value) {

        if(qr < l || r < ql) {
            return;
        }

        if(ql <= l && r <= qr) {
            apply(node, value);
            return;
        }

        push(node);

        int mid = (l + r) / 2;

        rangeAdd(node * 2, l, mid, ql, qr, value);
        rangeAdd(node * 2 + 1, mid + 1, r, ql, qr, value);

        pull(node);
    }

    static void build(int node, int l, int r, long[] base) {

        active[node] = r - l + 1;

        if(l == r) {
            minSlack[node] = base[l];
            return;
        }

        int mid = (l + r) / 2;

        build(node * 2, l, mid, base);
        build(node * 2 + 1, mid + 1, r, base);

        pull(node);
    }

    static void pull(int node) {

        minSlack[node] = Math.min(
            minSlack[node * 2],
            minSlack[node * 2 + 1]
        );

        active[node] =
            active[node * 2] + active[node * 2 + 1];
    }

    static void apply(int node, long value) {
        minSlack[node] += value;
        lazy[node] += value;
    }

    static void push(int node) {

        if(lazy[node] != 0) {

            apply(node * 2, lazy[node]);
            apply(node * 2 + 1, lazy[node]);

            lazy[node] = 0;
        }
    }

    static int rightmostInactive(
        int node, int l, int r,
        int ql, int qr
    ) {

        if(qr < l || r < ql) {
            return 0;
        }

        if(ql <= l && r <= qr &&
                active[node] == r - l + 1) {
            return 0;
        }

        if(l == r) {
            return l;
        }

        int mid = (l + r) / 2;

        int result = rightmostInactive(
            node * 2 + 1, mid + 1, r, ql, qr
        );

        if(result != 0) {
            return result;
        }

        return rightmostInactive(
            node * 2, l, mid, ql, qr
        );
    }

    static int findFirstNegative(
        int node, int l, int r,
        int ql, int qr
    ) {

        if(qr < l || r < ql || minSlack[node] >= 0) {
            return 0;
        }

        if(l == r) {
            return l;
        }

        push(node);

        int mid = (l + r) / 2;

        int result = findFirstNegative(
            node * 2, l, mid, ql, qr
        );

        if(result != 0) {
            return result;
        }

        return findFirstNegative(
            node * 2 + 1, mid + 1, r, ql, qr
        );
    }

    static void deactivate(
        int node, int l, int r, int index
    ) {

        if(l == r) {
            active[node] = 0;
            minSlack[node] = INF;
            lazy[node] = 0;
            return;
        }

        push(node);

        int mid = (l + r) / 2;

        if(index <= mid) {
            deactivate(node * 2, l, mid, index);
        } else {
            deactivate(node * 2 + 1, mid + 1, r, index);
        }

        pull(node);
    }

    static int[] pathUpdate(int v, long w) {

        int[] left = new int[32];
        int[] right = new int[32];

        int segments = 0;

        while(v != 0) {

            int h = head[v];

            int l = pos[h];
            int r = pos[v];

            int blocked = rightmostInactive(
                1, 1, n, l, r
            );

            if(blocked != 0) {

                if(blocked < r) {

                    rangeAdd(
                        1, 1, n,
                        blocked + 1, r, -w
                    );

                    left[segments] = blocked + 1;
                    right[segments] = r;
                    segments++;
                }

                break;
            }

            rangeAdd(1, 1, n, l, r, -w);

            left[segments] = l;
            right[segments] = r;
            segments++;

            v = parent[h];
        }

        int count = 0;
        int closest = 0;

        for(int i = 0; i < segments; i++) {

            boolean firstTrippedInSegment = true;

            while(true) {

                int index = findFirstNegative(
                    1, 1, n, left[i], right[i]
                );

                if(index == 0) {
                    break;
                }

                int station = nodeAtPos[index];

                count++;

                if(firstTrippedInSegment) {
                    closest = station;
                    firstTrippedInSegment = false;
                }

                deactivate(1, 1, n, index);
            }
        }

        return new int[]{count, closest};
    }

    public static void main(String[] args) throws Exception {

        FastScanner fs = new FastScanner(System.in);

        n = fs.nextInt();
        int q = fs.nextInt();

        parent = new int[n + 1];
        capacity = new long[n + 1];

        first = new int[n + 1];
        next = new int[n + 1];

        for(int i = 1; i <= n; i++) {

            capacity[i] = fs.nextLong();
            parent[i] = fs.nextInt();

            if(parent[i] != 0) {
                next[i] = first[parent[i]];
                first[parent[i]] = i;
            }
        }

        // Calculate subtree sizes and heavy children.
        int[] subtree = new int[n + 1];
        heavy = new int[n + 1];

        Arrays.fill(subtree, 1);

        for(int i = n; i >= 2; i--) {

            int p = parent[i];

            subtree[p] += subtree[i];

            if(heavy[p] == 0 ||
                    subtree[i] > subtree[heavy[p]]) {
                heavy[p] = i;
            }
        }

        // Heavy-Light Decomposition.
        head = new int[n + 1];
        pos = new int[n + 1];
        nodeAtPos = new int[n + 1];

        int[] chainNode = new int[n];
        int[] chainHead = new int[n];

        int top = 0;
        int timer = 0;

        chainNode[top] = 1;
        chainHead[top] = 1;
        top++;

        while(top > 0) {

            top--;

            int start = chainNode[top];
            int h = chainHead[top];

            for(int u = start; u != 0; u = heavy[u]) {

                head[u] = h;
                pos[u] = ++timer;
                nodeAtPos[timer] = u;

                for(int c = first[u]; c != 0; c = next[c]) {

                    if(c != heavy[u]) {
                        chainNode[top] = c;
                        chainHead[top] = c;
                        top++;
                    }
                }
            }
        }

        // Initial remaining capacity.
        long[] base = new long[n + 1];

        for(int i = 1; i <= n; i++) {
            base[pos[i]] = capacity[i];
        }

        // Initialize segment tree.
        minSlack = new long[4 * n + 5];
        lazy = new long[4 * n + 5];
        active = new int[4 * n + 5];

        build(1, 1, n, base);

        StringBuilder output = new StringBuilder();

        // Process surges in input order.
        for(int i = 0; i < q; i++) {

            int v = fs.nextInt();
            long w = fs.nextLong();

            int[] result = pathUpdate(v, w);

            output.append(result[0])
                  .append(' ')
                  .append(result[1])
                  .append('\n');
        }

        System.out.print(output);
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

                if(len <= 0) {
                    return -1;
                }
            }

            return buffer[ptr++];
        }

        int nextInt() throws IOException {
            return (int)nextLong();
        }

        long nextLong() throws IOException {

            int c;

            do {
                c = read();
            } while(c <= ' ');

            long num = 0;

            while(c > ' ') {
                num = num * 10 + c - '0';
                c = read();
            }

            return num;
        }
    }
}
