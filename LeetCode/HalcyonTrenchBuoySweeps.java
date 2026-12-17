import java.io.*;
import java.util.*;

public class HalcyonTrenchBuoySweeps {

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

        long nextLong() throws IOException {
            int c;
            do {
                c = read();
            } while (c <= 32 && c != -1);

            long value = 0;

            while (c > 32) {
                value = value * 10 + c - '0';
                c = read();
            }

            return value;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    static class Query {
        long limit;
        int left, right, index;

        Query(long limit, int left, int right, int index) {
            this.limit = limit;
            this.left = left;
            this.right = right;
            this.index = index;
        }
    }

    static class Fenwick {
        int n;
        int[] count;
        long[] sum;

        Fenwick(int n) {
            this.n = n;
            count = new int[n + 1];
            sum = new long[n + 1];
        }

        void update(int index, long value) {
            while (index <= n) {
                count[index]++;
                sum[index] += value;
                index += index & -index;
            }
        }

        int prefixCount(int index) {
            int result = 0;

            while (index > 0) {
                result += count[index];
                index -= index & -index;
            }

            return result;
        }

        long prefixSum(int index) {
            long result = 0;

            while (index > 0) {
                result += sum[index];
                index -= index & -index;
            }

            return result;
        }

        int rangeCount(int left, int right) {
            return prefixCount(right) - prefixCount(left - 1);
        }

        long rangeSum(int left, int right) {
            return prefixSum(right) - prefixSum(left - 1);
        }
    }

    static class SegmentTree {
        int size;
        int[] tree;
        long[] backlog;

        SegmentTree(int n, long[] backlog) {
            size = 1;

            while (size < n) {
                size <<= 1;
            }

            tree = new int[size << 1];
            Arrays.fill(tree, -1);
            this.backlog = backlog;
        }

        int better(int a, int b) {
            if (a == -1) return b;
            if (b == -1) return a;

            if (backlog[a] > backlog[b]) return a;
            if (backlog[b] > backlog[a]) return b;

            return Math.min(a, b);
        }

        void update(int position, int node) {
            int p = position + size;
            tree[p] = node;

            while (p > 1) {
                p >>= 1;
                tree[p] = better(tree[p << 1], tree[p << 1 | 1]);
            }
        }

        int query(int left, int right) {
            left += size;
            right += size;

            int answer = -1;

            while (left <= right) {
                if ((left & 1) == 1) {
                    answer = better(answer, tree[left]);
                    left++;
                }

                if ((right & 1) == 0) {
                    answer = better(answer, tree[right]);
                    right--;
                }

                left >>= 1;
                right >>= 1;
            }

            return answer;
        }
    }

    public static void main(String[] args) throws Exception {
        FastScanner fs = new FastScanner();

        int n = fs.nextInt();

        long[] backlog = new long[n + 1];
        backlog[1] = fs.nextLong();

        int[] head = new int[n + 1];
        int[] to = new int[n];
        int[] next = new int[n];

        Arrays.fill(head, -1);

        int edgeCount = 0;

        for (int i = 2; i <= n; i++) {
            int parent = fs.nextInt();
            backlog[i] = fs.nextLong();

            to[edgeCount] = i;
            next[edgeCount] = head[parent];
            head[parent] = edgeCount++;
        }

        int[] depth = new int[n + 1];
        int[] tin = new int[n + 1];
        int[] tout = new int[n + 1];

        int[] iterator = head.clone();
        int[] stack = new int[n];

        int top = 0;
        int timer = 0;
        int maxDepth = 0;

        stack[0] = 1;
        tin[1] = timer++;

        while (top >= 0) {
            int u = stack[top];
            int e = iterator[u];

            if (e == -1) {
                tout[u] = timer - 1;
                top--;
            } else {
                iterator[u] = next[e];

                int v = to[e];

                depth[v] = depth[u] + 1;
                maxDepth = Math.max(maxDepth, depth[v]);

                tin[v] = timer++;
                stack[++top] = v;
            }
        }

        int[] depthCount = new int[maxDepth + 1];

        for (int i = 1; i <= n; i++) {
            depthCount[depth[i]]++;
        }

        int[] start = new int[maxDepth + 2];

        for (int d = 0; d <= maxDepth; d++) {
            start[d + 1] = start[d] + depthCount[d];
        }

        int[] cursor = start.clone();
        int[] nodesByDepth = new int[n];

        for (int i = 1; i <= n; i++) {
            nodesByDepth[cursor[depth[i]]++] = i;
        }

        int q = fs.nextInt();

        Query[] queries = new Query[q];

        for (int i = 0; i < q; i++) {
            int v = fs.nextInt();
            long r = fs.nextLong();

            queries[i] = new Query(
                (long) depth[v] + r,
                tin[v] + 1,
                tout[v] + 1,
                i
            );
        }

        Arrays.sort(queries, (a, b) ->
            Long.compare(a.limit, b.limit)
        );

        Fenwick fenwick = new Fenwick(n);
        SegmentTree segmentTree = new SegmentTree(n, backlog);

        String[] answers = new String[q];

        int currentDepth = 0;

        for (Query query : queries) {

            while (currentDepth <= maxDepth &&
                   currentDepth <= query.limit) {

                for (int i = start[currentDepth];
                     i < start[currentDepth + 1]; i++) {

                    int node = nodesByDepth[i];

                    fenwick.update(tin[node] + 1, backlog[node]);
                    segmentTree.update(tin[node], node);
                }

                currentDepth++;
            }

            int count = fenwick.rangeCount(
                query.left,
                query.right
            );

            long total = fenwick.rangeSum(
                query.left,
                query.right
            );

            int heaviest = segmentTree.query(
                query.left - 1,
                query.right - 1
            );

            answers[query.index] =
                "buoys=" + count +
                " total=" + total +
                " heaviest=" + heaviest;
        }

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < q; i++) {
            output.append(answers[i]).append('\n');
        }

        System.out.print(output);
    }
}
