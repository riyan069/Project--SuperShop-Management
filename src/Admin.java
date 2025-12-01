import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Admin extends JFrame {
    private JFrame admin;
    private Container c;
    private JButton ad_item, mngmnt, settings;
    private Cursor crsr;
    private JButton back;

    public void admin_body(){
        crsr = new Cursor(Cursor.HAND_CURSOR);

        ad_item = new JButton("Items");
        ad_item.setBounds(300, 150, 150, 30);
        ad_item.setCursor(crsr);
        c.add(ad_item);

        mngmnt = new JButton("Management");
        mngmnt.setBounds(300, 200, 150, 30);
        mngmnt.setCursor(crsr);
        c.add(mngmnt);

        settings = new JButton("Settings");
        settings.setBounds(300, 250, 150, 30);
        settings.setCursor(crsr);
        c.add(settings);
        settings.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                if (ae.getSource() ==settings){
                    dispose();
                    new ChangePassword(Admin.this);

                }
            }
        });


    }

    Admin(Login lg){
        setTitle("Welcome Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(800, 600);
        setVisible(true);

        c = this.getContentPane();
        c.setLayout(null);
        c.setBackground(Color.BLACK);

        BackButton back = new BackButton(this,lg);
        c.add(back);
        admin_body();

    }

}
