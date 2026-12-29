package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req7PromoTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { assertTrue(gym.quote(1, "").contains("30")); }
        @Test void s2() { assertTrue(gym.quote(1, "SAVE10").contains("27")); }
        @Test void s3() { assertTrue(gym.quote(1, "STUDENT20").contains("24")); }
        @Test void s4() { rejects("Invalid promo code", () -> gym.quote(1, "FREE")); }
    }

    @Nested
    class Branch {
        @Test void d1() { assertTrue(gym.quote(1, "").contains("30")); }
        @Test void d2() { assertTrue(gym.quote(1, "SAVE10").contains("27")); }
        @Test void d3() { assertTrue(gym.quote(1, "STUDENT20").contains("24")); }
        @Test void d4() { rejects("Invalid promo code", () -> gym.quote(1, "FREE")); }
    }
}
