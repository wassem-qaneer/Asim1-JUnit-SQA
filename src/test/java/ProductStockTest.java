
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ProductStockTest {

    private ProductStock product;

    @BeforeAll
    static void setUpAll() {
        System.out.println("START PRODUCT STOCK TESTS");
    }

    @BeforeEach
    void setup() {
        product = new ProductStock("P-1", "NABLUS-S1", 10, 5, 50);
        System.out.println(" new test starting ");
    }

    @AfterEach
    void tearDown() {
        product = null;
        System.out.println(" test finished ");
    }

    @AfterAll
    static void tearDownAll() {
        System.out.println(" END PRODUCT STOCK TESTS ");
    }

    // ---------------- Constructor Tests ----------------

    @Test
    @Tag("sanity")
    @Timeout(value = 500, unit = TimeUnit.MILLISECONDS)
    @DisplayName("Valid constructor should create object correctly")
    void testValidConstructor() {
        ProductStock ps = new ProductStock("P-1", "NABLUS-S1", 10, 5, 50);

        assertAll(
                () -> assertEquals("P-1", ps.getProductId()),
                () -> assertEquals("NABLUS-S1", ps.getLocation()),
                () -> assertEquals(10, ps.getOnHand()),
                () -> assertEquals(5, ps.getReorderThreshold()),
                () -> assertEquals(50, ps.getMaxCapacity())
        );
    }

    @Test
    @DisplayName("Constructor should reject NULL productId")
    void testConstructorInvalidProductId() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock(null, "NABLUS-S1", 11, 5, 50));
    }

    @Test
    @DisplayName("Constructor should reject BLANK productId")
    void testConstructorProductIdBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock(" ", "NABLUS-S1", 11, 5, 50));
    }

    @Test
    @DisplayName("Constructor should reject NULL location")
    void testConstructorInvalidLocation() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", null, 11, 5, 50));
    }

    @Test
    @DisplayName("Constructor should reject BLANK location")
    void testConstructorBlankLocation() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", " ", 11, 5, 50));
    }

    @Test
    @DisplayName("Constructor should reject negative initialOnHand")
    void testConstructorInitialOnHandNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "NABLUS-S1", -1, 5, 50));
    }

    @Test
    @DisplayName("Constructor should reject zero or negative maxCapacity")
    void testConstructorMaxCapacityZeroOrNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "NABLUS-S1", 5, 2, 0));
    }

    @Test
    @DisplayName("Constructor should reject initialOnHand exceeding maxCapacity")
    void testConstructorInitialOnHandExceedsMaxCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "NABLUS-S1", 60, 5, 50));
    }

    @Test
    @Tag("sanity")
    @Timeout(value = 500, unit = TimeUnit.MILLISECONDS)
    @DisplayName("toString should return a well-formatted representation")
    void testToString() {

        String str = product.toString();

        assertAll(
                () -> assertNotNull(str),
                () -> assertTrue(str.contains("ProductStock{")),
                () -> assertTrue(str.contains("productId='P-1'")),
                () -> assertTrue(str.contains("location='NABLUS-S1'")),
                () -> assertTrue(str.contains("onHand=10")),
                () -> assertTrue(str.contains("reserved=0")),
                () -> assertTrue(str.contains("available=10")),
                () -> assertTrue(str.contains("reorderThreshold=5")),
                () -> assertTrue(str.contains("maxCapacity=50"))
        );
    }

    // ---------------- addStock Tests ----------------

    @Test
    @Tag("sanity")
    @DisplayName("addStock should increase onHand when valid amount")
    void testAddStockValid() {
        product.addStock(15);
        assertEquals(25, product.getOnHand());
    }

    @Test
    @DisplayName("addStock should reject non-positive amount")
    void testAddStockRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () -> product.addStock(0));
    }

    @Test
    @DisplayName("addStock should throw when exceeding max capacity")
    void testAddStockExceedMaxCapacity() {
        ProductStock ps = new ProductStock("P-1", "NABLUS-1", 48, 5, 50);
        assertThrows(IllegalStateException.class, () -> ps.addStock(5));
    }

    @Test
    @DisplayName("addStock should allow exact-fill boundary to max capacity")
    void testAddStockBoundaryToCapacity() {
        ProductStock ps = new ProductStock("P-1", "NABLUS-1", 40, 5, 50);
        ps.addStock(10);
        assertEquals(50, ps.getOnHand());
    }

    //---------------- removeDamaged Tests ----------------

    @Test
    @DisplayName("removeDamaged should reduce onHand when valid amount")
    void testRemoveDamagedValid() {
        product.removeDamaged(5);
        assertEquals(5, product.getOnHand());
    }

    @Test
    void testRemoveDamagedRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () -> product.removeDamaged(0));
    }

    @Test
    void testRemoveDamagedMoreThanOnHand() {
        assertThrows(IllegalStateException.class, () -> product.removeDamaged(100));
    }

    @Test
    void testRemoveDamagedAdjustsReservedIfNeeded() {
        product.reserve(6);
        product.removeDamaged(5);
        assertEquals(5, product.getReserved());
    }

    //---------------- reserve Tests ----------------

    @Test
    @DisplayName("reserve should increase reserved when valid amount")
    void testReserveValid() {
        product.reserve(3);
        assertEquals(3, product.getReserved());
        assertEquals(7, product.getAvailable());
    }

    @Test
    @DisplayName("reserve should Trows exception reserved when amount <= 0")
    void testReserveRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () -> product.reserve(0));
    }

    @DisplayName("reserve should Trows exception reserved when amount > available")
    @Test
    void testReserveExceedAvailable() {
        assertThrows(IllegalStateException.class, () -> product.reserve(20));
    }

    // ---------------- releaseReservation Tests ----------------

    @Test
    @DisplayName("release should decrease reserved when valid amount")
    void testReleaseReservationValid() {
        product.reserve(6);
        product.releaseReservation(4);
        assertEquals(2, product.getReserved());
        assertEquals(8, product.getAvailable());
    }

    @Test
    @DisplayName("release should reject amount <= 0")
    void testReleaseReservationRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> product.releaseReservation(0));
    }

    @Test
    @DisplayName("release should reject amount > reserved")
    void testReleaseReservationExceedReserved() {
        product.reserve(5);
        assertThrows(IllegalStateException.class,
                () -> product.releaseReservation(10));
    }

    @Test
    @DisplayName("release should work correct with boundary value")
    void testReleaseReservationBoundary() {
        product.reserve(5);
        product.releaseReservation(5);
        assertEquals(0, product.getReserved());
        assertEquals(10, product.getAvailable());
    }


    // ---------------- shipReserved Tests ----------------

    @Test
    @Tag("regression")
    @DisplayName("ship should reduce reserved and onHand when valid")
    void testShipReservedValid() {
        product.reserve(6);
        product.shipReserved(4);
        assertEquals(2, product.getReserved());  // 6 - 4
        assertEquals(6, product.getOnHand());    // 10 - 4
    }

    @Test
    @DisplayName("ship should reject amount <= 0")
    void testShipReservedRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> product.shipReserved(0));
    }

    @Test
    @DisplayName("ship should reject amount > reserved")
    void testShipReservedMoreThanReserved() {
        product.reserve(3);
        assertThrows(IllegalStateException.class,
                () -> product.shipReserved(5));
    }

    @Test
    @DisplayName("ship should reject when onHand not enough")
    void testShipReservedMoreThanOnHand() {
        product.reserve(8);
        product.removeDamaged(5);  // onHand=5, reserved=5
        assertThrows(IllegalStateException.class,
                () -> product.shipReserved(6));
    }

    // ---------------- isReorderNeeded Tests ----------------

    @Test
    @DisplayName("reorder needed when available < threshold")
    void testReorderNeededTrue() {
        product.reserve(6); // available = 4, threshold = 5
        assertTrue(product.isReorderNeeded());
    }

    @Test
    @DisplayName("reorder NOT needed when available >= threshold")
    void testReorderNeededFalse() {
        product.reserve(3); // available = 7 >= 5
        assertFalse(product.isReorderNeeded());
    }

// ---------------- updateReorderThreshold Tests ----------------

    @Test
    @DisplayName("update threshold change value when valid")
    void testUpdateReorderThresholdValid() {
        product.updateReorderThreshold(8);
        assertEquals(8, product.getReorderThreshold());
    }

    @Test
    @DisplayName("update threshold reject negative value")
    void testUpdateReorderThresholdNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> product.updateReorderThreshold(-1));
    }

    @Test
    @DisplayName("update threshold reject value > max capacity")
    void testUpdateReorderThresholdExceedsCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> product.updateReorderThreshold(100));
    }


// ---------------- updateMaxCapacity Tests ----------------

    @Test
    @DisplayName("update max capacity should change when valid")
    void testUpdateMaxCapacityValid() {
        product.updateMaxCapacity(60);
        assertEquals(60, product.getMaxCapacity());
    }

    @Test
    @DisplayName("update max capacity reject <= 0")
    void testUpdateMaxCapacityRejectZeroOrNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> product.updateMaxCapacity(0));
    }

    @Test
    @DisplayName("update max capacity reject < onHand")
    void testUpdateMaxCapacityRejectLessThanOnHand() {
        assertThrows(IllegalStateException.class,
                () -> product.updateMaxCapacity(5)); // onHand = 10
    }

    @Test
    @DisplayName("changeLocation should update the location when valid")
    void testChangeLocationValid() {
        product.changeLocation("RAMALLAH-A1");
        assertEquals("RAMALLAH-A1", product.getLocation());
    }

    @Test
    @Disabled("Future feature: auto-reorder integration not implemented yet")
    @DisplayName("future feature: auto reorder should create purchase order")
    void testAutoReorderFeature() {
        fail("Not implemented yet");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10})
    @DisplayName("addStock should work for different valid amounts")
    void testAddStockMultipleValues(int amount) {
        ProductStock ps = new ProductStock("P-1", "L1", 0, 0, 50);
        ps.addStock(amount);
        assertEquals(amount, ps.getOnHand());
    }


}
