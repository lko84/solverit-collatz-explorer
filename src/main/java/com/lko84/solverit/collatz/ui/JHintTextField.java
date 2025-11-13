package com.lko84.solverit.collatz.ui;


import javax.swing.*;
import javax.swing.text.Document;
import java.awt.*;

public class JHintTextField extends JTextField {
    private String hint;

    public JHintTextField(String text, int columns, String hint) {
        super(text, columns);
        this.hint = hint;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (hint != null && !hint.isEmpty()
                && getText().isEmpty() && !isFocusOwner()) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.GRAY);
            Insets insets = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            int y = insets.top + fm.getAscent();

            g2.drawString(hint, insets.left + 2, y);
            g2.dispose();
        }
    }
}
