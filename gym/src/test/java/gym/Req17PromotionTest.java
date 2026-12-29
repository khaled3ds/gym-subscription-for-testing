package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req17PromotionTest extends ReqBase {
    String status(int member) {
        return (String) db.query("SELECT status FROM bookings WHERE member=?", member).get(0).get("status");
    }

    @Nested
    class Statement {
        @Test void s1() { fill(); int w = subscriber("w@mail.com"); gym.joinWaitlist(1); gym.login("f0@mail.com", PASS); gym.cancelBooking(1); assertEquals("BOOKED", status(w)); }
    }

    @Nested
    class Branch {
        @Test void d1() { fill(); int w = subscriber("w@mail.com"); gym.joinWaitlist(1); gym.login("f0@mail.com", PASS); gym.cancelBooking(1); assertEquals("BOOKED", status(w)); }
        @Test void d2() { fill(); int w = subscriber("w@mail.com"); gym.joinWaitlist(1); gym.cancelBooking(1); assertEquals("CANCELLED", status(w)); }
    }
}
