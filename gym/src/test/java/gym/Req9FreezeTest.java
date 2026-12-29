package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req9FreezeTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { subscriber("a@mail.com"); assertTrue(gym.freeze(10).contains("Frozen")); }
        @Test void s2() { subscriber("a@mail.com"); gym.freeze(10); rejects("Already frozen once", () -> gym.freeze(10)); }
        @Test void s3() { subscriber("a@mail.com"); rejects("Freeze days must be 7-60", () -> gym.freeze(2)); }
        @Test void s4() { member("a@mail.com"); rejects("No active membership", () -> gym.freeze(10)); }
    }

    @Nested
    class Branch {
        @Test void d1() { subscriber("a@mail.com"); assertTrue(gym.freeze(10).contains("Frozen")); }
        @Test void d2() { subscriber("a@mail.com"); gym.freeze(10); rejects("Already frozen once", () -> gym.freeze(10)); }
        @Test void d3() { subscriber("a@mail.com"); rejects("Freeze days must be 7-60", () -> gym.freeze(2)); }
        @Test void d4() { member("a@mail.com"); rejects("No active membership", () -> gym.freeze(10)); }
        @Test void d5() { subscriber("a@mail.com"); rejects("Freeze days must be 7-60", () -> gym.freeze(90)); }
    }
}
