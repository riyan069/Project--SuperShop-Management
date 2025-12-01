import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BackButton extends JButton {
    private Cursor crsr;
    public BackButton(JFrame cur_frame, JFrame back_frame){
        super("Back");
        setBounds(50, 50, 70, 20);
        crsr = new Cursor(Cursor.HAND_CURSOR);
        setCursor(crsr);

        addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                cur_frame.dispose();
                back_frame.setVisible(true);
            }
        });
    }
}
