package com.preemptive.dasho;

import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.LabelFactory;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import javax.swing.JTextField;

public abstract class AbstractPropertyModel<T>
extends LabelFactory {
    public final PropertyChangeSupport propertyChangeSupport;
    public final T source;

    public AbstractPropertyModel(T param1) {
        this.source = param1;
        this.propertyChangeSupport = new PropertyChangeSupport(param1);
    }

    public void addPropertyChangeListener(PropertyChangeListener param1) {
        this.propertyChangeSupport.addPropertyChangeListener(param1);
    }

    public void removePropertyChangeListener(PropertyChangeListener param1) {
        this.propertyChangeSupport.removePropertyChangeListener(param1);
    }

    public JTextField getValueEditor() {
        return null;
    }

    public abstract String getEditorName();

    public abstract void setPropertyModel(BuilderPanel var1);
}

