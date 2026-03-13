import java.util.*;
import java.util.stream.Collectors;

// ===== ENUM =====
enum OrderStatus {
    PENDING, PAID, CANCELLED
}

// ===== EXCEPTION =====
class InvalidOrderIdException extends Exception {
    public InvalidOrderIdException(String message) {
        super(message);
    }
}

// ===== ABSTRACT CLASS =====
abstract class MenuItem {
    private String id;
    private String name;
    private double price;

    public MenuItem(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    public abstract double calculatePrice();

    @Override
    public String toString() {
        return id + " - " + name + " : " + calculatePrice();
    }
}

// ===== FOOD =====
class Food extends MenuItem {

    public Food(String id, String name, double price) {
        super(id, name, price);
    }

    @Override
    public double calculatePrice() {
        return getPrice();
    }
}

// ===== DRINK =====
class Drink extends MenuItem {

    private String size;

    public Drink(String id, String name, double price, String size) {
        super(id, name, price);
        this.size = size;
    }

    @Override
    public double calculatePrice() {
        if (size.equalsIgnoreCase("L")) return getPrice() + 5000;
        if (size.equalsIgnoreCase("M")) return getPrice() + 2000;
        return getPrice();
    }
}

// ===== ORDER =====
class Order {
    private String orderId;
    private Map<MenuItem, Integer> items = new HashMap<>();
    private OrderStatus status = OrderStatus.PENDING;

    public Order(String orderId) {
        this.orderId = orderId;
    }

    public void addItem(MenuItem item, int quantity) {
        items.put(item, items.getOrDefault(item, 0) + quantity);
    }

    public double calculateTotal() {
        return items.entrySet()
                .stream()
                .mapToDouble(e -> e.getKey().calculatePrice() * e.getValue())
                .sum();
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public double getTotal() {
        return calculateTotal();
    }

    @Override
    public String toString() {
        return "Order: " + orderId + " | Total: " + calculateTotal() + " | Status: " + status;
    }
}

// ===== SERVICE =====
class StoreService {

    private List<MenuItem> menu = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();

    public void addMenuItem(MenuItem item) {
        menu.add(item);
    }

    public void showMenu() {
        menu.forEach(System.out::println);
    }

    public Optional<MenuItem> findItemByName(String name) {
        return menu.stream()
                .filter(i -> i.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public Order createOrder(String id) {
        Order order = new Order(id);
        orders.add(order);
        return order;
    }

    public Order findOrder(String id) throws InvalidOrderIdException {
        return orders.stream()
                .filter(o -> o.getOrderId().equals(id))
                .findFirst()
                .orElseThrow(() -> new InvalidOrderIdException("Order not found"));
    }

    public double totalRevenue() {
        return orders.stream()
                .filter(o -> o.getTotal() > 0)
                .mapToDouble(Order::getTotal)
                .sum();
    }

    public List<MenuItem> bestSellingItems() {
        return menu.stream().limit(3).collect(Collectors.toList());
    }
}

// ===== MAIN =====
public class thuchanh {

    public static void main(String[] args) {

        StoreService store = new StoreService();

        MenuItem burger = new Food("F1", "Burger", 30000);
        MenuItem coke = new Drink("D1", "Coke", 10000, "L");

        store.addMenuItem(burger);
        store.addMenuItem(coke);

        System.out.println("MENU:");
        store.showMenu();

        Order order = store.createOrder("O1");

        order.addItem(burger, 2);
        order.addItem(coke, 1);

        order.setStatus(OrderStatus.PAID);

        System.out.println("\nORDER INFO:");
        System.out.println(order);

        System.out.println("\nTOTAL REVENUE: " + store.totalRevenue());
    }
}