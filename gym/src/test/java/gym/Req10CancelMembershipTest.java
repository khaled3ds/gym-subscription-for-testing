package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req10CancelMembershipTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { subscriber("a@mail.com"); assertTrue(gym.cancelMembership().contains("24")); }
        @Test void s2() { member("a@mail.com"); rejects("No active membership", () -> gym.cancelMembership()); }
    }

    @Nested
    class Branch {
        @Test void d1() { subscriber("a@mail.com"); assertTrue(gym.cancelMembership().contains("24")); }
        @Test void d2() { member("a@mail.com"); rejects("No active membership", () -> gym.cancelMembership()); }
    }
}
