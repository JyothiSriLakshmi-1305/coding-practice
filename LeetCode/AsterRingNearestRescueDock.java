import java.io.*;
import java.util.*;

public class AsterRingNearestRescueDock {
    static int n, q;
    static int[] head, to, next, weight;
    static int edgeCount;

    static boolean[] removed, active;
    static int[][] centroidPath, distancePath;
    static int[] pathLen, parent, subtreeSize;
    static int[] nodes, stack, stackParent, stackDistance;

    static ArrayList<PriorityQueue<Long>> heaps;
    static int activeCount;

    static class FastScanner {
        private final InputStream in = System.in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr, len;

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

    static void addEdge(int u, int v, int w) {
        to[edgeCount] = v;
        weight[edgeCount] = w;
        next[edgeCount] = head[u];
        head[u] = edgeCount++;
    }

    static void decompose(int start) {
        int top = 0;
        int count = 0;

        stack[top++] = start;
        parent[start] = 0;

        while (top > 0) {
            int u = stack[--top];
            nodes[count++] = u;

            for (int e = head[u]; e != -1; e = next[e]) {
                int v = to[e];

                if (!removed[v] && v != parent[u]) {
                    parent[v] = u;
                    stack[top++] = v;
                }
            }
        }

        for (int i = count - 1; i >= 0; i--) {
            int u = nodes[i];
            subtreeSize[u] = 1;

            for (int e = head[u]; e != -1; e = next[e]) {
                int v = to[e];

                if (!removed[v] && parent[v] == u) {
                    subtreeSize[u] += subtreeSize[v];
                }
            }
        }

        int centroid = -1;

        for (int i = 0; i < count; i++) {
            int u = nodes[i];
            int largest = count - subtreeSize[u];

            for (int e = head[u]; e != -1; e = next[e]) {
                int v = to[e];

                if (!removed[v] && parent[v] == u) {
                    largest = Math.max(largest, subtreeSize[v]);
                }
            }

            if (largest <= count / 2) {
                centroid = u;
                break;
            }
        }

        top = 0;
        stack[top] = centroid;
        stackParent[top] = 0;
        stackDistance[top] = 0;
        top++;

        while (top > 0) {
            top--;

            int u = stack[top];
            int p = stackParent[top];
            int dist = stackDistance[top];

            int index = pathLen[u]++;
            centroidPath[u][index] = centroid;
            distancePath[u][index] = dist;

            for (int e = head[u]; e != -1; e = next[e]) {
                int v = to[e];

                if (!removed[v] && v != p) {
                    stack[top] = v;
                    stackParent[top] = u;
                    stackDistance[top] = dist + weight[e];
                    top++;
                }
            }
        }

        removed[centroid] = true;

        for (int e = head[centroid]; e != -1; e = next[e]) {
            int v = to[e];

            if (!removed[v]) {
                decompose(v);
            }
        }
    }

    static void insertDock(int v) {
        long base = n + 1L;

        for (int i = 0; i < pathLen[v]; i++) {
            int c = centroidPath[v][i];

            PriorityQueue<Long> pq = heaps.get(c);

            if (pq == null) {
                pq = new PriorityQueue<>();
                heaps.set(c, pq);
            }

            long key = (long) distancePath[v][i] * base + v;
            pq.offer(key);
        }
    }

    static void toggle(int v) {
        active[v] = !active[v];

        if (active[v]) {
            activeCount++;
            insertDock(v);
        } else {
            activeCount--;
        }
    }

    static void query(int v, StringBuilder result) {
        long bestDistance = Long.MAX_VALUE;
        int bestDock = Integer.MAX_VALUE;
        long base = n + 1L;

        for (int i = 0; i < pathLen[v]; i++) {
            int c = centroidPath[v][i];
            PriorityQueue<Long> pq = heaps.get(c);

            if (pq == null) {
                continue;
            }

            while (!pq.isEmpty()) {
                int dock = (int) (pq.peek() % base);

                if (!active[dock]) {
                    pq.poll();
                } else {
                    break;
                }
            }

            if (pq.isEmpty()) {
                continue;
            }

            long key = pq.peek();
            long dockDistance = key / base;
            int dock = (int) (key % base);

            long totalDistance = distancePath[v][i] + dockDistance;

            if (totalDistance < bestDistance ||
                (totalDistance == bestDistance && dock < bestDock)) {
                bestDistance = totalDistance;
                bestDock = dock;
            }
        }

        if (bestDock == Integer.MAX_VALUE) {
            result.append("NONE\n");
        } else {
            result.append(bestDock).append(' ')
                  .append(bestDistance).append('\n');
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner();

        n = fs.nextInt();
        q = fs.nextInt();

        String initial = fs.next();

        head = new int[n + 1];
        Arrays.fill(head, -1);

        to = new int[2 * (n - 1)];
        next = new int[2 * (n - 1)];
        weight = new int[2 * (n - 1)];

        for (int i = 0; i < n - 1; i++) {
            int u = fs.nextInt();
            int v = fs.nextInt();
            int w = fs.nextInt();

            addEdge(u, v, w);
            addEdge(v, u, w);
        }

        removed = new boolean[n + 1];
        active = new boolean[n + 1];

        centroidPath = new int[n + 1][21];
        distancePath = new int[n + 1][21];
        pathLen = new int[n + 1];

        parent = new int[n + 1];
        subtreeSize = new int[n + 1];

        nodes = new int[n + 1];
        stack = new int[n + 1];
        stackParent = new int[n + 1];
        stackDistance = new int[n + 1];

        heaps = new ArrayList<>(
            Collections.nCopies(n + 1, null)
        );

        decompose(1);

        for (int i = 1; i <= n; i++) {
            if (initial.charAt(i - 1) == '1') {
                active[i] = true;
                activeCount++;
                insertDock(i);
            }
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < q; i++) {
            String operation = fs.next();
            int v = fs.nextInt();

            if (operation.equals("T")) {
                toggle(v);
            } else {
                query(v, result);
            }
        }

        result.append("ACTIVE ").append(activeCount);
        System.out.print(result);
    }
}
