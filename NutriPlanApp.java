import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/* =========================
   MODEL CLASSES
   ========================= */

class Food {

    private String name;
    private int calories;
    private String unit;

    public Food(String name, int calories, String unit) {
        this.name = name;
        this.calories = calories;
        this.unit = unit;
    }

    public String getName() { return name; }
    public int getCalories() { return calories; }
    public String getUnit() { return unit; }

    public String toString() {
        return name + " (" + calories + " kcal / " + unit + ")";
    }
}

class Meal {

    private String type;
    private String name;
    private double quantity;
    private String unit;
    private int calories;
    private String time;

    public Meal(String type, String name, double quantity,
                String unit, int calories, String time) {

        this.type = type;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.calories = calories;
        this.time = time;
    }

    public int getCalories() { return calories; }

    public String toString() {

        return String.format("[%s] %s - %.1f %s (%d kcal) at %s",
                type, name, quantity, unit, calories, time);
    }
}

class UserProfile {

    private String name;
    private int age;
    private double height;
    private double weight;
    private String gender;
    private String dietPreference;
    private String goal;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDietPreference() { return dietPreference; }
    public void setDietPreference(String dietPreference) { this.dietPreference = dietPreference; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public double calculateBMI() {

        if (height == 0) return 0;

        double h = height / 100;
        return weight / (h * h);
    }

    public String getBMIStatus() {

        double bmi = calculateBMI();

        if (bmi < 18.5) return "Underweight";
        if (bmi < 25) return "Normal";
        if (bmi < 30) return "Overweight";

        return "Obese";
    }
}

/* =========================
   DIET PLAN CLASS
   ========================= */

class DietPlan {

    String breakfast;
    String lunch;
    String snacks;
    String dinner;

    int breakfastCal;
    int lunchCal;
    int snacksCal;
    int dinnerCal;

    public DietPlan(String b, int bc,
                    String l, int lc,
                    String s, int sc,
                    String d, int dc) {

        breakfast = b;
        breakfastCal = bc;

        lunch = l;
        lunchCal = lc;

        snacks = s;
        snacksCal = sc;

        dinner = d;
        dinnerCal = dc;
    }

    public int getTotalCalories(){
        return breakfastCal + lunchCal + snacksCal + dinnerCal;
    }

    public void display() {

        int total = getTotalCalories();

        System.out.println("\n----- DAILY DIET PLAN -----");

        System.out.println("Breakfast : " + breakfast + " (" + breakfastCal + " kcal)");
        System.out.println("Lunch     : " + lunch + " (" + lunchCal + " kcal)");
        System.out.println("Snacks    : " + snacks + " (" + snacksCal + " kcal)");
        System.out.println("Dinner    : " + dinner + " (" + dinnerCal + " kcal)");

        System.out.println("\nTotal Daily Calories : " + total + " kcal");
    }
}

/* =========================
   SERVICE LAYER
   ========================= */

class NutriPlanService {

    private Map<String, Food> foodDatabase = new HashMap<>();
    private List<Meal> mealHistory = new ArrayList<>();
    private Stack<Meal> mealStack = new Stack<>();

    private PriorityQueue<Meal> highCalorieMeals =
            new PriorityQueue<>((a, b) -> b.getCalories() - a.getCalories());

    private UserProfile profile = new UserProfile();

    private int targetCalories = 2000;
    private int targetWater = 7;
    private int consumedWater = 0;

    private int plannedCalories = 0;

    public NutriPlanService() {
        initializeFoodDatabase();
    }

    private void addFood(String name, int cal, String unit) {
        foodDatabase.put(name.toLowerCase(), new Food(name, cal, unit));
    }

    private void initializeFoodDatabase() {

        addFood("Egg", 70, "unit");
        addFood("Chicken Breast", 165, "100g");
        addFood("Rice", 130, "100g");
        addFood("Chapati", 80, "unit");
        addFood("Oatmeal", 68, "100g");
        addFood("Apple", 52, "unit");
        addFood("Banana", 89, "unit");
        addFood("Idli", 58, "unit");
        addFood("Dosa", 133, "unit");
        addFood("Upma", 180, "100g");
        addFood("Sambar", 80, "100g");
        addFood("Rasam", 40, "100g");
        addFood("Dal", 116, "100g");
        addFood("Paneer Curry", 265, "100g");
        addFood("Vegetable Curry", 120, "100g");
        addFood("Sprouts", 30, "100g");
        addFood("Buttermilk", 40, "glass");
    }

    public List<Food> searchFood(String query) {

        String q = query.toLowerCase();

        return foodDatabase.values()
                .stream()
                .filter(f -> f.getName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public void logMeal(String type, Food food, double qty) {

        int total = (int) (food.getCalories() * qty);

        String time = LocalTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm"));

        Meal meal = new Meal(type, food.getName(), qty,
                food.getUnit(), total, time);

        mealHistory.add(0, meal);
        mealStack.push(meal);
        highCalorieMeals.add(meal);
    }

    public void undoLastMeal() {

        if (mealStack.isEmpty()) {
            System.out.println("No meals to undo.");
            return;
        }

        Meal last = mealStack.pop();
        mealHistory.remove(last);

        System.out.println("Last meal removed: " + last);
    }

    public Meal highestCalorieMeal() {
        return highCalorieMeals.peek();
    }

    public int getConsumedCalories() {

        return mealHistory
                .stream()
                .mapToInt(Meal::getCalories)
                .sum();
    }

    public int getPlannedCalories(){
        return plannedCalories;
    }

    public void addWater(int glasses) {
        consumedWater += glasses;
    }

    public int getConsumedWater() { return consumedWater; }
    public int getTargetWater() { return targetWater; }
    public int getTargetCalories() { return targetCalories; }
    public UserProfile getProfile() { return profile; }
    public List<Meal> getMealHistory() { return mealHistory; }

    public DietPlan generateDietPlan() {

        String diet = profile.getDietPreference() == null ?
                "" : profile.getDietPreference().toLowerCase();

        Random rand = new Random();

        String[] vegBreakfast = {"Idli + Sambar", "Oatmeal + Banana", "Upma"};
        String[] vegLunch = {"Rice + Dal + Vegetable Curry", "Chapati + Paneer Curry"};
        String[] vegSnacks = {"Apple + Buttermilk", "Sprouts + Banana"};
        String[] vegDinner = {"Chapati + Paneer Curry", "Rice + Dal"};

        String[] nonVegBreakfast = {"Eggs + Oatmeal", "Omelette + Chapati"};
        String[] nonVegLunch = {"Rice + Chicken Breast", "Chapati + Chicken Curry"};
        String[] nonVegSnacks = {"Boiled Eggs", "Banana + Eggs"};
        String[] nonVegDinner = {"Chapati + Chicken Breast", "Rice + Chicken Curry"};

        DietPlan plan;

        if (diet.contains("non")) {

            plan = new DietPlan(
                    nonVegBreakfast[rand.nextInt(nonVegBreakfast.length)], 400,
                    nonVegLunch[rand.nextInt(nonVegLunch.length)], 700,
                    nonVegSnacks[rand.nextInt(nonVegSnacks.length)], 250,
                    nonVegDinner[rand.nextInt(nonVegDinner.length)], 500
            );

        } else {

            plan = new DietPlan(
                    vegBreakfast[rand.nextInt(vegBreakfast.length)], 350,
                    vegLunch[rand.nextInt(vegLunch.length)], 600,
                    vegSnacks[rand.nextInt(vegSnacks.length)], 200,
                    vegDinner[rand.nextInt(vegDinner.length)], 450
            );
        }

        plannedCalories = plan.getTotalCalories();
        return plan;
    }
}

/* =========================
   APPLICATION UI
   ========================= */

public class NutriPlanApp {

    private static NutriPlanService service = new NutriPlanService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        boolean exit = false;

        while (!exit) {

            System.out.println("\n===== NUTRIPLAN MENU =====");

            System.out.println("1. Dashboard");
            System.out.println("2. Profile Management");
            System.out.println("3. Diet Planner");
            System.out.println("4. Log Meal");
            System.out.println("5. Water Tracker");
            System.out.println("6. Meal History");
            System.out.println("7. Undo Last Meal (Stack)");
            System.out.println("8. Highest Calorie Meal");
            System.out.println("0. Exit");

            System.out.print("Select: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1": showDashboard(); break;
                case "2": manageProfile(); break;
                case "3": showDietPlanner(); break;
                case "4": logMeal(); break;
                case "5": logWater(); break;
                case "6": showHistory(); break;
                case "7": service.undoLastMeal(); break;

                case "8":

                    Meal m = service.highestCalorieMeal();

                    if(m == null){
                        System.out.println("No meals logged yet.");
                    }
                    else{

                        System.out.println("Highest Calorie Meal: " + m);

                        int consumed = service.getConsumedCalories();
                        int planned = service.getPlannedCalories();

                        if(planned > 0 && consumed > planned){

                            System.out.println("\n⚠ WARNING: You exceeded your planned daily calories!");
                            System.out.println("Consumed: " + consumed + " kcal");
                            System.out.println("Planned : " + planned + " kcal");
                        }
                    }

                    break;

                case "0": exit = true; break;
                default: System.out.println("Invalid Option!");
            }
        }

        System.out.println("Thank you for using NutriPlan!");
    }

   private static void showDashboard() {

    UserProfile p = service.getProfile();

    System.out.println("\n---- DASHBOARD ----");

    System.out.println("User: " + p.getName());

    int consumed = service.getConsumedCalories();
    int planned = service.getPlannedCalories();

    if(planned == 0){
        planned = service.getTargetCalories();
    }

    System.out.println("Calories: "
            + consumed
            + "/"
            + planned);

    System.out.println("Water: "
            + service.getConsumedWater()
            + "/"
            + service.getTargetWater());

    System.out.println("BMI: "
            + String.format("%.1f", p.calculateBMI())
            + " ("
            + p.getBMIStatus()
            + ")");
}

    private static void manageProfile() {

        UserProfile p = service.getProfile();

        System.out.print("Name: ");
        p.setName(scanner.nextLine());

        System.out.print("Age: ");
        p.setAge(Integer.parseInt(scanner.nextLine()));

        System.out.print("Gender: ");
        p.setGender(scanner.nextLine());

        System.out.print("Diet Preference (Veg/NonVeg): ");
        p.setDietPreference(scanner.nextLine());

        System.out.print("Height (cm): ");
        p.setHeight(Double.parseDouble(scanner.nextLine()));

        System.out.print("Weight (kg): ");
        p.setWeight(Double.parseDouble(scanner.nextLine()));

        System.out.print("Goal (Weight Loss / Muscle Gain / Maintain): ");
        p.setGoal(scanner.nextLine());

        System.out.println("Profile Updated!");
    }

    private static void showDietPlanner() {

        DietPlan plan = service.generateDietPlan();
        plan.display();
    }

    private static void logMeal() {

        System.out.print("Search food: ");
        String q = scanner.nextLine();

        List<Food> results = service.searchFood(q);

        if (results.isEmpty()) {
            System.out.println("Food not found!");
            return;
        }

        Food food = results.get(0);

        System.out.println("Selected: " + food);

        System.out.print("Quantity: ");
        double qty = Double.parseDouble(scanner.nextLine());

        System.out.print("Meal type: ");
        String type = scanner.nextLine();

        service.logMeal(type, food, qty);

        System.out.println("Meal logged!");
    }

    private static void logWater() {

        System.out.print("How many glasses? ");
        int g = Integer.parseInt(scanner.nextLine());

        service.addWater(g);

        System.out.println("Water logged 💧");
    }

    private static void showHistory() {

        List<Meal> history = service.getMealHistory();

        if (history.isEmpty()) {
            System.out.println("No meals logged yet.");
            return;
        }

        System.out.println("\n--- MEAL HISTORY ---");

        for (Meal m : history)
            System.out.println(m);
    }
}