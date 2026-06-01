import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShoppingCartTest {

    @Test
    public void testAddItem() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50);
        assertEquals(1, cart.getItemCount());
        assertEquals(50.0, cart.getTotal());
    }

    @Test
    public void testRemoveItem() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Pen", 5);
        boolean removed = cart.removeItem("Pen");

        assertTrue(removed);
        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.getTotal());
    }

    @Test
    public void testDiscountAboveThreshold() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Laptop Bag", 120);

        double discounted = cart.getTotalWithDiscount();

        assertEquals(108.0, discounted);
    }

    @Test
    public void testDiscountExactlyAtOneHundred_ShouldNotApplyDiscount() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Item1", 50.0);
        cart.addItem("Item2", 50.0);

        double discountedTotal = cart.getTotalWithDiscount();

        assertEquals(100.0, discountedTotal, 0.001);
    }

    @Test
    public void testDiscountAtBoundary() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("A", 40);
        cart.addItem("B", 60);

        double discounted = cart.getTotalWithDiscount();

        assertEquals(100.0, discounted);
    }

    @Test
    public void testDiscountBoundary_NinetyNinePointNinetyNine() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Item1", 99.99);

        assertEquals(99.99, cart.getTotalWithDiscount(), 0.001);
    }

    @Test
    public void testDiscountBoundary_OneHundredPointZeroOne() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Item1", 100.01);

        double expected = 100.01 * 0.9;
        assertEquals(expected, cart.getTotalWithDiscount(), 0.001);
    }


    @Test
    public void testEmptyCart_TotalShouldBeZero() {
        ShoppingCart cart = new ShoppingCart();
        assertEquals(0.0, cart.getTotal(), 0.001);
        assertEquals(0.0, cart.getTotalWithDiscount(), 0.001);
    }

    @Test
    public void testSingleItem_TotalShouldBeExact() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Single", 150.0);
        assertEquals(150.0, cart.getTotal(), 0.001);
        assertEquals(135.0, cart.getTotalWithDiscount(), 0.001);
    }

    @Test
    public void testDuplicateItemNames_ShouldOverwritePrice() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("SameName", 30.0);
        cart.addItem("SameName", 50.0);
        assertEquals(50.0, cart.getTotal(), 0.001);
        assertEquals(1, cart.getItemCount());
    }


    @Test
    public void testUpdateItemPrice_ShouldChangePrice() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50);
        cart.updateItemPrice("Book", 80);
        assertEquals(80.0, cart.getTotal());
    }

    @Test
    public void testUpdateItemPrice_ItemNotFound_ShouldDoNothing() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Notebook", 30);
        cart.updateItemPrice("Eraser", 5);
        assertEquals(30.0, cart.getTotal());
    }

    @Test
    public void testUpdateItemPrice_ZeroOrNegative_ShouldDoNothing() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50);

        cart.updateItemPrice("Book", 0);
        assertEquals(50.0, cart.getTotal());

        cart.updateItemPrice("Book", -10);
        assertEquals(50.0, cart.getTotal());
    }

    @Test
    public void testRemoveNonExistentItem_ShouldReturnFalse() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Pen", 5);

        boolean removed = cart.removeItem("NonExistentItem");

        assertFalse(removed);
    }

    @Test
    public void testLargeNumberOfItems() {
        ShoppingCart cart = new ShoppingCart();
        for (int i = 0; i < 1000; i++) {
            cart.addItem("Item" + i, 1.0);
        }
        assertEquals(1000.0, cart.getTotal(), 0.001);
        assertEquals(1000, cart.getItemCount());
    }
}