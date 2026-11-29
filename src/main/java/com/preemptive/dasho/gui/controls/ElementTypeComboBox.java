package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.EntryPointType;
import javax.swing.JComboBox;

public final class ElementTypeComboBox
extends JComboBox<EntryPointType> {
    public ElementTypeComboBox() {
        this.addItem(EntryPointType.PUBLIC_MEMBER_CLASS);
        this.addItem(EntryPointType.ALL_MEMBER_CLASS);
        this.addItem(EntryPointType.APPLET_CLASS);
        this.addItem(EntryPointType.SERVLET_CLASS);
        this.addItem(EntryPointType.ENTERPRISE_JAVA_BEAN);
        this.addItem(EntryPointType.MIDLET_CLASS);
        this.addItem(EntryPointType.ANDROID_CLASS);
        this.addItem(EntryPointType.SPRING_BEAN);
        this.addItem(EntryPointType.IAPPLI_CLASS);
    }

    public EntryPointType getSelectedType() {
        return (EntryPointType)super.getSelectedItem();
    }

    public void setSelectedType(EntryPointType param1) {
        if (param1 == null) {
            this.setSelectedIndex(-1);
        } else {
            super.setSelectedItem(param1);
        }
    }
}
