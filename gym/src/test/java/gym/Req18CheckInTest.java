package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req18CheckInTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(20); admin(); assertEquals("Checked in", gym.checkIn(id, 1)); }
        @Test void s2() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(60); admin(); rejects("Minutes before start must be -15-30", () -> gym.checkIn(id, 1)); }
        @Test void s3() { yoga(5); minutesBeforeStart(20); admin(); rejects("No booking", () -> gym.checkIn(999, 1)); }
        @Test void s4() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); rejects("Admin only", () -> gym.checkIn(id, 1)); }
    }

    @Nested
    class Branch {
        @Test void d1() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(20); admin(); assertEquals("Checked in", gym.checkIn(id, 1)); }
        @Test void d2() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(60); admin(); rejects("Minutes before start must be -15-30", () -> gym.checkIn(id, 1)); }
        @Test void d3() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(-20); admin(); rejects("Minutes before start must be -15-30", () -> gym.checkIn(id, 1)); }
        @Test void d4() { yoga(5); minutesBeforeStart(20); admin(); rejects("No booking", () -> gym.checkIn(999, 1)); }
        @Test void d5() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); rejects("Admin only", () -> gym.checkIn(id, 1)); }
    }
}
