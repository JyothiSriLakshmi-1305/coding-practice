/*
 * Problem: Storm Network Queries
 *
 * Approach: Offline Sorting + Disjoint Set Union (DSU)
 *
 * 1. Sort all cables by capacity in descending order.
 * 2. Sort all queries by safety rating in descending order.
 * 3. Process queries from highest rating to lowest rating.
 * 4. Before answering a query, activate every cable whose
 *    capacity is greater than or equal to the query rating.
 * 5. Use DSU to merge connected substations.
 *
 * Each component maintains:
 * - size: Number of substations in the component.
 * - bestCharge: Maximum battery charge in the component.
 * - bestNode: Smallest substation number having that charge.
 *
 * Tie-breaking:
 * If multiple substations have the same maximum charge,
 * choose the smallest substation number.
 *
 * Answers are stored using the original query index so
 * that output follows the input order.
 *
 * Complexity:
 * Time: O(m log m + q log q + (n + m) alpha(n))
 * Space: O(n + m + q)
 */

import java.io.*;
import java.util.*;

public class StormNetworkQueries {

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
    }

    static class Edge {
        int u, v, capacity;

        Edge(int u, int v, int capacity) {
            this.u = u;
            this.v = v;
            this.capacity = capacity;
        }
    }

    static class Query {
        int node, rating, index;

        Query(int node, int rating, int index) {
            this.node = node;
            this.rating = rating;
            this.index = index;
        }
    }

    static class DSU {
        int[] parent;
        int[] size;
        int[] bestNode;
        int[] bestCharge;

        DSU(int n, int[] charges) {
            parent = new int[n + 1];
            size = new int[n + 1];
            bestNode = new int[n + 1];
            bestCharge = new int[n + 1];

            for(int i = 1; i <= n; i++) {
                parent[i] = i;
                size[i] = 1;
                bestNode[i] = i;
                bestCharge[i] = charges[i];
            }
        }

        int find(int x) {
            while(parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }

            return x;
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);

            if(rootA == rootB) {
                return;
            }

            if(size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }

            parent[rootB] = rootA;
            size[rootA] += size[rootB];

            if(bestCharge[rootB] > bestCharge[rootA]) {
                bestCharge[rootA] = bestCharge[rootB];
                bestNode[rootA] = bestNode[rootB];

            } else if(bestCharge[rootB] == bestCharge[rootA]) {
                bestNode[rootA] = Math.min(
                    bestNode[rootA],
                    bestNode[rootB]
                );
            }
        }
    }

    public static void main(String[] args) throws IOException {

        FastScanner fs = new FastScanner();

        int n = fs.nextInt();
        int m = fs.nextInt();
        int q = fs.nextInt();

        int[] charges = new int[n + 1];

        for(int i = 1; i <= n; i++) {
            charges[i] = fs.nextInt();
        }

        Edge[] edges = new Edge[m];

        for(int i = 0; i < m; i++) {
            int u = fs.nextInt();
            int v = fs.nextInt();
            int capacity = fs.nextInt();

            edges[i] = new Edge(u, v, capacity);
        }

        Query[] queries = new Query[q];

        for(int i = 0; i < q; i++) {
            int s = fs.nextInt();
            int w = fs.nextInt();

            queries[i] = new Query(s, w, i);
        }

        Arrays.sort(edges, (a, b) ->
            Integer.compare(b.capacity, a.capacity)
        );

        Arrays.sort(queries, (a, b) ->
            Integer.compare(b.rating, a.rating)
        );

        DSU dsu = new DSU(n, charges);

        String[] answers = new String[q];

        int edgeIndex = 0;

        for(Query query : queries) {

            while(edgeIndex < m &&
                    edges[edgeIndex].capacity >= query.rating) {

                dsu.union(
                    edges[edgeIndex].u,
                    edges[edgeIndex].v
                );

                edgeIndex++;
            }

            int root = dsu.find(query.node);

            answers[query.index] =
                dsu.size[root] + "/" + dsu.bestNode[root];
        }

        StringBuilder output = new StringBuilder();

        for(int i = 0; i < q; i++) {
            output.append(answers[i]).append('\n');
        }

        System.out.print(output);
    }
}
