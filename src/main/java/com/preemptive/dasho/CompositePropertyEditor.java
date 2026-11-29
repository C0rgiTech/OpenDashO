package com.preemptive.dasho;

import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.PropertyModel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public abstract class CompositePropertyEditor<T>
extends AbstractPropertyModel<T> {
    private final List<PropertyModel<T>> modules = new ArrayList<PropertyModel<T>>();

    public CompositePropertyEditor(T param1) {
        super(param1);
        this.registerColumnBinding();
        this.refreshModules();
    }

    public void refreshModules() {
        String v1 = this.getEditorName();
        for (PropertyModel<T> propertyModel : this.modules) {
            if (!this.matchesEvent(propertyModel)) continue;
            propertyModel.setValue(v1, this.source, this.propertyChangeSupport);
        }
    }

    public abstract void registerColumnBinding();

    public final void addModule(PropertyModel<T> param1) {
        this.modules.add(param1);
    }

    public abstract boolean matchesEvent(PropertyModel<T> var1);

    @Override
    public void setPropertyModel(BuilderPanel param12) {
        this.modules.stream().filter(this::matchesEvent).sorted(Comparator.comparingInt(PropertyModel::getPropertyType)).forEach(param1 -> param1.installInRow(param12));
    }
}

