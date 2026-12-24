package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

@DisplayName("Business rules")
class RulesTest {
    @ParameterizedTest(name = "{0} months costs {1}")
    @CsvSource({"1,30", "2,60", "3,85.5", "5,142.5", "6,162", "11,297", "12,288"})
    void price(int months, double expected) {
        assertEquals(expected, Rules.price(months), 0.001);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 13})
    void invalidMonths(int months) {
        assertThrows(IllegalArgumentException.class, () -> Rules.price(months));
    }

    @ParameterizedTest
    @CsvSource({"'',100", "SAVE10,90", "STUDENT20,80"})
    void promo(String code, double expected) {
        assertEquals(expected, Rules.promo(100, code), 0.001);
    }

    @Test
    void invalidPromo() {
        assertThrows(IllegalArgumentException.class, () -> Rules.promo(100, "FREE"));
    }

    @Test
    void passwordBoundaries() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> Rules.password("a".repeat(7))),
            () -> assertDoesNotThrow(() -> Rules.password("a".repeat(8))),
            () -> assertDoesNotThrow(() -> Rules.password("a".repeat(20))),
            () -> assertThrows(IllegalArgumentException.class, () -> Rules.password("a".repeat(21))));
    }

    @ParameterizedTest
    @CsvSource({"-1,0", "0,0", "50,40", "100,80", "101,80"})
    void refund(long daysLeft, double expected) {
        assertEquals(expected, Rules.refund(100, daysLeft, 100), 0.001);
    }
}
