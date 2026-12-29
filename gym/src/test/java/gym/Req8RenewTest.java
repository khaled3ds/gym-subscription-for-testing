package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req8RenewTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { subscriber("a@mail.com"); assertEquals("Renewed until 2027-03-10", gym.renew(1)); }
        @Test void s2() { subscriber("a@mail.com"); rejects("Months must be 1-12", () -> gym.renew(0)); }
        @Test void s3() { member("a@mail.com"); rejects("No active membership", () -> gym.renew(1)); }
    }

    @Nested
    class Branch {
        @Test void d1() { subscriber("a@mail.com"); assertEquals("Renewed until 2027-03-10", gym.renew(1)); }
        @Test void d2() { subscriber("a@mail.com"); rejects("Months must be 1-12", () -> gym.renew(0)); }
        @Test void d3() { member("a@mail.com"); rejects("No active membership", () -> gym.renew(1)); }
        @Test void d4() { subscriber("a@mail.com"); rejects("Months must be 1-12", () -> gym.renew(20)); }
    }
}
