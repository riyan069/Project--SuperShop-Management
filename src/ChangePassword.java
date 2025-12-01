import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChangePassword extends JFrame{
    private JFrame chng_pass;
    private Container c;
    private JLabel old_label, new_label, re_label;
    private Font fnt;
    private JPasswordField old_pass, new_pass, re_pass;
    private JButton save;
    private Cursor crsr;
    public void chng_pass_body(){
        fnt = new Font("MV Boli", Font.PLAIN, 18);

        old_label = new JLabel("Enter old pass   ");
        old_label.setBounds(200, 150, 200, 100);
        old_label.setFont(fnt);
        old_label.setForeground(Color.WHITE);
        c.add(old_label);

        old_pass = new JPasswordField();
        old_pass.setFont(fnt);
        old_pass.setEchoChar('*');
        old_pass.setBounds(350, 188, 200, 30);
        c.add(old_pass);

        new_label = new JLabel("Enter new pass   ");
        new_label.setBounds(200, 200, 200, 100);
        new_label.setFont(fnt);
        new_label.setForeground(Color.WHITE);
        c.add(new_label);

        new_pass = new JPasswordField();
        new_pass.setFont(fnt);
        new_pass.setBounds(350, 238, 200, 30);
        new_pass.setEchoChar('*');
        c.add(new_pass);

        re_label = new JLabel("Re-enter new pass  ");
        re_label.setBounds(200, 250, 200, 100);
        re_label.setFont(new Font("MV Boli", Font.PLAIN, 16));
        re_label.setForeground(Color.WHITE);
        c.add(re_label);

        re_pass = new JPasswordField();
        re_pass.setFont(fnt);
        re_pass.setBounds(350, 288, 200, 30);
        re_pass.setEchoChar('*');
        c.add(re_pass);

        crsr = new Cursor(Cursor.HAND_CURSOR);

        save = new JButton("save");
        save.setBounds(450, 350, 100, 30);
        save.setCursor(crsr);
        c.add(save);

        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                String s1 = old_pass.getText();
                String s2 = new_pass.getText();
                if(s1.isEmpty() || s2.isEmpty()){
                    JOptionPane.showMessageDialog(null, "Something is error!");
                    old_pass.setText(null);
                    new_pass.setText(null);
                    re_pass.setText(null);
                }
                else if(!s1.equals("123")){
                    JOptionPane.showMessageDialog(null, "Your password is wrong!");
                    old_pass.setText(null);
                    new_pass.setText(null);
                    re_pass.setText(null);
                }
                else if(!s1.equals(s2)){
                    JOptionPane.showMessageDialog(null, "Password not matched!");
                    old_pass.setText(null);
                    new_pass.setText(null);
                    re_pass.setText(null);
                }
                else{
                    JOptionPane.showMessageDialog(null, "New password saved!");
                    old_pass.setText(null);
                    new_pass.setText(null);
                    re_pass.setText(null);
                }
            }
        });

    }
    ChangePassword(Admin lg){
        setTitle("Change Admin Password");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(800, 600);
        setVisible(true);

        c = this.getContentPane();
        c.setLayout(null);
        c.setBackground(Color.BLACK);

        BackButton back = new BackButton(this,lg);
        c.add(back);

        chng_pass_body();
    }
}
