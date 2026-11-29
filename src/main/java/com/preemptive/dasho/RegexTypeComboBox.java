package com.preemptive.dasho;

import com.preemptive.dasho.ResourceBundleHelper;
import javax.swing.JComboBox;

public final class RegexTypeComboBox
extends JComboBox<String> {
    public RegexTypeComboBox() {
        this.addItem(ResourceBundleHelper.getString("RegEx.RegExType"));
        this.addItem(ResourceBundleHelper.getString("RegEx.TextType"));
    }

    public boolean isEntryValid() {
        return this.getSelectedIndex() == 0;
    }

    public void setEntryValid(boolean param1) {
        this.setSelectedIndex(param1 ? 0 : 1);
    }
}

