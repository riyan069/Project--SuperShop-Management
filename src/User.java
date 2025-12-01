import javax.swing.*;
import java.awt.*;

public class User extends JFrame {
    private JFrame user;
    private Container c;
    private JButton user_item,cart,helpline, order,outlate, offers;
    private Cursor crsr;

    public void user_body(){
        cart = new JButton();
        cart = new JButton("Items");
        cart.setBounds(300, 150, 150, 30);
        cart.setCursor(crsr);
        c.add(cart);
        
        user_item = new JButton();
        user_item = new JButton("Items");
        user_item.setBounds(300, 150, 150, 30);
        user_item.setCursor(crsr);
        c.add(user_item);

        order = new JButton();
        order = new JButton("Items");
        order.setBounds(300, 150, 150, 30);
        order.setCursor(crsr);
        c.add(order);

        offers = new JButton();
        offers = new JButton("Items");
        offers.setBounds(300, 150, 150, 30);
        offers.setCursor(crsr);
        c.add(offers);

    }
    User(Login lg){
        setTitle("Welcome to our Shop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(800, 600);
        setVisible(true);

        c = this.getContentPane();
        c.setLayout(null);
        c.setBackground(Color.BLACK);

        BackButton back = new BackButton(this,lg);
        c.add(back);
        user_body();

    }
}
// great deals
// buy and save mroe
//our outlates
// order history
// helpline
// Recipes
//offers

