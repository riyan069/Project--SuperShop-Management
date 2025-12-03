import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class UserPage extends JPanel {

    private JButton user_item, cart, helpline, order, offers;
    private Cursor crsr;

    public UserPage(MainFrame frame) {
        setLayout(null);
        setBackground(Color.decode("#0c382b"));

        crsr = new Cursor(Cursor.HAND_CURSOR);

        cart = new JButton("Your Cart");
        cart.setBounds(300, 150, 150, 30);
        cart.setCursor(crsr);
        add(cart);

        user_item = new JButton("Items Category");
        user_item.setBounds(300, 200, 150, 30);
        user_item.setCursor(crsr);
        add(user_item);

        order = new JButton("Start Shopping");
        order.setBounds(300, 250, 150, 30);
        order.setCursor(crsr);
        add(order);

        offers = new JButton("Your Offer");
        offers.setBounds(300, 300, 150, 30);
        offers.setCursor(crsr);
        add(offers);

        helpline = new JButton("Helpline");
        helpline.setBounds(300, 350, 150, 30);
        helpline.setCursor(crsr);
        add(helpline);

        user_item.addActionListener(ae -> frame.showPage("userItemCat"));

        add(new BackButton(frame, "userLogin"));
    }
}
