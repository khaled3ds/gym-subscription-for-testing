package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req3ResetPasswordTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { member("a@mail.com"); assertEquals("Password changed", gym.resetPassword("a@mail.com", "NewPass@1")); }
        @Test void s2() { rejects("Password length must be 8-20", () -> gym.resetPassword("a@mail.com", "abc")); }
        @Test void s3() { rejects("Unknown email", () -> gym.resetPassword("x@mail.com", "NewPass@1")); }
    }

    @Nested
    class Branch {
        @Test void d1() { member("a@mail.com"); assertEquals("Password changed", gym.resetPassword("a@mail.com", "NewPass@1")); }
        @Test void d2() { rejects("Password length must be 8-20", () -> gym.resetPassword("a@mail.com", "abc")); }
        @Test void d3() { rejects("Unknown email", () -> gym.resetPassword("x@mail.com", "NewPass@1")); }
        @Test void d4() { rejects("Password length must be 8-20", () -> gym.resetPassword("a@mail.com", "a".repeat(21))); }
    }
}
