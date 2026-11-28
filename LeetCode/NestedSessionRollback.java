/*
 * Problem: Nested Session Rollback
 *
 * Description:
 * Manage numbered parameters and nested trial sessions.
 * Parameters can be updated, queried, and included in a
 * total sum. Sessions can be discarded or kept.
 *
 * Instructions:
 * S(k)=v : Set parameter k to value v.
 * G(k)   : Get parameter k, or -1 if unassigned.
 * T      : Print the sum of all assigned parameters.
 * B      : Begin a new session.
 * D      : Discard the latest session and undo its changes.
 * K      : Keep the latest session's changes.
 *
 * Techniques Used:
 * 1. HashMap
 * 2. Stack
 * 3. ArrayList
 * 4. Rollback / Undo Operations
 *
 * Approach:
 * - Use a HashMap to store current parameter values.
 * - Maintain the current sum using a long variable.
 * - Record each change in a global history list.
 * - Store the history size when a session begins.
 * - On D, undo all changes after the saved history size.
 * - On K, remove only the latest session marker.
 * - Preserve the history after K so an outer D can undo
 *   changes made in the kept inner session.
 * - Clear history when no session remains open.
 *
 * Complexity:
 * Time: O(M) average
 * Space: O(M)
 *
 * Key Learning:
 * Global undo history with session markers supports
 * nested transactions efficiently.
 */

import java.io.*;
import java.util.*;

public class NestedSessionRollback {

    static class Change {
        int key;
        boolean existed;
        long oldValue;

        Change(int key, boolean existed, long oldValue) {
            this.key = key;
            this.existed = existed;
            this.oldValue = oldValue;
        }
    }

    static class FastScanner {
        BufferedReader br;
        StringTokenizer st;

        FastScanner() {
            br = new BufferedReader(
                new InputStreamReader(System.in)
            );
        }

        String next() throws IOException {
            while(st == null || !st.hasMoreTokens()) {
                st = new StringTokenizer(br.readLine());
            }

            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }
    }

    public static void main(String[] args) throws IOException {

        FastScanner fs = new FastScanner();

        int m = fs.nextInt();

        HashMap<Integer, Long> values = new HashMap<>();

        ArrayList<Change> history = new ArrayList<>();

        ArrayDeque<Integer> sessions = new ArrayDeque<>();

        long total = 0;

        StringBuilder output = new StringBuilder();

        for(int i = 0; i < m; i++) {

            String token = fs.next();

            if(token.charAt(0) == 'S') {

                int equal = token.indexOf('=');

                int key = Integer.parseInt(
                    token.substring(1, equal)
                );

                long value = Long.parseLong(
                    token.substring(equal + 1)
                );

                boolean existed = values.containsKey(key);

                long oldValue = 0;

                if(existed) {
                    oldValue = values.get(key);
                }

                if(!sessions.isEmpty()) {
                    history.add(
                        new Change(key, existed, oldValue)
                    );
                }

                if(existed) {
                    total -= oldValue;
                }

                values.put(key, value);
                total += value;

            } else if(token.charAt(0) == 'G') {

                int key = Integer.parseInt(
                    token.substring(1)
                );

                output.append(
                    values.getOrDefault(key, -1L)
                ).append(' ');

            } else if(token.equals("T")) {

                output.append(total).append(' ');

            } else if(token.equals("B")) {

                sessions.push(history.size());

            } else if(token.equals("D")) {

                int marker = sessions.pop();

                while(history.size() > marker) {

                    Change change = history.remove(
                        history.size() - 1
                    );

                    if(values.containsKey(change.key)) {
                        total -= values.get(change.key);
                    }

                    if(change.existed) {

                        values.put(
                            change.key,
                            change.oldValue
                        );

                        total += change.oldValue;

                    } else {

                        values.remove(change.key);
                    }
                }

            } else if(token.equals("K")) {

                sessions.pop();

                if(sessions.isEmpty()) {
                    history.clear();
                }
            }
        }

        System.out.println(output.toString().trim());
    }
}
