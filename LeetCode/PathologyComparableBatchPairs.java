import java.io.*;
import java.util.*;

public class PathologyComparableBatchPairs {

    static class FenwickTree {
        int n;
        int[] tree;

        FenwickTree(int n) {
            this.n=n;
            tree=new int[n+1];
        }

        void update(int index) {
            while(index<=n) {
                tree[index]++;
                index+=index&-index;
            }
        }

        long query(int index) {
            long sum=0;

            while(index>0) {
                sum+=tree[index];
                index-=index&-index;
            }

            return sum;
        }

        long rangeQuery(int left,int right) {
            return query(right)-query(left-1);
        }
    }

    static int lowerBound(long[] arr,long target) {
        int low=0;
        int high=arr.length;

        while(low<high) {
            int mid=low+(high-low)/2;

            if(arr[mid]<target) {
                low=mid+1;
            } else {
                high=mid;
            }
        }

        return low;
    }

    static int upperBound(long[] arr,long target) {
        int low=0;
        int high=arr.length;

        while(low<high) {
            int mid=low+(high-low)/2;

            if(arr[mid]<=target) {
                low=mid+1;
            } else {
                high=mid;
            }
        }

        return low;
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br=new BufferedReader(
            new InputStreamReader(System.in)
        );

        StringTokenizer st=new StringTokenizer(br.readLine());

        int n=Integer.parseInt(st.nextToken());
        long d=Long.parseLong(st.nextToken());

        long[] scores=new long[n];
        long[] sorted=new long[n];

        for(int i=0;i<n;i++) {
            st=new StringTokenizer(br.readLine());

            int batch=Integer.parseInt(st.nextToken());
            long score=Long.parseLong(st.nextToken());

            scores[batch-1]=score;
            sorted[i]=score;
        }

        Arrays.sort(sorted);

        int size=0;

        for(int i=0;i<n;i++) {
            if(i==0 || sorted[i]!=sorted[i-1]) {
                sorted[size++]=sorted[i];
            }
        }

        long[] unique=new long[size];
        System.arraycopy(sorted,0,unique,0,size);

        FenwickTree bit=new FenwickTree(size);

        long totalPairs=0;
        long maxPartners=-1;
        int busiestBatch=1;

        for(int i=0;i<n;i++) {

            long score=scores[i];

            long lowValue=score-d;
            long highValue=score+d;

            int left=lowerBound(unique,lowValue)+1;
            int right=upperBound(unique,highValue);

            long partners=bit.rangeQuery(left,right);

            totalPairs+=partners;

            if(partners>maxPartners) {
                maxPartners=partners;
                busiestBatch=i+1;
            }

            int position=lowerBound(unique,score)+1;
            bit.update(position);
        }

        System.out.println("Comparable pairs: "+totalPairs);

        System.out.println(
            "Busiest batch: "+busiestBatch+
            ", earlier partners: "+maxPartners
        );
    }
}
