package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req14BookTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { yoga(5); subscriber("a@mail.com"); assertTrue(gym.book(1).contains("BOOKED")); }
        @Test void s2() { yoga(5); subscriber("a@mail.com"); gym.book(1); rejects("Already booked", () -> gym.book(1)); }
        @Test void s3() { subscriber("a@mail.com"); rejects("Class not found", () -> gym.book(999)); }
        @Test void s4() { yoga(5); member("a@mail.com"); rejects("No active membership", () -> gym.book(1)); }
        @Test void s5() { fill(); subscriber("a@mail.com"); rejects("Class full, join the waitlist", () -> gym.book(1)); }
        @Test void s6() { yoga(5); subscriber("a@mail.com"); minutesBeforeStart(-1); rejects("Class already started", () -> gym.book(1)); }
    }

    @Nested
    class Branch {
        @Test void d1() { yoga(5); subscriber("a@mail.com"); assertTrue(gym.book(1).contains("BOOKED")); }
        @Test void d2() { yoga(5); subscriber("a@mail.com"); gym.book(1); rejects("Already booked", () -> gym.book(1)); }
        @Test void d3() { subscriber("a@mail.com"); rejects("Class not found", () -> gym.book(999)); }
        @Test void d4() { yoga(5); member("a@mail.com"); rejects("No active membership", () -> gym.book(1)); }
        @Test void d5() { fill(); subscriber("a@mail.com"); rejects("Class full, join the waitlist", () -> gym.book(1)); }
        @Test void d6() { yoga(5); subscriber("a@mail.com"); minutesBeforeStart(-1); rejects("Class already started", () -> gym.book(1)); }
    }
}
