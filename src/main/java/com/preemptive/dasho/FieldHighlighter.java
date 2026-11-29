package com.preemptive.dasho;

import com.preemptive.dasho.LookAndFeelHelper;
import java.awt.Color;
import java.awt.Component;
import java.util.HashMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

public class FieldHighlighter {
    private static final Color NORMAL_BACKGROUND = LookAndFeelHelper.getColor("TextField.background");
    private static final Color DISABLED_BACKGROUND = LookAndFeelHelper.getColor("TextField.disabledBackground");
    private final HashMap<JComponent, String> originalToolTips = new HashMap();

    public void rememberToolTip(JComponent param1) {
        this.originalToolTips.put(param1, param1.getToolTipText());
    }

    public void clearHighlight(JTextField param1) {
        this.highlight(param1, null);
    }

    public void highlight(JTextField param1, String param2) {
        param1.setBackground(param1.isEnabled() ? Color.YELLOW : DISABLED_BACKGROUND);
        if (param2 != null) {
            param1.setToolTipText(param2);
        }
    }

    public void restoreHighlight(JTextField param1) {
        param1.setBackground(param1.isEnabled() ? NORMAL_BACKGROUND : DISABLED_BACKGROUND);
        if (this.originalToolTips.containsKey(param1)) {
            param1.setToolTipText(this.originalToolTips.get(param1));
        }
    }

    public void highlightCombo(JComboBox<?> param1, String param2) {
        Component v3 = param1.getEditor().getEditorComponent();
        v3.setBackground(param1.isEnabled() ? Color.YELLOW : DISABLED_BACKGROUND);
        if (v3 instanceof JTextField) {
            ((JTextField)v3).setOpaque(true);
        }
        if (param2 != null) {
            param1.setToolTipText(param2);
        }
    }

    public void restoreCombo(JComboBox<?> param1) {
        Component v2 = param1.getEditor().getEditorComponent();
        v2.setBackground(param1.isEnabled() ? NORMAL_BACKGROUND : DISABLED_BACKGROUND);
        if (v2 instanceof JTextField) {
            ((JTextField)v2).setOpaque(true);
        }
        if (this.originalToolTips.containsKey(param1)) {
            param1.setToolTipText(this.originalToolTips.get(param1));
        }
    }
}

