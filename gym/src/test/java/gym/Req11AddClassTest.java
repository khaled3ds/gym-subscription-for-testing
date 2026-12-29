package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req11AddClassTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { admin(); assertEquals("Class added", gym.addClass("Yoga", 10, FUTURE)); }
        @Test void s2() { admin(); rejects("Name is required", () -> gym.addClass("", 10, FUTURE)); }
        @Test void s3() { admin(); rejects("Capacity must be 5-30", () -> gym.addClass("Yoga", 2, FUTURE)); }
        @Test void s4() { admin(); rejects("Start must be in the future", () -> gym.addClass("Yoga", 10, PAST)); }
        @Test void s5() { member("a@mail.com"); rejects("Admin only", () -> gym.addClass("Yoga", 10, FUTURE)); }
    }

    @Nested
    class Branch {
        @Test void d1() { admin(); assertEquals("Class added", gym.addClass("Yoga", 10, FUTURE)); }
        @Test void d2() { admin(); rejects("Name is required", () -> gym.addClass("", 10, FUTURE)); }
        @Test void d3() { admin(); rejects("Capacity must be 5-30", () -> gym.addClass("Yoga", 2, FUTURE)); }
        @Test void d4() { admin(); rejects("Start must be in the future", () -> gym.addClass("Yoga", 10, PAST)); }
        @Test void d5() { member("a@mail.com"); rejects("Admin only", () -> gym.addClass("Yoga", 10, FUTURE)); }
        @Test void d6() { admin(); rejects("Capacity must be 5-30", () -> gym.addClass("Yoga", 50, FUTURE)); }
    }
}
