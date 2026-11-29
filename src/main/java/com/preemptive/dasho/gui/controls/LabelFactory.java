package com.preemptive.dasho.gui.controls;

import javax.swing.JComponent;
import javax.swing.JLabel;

public class LabelFactory {
    public static JLabel createAlignedLabel(String param0) {
        JLabel v1 = new JLabel(param0);
        v1.setHorizontalAlignment(4);
        return v1;
    }

    public static JComponent makeTransparent(JComponent param0) {
        param0.setOpaque(false);
        return param0;
    }
}
