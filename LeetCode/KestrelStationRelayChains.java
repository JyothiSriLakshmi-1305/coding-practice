/*
 * Problem: Kestrel Station Transmitter Relay Chains
 *
 * Approach:
 * 1. Convert each module's transmission range into an index interval
 *    using binary search.
 * 2. Use BFS to calculate the minimum number of relay hops.
 * 3. Use DSU (Disjoint Set Union) to efficiently discover unvisited
 *    modules inside each reachable interval.
 * 4. Use a Fenwick Tree with range updates and point queries to
 *    calculate the number of shortest relay chains.
 *
 * Time Complexity: O(N log N)
 * Space Complexity: O(N)
 */

import java.io.*;
import java.util.*;

public class KestrelStationRelayChains {

    static final long MOD=1_000_000_007L;

    static int n;
    static int[] parent;
    static int[] left;
    static int[] right;
    static int[] distance;
    static long[] ways;

    static long[] x;
    static long[] radius;

    static int find(int v) {
        int root=v;

        while(parent[root]!=root) {
            root=parent[root];
        }

        while(parent[v]!=v) {
            int next=parent[v];
            parent[v]=root;
            v=next;
        }

        return root;
    }

    static void remove(int v) {
        parent[v]=find(v+1);
    }

    static int lowerBound(long target) {
        int low=0;
        int high=n;

        while(low<high) {
            int mid=low+(high-low)/2;

            if(x[mid]<target) {
                low=mid+1;
            } else {
                high=mid;
            }
        }

        return low;
    }

    static int upperBound(long target) {
        int low=0;
        int high=n;

        while(low<high) {
            int mid=low+(high-low)/2;

            if(x[mid]<=target) {
                low=mid+1;
            } else {
                high=mid;
            }
        }

        return low;
    }

    static class FenwickTree {
        int size;
        long[] tree;

        FenwickTree(int size) {
            this.size=size;
            tree=new long[size+1];
        }

        void add(int index,long value) {
            while(index<=size) {
                tree[index]+=value;

                if(tree[index]>=MOD) {
                    tree[index]-=MOD;
                }

                index+=index&-index;
            }
        }

        long query(int index) {
            long result=0;

            while(index>0) {
                result+=tree[index];

                if(result>=MOD) {
                    result-=MOD;
                }

                index-=index&-index;
            }

            return result;
        }

        void rangeAdd(int l,int r,long value) {
            add(l+1,value);
            add(r+2,(MOD-value)%MOD);
        }

        void undoRangeAdd(int l,int r,long value) {
            add(l+1,(MOD-value)%MOD);
            add(r+2,value);
        }

        long pointQuery(int index) {
            return query(index+1);
        }
    }

    public static void main(String[] args) throws Exception {
        FastScanner fs=new FastScanner(System.in);

        n=fs.nextInt();
        int source=fs.nextInt()-1;

        x=new long[n];
        radius=new long[n];

        left=new int[n];
        right=new int[n];

        distance=new int[n];
        ways=new long[n];

        Arrays.fill(distance,-1);

        for(int i=0;i<n;i++) {
            x[i]=fs.nextLong();
            radius[i]=fs.nextLong();
        }

        for(int i=0;i<n;i++) {
            left[i]=lowerBound(x[i]-radius[i]);
            right[i]=upperBound(x[i]+radius[i])-1;
        }

        parent=new int[n+1];

        for(int i=0;i<=n;i++) {
            parent[i]=i;
        }

        distance[source]=0;
        ways[source]=1;

        remove(source);

        FenwickTree bit=new FenwickTree(n);

        int[] current=new int[n];
        int[] next=new int[n];

        int currentSize=1;
        current[0]=source;

        int level=0;

        while(currentSize>0) {

            // Add contributions from every node in this BFS level.
            for(int i=0;i<currentSize;i++) {
                int u=current[i];

                bit.rangeAdd(left[u],right[u],ways[u]);
            }

            int nextSize=0;

            // Discover all unvisited nodes reachable from this level.
            for(int i=0;i<currentSize;i++) {
                int u=current[i];

                int v=find(left[u]);

                while(v<=right[u]) {
                    distance[v]=level+1;
                    remove(v);

                    next[nextSize++]=v;

                    v=find(v);
                }
            }

            // Calculate shortest-path counts after all contributions
            // from the current BFS level have been added.
            for(int i=0;i<nextSize;i++) {
                int v=next[i];
                ways[v]=bit.pointQuery(v);
            }

            // Remove this level's contributions before processing
            // the next BFS level.
            for(int i=0;i<currentSize;i++) {
                int u=current[i];

                bit.undoRangeAdd(left[u],right[u],ways[u]);
            }

            int[] temp=current;
            current=next;
            next=temp;

            currentSize=nextSize;
            level++;
        }

        StringBuilder distOutput=new StringBuilder();
        StringBuilder waysOutput=new StringBuilder();

        for(int i=0;i<n;i++) {
            if(i>0) {
                distOutput.append(' ');
                waysOutput.append(' ');
            }

            distOutput.append(distance[i]);
            waysOutput.append(ways[i]);
        }

        System.out.println(distOutput);
        System.out.println(waysOutput);
    }

    static class FastScanner {
        BufferedReader br;
        StringTokenizer st;

        FastScanner(InputStream in) {
            br=new BufferedReader(new InputStreamReader(in));
        }

        String next() throws IOException {
            while(st==null || !st.hasMoreTokens()) {
                st=new StringTokenizer(br.readLine());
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
}
