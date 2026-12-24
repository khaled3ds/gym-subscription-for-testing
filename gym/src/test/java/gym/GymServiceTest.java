package gym;

import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

@DisplayName("Gym service")
class GymServiceTest {
    static final String PASS = "Secret@123";

    /** A clock the tests can move. */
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
    void setUp() {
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
    /** Adds class 1 with the given capacity, starting at 14:00 (4 hours from now). */
    void yoga(int capacity) {
        admin();
        gym.addClass("Yoga", capacity, "2027-01-10 14:00");
    }
    void fillClass() {
        yoga(5);
        for (int i = 0; i < 5; i++) {
            subscriber("f" + i + "@mail.com");
            gym.book(1);
        }
    }

    @Nested
    @DisplayName("R1-R4 Accounts")
    class Accounts {
        @ParameterizedTest
        @ValueSource(ints = {16, 80})
        void validAge(int age) {
            assertEquals("Registration successful", gym.register("Sara", "s@mail.com", age, PASS));
        }

        @ParameterizedTest
        @ValueSource(ints = {15, 81})
        void invalidAge(int age) {
            rejects("Age must be 16-80", () -> gym.register("Sara", "s@mail.com", age, PASS));
        }

        @Test
        void badInput() {
            rejects("Name is required", () -> gym.register(" ", "s@mail.com", 20, PASS));
            rejects("Invalid email", () -> gym.register("Sara", "mail.com", 20, PASS));
            member("s@mail.com");
            rejects("Email already used", () -> gym.register("Sara", "s@mail.com", 20, PASS));
        }

        @Test
        void locksAfterThreeFailures() {
            member("s@mail.com");
            for (int i = 0; i < 3; i++) rejects("Wrong password", () -> gym.login("s@mail.com", "bad"));
            rejects("Account locked", () -> gym.login("s@mail.com", PASS));
            rejects("Unknown email", () -> gym.login("x@mail.com", PASS));
        }

        @Test
        void resetAndProfile() {
            rejects("Please log in", () -> gym.updateProfile("Sara", 20));
            member("s@mail.com");
            assertEquals("Profile updated", gym.updateProfile("Sara Ali", 30));
            assertEquals("Password changed", gym.resetPassword("s@mail.com", "NewPass@1"));
            assertDoesNotThrow(() -> gym.login("s@mail.com", "NewPass@1"));
            rejects("Unknown email", () -> gym.resetPassword("x@mail.com", "NewPass@1"));
        }
    }

    @Nested
    @DisplayName("R5-R10 Memberships")
    class Memberships {
        @Test
        void quoteBuyAndRenew() {
            assertTrue(gym.quote(1, "SAVE10").contains("27"));
            subscriber("s@mail.com");
            rejects("Already active", () -> gym.buy(1, ""));
            assertEquals("Renewed until 2027-03-10", gym.renew(1));
        }

        @ParameterizedTest
        @ValueSource(ints = {7, 60})
        void validFreeze(int days) {
            subscriber("s@mail.com");
            assertTrue(gym.freeze(days).startsWith("Frozen"));
            rejects("Already frozen once", () -> gym.freeze(days));
        }

        @ParameterizedTest
        @ValueSource(ints = {6, 61})
        void invalidFreeze(int days) {
            subscriber("s@mail.com");
            rejects("Freeze days must be 7-60", () -> gym.freeze(days));
        }

        @Test
        void cancel() {
            member("s@mail.com");
            rejects("No active membership", gym::cancelMembership);
            gym.buy(1, "");
            assertTrue(gym.cancelMembership().contains("24"));
        }
    }

    @Nested
    @DisplayName("R11-R13 Classes")
    class Classes {
        @ParameterizedTest
        @ValueSource(ints = {4, 31})
        void invalidCapacity(int capacity) {
            admin();
            rejects("Capacity must be 5-30", () -> gym.addClass("Yoga", capacity, "2027-01-11 10:00"));
        }

        @ParameterizedTest
        @ValueSource(ints = {5, 30})
        void validCapacity(int capacity) {
            admin();
            assertEquals("Class added", gym.addClass("Yoga", capacity, "2027-01-11 10:00"));
        }

        @Test
        void addRules() {
            rejects("Admin only", () -> gym.addClass("Yoga", 5, "2027-01-11 10:00"));
            admin();
            rejects("Name is required", () -> gym.addClass("", 5, "2027-01-11 10:00"));
            rejects("Start must be in the future", () -> gym.addClass("Yoga", 5, "2027-01-09 10:00"));
        }

        @Test
        void editSearchAndCancel() {
            yoga(5);
            assertTrue(gym.search("Yo").contains("Yoga"));
            assertEquals("Class updated", gym.editClass(1, 6, "2027-01-11 10:00"));
            rejects("Class not found", () -> gym.editClass(9, 6, "2027-01-11 10:00"));
            assertEquals("Class cancelled", gym.cancelClass(1));
            assertEquals("No classes found", gym.search("Yo"));
            rejects("Class not found", () -> gym.cancelClass(1));
        }

        @Test
        void editWithBookingsAndWaitlist() {
            fillClass();
            subscriber("w@mail.com");
            gym.joinWaitlist(1);
            admin();
            gym.editClass(1, 6, "2027-01-10 14:00");
            gym.login("w@mail.com", PASS);
            rejects("Already booked", () -> gym.book(1));
            admin();
            rejects("Capacity below current bookings", () -> gym.editClass(1, 5, "2027-01-10 14:00"));
        }
    }

    @Nested
    @DisplayName("R14-R17 Bookings")
    class Bookings {
        @Test
        void bookOnce() {
            yoga(5);
            subscriber("s@mail.com");
            assertTrue(gym.book(1).startsWith("BOOKED"));
            rejects("Already booked", () -> gym.book(1));
            rejects("Already booked", () -> gym.joinWaitlist(1));
        }

        @Test
        void noWaitlistWhenFree() {
            yoga(5);
            subscriber("s@mail.com");
            rejects("Class has free places", () -> gym.joinWaitlist(1));
            rejects("No booking", () -> gym.cancelBooking(1));
            clock.now = clock.now.plus(Duration.ofHours(4));
            rejects("Class already started", () -> gym.book(1));
            rejects("Class already started", () -> gym.joinWaitlist(1));
        }

        @Test
        void waitlistLimit() {
            fillClass();
            for (int i = 0; i < 10; i++) {
                subscriber("w" + i + "@mail.com");
                assertTrue(gym.joinWaitlist(1).startsWith("WAIT"));
                rejects("Already booked", () -> gym.book(1));
            }
            subscriber("last@mail.com");
            rejects("Class full, join the waitlist", () -> gym.book(1));
            rejects("Waitlist full", () -> gym.joinWaitlist(1));
        }

        @Test
        void cancellingPromotesFirstWaiting() {
            fillClass();
            int waiting = subscriber("w@mail.com");
            gym.joinWaitlist(1);
            gym.login("f0@mail.com", PASS);
            gym.cancelBooking(1);
            var row = db.query("SELECT status FROM bookings WHERE member=?", waiting).get(0);
            assertEquals("BOOKED", row.get("status"));
        }

        @Test
        void waitingMemberCanCancelLate() {
            fillClass();
            subscriber("w@mail.com");
            gym.joinWaitlist(1);
            clock.now = clock.now.plus(Duration.ofHours(3));
            assertEquals("Booking cancelled", gym.cancelBooking(1));
        }

        @ParameterizedTest
        @CsvSource({"120,true", "119,false"})
        void cancellationDeadline(int minutesBefore, boolean allowed) {
            yoga(5);
            subscriber("s@mail.com");
            gym.book(1);
            clock.now = Instant.parse("2027-01-10T14:00:00Z").minusSeconds(minutesBefore * 60L);
            if (allowed) assertEquals("Booking cancelled", gym.cancelBooking(1));
            else rejects("Too late to cancel", () -> gym.cancelBooking(1));
        }
    }

    @Nested
    @DisplayName("R18-R20 Attendance")
    class Attendance {
        int id;

        @BeforeEach
        void bookClass() {
            yoga(5);
            id = subscriber("s@mail.com");
            gym.book(1);
        }

        void minutesBeforeStart(int minutes) {
            clock.now = Instant.parse("2027-01-10T14:00:00Z").minusSeconds(minutes * 60L);
        }

        @ParameterizedTest
        @ValueSource(ints = {30, -15})
        void checkInThenRate(int minutes) {
            rejects("Attend the class first", () -> gym.rate(1, 5));
            minutesBeforeStart(minutes);
            admin();
            assertEquals("Checked in", gym.checkIn(id, 1));
            rejects("No booking", () -> gym.checkIn(id, 1));
            gym.login("s@mail.com", PASS);
            rejects("Rating must be 1-5", () -> gym.rate(1, 0));
            rejects("Rating must be 1-5", () -> gym.rate(1, 6));
            assertEquals("Thanks for rating", gym.rate(1, 1));
            assertEquals("Thanks for rating", gym.rate(1, 5));
        }

        @ParameterizedTest
        @ValueSource(ints = {31, -16})
        void checkInOutsideWindow(int minutes) {
            minutesBeforeStart(minutes);
            admin();
            rejects("Minutes before start must be -15-30", () -> gym.checkIn(id, 1));
        }

        @Test
        void noShowFee() {
            admin();
            minutesBeforeStart(-15);
            rejects("Too early", () -> gym.noShow(id, 1));
            minutesBeforeStart(-16);
            assertTrue(gym.noShow(id, 1).contains("5"));
            assertEquals(1, db.query("SELECT * FROM fees").size());
        }
    }
}
