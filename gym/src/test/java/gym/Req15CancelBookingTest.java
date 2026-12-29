package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req15CancelBookingTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { yoga(5); subscriber("a@mail.com"); gym.book(1); assertEquals("Booking cancelled", gym.cancelBooking(1)); }
        @Test void s2() { yoga(5); subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(60); rejects("Too late to cancel", () -> gym.cancelBooking(1)); }
        @Test void s3() { yoga(5); subscriber("a@mail.com"); rejects("No booking", () -> gym.cancelBooking(1)); }
        @Test void s4() { subscriber("a@mail.com"); rejects("Class not found", () -> gym.cancelBooking(999)); }
    }

    @Nested
    class Branch {
        @Test void d1() { yoga(5); subscriber("a@mail.com"); gym.book(1); assertEquals("Booking cancelled", gym.cancelBooking(1)); }
        @Test void d2() { yoga(5); subscriber("a@mail.com"); gym.book(1); minutesBeforeStart(60); rejects("Too late to cancel", () -> gym.cancelBooking(1)); }
        @Test void d3() { yoga(5); subscriber("a@mail.com"); rejects("No booking", () -> gym.cancelBooking(1)); }
        @Test void d4() { subscriber("a@mail.com"); rejects("Class not found", () -> gym.cancelBooking(999)); }
        @Test void d5() { fill(); subscriber("a@mail.com"); gym.joinWaitlist(1); minutesBeforeStart(60); assertEquals("Booking cancelled", gym.cancelBooking(1)); }
    }
}
