/*
 * Problem: Glasshouse Longest Settled Stretch
 *
 * Approach:
 * 1. Use Sliding Window to maintain a continuous range of days.
 * 2. Use a Monotonic Increasing Deque to track minimum moisture.
 * 3. Use a Monotonic Decreasing Deque to track maximum moisture.
 * 4. Use HashMap to track variety frequencies and distinct varieties.
 * 5. Shrink the window whenever either condition is violated.
 *
 * Conditions:
 * - Maximum moisture - Minimum moisture <= K
 * - Distinct varieties <= M
 *
 * Tie-breaking:
 * If multiple valid stretches have the same maximum length,
 * choose the earliest starting day.
 *
 * Time Complexity: O(N)
 * Space Complexity: O(N)
 */

import java.io.*;
import java.util.*;

public class GlasshouseLongestSettledStretch {

    public static void main(String[] args) throws IOException {

        BufferedReader br=new BufferedReader(
            new InputStreamReader(System.in)
        );

        StringTokenizer st=new StringTokenizer(br.readLine());

        int n=Integer.parseInt(st.nextToken());
        long k=Long.parseLong(st.nextToken());
        int m=Integer.parseInt(st.nextToken());

        long[] moisture=new long[n];
        int[] variety=new int[n];

        for(int i=0;i<n;i++) {
            st=new StringTokenizer(br.readLine());

            moisture[i]=Long.parseLong(st.nextToken());
            variety[i]=Integer.parseInt(st.nextToken());
        }

        Deque<Integer> minDeque=new ArrayDeque<>();
        Deque<Integer> maxDeque=new ArrayDeque<>();

        HashMap<Integer,Integer> frequency=new HashMap<>();

        int left=0;

        int bestLength=0;
        int bestStart=0;
        int bestEnd=0;

        for(int right=0;right<n;right++) {

            // Maintain increasing order for minimum moisture.
            while(!minDeque.isEmpty() &&
                  moisture[minDeque.peekLast()]>=moisture[right]) {
                minDeque.pollLast();
            }

            minDeque.offerLast(right);

            // Maintain decreasing order for maximum moisture.
            while(!maxDeque.isEmpty() &&
                  moisture[maxDeque.peekLast()]<=moisture[right]) {
                maxDeque.pollLast();
            }

            maxDeque.offerLast(right);

            // Update variety frequency.
            frequency.put(
                variety[right],
                frequency.getOrDefault(variety[right],0)+1
            );

            // Restore both window conditions.
            while(
                moisture[maxDeque.peekFirst()]-
                moisture[minDeque.peekFirst()]>k ||
                frequency.size()>m
            ) {

                int count=frequency.get(variety[left]);

                if(count==1) {
                    frequency.remove(variety[left]);
                } else {
                    frequency.put(variety[left],count-1);
                }

                // Remove indices outside the current window.
                if(minDeque.peekFirst()==left) {
                    minDeque.pollFirst();
                }

                if(maxDeque.peekFirst()==left) {
                    maxDeque.pollFirst();
                }

                left++;
            }

            int currentLength=right-left+1;

            // Update only for a strictly longer stretch.
            // This preserves the earliest starting day on ties.
            if(currentLength>bestLength) {
                bestLength=currentLength;
                bestStart=left+1;
                bestEnd=right+1;
            }
        }

        System.out.println(
            "Longest stretch: "+bestLength+
            " days, from day "+bestStart+
            " to day "+bestEnd
        );
    }
}
