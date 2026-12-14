// MakeData.java - creates the dish files for Aling Nena's Carinderia
// Run once:  javac MakeData.java   then   java MakeData
import java.io.PrintWriter;
import java.util.Random;

public class MakeData {
    static final String[] FIRST = {"Chicken", "Pork", "Beef", "Fish", "Shrimp", "Tofu", "Egg", "Squid",
            "Veggie", "Spicy", "Crispy", "Garlic", "Sweet", "Creamy", "Smoky", "Fresh", "Tangy", "Cheesy",
            "Coconut", "Mango"};
    static final String[] SECOND = {"Adobo", "Sinigang", "Tinola", "Fried Rice", "Kare-Kare", "Sisig",
            "Silog", "Lumpia", "Pancit", "Menudo", "Caldereta", "Bistek", "Nilaga", "Soup", "Burger",
            "Pasta", "Salad", "Sandwich", "Halo-Halo", "Shake"};
    static final String[] CATEGORY = {"Main Dish", "Soup", "Rice Meal", "Noodles", "Snack", "Dessert",
            "Drink", "Appetizer"};

    static Random rand = new Random(42); // same data every time

    static String pick(String[] list) {
        return list[rand.nextInt(list.length)];
    }

    static void makeFile(String filename, int n) throws Exception {
        PrintWriter out = new PrintWriter(filename);
        out.println("id,name,price,category,prep_time,rating");
        for (int i = 1; i <= n; i++) {
            String name = pick(FIRST) + " " + pick(SECOND);
            int price = 20 + rand.nextInt(481);        // 20 to 500 pesos
            int prepTime = 5 + rand.nextInt(41);       // 5 to 45 minutes
            int rating = 1 + rand.nextInt(5);          // 1 to 5 stars
            out.println(i + "," + name + "," + price + "," + pick(CATEGORY) + "," + prepTime + "," + rating);
        }
        out.close();
        System.out.println("Made " + filename + " with " + n + " records");
    }

    public static void main(String[] args) throws Exception {
        makeFile("dishes.csv", 1000);
        makeFile("dishes_10000.csv", 10000);
        makeFile("dishes_100000.csv", 100000);
    }
}