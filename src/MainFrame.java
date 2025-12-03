import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    CardLayout card;
    JPanel mainPanel;
    ChooseLoginPage chooseLoginPage;
    AdminLogin adminLogin;
    UserLogin userLogin;
    UserPage userPage;
    UserItemCategory userItemCategory;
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

        chooseLoginPage = new ChooseLoginPage(this);
        adminLogin = new AdminLogin(this);
        userLogin = new UserLogin(this);
        userPage = new UserPage(this);
        userItemCategory = new UserItemCategory(this);
        adminPage = new AdminPage(this);
        changePasswordPage = new ChangePasswordPage(this);


        mainPanel.add(chooseLoginPage, "choose");
        mainPanel.add(adminLogin, "adminLogin");
        mainPanel.add(userLogin, "userLogin");
        mainPanel.add(userPage, "user");
        mainPanel.add(userItemCategory,"userItemCat");
        mainPanel.add(adminPage, "admin");
        mainPanel.add(changePasswordPage, "changePass");

        add(mainPanel);
        setVisible(true);

        card.show(mainPanel, "choose");
    }

    public void showPage(String name) {
        card.show(mainPanel, name);
    }

    public static void main(String[] args) {
        new MainFrame();
    }
}
