package com.preemptive.dasho.gui.actions;

import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.gui.panels.BuilderPanel;
import com.preemptive.dasho.gui.controls.InjectorEditor;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.panels.ShelfLifePanel;

public class ShelfLifeCheckAction
extends InjectorEditor {
    private static final String TOOLTIP = ResourceBundleHelper.getString("InjectorEditor.ShelfLifeCheck.Action.tooltip");

    public ShelfLifeCheckAction(BuildContext param1) {
        super(param1, InjectorEditor.InjectorFieldType.NUMBER_TYPE);
    }

    @Override
    public void buildLayout(BuilderPanel param1) {
    }

    @Override
    public String getTooltip() {
        return TOOLTIP;
    }

    @Override
    public BuilderPanel buildDescription() {
        BuilderPanel v1 = super.buildDescription();
        this.addDateField(v1, "ExpirationDate", "expirationDate");
        this.addDateField(v1, "WarningDate", "warningDate");
        new InjectorEditor.AbstractFieldEditor(v1, "InjectorEditor.ShelfLifeCheck.StartDateSource", "startDateSource");
        this.addPeriodField(v1, "ExpirationPeriod", "expirationPeriod");
        this.addPeriodField(v1, "WarningPeriod", "warningPeriod");
        new InjectorEditor.AbstractFieldEditor(v1, "InjectorEditor.ShelfLifeCheck.TokenSource", "tokenSource");
        ResourceBundleHelper.localizeComponent("InjectorEditor.ShelfLifeCheck", v1);
        return v1;
    }

    public void addDateField(BuilderPanel param1, String param2, String param3) {
        new DateField(param1, "InjectorEditor.ShelfLifeCheck." + param2, param3);
    }

    public void addPeriodField(BuilderPanel param1, String param2, String param3) {
        new PeriodField(param1, "InjectorEditor.ShelfLifeCheck." + param2, param3);
    }

    private class PeriodField
    extends InjectorEditor.TextFieldEditor {
        public PeriodField(BuilderPanel param2, String param3, String param4) {
            super(param2, param3, param4);
        }

        @Override
        public boolean validate(String param1) {
            return ShelfLifePanel.isKnownProperty(param1);
        }
    }

    private class DateField
    extends InjectorEditor.TextFieldEditor {
        public DateField(BuilderPanel param2, String param3, String param4) {
            super(param2, param3, param4);
        }

        @Override
        public boolean validate(String param1) {
            return ShelfLifePanel.isValidKey(param1);
        }
    }
}
