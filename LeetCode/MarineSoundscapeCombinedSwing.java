import java.io.*;
import java.util.*;

public class MarineSoundscapeCombinedSwing {

    static class FastScanner {
        private final InputStream in;
        private final byte[] buffer=new byte[1<<16];
        private int ptr=0,len=0;

        FastScanner(InputStream in) {
            this.in=in;
        }

        private int read() throws IOException {
            if(ptr>=len) {
                len=in.read(buffer);
                ptr=0;
                if(len<=0) return -1;
            }
            return buffer[ptr++];
        }

        int nextInt() throws IOException {
            int c;
            while((c=read())<=32) {
                if(c==-1) return -1;
            }

            int sign=1;

            if(c=='-') {
                sign=-1;
                c=read();
            }

            int res=0;

            while(c>32) {
                res=res*10+(c-'0');
                c=read();
            }

            return res*sign;
        }
    }

    static class HistSegTree {
        int n;
        long[] sumA,sumH;
        long[] addA,addH,tickCnt;

        HistSegTree(int n) {
            this.n=n;
            sumA=new long[4*n+4];
            sumH=new long[4*n+4];
            addA=new long[4*n+4];
            addH=new long[4*n+4];
            tickCnt=new long[4*n+4];
        }

        private void apply(int node,int len,long dA,long dH,long ticks) {
            sumH[node]+=sumA[node]*ticks+dH*len;
            sumA[node]+=dA*len;

            addH[node]+=addA[node]*ticks+dH;
            addA[node]+=dA;
            tickCnt[node]+=ticks;
        }

        private void push(int node,int l,int r) {
            if(addA[node]==0&&addH[node]==0&&tickCnt[node]==0) return;

            int mid=(l+r)>>>1;

            apply(node<<1,mid-l+1,addA[node],addH[node],tickCnt[node]);
            apply(node<<1|1,r-mid,addA[node],addH[node],tickCnt[node]);

            addA[node]=0;
            addH[node]=0;
            tickCnt[node]=0;
        }

        void rangeAdd(int ql,int qr,long val) {
            if(ql>qr) return;
            update(1,1,n,ql,qr,val);
        }

        private void update(int node,int l,int r,int ql,int qr,long val) {
            if(ql<=l&&r<=qr) {
                apply(node,r-l+1,val,0,0);
                return;
            }

            push(node,l,r);

            int mid=(l+r)>>>1;

            if(ql<=mid) update(node<<1,l,mid,ql,qr,val);
            if(qr>mid) update(node<<1|1,mid+1,r,ql,qr,val);

            sumA[node]=sumA[node<<1]+sumA[node<<1|1];
            sumH[node]=sumH[node<<1]+sumH[node<<1|1];
        }

        void tick() {
            apply(1,n,0,0,1);
        }

        long queryHist(int ql,int qr) {
            return query(1,1,n,ql,qr);
        }

        private long query(int node,int l,int r,int ql,int qr) {
            if(ql<=l&&r<=qr) return sumH[node];

            push(node,l,r);

            int mid=(l+r)>>>1;
            long res=0;

            if(ql<=mid) res+=query(node<<1,l,mid,ql,qr);
            if(qr>mid) res+=query(node<<1|1,mid+1,r,ql,qr);

            return res;
        }
    }

    static long[] solveMaxSubarrays(int n,long[] arr,int q,
                                    int[] qa,int[] qb,int[][] queriesByR) {

        HistSegTree st=new HistSegTree(n);
        int[] stack=new int[n+1];
        int top=0;

        long[] res=new long[q];

        for(int r=1;r<=n;r++) {
            long val=arr[r];

            while(top>0&&arr[stack[top]]<=val) {
                int idx=stack[top--];
                int prevIdx=(top>0)?stack[top]:0;
                st.rangeAdd(prevIdx+1,idx,val-arr[idx]);
            }

            st.rangeAdd(r,r,val);
            stack[++top]=r;

            st.tick();

            for(int qIdx:queriesByR[r]) {
                res[qIdx]=st.queryHist(qa[qIdx],qb[qIdx]);
            }
        }

        return res;
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs=new FastScanner(System.in);

        int H=fs.nextInt();

        if(H==-1) return;

        long[] log=new long[200005];
        int n=0;

        for(int i=0;i<H;i++) {
            int k=fs.nextInt();

            for(int j=0;j<k;j++) {
                log[++n]=fs.nextInt();
            }
        }

        int Q=fs.nextInt();

        int[] qa=new int[Q];
        int[] qb=new int[Q];
        int[] countR=new int[n+1];

        for(int i=0;i<Q;i++) {
            qa[i]=fs.nextInt();
            qb[i]=fs.nextInt();
            countR[qb[i]]++;
        }

        int[][] queriesByR=new int[n+1][];

        for(int r=1;r<=n;r++) {
            queriesByR[r]=new int[countR[r]];
            countR[r]=0;
        }

        for(int i=0;i<Q;i++) {
            int r=qb[i];
            queriesByR[r][countR[r]++]=i;
        }

        long[] maxSums=solveMaxSubarrays(n,log,Q,qa,qb,queriesByR);

        long[] negLog=new long[n+1];

        for(int i=1;i<=n;i++) {
            negLog[i]=-log[i];
        }

        long[] negMinSums=solveMaxSubarrays(n,negLog,Q,qa,qb,queriesByR);

        StringBuilder sb=new StringBuilder();

        long bestTotal=-1;
        int bestIndex=1;

        for(int i=0;i<Q;i++) {
            long total=maxSums[i]+negMinSums[i];

            sb.append("Span ")
              .append(qa[i])
              .append(" to ")
              .append(qb[i])
              .append(": ")
              .append(total)
              .append('\n');

            if(total>bestTotal) {
                bestTotal=total;
                bestIndex=i+1;
            }
        }

        sb.append("Heaviest inspection: #")
          .append(bestIndex)
          .append(" with total ")
          .append(bestTotal);

        System.out.print(sb);
    }
}
