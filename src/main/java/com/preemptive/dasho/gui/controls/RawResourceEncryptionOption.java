package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.AbstractEnableHelpView;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.model.Project;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.JCheckBox;

public final class RawResourceEncryptionOption
extends AbstractEnableHelpView {
    public RawResourceEncryptionOption() {
        super("RawResourceEncryption");
    }

    @Override
    public int normalizeValue(int param1) {
        return param1;
    }

    @Override
    public void createComponents() {
        this.enableCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!RawResourceEncryptionOption.this.hidden && (v2 = RawResourceEncryptionOption.this.getProject()) != null) {
                    boolean v3 = ((JCheckBox)param1.getSource()).isSelected();
                    if (v2.isOptionForDefault2() != v3) {
                        v2.setOptionForBoolean5(v3);
                        RawResourceEncryptionOption.this.updateActions();
                    }
                }
            }
        });
    }

    @Override
    public boolean shouldShow(@NonNull Project param1) {
        return param1.isOptionForDefault();
    }

    @Override
    public boolean isModified(@NonNull Project param1) {
        return param1.isOptionForDefault2();
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.hidden = true;
            this.enableCheckBox.setSelected(param1 != null && param1.isOptionForDefault2());
            return;
        }
        finally {
            this.hidden = false;
        }
    }
}
