import javax.swing.*;
import java.awt.*;

public class MyFrame extends JFrame {

    NightCityScene panel;

    public MyFrame() {
        panel = new NightCityScene();

        panel.setPreferredSize(new Dimension(1500, 760));

        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(Color.WHITE);
        container.add(panel);

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.add(new JScrollPane(container));
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }
}
