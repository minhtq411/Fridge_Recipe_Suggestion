import fridge.Unit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UnitTest {

    @Test
    public void changeMass() {
        Unit kilogram = Unit.KG;
        assertEquals(Unit.UnitType.MASS, kilogram.getType());
        assertEquals(1000.0, kilogram.getToBase());

        Unit milligram = Unit.MG;
        assertEquals(Unit.UnitType.MASS, milligram.getType());
        assertEquals(0.001, milligram.getToBase());
    }

    @Test
    public void changeVolume() {
        Unit litres = Unit.L;
        assertEquals(Unit.UnitType.VOLUME, litres.getType());
        assertEquals(1000.0, litres.getToBase());
    }

    @Test
    public void changeCount() {
        Unit count = Unit.DOZEN;
        assertEquals(Unit.UnitType.COUNT, count.getType());
        assertEquals(12, count.getToBase());
    }
}
