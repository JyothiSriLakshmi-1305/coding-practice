/*
 * Problem: Oxygen Cylinder Management
 *
 * Approach:
 * 1. Use a PriorityQueue to select the cylinder with:
 *    - Earliest expiry day.
 *    - Smallest serial number when expiry days are equal.
 *
 * 2. Use a HashMap to maintain the current state of each
 *    cylinder.
 *
 * 3. Use version numbers for lazy deletion:
 *    - Every refill increments the cylinder's version.
 *    - Old priority queue entries become invalid.
 *
 * 4. ADD:
 *    Insert the cylinder into the map and priority queue.
 *
 * 5. REFILL:
 *    Update expiry only if the cylinder is available
 *    and its current expiry is greater than or equal
 *    to the current day.
 *
 * 6. RECALL:
 *    Mark the cylinder unavailable.
 *
 * 7. ISSUE:
 *    Remove outdated, recalled, expired, and old-version
 *    entries from the priority queue.
 *    Issue the first valid cylinder.
 *
 * Complexity:
 * Time: O(N log N)
 * Space: O(N)
 *
 * long is used for serial numbers and expiry days.
 */

import java.io.*;
import java.util.*;

public class OxygenCylinderManagement {

    static class Cylinder {
        long serial;
        long expiry;
        int version;

        Cylinder(long serial, long expiry, int version) {
            this.serial = serial;
            this.expiry = expiry;
            this.version = version;
        }
    }

    static class State {
        long expiry;
        int version;
        boolean available;

        State(long expiry, int version) {
            this.expiry = expiry;
            this.version = version;
            this.available = true;
        }
    }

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

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }

    public static void main(String[] args) throws IOException {

        FastScanner fs = new FastScanner();

        int n = fs.nextInt();

        PriorityQueue<Cylinder> pq = new PriorityQueue<>(
            (a, b) -> {
                int cmp = Long.compare(a.expiry, b.expiry);

                if(cmp != 0) {
                    return cmp;
                }

                return Long.compare(a.serial, b.serial);
            }
        );

        HashMap<Long, State> cylinders = new HashMap<>();

        StringBuilder output = new StringBuilder();

        long totalIssued = 0;

        for(int i = 0; i < n; i++) {

            long day = fs.nextLong();
            String operation = fs.next();

            if(operation.equals("ADD")) {

                long serial = fs.nextLong();
                long expiry = fs.nextLong();

                State state = new State(expiry, 1);

                cylinders.put(serial, state);

                pq.offer(new Cylinder(serial, expiry, 1));

            } else if(operation.equals("REFILL")) {

                long serial = fs.nextLong();
                long newExpiry = fs.nextLong();

                State state = cylinders.get(serial);

                if(state != null && state.available
                        && state.expiry >= day) {

                    state.expiry = newExpiry;
                    state.version++;

                    pq.offer(
                        new Cylinder(
                            serial,
                            newExpiry,
                            state.version
                        )
                    );
                }

            } else if(operation.equals("RECALL")) {

                long serial = fs.nextLong();

                State state = cylinders.get(serial);

                if(state != null && state.available) {
                    state.available = false;
                }

            } else if(operation.equals("ISSUE")) {

                while(!pq.isEmpty()) {

                    Cylinder current = pq.peek();

                    State state = cylinders.get(current.serial);

                    if(state == null
                            || !state.available
                            || state.version != current.version
                            || state.expiry != current.expiry
                            || current.expiry < day) {

                        pq.poll();

                    } else {
                        break;
                    }
                }

                if(pq.isEmpty()) {

                    output.append(day)
                          .append(" NONE\n");

                } else {

                    Cylinder selected = pq.poll();

                    State state = cylinders.get(selected.serial);
                    state.available = false;

                    output.append(day)
                          .append(" ")
                          .append(selected.serial)
                          .append("\n");

                    totalIssued++;
                }
            }
        }

        output.append("TOTAL ")
              .append(totalIssued);

        System.out.print(output);
    }
}
