package gym;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Clock;
import org.junit.jupiter.api.*;

class Req1RegisterTest {
    GymService gym;

    @BeforeEach
    void setUp() {
        gym = new GymService(new Db("jdbc:sqlite::memory:"), Clock.systemUTC());
    }

    String register(String name, String email, int age, String pass) {
        return gym.register(name, email, age, pass);
    }

    void rejects(String name, String email, int age, String pass) {
        assertThrows(IllegalArgumentException.class, () -> register(name, email, age, pass));
    }

    @Nested
    class Statement {
        @Test void s1() { assertEquals("Registration successful", register("Sara", "s@mail.com", 20, "Secret@123")); }
        @Test void s2() { rejects("Sara", "s@mail.com", 15, "Secret@123"); }
        @Test void s3() { rejects("", "s@mail.com", 20, "Secret@123"); }
    }

    @Nested
    class Branch {
        @Test void d1() { assertEquals("Registration successful", register("Sara", "s@mail.com", 20, "Secret@123")); }
        @Test void d2() { rejects("", "s@mail.com", 20, "Secret@123"); }
        @Test void d3() { rejects("Sara", "saramail.com", 20, "Secret@123"); }
        @Test void d4() { rejects("Sara", "s@mail.com", 15, "Secret@123"); }
        @Test void d5() { rejects("Sara", "s@mail.com", 20, "abc"); }
        @Test void d6() {
            register("Sara", "s@mail.com", 20, "Secret@123");
            rejects("Sara", "s@mail.com", 20, "Secret@123");
        }
        @Test void d7() { rejects("Sara", "s@mail.com", 81, "Secret@123"); }
    }
}