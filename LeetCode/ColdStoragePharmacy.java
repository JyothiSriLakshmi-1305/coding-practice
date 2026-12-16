import java.util.*;

class Batch {
    int expiry;
    int id;
    long units;

    Batch(int expiry, long units, int id) {
        this.expiry = expiry;
        this.units = units;
        this.id = id;
    }
}

public class ColdStoragePharmacy {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int e = sc.nextInt();

        HashMap<Integer, PriorityQueue<Batch>> inventory = new HashMap<>();

        int id = 0;
        long waste = 0;
        int finalDay = 0;

        StringBuilder result = new StringBuilder();

        Comparator<Batch> comparator = (a, b) -> {
            int cmp = Integer.compare(a.expiry, b.expiry);
            if (cmp == 0) {
                return Integer.compare(a.id, b.id);
            }
            return cmp;
        };

        for (int i = 0; i < e; i++) {
            char type = sc.next().charAt(0);
            int day = sc.nextInt();
            int drug = sc.nextInt();
            long units = sc.nextLong();

            finalDay = day;

            PriorityQueue<Batch> pq = inventory.computeIfAbsent(
                drug, k -> new PriorityQueue<>(comparator)
            );

            if (type == 'R') {
                int expiry = sc.nextInt();
                pq.offer(new Batch(expiry, units, id++));
            } else {
                while (!pq.isEmpty() && pq.peek().expiry < day) {
                    waste += pq.poll().units;
                }

                long remaining = units;
                int batchesUsed = 0;

                while (remaining > 0 && !pq.isEmpty()) {
                    Batch batch = pq.peek();

                    long taken = Math.min(remaining, batch.units);

                    remaining -= taken;
                    batch.units -= taken;
                    batchesUsed++;

                    if (batch.units == 0) {
                        pq.poll();
                    }
                }

                if (remaining == 0) {
                    result.append("FULL ").append(batchesUsed).append('\n');
                } else {
                    result.append("SHORT ").append(remaining).append('\n');
                }
            }
        }

        for (PriorityQueue<Batch> pq : inventory.values()) {
            for (Batch batch : pq) {
                if (batch.expiry < finalDay) {
                    waste += batch.units;
                }
            }
        }

        result.append("WASTE ").append(waste);

        System.out.print(result);
        sc.close();
    }
}
