package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req19NoShowTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(-20); admin(); assertTrue(gym.noShow(id, 1).contains("fee")); }
        @Test void s2() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); admin(); rejects("Too early", () -> gym.noShow(id, 1)); }
        @Test void s3() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(-20); admin(); gym.noShow(id, 1); rejects("No booking", () -> gym.noShow(id, 1)); }
        @Test void s4() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); rejects("Admin only", () -> gym.noShow(id, 1)); }
    }

    @Nested
    class Branch {
        @Test void d1() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(-20); admin(); assertTrue(gym.noShow(id, 1).contains("fee")); }
        @Test void d2() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); admin(); rejects("Too early", () -> gym.noShow(id, 1)); }
        @Test void d3() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(-20); admin(); gym.noShow(id, 1); rejects("No booking", () -> gym.noShow(id, 1)); }
        @Test void d4() { yoga(5); int id = subscriber("a@mail.com"); gym.book(1); rejects("Admin only", () -> gym.noShow(id, 1)); }
    }
}
