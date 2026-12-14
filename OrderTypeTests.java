/**
 * Task 3.04 tests: call the same polymorphic operation on each Order subtype.
 * Compile with the standalone main-flow source:
 * javac --release 8 -d out3 "orca_share_media1795929578762_7532674615919996017 (2).java" test/OrderTypeTests.java
 * Run with: java -cp out3 OrderTypeTests
 */
public class OrderTypeTests {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        DineInOrder dineIn = new DineInOrder(7);
        dineIn.assignTable(12);
        run("DineInOrder returns its table reference", () ->
                checkReference(dineIn, "Table: 12"));

        TakeoutOrder takeout = new TakeoutOrder(8);
        run("TakeoutOrder returns its order number", () ->
                checkReference(takeout, "Order no: TO-0008"));

        System.out.printf("%nResults: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            throw new AssertionError("Some order type tests failed.");
        }
    }

    // The same operation is exercised through the shared base type.
    private static void checkReference(Order order, String expected) {
        String actual = order.getReceiptReference();
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected '" + expected + "' but got '" + actual + "'.");
        }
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
}