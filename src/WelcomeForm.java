import javax.swing.*;
import java.awt.*;

public class WelcomeForm extends JDialog {
    public WelcomeForm() {
        super((Frame) null, "Selamat Datang", true);


        JLabel messageLabel = new JLabel("Selamat Datang di Aplikasi To-Do List", SwingConstants.CENTER);

        JButton lanjutButton = new JButton("Lanjut");
        JButton keluarButton = new JButton("Keluar");

        lanjutButton.addActionListener(e -> dispose());

        keluarButton.addActionListener(e -> System.exit(0));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(lanjutButton);
        buttonPanel.add(keluarButton);

        setLayout(new BorderLayout());
        add(messageLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }
}