/*
 * Problem: Recent Species Memory
 *
 * Approach:
 * HashMap + Sliding Window + Queue
 *
 * Logic:
 * 1. Maintain previous entries inside the W-minute memory window.
 * 2. Use a HashMap to track the frequency of each species.
 * 3. Remove entries whose time is less than currentTime - W.
 * 4. The current species frequency gives the tally.
 * 5. Insert the current entry only after calculating its tally.
 * 6. Track the maximum tally and its earliest position.
 *
 * Important:
 * Entries exactly at currentTime - W remain in memory.
 *
 * Time Complexity: O(N) expected
 * Space Complexity: O(N)
 */

import java.io.*;
import java.util.*;

public class RecentSpeciesMemory {

    static class Entry {
        long time;
        long species;

        Entry(long time,long species) {
            this.time = time;
            this.species = species;
        }
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(
            new InputStreamReader(System.in)
        );

        StringTokenizer st = new StringTokenizer(br.readLine());

        int n = Integer.parseInt(st.nextToken());
        long w = Long.parseLong(st.nextToken());

        HashMap<Long,Integer> freq = new HashMap<>();

        Queue<Entry> queue = new ArrayDeque<>();

        int[] tally = new int[n];

        int maxTally = -1;
        int bestPosition = 1;

        for(int i=0;i<n;i++) {

            st = new StringTokenizer(br.readLine());

            long time = Long.parseLong(st.nextToken());
            long species = Long.parseLong(st.nextToken());

            long startTime = time-w;

            // Remove entries outside the recent memory window.
            while(!queue.isEmpty() &&
                  queue.peek().time < startTime) {

                Entry old = queue.poll();

                int count = freq.get(old.species);

                if(count==1) {
                    freq.remove(old.species);
                } else {
                    freq.put(old.species,count-1);
                }
            }

            // Count previous entries of the same species.
            int currentTally = freq.getOrDefault(species,0);

            tally[i] = currentTally;

            // Update maximum and earliest position.
            if(currentTally>maxTally) {
                maxTally = currentTally;
                bestPosition = i+1;
            }

            // Insert current entry after calculating its tally.
            queue.offer(new Entry(time,species));

            freq.put(species,currentTally+1);
        }

        StringBuilder output = new StringBuilder();

        for(int i=0;i<n;i++) {
            if(i>0) {
                output.append(" ");
            }

            output.append(tally[i]);
        }

        output.append("\n");
        output.append(maxTally)
              .append(" ")
              .append(bestPosition);

        System.out.println(output);
    }
}
