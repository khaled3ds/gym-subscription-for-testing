package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req6PriceTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { assertTrue(gym.quote(1, "").contains("30")); }
        @Test void s2() { assertTrue(gym.quote(4, "").contains("114")); }
        @Test void s3() { assertTrue(gym.quote(8, "").contains("216")); }
        @Test void s4() { assertTrue(gym.quote(12, "").contains("288")); }
        @Test void s5() { rejects("Months must be 1-12", () -> gym.quote(0, "")); }
    }

    @Nested
    class Branch {
        @Test void d1() { assertTrue(gym.quote(1, "").contains("30")); }
        @Test void d2() { assertTrue(gym.quote(4, "").contains("114")); }
        @Test void d3() { assertTrue(gym.quote(8, "").contains("216")); }
        @Test void d4() { assertTrue(gym.quote(12, "").contains("288")); }
        @Test void d5() { rejects("Months must be 1-12", () -> gym.quote(0, "")); }
        @Test void d6() { rejects("Months must be 1-12", () -> gym.quote(20, "")); }
    }
}
