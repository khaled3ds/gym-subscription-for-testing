package gym;

import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.function.Executable;

/** Shared setup for the requirement tests. */
abstract class ReqBase {
    static final String PASS = "Secret@123";
    static final String FUTURE = "2027-01-11 10:00";
    static final String PAST = "2027-01-09 10:00";

    static class TestClock extends Clock {
        Instant now = Instant.parse("2027-01-10T10:00:00Z");
        public Instant instant() { return now; }
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId z) { return this; }
    }

    TestClock clock;
    Db db;
    GymService gym;

    @BeforeEach
    void start() {
        clock = new TestClock();
        db = new Db("jdbc:sqlite::memory:");
        gym = new GymService(db, clock);
    }

    static void rejects(String message, Executable action) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, action).getMessage());
    }
    void admin() { gym.login("admin@gym.com", "Admin@123"); }
    int member(String email) {
        gym.register("Sara", email, 20, PASS);
        gym.login(email, PASS);
        return ((Number) db.query("SELECT id FROM members WHERE email=?", email).get(0).get("id")).intValue();
    }
    int subscriber(String email) {
        int id = member(email);
        gym.buy(1, "");
        return id;
    }
    /** Class 1, starting at 14:00 (4 hours from now). */
    void yoga(int capacity) {
        admin();
        gym.addClass("Yoga", capacity, "2027-01-10 14:00");
    }
    void fill() {
        yoga(5);
        for (int i = 0; i < 5; i++) {
            subscriber("f" + i + "@mail.com");
            gym.book(1);
        }
    }
    void minutesBeforeStart(int minutes) {
        clock.now = Instant.parse("2027-01-10T14:00:00Z").minusSeconds(minutes * 60L);
    }
}
