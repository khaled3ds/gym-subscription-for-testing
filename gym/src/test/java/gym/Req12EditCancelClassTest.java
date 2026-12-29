package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req12EditCancelClassTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { yoga(10); assertEquals("Class updated", gym.editClass(1, 10, FUTURE)); }
        @Test void s2() { admin(); rejects("Class not found", () -> gym.editClass(999, 10, FUTURE)); }
        @Test void s3() { yoga(10); rejects("Capacity must be 5-30", () -> gym.editClass(1, 2, FUTURE)); }
        @Test void s4() { yoga(10); assertEquals("Class cancelled", gym.cancelClass(1)); }
        @Test void s5() { yoga(10); member("a@mail.com"); rejects("Admin only", () -> gym.editClass(1, 10, FUTURE)); }
        @Test void s6() { yoga(6); for (int i = 0; i < 6; i++) { subscriber("m" + i + "@mail.com"); gym.book(1); } admin(); rejects("Capacity below current bookings", () -> gym.editClass(1, 5, FUTURE)); }
    }

    @Nested
    class Branch {
        @Test void d1() { yoga(10); assertEquals("Class updated", gym.editClass(1, 10, FUTURE)); }
        @Test void d2() { admin(); rejects("Class not found", () -> gym.editClass(999, 10, FUTURE)); }
        @Test void d3() { yoga(10); rejects("Capacity must be 5-30", () -> gym.editClass(1, 2, FUTURE)); }
        @Test void d4() { yoga(10); rejects("Start must be in the future", () -> gym.editClass(1, 10, PAST)); }
        @Test void d5() { yoga(10); assertEquals("Class cancelled", gym.cancelClass(1)); }
        @Test void d6() { yoga(10); gym.cancelClass(1); rejects("Class not found", () -> gym.cancelClass(1)); }
        @Test void d7() { yoga(10); member("a@mail.com"); rejects("Admin only", () -> gym.editClass(1, 10, FUTURE)); }
        @Test void d8() { yoga(6); for (int i = 0; i < 6; i++) { subscriber("m" + i + "@mail.com"); gym.book(1); } admin(); rejects("Capacity below current bookings", () -> gym.editClass(1, 5, FUTURE)); }
    }
}
