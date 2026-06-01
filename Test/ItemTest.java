import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    @Test
    public void testItemConstructorAndGetters() {
        Item item = new Item("Laptop", 1200.0);

        assertEquals("Laptop", item.getName());
        assertEquals(1200.0, item.getPrice(), 0.001);
    }
}