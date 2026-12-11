import java.io.*;
import java.util.*;

public class GrainYardSiloAllocation {

    static class SegmentTree {
        int n;
        long[] tree;

        SegmentTree(long[] arr,int n) {
            this.n=n;
            tree=new long[4*n];
            build(arr,1,0,n-1);
        }

        void build(long[] arr,int node,int start,int end) {
            if(start==end) {
                tree[node]=arr[start];
                return;
            }

            int mid=(start+end)/2;
            build(arr,node*2,start,mid);
            build(arr,node*2+1,mid+1,end);
            tree[node]=Math.max(tree[node*2],tree[node*2+1]);
        }

        int findFirst(int node,int start,int end,long weight) {
            if(tree[node]<weight) return -1;
            if(start==end) return start;

            int mid=(start+end)/2;

            if(tree[node*2]>=weight) {
                return findFirst(node*2,start,mid,weight);
            }

            return findFirst(node*2+1,mid+1,end,weight);
        }

        void update(int node,int start,int end,int index,long value) {
            if(start==end) {
                tree[node]=value;
                return;
            }

            int mid=(start+end)/2;

            if(index<=mid) {
                update(node*2,start,mid,index,value);
            } else {
                update(node*2+1,mid+1,end,index,value);
            }

            tree[node]=Math.max(tree[node*2],tree[node*2+1]);
        }

        int findFirst(long weight) {
            if(tree[1]<weight) return -1;
            return findFirst(1,0,n-1,weight);
        }

        void update(int index,long value) {
            update(1,0,n-1,index,value);
        }
    }

    static class Booking {
        int silo;
        long weight;

        Booking(int silo,long weight) {
            this.silo=silo;
            this.weight=weight;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br=new BufferedReader(new InputStreamReader(System.in));

        int n=Integer.parseInt(br.readLine().trim());
        long[] capacity=new long[n];

        StringTokenizer st=new StringTokenizer(br.readLine());
        long remaining=0;

        for(int i=0;i<n;i++) {
            capacity[i]=Long.parseLong(st.nextToken());
            remaining+=capacity[i];
        }

        SegmentTree segmentTree=new SegmentTree(capacity,n);
        int q=Integer.parseInt(br.readLine().trim());

        HashMap<Integer,Booking> bookings=new HashMap<>();
        StringBuilder result=new StringBuilder();

        for(int i=0;i<q;i++) {
            st=new StringTokenizer(br.readLine());
            String operation=st.nextToken();

            if(operation.equals("IN")) {
                int id=Integer.parseInt(st.nextToken());
                long weight=Long.parseLong(st.nextToken());

                int index=segmentTree.findFirst(weight);

                if(index==-1) {
                    result.append("0\n");
                } else {
                    capacity[index]-=weight;
                    segmentTree.update(index,capacity[index]);
                    bookings.put(id,new Booking(index,weight));
                    remaining-=weight;
                    result.append(index+1).append('\n');
                }
            } else if(operation.equals("OUT")) {
                int id=Integer.parseInt(st.nextToken());
                Booking booking=bookings.remove(id);

                if(booking==null) {
                    result.append("0\n");
                } else {
                    int index=booking.silo;
                    capacity[index]+=booking.weight;
                    segmentTree.update(index,capacity[index]);
                    remaining+=booking.weight;
                    result.append(index+1).append('\n');
                }
            }
        }

        result.append("Remaining room: ").append(remaining);
        System.out.print(result);
    }
}
