import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    CardLayout card;
    JPanel mainPanel;
    ChooseLoginPage chooseLoginPage;
    AdminLogin adminLogin;
    UserLogin userLogin;
    UserPage userPage;
    UserItemCategory userItemCategory;
    ChangeUserPassword changeUserPassword;
    AdminPage adminPage;
    ChangePasswordPage changePasswordPage;
    AdminProductPage adminProductPage;
    AdminCategoryPage adminCat;
    AdminDashboard adminDashboard;


    public ProductPage foodPage;
    public ProductPage babyFoodPage;
    public ProductPage groceryPage;
    public ProductPage sportsPage;
    public ProductPage beautyHealthPage;
    public ProductPage stationaryPage;
    public ProductPage toysPage;

    AdminProductPage adminFood = new AdminProductPage(this, "Food");
    AdminProductPage adminBabyFood = new AdminProductPage(this, "BabyFood");
    AdminProductPage adminGrocery = new AdminProductPage(this, "Grocery");
    AdminProductPage adminSports = new AdminProductPage(this, "Sports");
    AdminProductPage adminBeauty = new AdminProductPage(this, "BeautyHealth");
    AdminProductPage adminStationary = new AdminProductPage(this, "Stationary");
    AdminProductPage adminToys = new AdminProductPage(this, "Toys");

    public MainFrame() {
        setTitle("Proyojon - Super Shop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setResizable(false);
        setLocation(300, 150);

        Image icon = Toolkit.getDefaultToolkit().getImage("images/shop_logo.png");
        setIconImage(icon);


        card = new CardLayout();
        mainPanel = new JPanel(card);

        chooseLoginPage = new ChooseLoginPage(this);
        adminLogin = new AdminLogin(this);
        userLogin = new UserLogin(this);
        userPage = new UserPage(this);
        userItemCategory = new UserItemCategory(this);
        adminPage = new AdminPage(this);
        changePasswordPage = new ChangePasswordPage(this);
        adminCat = new AdminCategoryPage(this);
        changeUserPassword = new ChangeUserPassword(this);
        adminDashboard = new AdminDashboard(this);

        foodPage = new ProductPage(this,"Food");
        babyFoodPage = new ProductPage(this,"BabyFood");
        groceryPage = new ProductPage(this,"Grocery");
        sportsPage = new ProductPage(this,"Sports");
        beautyHealthPage = new ProductPage(this,"BeautyHealth");
        stationaryPage = new ProductPage(this,"Stationary");
        toysPage = new ProductPage(this,"Toys");

        adminFood = new AdminProductPage(this, "Food");
        adminBabyFood = new AdminProductPage(this, "BabyFood");
        adminGrocery = new AdminProductPage(this, "Grocery");
        adminSports = new AdminProductPage(this, "Sports");
        adminBeauty = new AdminProductPage(this, "BeautyHealth");
        adminStationary = new AdminProductPage(this, "Stationary");
        adminToys = new AdminProductPage(this, "Toys");

        CartPage cartPage = new CartPage(this);
        mainPanel.add(cartPage, "cart");


        mainPanel.add(chooseLoginPage, "choose");
        mainPanel.add(adminLogin, "adminLogin");
        mainPanel.add(userLogin, "userLogin");
        mainPanel.add(userPage, "user");
        mainPanel.add(userItemCategory,"userItemCat");
        mainPanel.add(adminPage, "admin");
        mainPanel.add(adminDashboard, "adminDashboard");
        mainPanel.add(changePasswordPage, "changePass");
        mainPanel.add(changeUserPassword, "changeUserPass");

        mainPanel.add(foodPage,"food");
        mainPanel.add(babyFoodPage,"babyFood");
        mainPanel.add(groceryPage,"grocery");
        mainPanel.add(sportsPage,"sports");
        mainPanel.add(beautyHealthPage,"beautyHealth");
        mainPanel.add(stationaryPage,"stationary");
        mainPanel.add(toysPage,"toys");

        mainPanel.add(adminCat, "adminCategories");

        mainPanel.add(adminFood, "admin_product_Food");
        mainPanel.add(adminBabyFood, "admin_product_BabyFood");
        mainPanel.add(adminGrocery, "admin_product_Grocery");
        mainPanel.add(adminSports, "admin_product_Sports");
        mainPanel.add(adminBeauty, "admin_product_BeautyHealth");
        mainPanel.add(adminStationary, "admin_product_Stationary");
        mainPanel.add(adminToys, "admin_product_Toys");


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
