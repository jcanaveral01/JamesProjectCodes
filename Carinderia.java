// Carinderia.java - Aling Nena's Carinderia: DSA in Action
// Needs dishes.csv, dishes_10000.csv, dishes_100000.csv in the same folder
// (run MakeData.java once to create them).
import java.io.*;
import java.util.*;

public class Carinderia {

    // ================================================================
    // PART A - PROGRAMMER (Cashier): Dish record, load CSV into an array, name search
    // ================================================================

    static class Dish {
        int id;
        String name;
        int price;
        String category;
        int prepTime;
        int rating;

        Dish(int id, String name, int price, String category, int prepTime, int rating) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
            this.prepTime = prepTime;
            this.rating = rating;
        }

        void display() {
            System.out.println("\n--- DISH FOUND ---");
            System.out.println("ID: " + id);
            System.out.println("Name: " + name);
            System.out.println("Price: PHP " + price);
            System.out.println("Category: " + category);
            System.out.println("Prep time: " + prepTime + " minutes");
            System.out.println("Rating: " + rating + " / 5");
        }

        void displayShort() {
            System.out.printf("  #%-6d %-24s PHP %-5d %-11s %2d min  %d stars%n",
                    id, name, price, category, prepTime, rating);
        }
    }

    // Reads the CSV and stores every row in an ARRAY of Dish objects.
    static Dish[] loadData(String filename) {
        ArrayList<Dish> temp = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine(); // skip CSV header
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                temp.add(new Dish(
                        Integer.parseInt(p[0]),
                        p[1],
                        Integer.parseInt(p[2]),
                        p[3],
                        Integer.parseInt(p[4]),
                        Integer.parseInt(p[5])));
            }
        } catch (Exception e) {
            System.out.println("Could not read " + filename + ": " + e.getMessage());
            System.out.println("Run MakeData.java first to create the CSV files.");
        }
        return temp.toArray(new Dish[0]);
    }

    // Partial, case-insensitive name search using String methods. O(N).
    static ArrayList<Dish> searchByName(Dish[] records, String text) {
        text = text.toLowerCase().trim();
        ArrayList<Dish> matches = new ArrayList<>();
        for (Dish d : records) {                          // checks every record
            if (d.name.toLowerCase().contains(text)) {    // toLowerCase() + contains()
                matches.add(d);
            }
        }
        return matches;
    }

    // ================================================================
    // PART B - STRUCTURES (Waiter): linked list, stack, queue
    // ================================================================

    static class Node {
        String data;
        Node next;

        Node(String data) {
            this.data = data;
        }
    }

    // The customer's tray: each dish points to the next one.
    static class TrayList {
        Node head;

        void addFront(String data) {            // O(1)
            Node node = new Node(data);
            node.next = head;
            head = node;
        }

        String remove(String data) {            // O(N): must find it first
            Node cur = head, prev = null;
            while (cur != null) {
                if (cur.data.equalsIgnoreCase(data)) {
                    if (prev == null) head = cur.next;
                    else prev.next = cur.next;
                    return cur.data;
                }
                prev = cur;
                cur = cur.next;
            }
            return null;                        // not found
        }

        void show() {
            if (head == null) {
                System.out.println("  (tray is empty)");
                return;
            }
            StringBuilder sb = new StringBuilder("  ");
            for (Node cur = head; cur != null; cur = cur.next) {
                sb.append(cur.data).append(" -> ");
            }
            sb.append("null");
            System.out.println(sb);
        }
    }

    // Undo history: last in, first out.
    static class HistoryStack {
        ArrayList<String[]> items = new ArrayList<>();

        void push(String kind, String dish) {   // O(1)
            items.add(new String[]{kind, dish});
        }

        String[] pop() {                        // O(1)
            if (items.isEmpty()) return null;
            return items.remove(items.size() - 1);
        }
    }

    // Customer line: first in, first out. Linked nodes make enqueue and dequeue O(1).
    static class CustomerQueue {
        Node front, back;

        void enqueue(String data) {             // O(1): join at the back
            Node node = new Node(data);
            if (back == null) {
                front = back = node;
            } else {
                back.next = node;
                back = node;
            }
        }

        String dequeue() {                      // O(1): serve the one at the front
            if (front == null) return null;
            String data = front.data;
            front = front.next;
            if (front == null) back = null;
            return data;
        }

        void show() {
            StringBuilder sb = new StringBuilder("  FRONT -> ");
            if (front == null) sb.append("(empty)");
            for (Node cur = front; cur != null; cur = cur.next) {
                sb.append(cur.data);
                if (cur.next != null) sb.append(", ");
            }
            sb.append(" <- BACK");
            System.out.println(sb);
        }
    }

    // ================================================================
    // PART C - SEARCHER (Hungry Customer): linear search, binary search, bubble sort
    // ================================================================

    // Check every dish from the start. O(N). Returns {index, steps}.
    static int[] linearSearch(Dish[] list, int targetId) {
        int steps = 0;
        for (int i = 0; i < list.length; i++) {
            steps++;
            if (list[i].id == targetId) return new int[]{i, steps};
        }
        return new int[]{-1, steps};
    }

    // List MUST be sorted by id. Cuts the range in half each time. O(log N).
    static int[] binarySearch(Dish[] list, int targetId) {
        int low = 0, high = list.length - 1, steps = 0;
        while (low <= high) {
            steps++;
            int mid = (low + high) / 2;
            if (list[mid].id == targetId) return new int[]{mid, steps};
            else if (list[mid].id < targetId) low = mid + 1;   // throw away left half
            else high = mid - 1;                               // throw away right half
        }
        return new int[]{-1, steps};
    }

    // O(N^2) sort by price. Compare neighbors and swap. Returns a sorted copy.
    static Dish[] bubbleSort(Dish[] records) {
        Dish[] arr = Arrays.copyOf(records, records.length); // copy, original untouched
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {              // outer loop
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {      // inner loop -> N * N
                if (arr[j].price > arr[j + 1].price) {
                    Dish tmp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) break;                       // already sorted, stop early
        }
        return arr;
    }

    // ================================================================
    // PART D - TESTER (Manager): merge sort + speed test
    // ================================================================

    // O(N log N) sort by price. Split in half, sort each half, merge back.
    static Dish[] mergeSort(Dish[] arr) {
        if (arr.length <= 1) return arr;
        int mid = arr.length / 2;
        Dish[] left = mergeSort(Arrays.copyOfRange(arr, 0, mid));
        Dish[] right = mergeSort(Arrays.copyOfRange(arr, mid, arr.length));
        return merge(left, right);
    }

    static Dish[] merge(Dish[] left, Dish[] right) {
        Dish[] result = new Dish[left.length + right.length];
        int i = 0, j = 0, k = 0;
        while (i < left.length && j < right.length) {
            if (left[i].price <= right[j].price) result[k++] = left[i++];
            else result[k++] = right[j++];
        }
        while (i < left.length) result[k++] = left[i++];
        while (j < right.length) result[k++] = right[j++];
        return result;
    }

    static void speedTest() {
        int[] sizes = {1000, 10000, 100000};
        String[] files = {"dishes.csv", "dishes_10000.csv", "dishes_100000.csv"};
        double[] bubbleTimes = new double[3];
        double[] mergeTimes = new double[3];

        System.out.println("\nRunning speed test. Bubble sort on 100,000 may take a while...");

        // Warm-up: Java is slow on its very first run, so we sort once without timing it
        Dish[] warm = loadData(files[0]);
        mergeSort(warm);
        bubbleSort(warm);

        for (int k = 0; k < 3; k++) {
            Dish[] data = loadData(files[k]);
            if (data.length == 0) {
                System.out.println("Missing " + files[k] + " - run MakeData first.");
                return;
            }
            System.out.println("Testing " + sizes[k] + " records...");

            long t = System.nanoTime();
            mergeSort(data);
            mergeTimes[k] = (System.nanoTime() - t) / 1e9;

            t = System.nanoTime();
            bubbleSort(data);
            bubbleTimes[k] = (System.nanoTime() - t) / 1e9;
        }

        System.out.println("\n====================================================");
        System.out.printf("%-10s%-22s%-16s%n", "Records", "Bubble Sort (s)", "Merge Sort (s)");
        System.out.println("----------------------------------------------------");
        for (int k = 0; k < 3; k++) {
            System.out.printf("%-10d%-22.4f%-16.4f%n", sizes[k], bubbleTimes[k], mergeTimes[k]);
        }
        System.out.println("====================================================");

        double biggest = 0;
        for (int k = 0; k < 3; k++) biggest = Math.max(biggest, Math.max(bubbleTimes[k], mergeTimes[k]));
        System.out.println("\nChart (each # is relative time):");
        for (int k = 0; k < 3; k++) {
            System.out.printf("%7d bubble | %s %.3fs%n", sizes[k], bar(bubbleTimes[k], biggest), bubbleTimes[k]);
            System.out.printf("%7d merge  | %s %.3fs%n", sizes[k], bar(mergeTimes[k], biggest), mergeTimes[k]);
        }
        System.out.println("\nWinner: Merge Sort");
    }

    static String bar(double value, double biggest) {
        int len = Math.max(1, (int) (40 * value / biggest));
        return "#".repeat(len);
    }

    // ================================================================
    // MENU
    // ================================================================

    // Waits until the user presses ENTER, so results stay on screen
    static void pause(Scanner sc) {
        System.out.print("\nPress ENTER to go back to the menu...");
        if (sc.hasNextLine()) sc.nextLine();
    }

    static void printPrices(Dish[] arr) {
        for (int i = 0; i < Math.min(10, arr.length); i++) {
            System.out.println("    " + arr[i].name + " - PHP " + arr[i].price);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // The tray, undo history and customer line live for the whole program
        TrayList tray = new TrayList();
        HistoryStack history = new HistoryStack();
        CustomerQueue line = new CustomerQueue();

        while (true) {   // outer loop: dataset menu (this is the "start")
            System.out.println("\n===== ALING NENA'S CARINDERIA =====");
            System.out.println("1. 1,000 Dishes");
            System.out.println("2. 10,000 Dishes");
            System.out.println("3. 100,000 Dishes");
            System.out.println("0. Exit");
            System.out.print("Choose menu size: ");
            if (!sc.hasNextLine()) break;
            String d = sc.nextLine().trim();

            if (d.equals("0")) {
                System.out.println("Thank you! Come again!");
                break;
            }

            String file;
            if (d.equals("1")) file = "dishes.csv";
            else if (d.equals("2")) file = "dishes_10000.csv";
            else if (d.equals("3")) file = "dishes_100000.csv";
            else {
                System.out.println("Invalid choice.");
                continue;
            }

            Dish[] dishes = loadData(file);
            if (dishes.length == 0) continue;   // file problem, back to the start
            System.out.println("Loaded " + dishes.length + " dishes.");

            boolean backToStart = false;
            while (!backToStart) {   // main menu loop
                System.out.println("\n===== MAIN MENU =====");
                System.out.println(" 1. Search dish by name");
                System.out.println(" 2. Search dish by ID (Linear vs Binary)");
                System.out.println(" 3. Add dish to tray");
                System.out.println(" 4. Remove dish from tray");
                System.out.println(" 5. Show tray");
                System.out.println(" 6. Undo last tray action");
                System.out.println(" 7. Customer joins the line");
                System.out.println(" 8. Serve next customer");
                System.out.println(" 9. Show customer line");
                System.out.println("10. Bubble sort demo by price (O(N^2))");
                System.out.println("11. Merge sort demo by price (O(N log N))");
                System.out.println("12. Speed test (1,000 / 10,000 / 100,000)");
                System.out.println(" 0. Back to menu size");
                System.out.print("Choose: ");
                if (!sc.hasNextLine()) { sc.close(); return; }
                String choice = sc.nextLine().trim();

                if (choice.equals("1")) {
                    System.out.print("Enter dish name (or part of it): ");
                    String text = sc.nextLine();
                    ArrayList<Dish> found = searchByName(dishes, text);
                    for (int i = 0; i < Math.min(10, found.size()); i++) found.get(i).displayShort();
                    if (found.size() > 10) System.out.println("  ...and " + (found.size() - 10) + " more");
                    System.out.println(found.size() + " match(es) found.");

                } else if (choice.equals("2")) {
                    System.out.print("Enter dish ID (1-" + dishes.length + "): ");
                    int target;
                    try {
                        target = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Please type a number.");
                        pause(sc);
                        continue;
                    }
                    // IDs in the CSV are already in order, which Binary Search needs
                    int[] lin = linearSearch(dishes, target);
                    int[] bin = binarySearch(dishes, target);
                    if (lin[0] == -1) System.out.println("No dish with ID " + target + ".");
                    else dishes[lin[0]].display();
                    System.out.println("Linear Search: " + lin[1] + " steps");
                    System.out.println("Binary Search: " + bin[1] + " steps");

                } else if (choice.equals("3")) {
                    System.out.print("Dish name: ");
                    String dish = sc.nextLine().trim();
                    if (!dish.isEmpty()) {
                        tray.addFront(dish);
                        history.push("add", dish);
                        tray.show();
                    }

                } else if (choice.equals("4")) {
                    System.out.print("Dish to remove: ");
                    String toRemove = sc.nextLine().trim();
                    String removed = tray.remove(toRemove);
                    if (removed == null) {
                        System.out.println("Dish not found on the tray.");
                    } else {
                        history.push("remove", removed);
                        System.out.println("Removed: " + removed);
                    }
                    tray.show();

                } else if (choice.equals("5")) {
                    tray.show();

                } else if (choice.equals("6")) {
                    String[] action = history.pop();
                    if (action == null) {
                        System.out.println("Nothing to undo.");
                    } else {
                        if (action[0].equals("add")) {
                            tray.remove(action[1]);
                            System.out.println("Undid ADD of: " + action[1]);
                        } else {
                            tray.addFront(action[1]);
                            System.out.println("Undid REMOVE of: " + action[1]);
                        }
                        tray.show();
                    }

                } else if (choice.equals("7")) {
                    System.out.print("Customer name: ");
                    String c = sc.nextLine().trim();
                    if (!c.isEmpty()) {
                        line.enqueue(c);
                        line.show();
                    }

                } else if (choice.equals("8")) {
                    String served = line.dequeue();
                    System.out.println("Now serving: " + (served != null ? served : "nobody (line is empty)"));
                    line.show();

                } else if (choice.equals("9")) {
                    line.show();

                } else if (choice.equals("10")) {
                    Dish[] small = Arrays.copyOf(dishes, Math.min(10, dishes.length));
                    System.out.println("Before (first 10 dishes):");
                    printPrices(small);
                    System.out.println("After Bubble Sort (cheapest first):");
                    printPrices(bubbleSort(small));

                } else if (choice.equals("11")) {
                    Dish[] small = Arrays.copyOf(dishes, Math.min(10, dishes.length));
                    System.out.println("Before (first 10 dishes):");
                    printPrices(small);
                    System.out.println("After Merge Sort (cheapest first):");
                    printPrices(mergeSort(small));

                } else if (choice.equals("12")) {
                    speedTest();

                } else if (choice.equals("0")) {
                    backToStart = true;

                } else {
                    System.out.println("Invalid choice.");
                }

                // after any action (not "0"), wait for ENTER before showing the menu again
                if (!choice.equals("0")) pause(sc);
            }
        }

        sc.close();
    }
}