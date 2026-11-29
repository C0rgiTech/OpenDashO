package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.engine.rename.RenameModeOption;
import javax.swing.JComboBox;

public class RenameModeComboBox
extends JComboBox {
    private boolean updating;

    public RenameModeComboBox() {
        this.addItem(RenameModeOption.OFF);
        this.addItem(RenameModeOption.OVERLOAD);
        this.addItem(RenameModeOption.SIMPLE);
    }

    public void setProject(Project param1) {
        if (param1 == null) {
            this.setSelectedIndex(-1);
        } else {
            this.setSelectedItem(param1.isOptionForDefault5() ? (param1.isAdvancedRenaming() ? RenameModeOption.SIMPLE : RenameModeOption.OVERLOAD) : RenameModeOption.OFF);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean applyToProject(Project param1) {
        try {
            boolean v2 = false;
            if (param1 != null && !this.updating) {
                this.updating = true;
                if (this.getSelectedIndex() >= 0) {
                    boolean v3 = RenameModeOption.isRenamingEnabled((RenameModeOption)this.getSelectedItem());
                    if (v3 != param1.isOptionForDefault5()) {
                        param1.setOptionForBoolean4(v3);
                        v2 = true;
                    }
                    boolean v4 = RenameModeOption.isSimpleNames((RenameModeOption)this.getSelectedItem());
                    if (v2 || v4 != param1.isAdvancedRenaming()) {
                        param1.setAdvancedRenaming(v4);
                        v2 = true;
                    }
                }
            }
            return v2;
        }
        finally {
            this.updating = false;
        }
    }
}
