package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req16WaitlistTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { fill(); subscriber("a@mail.com"); assertTrue(gym.joinWaitlist(1).contains("WAIT")); }
        @Test void s2() { fill(); subscriber("a@mail.com"); gym.joinWaitlist(1); rejects("Already booked", () -> gym.joinWaitlist(1)); }
        @Test void s3() { yoga(5); subscriber("a@mail.com"); rejects("Class has free places", () -> gym.joinWaitlist(1)); }
        @Test void s4() { subscriber("a@mail.com"); rejects("Class not found", () -> gym.joinWaitlist(999)); }
        @Test void s5() { fill(); member("a@mail.com"); rejects("No active membership", () -> gym.joinWaitlist(1)); }
        @Test void s6() { fill(); subscriber("a@mail.com"); minutesBeforeStart(-1); rejects("Class already started", () -> gym.joinWaitlist(1)); }
        @Test void s7() { fill(); for (int i = 0; i < 10; i++) { subscriber("w" + i + "@mail.com"); gym.joinWaitlist(1); } subscriber("a@mail.com"); rejects("Waitlist full", () -> gym.joinWaitlist(1)); }
    }

    @Nested
    class Branch {
        @Test void d1() { fill(); subscriber("a@mail.com"); assertTrue(gym.joinWaitlist(1).contains("WAIT")); }
        @Test void d2() { fill(); subscriber("a@mail.com"); gym.joinWaitlist(1); rejects("Already booked", () -> gym.joinWaitlist(1)); }
        @Test void d3() { yoga(5); subscriber("a@mail.com"); rejects("Class has free places", () -> gym.joinWaitlist(1)); }
        @Test void d4() { subscriber("a@mail.com"); rejects("Class not found", () -> gym.joinWaitlist(999)); }
        @Test void d5() { fill(); member("a@mail.com"); rejects("No active membership", () -> gym.joinWaitlist(1)); }
        @Test void d6() { fill(); subscriber("a@mail.com"); minutesBeforeStart(-1); rejects("Class already started", () -> gym.joinWaitlist(1)); }
        @Test void d7() { fill(); for (int i = 0; i < 10; i++) { subscriber("w" + i + "@mail.com"); gym.joinWaitlist(1); } subscriber("a@mail.com"); rejects("Waitlist full", () -> gym.joinWaitlist(1)); }
    }
}
