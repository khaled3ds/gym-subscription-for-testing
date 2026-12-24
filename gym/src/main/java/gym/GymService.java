package gym;

import static gym.Rules.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class GymService {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Db db;
    private final Clock clock;
    private Integer userId;
    private String role;

    public GymService(Db db, Clock clock) {
        this.db = db;
        this.clock = clock;
        db.run("INSERT OR IGNORE INTO members(name,email,age,pass,role) VALUES('Admin','admin@gym.com',30,?,'ADMIN')", hash("Admin@123"));
    }

    // 1-4: accounts
    public String register(String name, String email, int age, String password) {
        require(!name.isBlank(), "Name is required");
        require(email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"), "Invalid email");
        range(age, 16, 80, "Age");
        password(password);
        require(db.query("SELECT id FROM members WHERE email=?", email).isEmpty(), "Email already used");
        db.run("INSERT INTO members(name,email,age,pass,role) VALUES(?,?,?,?,'MEMBER')", name, email, age, hash(password));
        return "Registration successful";
    }

    public String login(String email, String password) {
        userId = null;
        role = null;
        var m = one("SELECT * FROM members WHERE email=?", "Unknown email", email);
        require(num(m, "fails") < MAX_FAILS, "Account locked");
        if (!m.get("pass").equals(hash(password))) {
            db.run("UPDATE members SET fails=fails+1 WHERE email=?", email);
            throw new IllegalArgumentException("Wrong password");
        }
        db.run("UPDATE members SET fails=0 WHERE email=?", email);
        userId = num(m, "id");
        role = (String) m.get("role");
        return "Welcome " + m.get("name") + " (" + role + ")";
    }

    // Demo only: a real system would verify the email first
    public String resetPassword(String email, String newPassword) {
        password(newPassword);
        require(db.run("UPDATE members SET pass=?, fails=0 WHERE email=?", hash(newPassword), email) == 1, "Unknown email");
        return "Password changed";
    }

    public String updateProfile(String name, int age) {
        require(!name.isBlank(), "Name is required");
        range(age, 16, 80, "Age");
        db.run("UPDATE members SET name=?, age=? WHERE id=?", name, age, user());
        return "Profile updated";
    }

    // 5-10: memberships
    public String quote(int months, String promoCode) {
        return String.format("Price: %.2f JOD", promo(price(months), promoCode));
    }

    public String buy(int months, String promoCode) {
        require(db.query("SELECT * FROM memberships WHERE member=? AND finish>?", user(), today().toString()).isEmpty(), "Already active");
        double paid = promo(price(months), promoCode);
        db.run("INSERT OR REPLACE INTO memberships(member,start,finish,paid) VALUES(?,?,?,?)",
                user(), today().toString(), today().plusMonths(months).toString(), paid);
        return String.format("Membership active, paid %.2f JOD", paid);
    }

    public String renew(int months) {
        var m = membership();
        LocalDate finish = date(m, "finish").plusMonths(months);
        db.run("UPDATE memberships SET finish=?, paid=paid+? WHERE member=?", finish.toString(), price(months), user());
        return "Renewed until " + finish;
    }

    public String freeze(int days) {
        var m = membership();
        range(days, 7, 60, "Freeze days");
        require(num(m, "frozen") == 0, "Already frozen once");
        LocalDate finish = date(m, "finish").plusDays(days);
        db.run("UPDATE memberships SET finish=?, frozen=? WHERE member=?", finish.toString(), days, user());
        return "Frozen; new end date " + finish;
    }

    public String cancelMembership() {
        var m = membership();
        double back = refund(((Number) m.get("paid")).doubleValue(),
                ChronoUnit.DAYS.between(today(), date(m, "finish")),
                ChronoUnit.DAYS.between(date(m, "start"), date(m, "finish")));
        db.run("DELETE FROM memberships WHERE member=?", user());
        return String.format("Cancelled, refund %.2f JOD", back);
    }

    // 11-13: classes
    public String addClass(String name, int capacity, String start) {
        admin();
        require(!name.isBlank(), "Name is required");
        range(capacity, 5, 30, "Capacity");
        db.run("INSERT INTO classes(name,capacity,start) VALUES(?,?,?)", name, capacity, future(start));
        return "Class added";
    }

    public String editClass(int id, int capacity, String start) {
        admin();
        range(capacity, 5, 30, "Capacity");
        require(capacity >= count(id, "BOOKED"), "Capacity below current bookings");
        require(db.run("UPDATE classes SET capacity=?, start=? WHERE id=? AND cancelled=0", capacity, future(start), id) == 1, "Class not found");
        while (count(id, "WAIT") > 0 && count(id, "BOOKED") < capacity) promote(id);
        return "Class updated";
    }

    public String cancelClass(int id) {
        admin();
        require(db.run("UPDATE classes SET cancelled=1 WHERE id=? AND cancelled=0", id) == 1, "Class not found");
        db.run("UPDATE bookings SET status='CANCELLED' WHERE class=?", id);
        return "Class cancelled";
    }

    public String search(String text) {
        var rows = db.query("SELECT id,name,start,capacity FROM classes WHERE cancelled=0 AND name LIKE ? ORDER BY start", "%" + text + "%");
        return rows.isEmpty() ? "No classes found" : String.join("\n", rows.stream().map(Object::toString).toList());
    }

    // 14-17: bookings
    public String book(int classId) {
        var c = gymClass(classId);
        membership();
        require(time(c).isAfter(now()), "Class already started");
        require(!hasBooking(classId, "BOOKED") && !hasBooking(classId, "WAIT"), "Already booked");
        require(count(classId, "BOOKED") < num(c, "capacity"), "Class full, join the waitlist");
        return addBooking(classId, "BOOKED");
    }

    public String joinWaitlist(int classId) {
        var c = gymClass(classId);
        membership();
        require(time(c).isAfter(now()), "Class already started");
        require(!hasBooking(classId, "BOOKED") && !hasBooking(classId, "WAIT"), "Already booked");
        require(count(classId, "BOOKED") >= num(c, "capacity"), "Class has free places");
        require(count(classId, "WAIT") < MAX_WAITLIST, "Waitlist full");
        return addBooking(classId, "WAIT");
    }

    public String cancelBooking(int classId) {
        var c = gymClass(classId);
        boolean booked = hasBooking(classId, "BOOKED");
        require(booked || hasBooking(classId, "WAIT"), "No booking");
        require(!booked || Duration.between(now(), time(c)).toMinutes() >= CANCEL_HOURS * 60, "Too late to cancel");
        db.run("UPDATE bookings SET status='CANCELLED' WHERE class=? AND member=? AND status IN ('BOOKED','WAIT')", classId, user());
        if (booked) promote(classId);
        return "Booking cancelled";
    }

    private void promote(int classId) {
        db.run("UPDATE bookings SET status='BOOKED' WHERE id=(SELECT MIN(id) FROM bookings WHERE class=? AND status='WAIT')", classId);
    }

    // 18-20: attendance
    public String checkIn(int memberId, int classId) {
        admin();
        long minutes = Duration.between(now(), time(gymClass(classId))).toMinutes();
        range(minutes, -15, 30, "Minutes before start");
        return mark(memberId, classId, "ATTENDED", "Checked in");
    }

    public String noShow(int memberId, int classId) {
        admin();
        require(Duration.between(time(gymClass(classId)), now()).toMinutes() > 15, "Too early");
        String result = mark(memberId, classId, "NOSHOW", "No-show fee charged: " + NO_SHOW_FEE + " JOD");
        db.run("INSERT INTO fees VALUES(?,?)", memberId, NO_SHOW_FEE);
        return result;
    }

    public String rate(int classId, int stars) {
        range(stars, 1, 5, "Rating");
        require(db.run("UPDATE bookings SET rating=? WHERE class=? AND member=? AND status='ATTENDED'", stars, classId, user()) > 0, "Attend the class first");
        return "Thanks for rating";
    }

    // helpers
    private String mark(int member, int classId, String status, String message) {
        require(db.run("UPDATE bookings SET status=? WHERE member=? AND class=? AND status='BOOKED'", status, member, classId) == 1, "No booking");
        return message;
    }
    private String addBooking(int classId, String status) {
        db.run("INSERT INTO bookings(member,class,status) VALUES(?,?,?)", user(), classId, status);
        return status + " (your member id: " + userId + ")";
    }
    private boolean hasBooking(int classId, String status) {
        return !db.query("SELECT id FROM bookings WHERE class=? AND member=? AND status=?", classId, user(), status).isEmpty();
    }
    private int count(int classId, String status) {
        return num(db.query("SELECT COUNT(*) n FROM bookings WHERE class=? AND status=?", classId, status).get(0), "n");
    }
    private Map<String, Object> one(String sql, String error, Object... args) {
        var rows = db.query(sql, args);
        require(!rows.isEmpty(), error);
        return rows.get(0);
    }
    private Map<String, Object> membership() {
        return one("SELECT * FROM memberships WHERE member=? AND finish>?", "No active membership", user(), today().toString());
    }
    private Map<String, Object> gymClass(int id) {
        return one("SELECT * FROM classes WHERE id=? AND cancelled=0", "Class not found", id);
    }
    private String future(String start) {
        require(LocalDateTime.parse(start, TIME).isAfter(now()), "Start must be in the future");
        return start;
    }
    private int user() { require(userId != null, "Please log in"); return userId; }
    private void admin() { require("ADMIN".equals(role), "Admin only"); }
    private LocalDate today() { return LocalDate.now(clock); }
    private LocalDateTime now() { return LocalDateTime.now(clock); }
    private static LocalDateTime time(Map<String, Object> c) { return LocalDateTime.parse((String) c.get("start"), TIME); }
    private static LocalDate date(Map<String, Object> m, String key) { return LocalDate.parse((String) m.get(key)); }
    private static int num(Map<String, Object> m, String key) { return ((Number) m.get(key)).intValue(); }
    private static String hash(String p) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(p.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
