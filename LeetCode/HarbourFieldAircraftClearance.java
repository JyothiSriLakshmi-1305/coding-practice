/*
 * Problem: Harbour Field Aircraft Clearance
 *
 * Approach:
 * 1. PriorityQueue selects the aircraft with minimum fuel.
 * 2. If fuel is equal, the smaller registration number gets priority.
 * 3. HashMap maintains the latest fuel of active aircraft.
 * 4. Lazy deletion removes outdated or diverted aircraft entries
 *    from the PriorityQueue.
 *
 * Data Structures:
 * - PriorityQueue
 * - HashMap
 *
 * Time Complexity: O(Q log Q)
 * Space Complexity: O(Q)
 */

import java.io.*;
import java.util.*;

public class HarbourFieldAircraftClearance {

    static class Aircraft {
        int registration;
        long fuel;

        Aircraft(int registration,long fuel) {
            this.registration=registration;
            this.fuel=fuel;
        }
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br=new BufferedReader(
            new InputStreamReader(System.in)
        );

        int q=Integer.parseInt(br.readLine().trim());

        PriorityQueue<Aircraft> pq=new PriorityQueue<>(
            (a,b)-> {
                if(a.fuel!=b.fuel) {
                    return Long.compare(a.fuel,b.fuel);
                }

                return Integer.compare(a.registration,b.registration);
            }
        );

        HashMap<Integer,Long> active=new HashMap<>();

        StringBuilder result=new StringBuilder();

        for(int i=0;i<q;i++) {

            StringTokenizer st=new StringTokenizer(br.readLine());

            String operation=st.nextToken();

            if(operation.equals("ARRIVE")) {

                int r=Integer.parseInt(st.nextToken());
                long f=Long.parseLong(st.nextToken());

                active.put(r,f);
                pq.offer(new Aircraft(r,f));

            } else if(operation.equals("REFUEL")) {

                int r=Integer.parseInt(st.nextToken());
                long a=Long.parseLong(st.nextToken());

                long newFuel=active.get(r)+a;

                active.put(r,newFuel);
                pq.offer(new Aircraft(r,newFuel));

            } else if(operation.equals("DIVERT")) {

                int r=Integer.parseInt(st.nextToken());

                active.remove(r);

            } else if(operation.equals("LAND")) {

                while(!pq.isEmpty()) {

                    Aircraft top=pq.peek();

                    if(active.containsKey(top.registration)
                        && active.get(top.registration)==top.fuel) {
                        break;
                    }

                    pq.poll();
                }

                if(pq.isEmpty()) {

                    result.append("NONE\n");

                } else {

                    Aircraft landed=pq.poll();

                    result.append(landed.registration)
                          .append(" ")
                          .append(landed.fuel)
                          .append("\n");

                    active.remove(landed.registration);
                }
            }
        }

        System.out.print(result);
    }
}
