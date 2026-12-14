import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Dependency-free tests for the nine core Jollibee Smart Serve classes.
 * Compile from the project root with: javac -d out src/*.java src/test/SmartServeTests.java
 * Run with: java -cp out SmartServeTests
 */
public class SmartServeTests {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        testCustomer();
        testMenu();
        testMenuItem();
        testOrder();
        testOrderItem();
        testPayment();
        testReceipt();
        testReservation();
        testStaff();

        System.out.printf("%nResults: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            throw new AssertionError("Some tests failed.");
        }
    }

    private static void testCustomer() {
        run("Customer stores details", () -> {
            Customer customer = new Customer(1, "Ana", "09171234567");
            check(customer.getCustomerId() == 1, "customer ID");
            check("Ana".equals(customer.getName()), "customer name");
            check("09171234567".equals(customer.getContact()), "customer contact");
        });
        run("Customer accepts a null order status check", () ->
                new Customer(2, "Ben", "ben@example.com").checkOrderStatus(null));
    }

    private static void testMenu() {
        run("Menu adds, displays, and removes an item", () -> {
            Menu menu = new Menu(1, "Lunch");
            MenuItem item = new MenuItem(1, "Yumburger", "Burgers", 40.0);
            menu.addItem(item);
            check(menu.getItems().size() == 1, "item was added");
            check(menu.removeItem(1), "existing item was removed");
            check(!menu.removeItem(1), "missing item was not removed");
        });
        run("Menu rejects a null item", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Menu(1, "Lunch").addItem(null)));
    }

    private static void testMenuItem() {
        run("MenuItem stores valid details", () -> {
            MenuItem item = new MenuItem(1, "Fries", "Sides", 40.0);
            check("Fries".equals(item.getName()), "item name");
            check(item.getPrice() == 40.0, "item price");
            check(item.getDetails().contains("PHP 40.00"), "formatted item details");
        });
        run("MenuItem rejects a negative price", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new MenuItem(2, "Fries", "Sides", -1.0)));
    }

    private static void testOrder() {
        run("Order adds items and calculates the total", () -> {
            Order order = new Order(1, LocalDate.now(), "Dine-in", "Pending");
            order.addItem(new OrderItem(1, 2, 80.0));
            check(order.calculateTotal() == 80.0, "order total");
            check(order.getItems().size() == 1, "order item count");
            order.updateStatus("Preparing");
            check("Preparing".equals(order.getStatus()), "updated order status");
        });
        run("Order rejects an unsupported type", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Order(2, LocalDate.now(), "Delivery", "Pending")));
        run("Order rejects an unsupported status", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Order(3, LocalDate.now(), "Takeout", "Unknown")));
        run("Order rejects a null item", () -> {
            Order order = new Order(4, LocalDate.now(), "Takeout", "Pending");
            expectThrows(IllegalArgumentException.class, () -> order.addItem(null));
        });
    }

    private static void testOrderItem() {
        run("OrderItem stores valid values", () -> {
            OrderItem item = new OrderItem(1, 2, 80.0);
            check(item.getItemId() == 1, "item ID");
            check(item.getQuantity() == 2, "quantity");
            check(item.getSubtotal() == 80.0, "subtotal");
        });
        run("OrderItem rejects a zero quantity", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new OrderItem(1, 0, 0.0)));
        run("OrderItem rejects a negative subtotal", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new OrderItem(1, 1, -1.0)));
    }

    private static void testPayment() {
        run("Payment accepts and processes a valid payment", () -> {
            Payment payment = new Payment(1, "Cash", 100.0);
            check(payment.getAmount() == 100.0, "payment amount");
            payment.processPayment();
        });
        run("Payment rejects an unsupported method", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Payment(2, "Bitcoin", 100.0)));
        run("Payment rejects a negative amount", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Payment(3, "Card", -1.0)));
    }

    private static void testReceipt() {
        run("Receipt stores receipt data", () -> {
            Receipt receipt = new Receipt(1, 10, 100.0);
            check(receipt.getReceiptId() == 1, "receipt ID");
            check(receipt.getOrderId() == 10, "order ID");
            check(receipt.getTotalAmount() == 100.0, "receipt total");
        });
        run("Receipt rejects a negative total", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Receipt(2, 11, -1.0)));
    }

    private static void testReservation() {
        run("Reservation stores details and can be cancelled", () -> {
            Reservation reservation = new Reservation(1, LocalDate.now().plusDays(1),
                    LocalTime.NOON, "09171234567", "Pending");
            check(reservation.getReservationId() == 1, "reservation ID");
            check("09171234567".equals(reservation.getContactNumber()), "contact number");
            reservation.cancelReservation();
            check("Cancelled".equals(reservation.getStatus()), "cancelled status");
        });
        run("Reservation can be marked reserved", () -> {
            Reservation reservation = new Reservation(2, LocalDate.now().plusDays(1),
                    LocalTime.NOON, "09171234567", "Pending");
            reservation.reserveOrder();
            check("Reserved".equals(reservation.getStatus()), "reserved status");
        });
    }

    private static void testStaff() {
        run("Staff manages an order", () -> {
            Staff staff = new Staff(1, "Maria", "Cashier");
            Order order = new Order(1, LocalDate.now(), "Takeout", "Pending");
            staff.manageOrders(order, "Preparing");
            check("Preparing".equals(order.getStatus()), "order status updated");
        });
        run("Staff rejects a null order", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Staff(1, "Maria", "Cashier").manageOrders(null, "Ready")));
        run("Staff rejects missing menu data", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> new Staff(1, "Maria", "Cashier").manageMenu(null,
                                new MenuItem(1, "Pie", "Dessert", 45.0))));
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable error) {
            failed++;
            System.out.println("[FAIL] " + name + " - " + error.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Check failed: " + message);
        }
    }

    private static void expectThrows(Class<? extends Throwable> expected, Runnable action) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            throw new AssertionError("Expected " + expected.getSimpleName() + " but got "
                    + actual.getClass().getSimpleName() + ".");
        }
        throw new AssertionError("Expected " + expected.getSimpleName() + " but no exception was thrown.");
    }
}
