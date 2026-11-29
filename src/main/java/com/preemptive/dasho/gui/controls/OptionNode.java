package com.preemptive.dasho.gui.controls;

import java.util.regex.Pattern;
import javax.swing.JComponent;

public class OptionNode {
    private static final Pattern TAG_PATTERN = Pattern.compile("<[/a-z0-9][^>]*>");
    private static final Pattern NBSP_PATTERN = Pattern.compile("&nbsp;");
    private final String label;
    private final String uniqueId;
    private final String searchKey;
    private final JComponent component;

    public OptionNode(String param1, JComponent param2) {
        this.label = param1;
        this.searchKey = param1.toLowerCase();
        this.component = param2;
        this.uniqueId = param1 + Integer.toString(this.hashCode());
    }

    public final String getUniqueId() {
        return this.uniqueId;
    }

    public String toString() {
        return this.label;
    }

    public final JComponent getComponent() {
        return this.component;
    }
}
