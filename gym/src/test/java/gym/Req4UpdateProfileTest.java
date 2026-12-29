package gym;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class Req4UpdateProfileTest extends ReqBase {
    @Nested
    class Statement {
        @Test void s1() { member("a@mail.com"); assertEquals("Profile updated", gym.updateProfile("Sara Ali", 25)); }
        @Test void s2() { member("a@mail.com"); rejects("Name is required", () -> gym.updateProfile("", 25)); }
        @Test void s3() { member("a@mail.com"); rejects("Age must be 16-80", () -> gym.updateProfile("Sara", 10)); }
        @Test void s4() { rejects("Please log in", () -> gym.updateProfile("Sara", 25)); }
    }

    @Nested
    class Branch {
        @Test void d1() { member("a@mail.com"); assertEquals("Profile updated", gym.updateProfile("Sara Ali", 25)); }
        @Test void d2() { member("a@mail.com"); rejects("Name is required", () -> gym.updateProfile("", 25)); }
        @Test void d3() { member("a@mail.com"); rejects("Age must be 16-80", () -> gym.updateProfile("Sara", 10)); }
        @Test void d4() { rejects("Please log in", () -> gym.updateProfile("Sara", 25)); }
        @Test void d5() { member("a@mail.com"); rejects("Age must be 16-80", () -> gym.updateProfile("Sara", 90)); }

    }
}
