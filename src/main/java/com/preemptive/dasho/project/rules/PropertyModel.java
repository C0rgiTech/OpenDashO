package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.gui.panels.BuilderPanel;
import java.beans.PropertyChangeSupport;

public interface PropertyModel<T> {
    public void setValue(String var1, T var2, PropertyChangeSupport var3);

    public void installInRow(BuilderPanel var1);

    public int getPropertyType();

    public boolean isEditable();

    public boolean isMultiValued();

    public boolean isExclusive();

    public boolean isExtensible();
}
