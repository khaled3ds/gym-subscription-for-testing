package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req2LoginTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { member("a@mail.com"); assertEquals("Welcome Sara (MEMBER)", gym.login("a@mail.com", PASS)); }
        @Test void s2() { member("a@mail.com"); rejects("Wrong password", () -> gym.login("a@mail.com", "bad")); }
        @Test void s3() { rejects("Unknown email", () -> gym.login("x@mail.com", PASS)); }
    }

    @Nested
    class Branch {
        @Test void d1() { member("a@mail.com"); assertEquals("Welcome Sara (MEMBER)", gym.login("a@mail.com", PASS)); }
        @Test void d2() { rejects("Unknown email", () -> gym.login("x@mail.com", PASS)); }
        @Test void d3() { member("a@mail.com"); rejects("Wrong password", () -> gym.login("a@mail.com", "bad")); }
        @Test void d4() { member("a@mail.com"); for (int i = 0; i < 3; i++) rejects("Wrong password", () -> gym.login("a@mail.com", "bad")); rejects("Account locked", () -> gym.login("a@mail.com", PASS)); }
    }
}
