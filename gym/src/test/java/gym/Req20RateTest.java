package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req20RateTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(20); admin(); gym.checkIn(id, 1); gym.login("a@mail.com", PASS); assertEquals("Thanks for rating", gym.rate(1, 4)); }
        @Test void s2() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(20); admin(); gym.checkIn(id, 1); gym.login("a@mail.com", PASS); rejects("Rating must be 1-5", () -> gym.rate(1, -3)); }
        @Test void s3() { yoga(5); subscriber("a@mail.com"); gym.book(1); rejects("Attend the class first", () -> gym.rate(1, 4)); }
    }

    @Nested
    class Branch {
        @Test void d1() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(20); admin(); gym.checkIn(id, 1); gym.login("a@mail.com", PASS); assertEquals("Thanks for rating", gym.rate(1, 4)); }
        @Test void d2() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(20); admin(); gym.checkIn(id, 1); gym.login("a@mail.com", PASS); rejects("Rating must be 1-5", () -> gym.rate(1, -3)); }
        @Test void d3() { yoga(5); subscriber("a@mail.com"); gym.book(1); rejects("Attend the class first", () -> gym.rate(1, 4)); }
        @Test void d4() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(20); admin(); gym.checkIn(id, 1); gym.login("a@mail.com", PASS); rejects("Rating must be 1-5", () -> gym.rate(1, 9)); }
    }
}
