package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.HelpContentView;
import com.preemptive.dasho.project.model.Project;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

public class ProjectFieldBinder {
    public final boolean applyTextField(Project param1, JTextField param2) {
        String v3 = param2.getText();
        if (HelpContentView.equalsIgnoreCase(param1.getClassOptionsPrefix(), v3)) {
            param1.setPrefix(v3);
            return true;
        }
        return false;
    }

    public final boolean applyComboBox(Project param1, JComboBox param2) {
        boolean v3;
        boolean bl = v3 = param2.getSelectedIndex() == 1;
        if (v3 != param1.isClassOptionsKeeppackages()) {
            param1.setKeeppackages(v3);
            return true;
        }
        return false;
    }

    public final boolean applyCheckBox(Project param1, JCheckBox param2) {
        boolean v3 = param2.isSelected();
        if (param1.isClassOptionsRandomize() != v3) {
            param1.setRandomize(v3);
            return true;
        }
        return false;
    }
}
