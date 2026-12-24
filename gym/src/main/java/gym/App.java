package gym;

import java.awt.*;
import java.time.Clock;
import java.util.function.Function;
import javax.swing.*;

public class App {
    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextArea output = new JTextArea(8, 60);

    private void action(String tab, String title, Function<String[], String> run, String... labels) {
        int i = tabs.indexOfTab(tab);
        if (i < 0) {
            JPanel p = new JPanel(new GridLayout(0, 1));
            tabs.addTab(tab, new JScrollPane(p));
            i = tabs.indexOfTab(tab);
        }
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton button = new JButton(title);
        row.add(button);
        JTextField[] fields = new JTextField[labels.length];
        for (int k = 0; k < labels.length; k++) {
            row.add(new JLabel(labels[k]));
            row.add(fields[k] = labels[k].contains("assword") ? new JPasswordField(10) : new JTextField(10));
        }
        button.addActionListener(e -> {
            String[] v = new String[fields.length];
            for (int k = 0; k < v.length; k++) v[k] = fields[k].getText().trim();
            try {
                output.setText(run.apply(v));
            } catch (NumberFormatException ex) {
                output.setText("Please enter a whole number");
            } catch (RuntimeException ex) {
                output.setText(ex.getMessage());
            }
        });
        ((JPanel) ((JScrollPane) tabs.getComponentAt(i)).getViewport().getView()).add(row);
    }

    private static int n(String s) { return Integer.parseInt(s); }

    private void show(GymService s) {
        action("Account", "Register", v -> s.register(v[0], v[1], n(v[2]), v[3]), "Name", "Email", "Age", "Password");
        action("Account", "Log in", v -> s.login(v[0], v[1]), "Email", "Password");
        action("Account", "Reset password", v -> s.resetPassword(v[0], v[1]), "Email", "New password");
        action("Account", "Update profile", v -> s.updateProfile(v[0], n(v[1])), "Name", "Age");
        action("Membership", "Price", v -> s.quote(n(v[0]), v[1]), "Months", "Promo");
        action("Membership", "Buy", v -> s.buy(n(v[0]), v[1]), "Months", "Promo");
        action("Membership", "Renew", v -> s.renew(n(v[0])), "Months");
        action("Membership", "Freeze", v -> s.freeze(n(v[0])), "Days");
        action("Membership", "Cancel membership", v -> s.cancelMembership());
        action("Classes", "Search", v -> s.search(v[0]), "Name");
        action("Classes", "Book", v -> s.book(n(v[0])), "Class id");
        action("Classes", "Cancel booking", v -> s.cancelBooking(n(v[0])), "Class id");
        action("Classes", "Join waitlist", v -> s.joinWaitlist(n(v[0])), "Class id");
        action("Classes", "Rate", v -> s.rate(n(v[0]), n(v[1])), "Class id", "Stars");
        action("Admin", "Add class", v -> s.addClass(v[0], n(v[1]), v[2]), "Name", "Capacity", "Start (yyyy-MM-dd HH:mm)");
        action("Admin", "Edit class", v -> s.editClass(n(v[0]), n(v[1]), v[2]), "Class id", "Capacity", "Start");
        action("Admin", "Cancel class", v -> s.cancelClass(n(v[0])), "Class id");
        action("Admin", "Check in", v -> s.checkIn(n(v[0]), n(v[1])), "Member id", "Class id");
        action("Admin", "No-show", v -> s.noShow(n(v[0]), n(v[1])), "Member id", "Class id");

        JFrame frame = new JFrame("Gym Membership & Class Booking");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        output.setEditable(false);
        frame.add(tabs);
        frame.add(new JScrollPane(output), BorderLayout.SOUTH);
        frame.setSize(850, 550);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new App().show(new GymService(new Db("jdbc:sqlite:gym.db"), Clock.systemDefaultZone())));
    }
}
