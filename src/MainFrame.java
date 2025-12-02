import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    CardLayout card;
    JPanel mainPanel;

    LoginPage loginPage;
    UserPage userPage;
    AdminPage adminPage;
    ChangePasswordPage changePasswordPage;

    public MainFrame() {
        setTitle("Super Shop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setResizable(false);
        setLocation(300, 150);

        card = new CardLayout();
        mainPanel = new JPanel(card);

        loginPage = new LoginPage(this);
        userPage = new UserPage(this);
        adminPage = new AdminPage(this);
        changePasswordPage = new ChangePasswordPage(this);

        mainPanel.add(loginPage, "login");
        mainPanel.add(userPage, "user");
        mainPanel.add(adminPage, "admin");
        mainPanel.add(changePasswordPage, "changePass");

        add(mainPanel);
        setVisible(true);

        card.show(mainPanel, "login");
    }

    public void showPage(String name) {
        card.show(mainPanel, name);
    }

    public static void main(String[] args) {
        new MainFrame();
    }
}
