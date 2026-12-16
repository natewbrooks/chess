package chess.components;

import java.awt.Dimension;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JLabel;

public class MovementMarker extends JLabel {
    ImageIcon moveIcon = new ImageIcon(
            new ImageIcon(MovementMarker.class.getResource("/chess/icons/MoveMarker.png")).getImage().getScaledInstance(30, 30,
                    Image.SCALE_SMOOTH));

    ImageIcon attackIcon = new ImageIcon(
            new ImageIcon(MovementMarker.class.getResource("/chess/icons/AttackMarker.png")).getImage().getScaledInstance(30, 30,
                    Image.SCALE_SMOOTH));

    public MovementMarker(boolean attack) {
        this.setIcon(attack ? attackIcon : moveIcon);
        this.setPreferredSize(new Dimension(30, 30));
        this.setBounds(54, 2, 30, 30);
    }
}
