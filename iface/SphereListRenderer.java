package qed.iface;

import javax.swing.*;
import java.awt.*;

import qed.network.*;

public class SphereListRenderer extends JLabel implements ListCellRenderer {
    public SphereListRenderer() {
	setOpaque(true);
    }

    public Component getListCellRendererComponent (
						   JList list,
						   Object value,
						   int index,
						   boolean isSelected,
						   boolean cellHasFocus)
    {

	setText(value.toString());
	setBackground(isSelected ? Color.black : Color.white);
	setForeground(((Network) value).answersDHCP() ? Color.red : (isSelected ? Color.white : Color.black));
	return this;
	

    }

}
