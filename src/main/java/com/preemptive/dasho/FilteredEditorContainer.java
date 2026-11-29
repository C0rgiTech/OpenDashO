package com.preemptive.dasho;

import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.PropertyEditorBase;
import com.preemptive.dasho.PropertyModel;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.RuleRowKind;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.border.TitledBorder;

public class FilteredEditorContainer<T>
extends PropertyEditorBase<T> {
    private final List<PropertyModel<T>> modules = new ArrayList<PropertyModel<T>>();
    private final Predicate<PropertyModel<T>> filter;
    private boolean useBorder;
    private BuilderPanel container;

    public FilteredEditorContainer(RuleRowKind param1, Predicate<PropertyModel<T>> param2) {
        super(param1);
        this.filter = param2;
        this.useBorder = true;
    }

    @Override
    public void setValue(String param1, T param2, PropertyChangeSupport param32) {
        this.container = new BuilderPanel();
        this.modules.stream().filter(this.filter).forEach(param3 -> param3.setValue(param1, param2, param32));
        String v4 = param1 + "." + this.propertyKind.toString() + ".Title";
        String v5 = ResourceBundleHelper.getString(v4);
        TitledBorder v6 = BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(0), v5);
        this.container.setBorder(v6);
    }

    @Override
    public void installInRow(BuilderPanel param12) {
        BuilderPanel v2;
        if (this.useBorder) {
            v2 = this.container;
            param12.getPrimaryComponent().addComponentSpanned(this.container);
        } else {
            v2 = param12;
        }
        this.modules.stream().filter(this.filter).sorted(Comparator.comparingInt(PropertyModel::getPropertyType)).forEach(param1 -> param1.installInRow(v2));
    }

    public void addModule(PropertyModel<T> param1) {
        this.modules.add(param1);
    }
}

