package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req5BuyMembershipTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { member("a@mail.com"); assertTrue(gym.buy(1, "").contains("30")); }
        @Test void s2() { subscriber("a@mail.com"); rejects("Already active", () -> gym.buy(1, "")); }
        @Test void s3() { member("a@mail.com"); rejects("Months must be 1-12", () -> gym.buy(0, "")); }
        @Test void s4() { member("a@mail.com"); rejects("Invalid promo code", () -> gym.buy(1, "FREE")); }
        @Test void s5() { rejects("Please log in", () -> gym.buy(1, "")); }
    }

    @Nested
    class Branch {
        @Test void d1() { member("a@mail.com"); assertTrue(gym.buy(1, "").contains("30")); }
        @Test void d2() { subscriber("a@mail.com"); rejects("Already active", () -> gym.buy(1, "")); }
        @Test void d3() { member("a@mail.com"); rejects("Months must be 1-12", () -> gym.buy(0, "")); }
        @Test void d4() { member("a@mail.com"); rejects("Invalid promo code", () -> gym.buy(1, "FREE")); }
        @Test void d5() { rejects("Please log in", () -> gym.buy(1, "")); }
        @Test void d6() { member("a@mail.com"); rejects("Months must be 1-12", () -> gym.buy(20, "")); }
    }
}
