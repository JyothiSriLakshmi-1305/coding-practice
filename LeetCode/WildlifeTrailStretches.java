/*
 * Problem: Wildlife Trail Stretches
 *
 * Approach:
 * Sliding Window + HashMap + Monotonic Deques
 *
 * Rules:
 * 1. At most K distinct species.
 * 2. Maximum elevation - Minimum elevation <= D.
 *
 * We maintain:
 * - HashMap for species frequencies.
 * - Increasing deque for minimum elevation.
 * - Decreasing deque for maximum elevation.
 *
 * For each right endpoint, after restoring window validity,
 * (right - left + 1) gives the number of valid stretches
 * ending at that position.
 *
 * Time Complexity: O(N) expected
 * Space Complexity: O(N)
 */

import java.io.*;
import java.util.*;

public class WildlifeTrailStretches {

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(
            new InputStreamReader(System.in)
        );

        StringTokenizer st = new StringTokenizer(br.readLine());

        int n = Integer.parseInt(st.nextToken());
        int k = Integer.parseInt(st.nextToken());
        long d = Long.parseLong(st.nextToken());

        int[] species = new int[n];
        long[] elevation = new long[n];

        for(int i=0;i<n;i++) {
            st = new StringTokenizer(br.readLine());

            species[i] = Integer.parseInt(st.nextToken());
            elevation[i] = Long.parseLong(st.nextToken());
        }

        HashMap<Integer,Integer> freq = new HashMap<>();

        Deque<Integer> minDeque = new ArrayDeque<>();
        Deque<Integer> maxDeque = new ArrayDeque<>();

        int left = 0;
        int bestLength = 0;
        int bestStart = 0;
        int bestEnd = 0;

        long total = 0;

        for(int right=0;right<n;right++) {

            int currentSpecies = species[right];

            freq.put(currentSpecies,
                freq.getOrDefault(currentSpecies,0)+1);

            while(!minDeque.isEmpty() &&
                  elevation[minDeque.peekLast()] >= elevation[right]) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            while(!maxDeque.isEmpty() &&
                  elevation[maxDeque.peekLast()] <= elevation[right]) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            while(freq.size()>k ||
                  elevation[maxDeque.peekFirst()] -
                  elevation[minDeque.peekFirst()] > d) {

                int oldSpecies = species[left];

                freq.put(oldSpecies,freq.get(oldSpecies)-1);

                if(freq.get(oldSpecies)==0) {
                    freq.remove(oldSpecies);
                }

                if(minDeque.peekFirst()==left) {
                    minDeque.pollFirst();
                }

                if(maxDeque.peekFirst()==left) {
                    maxDeque.pollFirst();
                }

                left++;
            }

            int length = right-left+1;

            total += length;

            if(length>bestLength) {
                bestLength = length;
                bestStart = left+1;
                bestEnd = right+1;
            }
        }

        System.out.println("LONGEST " + bestLength +
                           " FROM " + bestStart +
                           " TO " + bestEnd);

        System.out.println("TOTAL " + total);
    }
}
