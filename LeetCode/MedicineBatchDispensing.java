/*
 * Problem: Medicine Batch Dispensing
 *
 * Approach:
 * HashMap + PriorityQueue (Min-Heap)
 *
 * Logic:
 * 1. Maintain a separate priority queue for each medicine.
 * 2. Sort batches by expiry day in ascending order.
 * 3. Remove batches whose expiry day is earlier than the
 *    current request day.
 * 4. Dispense units from the earliest-expiring batch first.
 * 5. Keep partially used batches for future requests.
 * 6. Report served and missing units for every request.
 *
 * Important:
 * A batch is valid on its expiry day.
 *
 * Time Complexity: O(N log N)
 * Space Complexity: O(N)
 */

import java.io.*;
import java.util.*;

public class MedicineBatchDispensing {

    static class Batch {
        long units;
        long expiry;

        Batch(long units,long expiry) {
            this.units = units;
            this.expiry = expiry;
        }
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(
            new InputStreamReader(System.in)
        );

        int n = Integer.parseInt(br.readLine().trim());

        HashMap<Long,PriorityQueue<Batch>> medicines = new HashMap<>();

        StringBuilder output = new StringBuilder();

        for(int i=0;i<n;i++) {

            StringTokenizer st = new StringTokenizer(br.readLine());

            String type = st.nextToken();
            long day = Long.parseLong(st.nextToken());
            long medicine = Long.parseLong(st.nextToken());
            long units = Long.parseLong(st.nextToken());

            PriorityQueue<Batch> pq = medicines.computeIfAbsent(
                medicine,
                key -> new PriorityQueue<>(
                    Comparator.comparingLong(batch -> batch.expiry)
                )
            );

            if(type.equals("S")) {

                long expiry = Long.parseLong(st.nextToken());

                pq.offer(new Batch(units,expiry));

            } else {

                long served = 0;
                long missing = units;

                // Remove batches that expired before the request day.
                while(!pq.isEmpty() && pq.peek().expiry < day) {
                    pq.poll();
                }

                // Dispense from earliest-expiring batches first.
                while(missing > 0 && !pq.isEmpty()) {

                    Batch batch = pq.peek();

                    long taken = Math.min(missing,batch.units);

                    served += taken;
                    missing -= taken;
                    batch.units -= taken;

                    if(batch.units == 0) {
                        pq.poll();
                    }
                }

                output.append(served)
                      .append(" ")
                      .append(missing)
                      .append("\n");
            }
        }

        System.out.print(output);
    }
}
