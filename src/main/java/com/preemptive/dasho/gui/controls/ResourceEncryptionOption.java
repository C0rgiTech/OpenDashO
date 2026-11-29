package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.AbstractEnableHelpView;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.model.Project;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.JCheckBox;

public final class ResourceEncryptionOption
extends AbstractEnableHelpView {
    public ResourceEncryptionOption() {
        super("ResourceEncryption");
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
                if (!ResourceEncryptionOption.this.hidden && (v2 = ResourceEncryptionOption.this.getProject()) != null) {
                    boolean v3 = ((JCheckBox)param1.getSource()).isSelected();
                    if (v2.isOptionForDefault() != v3) {
                        v2.setOptionForBoolean6(v3);
                        ResourceEncryptionOption.this.updateActions();
                    }
                }
            }
        });
    }

    @Override
    public boolean shouldShow(@NonNull Project param1) {
        return true;
    }

    @Override
    public boolean isModified(@NonNull Project param1) {
        return param1.isOptionForDefault();
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.hidden = true;
            this.enableCheckBox.setSelected(param1 != null && param1.isOptionForDefault());
            return;
        }
        finally {
            this.hidden = false;
        }
    }
}
