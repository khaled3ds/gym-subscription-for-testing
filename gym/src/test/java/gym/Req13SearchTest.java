package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req13SearchTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { yoga(10); assertTrue(gym.search("Yoga").contains("Yoga")); }
        @Test void s2() { yoga(10); assertEquals("No classes found", gym.search("zzz")); }
    }

    @Nested
    class Branch {
        @Test void d1() { yoga(10); assertTrue(gym.search("Yoga").contains("Yoga")); }
        @Test void d2() { yoga(10); assertEquals("No classes found", gym.search("zzz")); }
    }
}
