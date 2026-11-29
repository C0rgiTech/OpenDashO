package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationRuleValidator;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.CompositePropertyEditor;
import com.preemptive.dasho.ElementTypeComboBox;
import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.FilteredEditorContainer;
import com.preemptive.dasho.ObfuscationEntry;
import com.preemptive.dasho.OkCancelDialog;
import com.preemptive.dasho.PredicatePropertyEditor;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.PropertyAdapter;
import com.preemptive.dasho.PropertyBindingCoordinator;
import com.preemptive.dasho.PropertyModel;
import com.preemptive.dasho.RegexChoiceEditor;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.StringPropertyEditor;
import com.preemptive.dasho.SubtitlePropertyEditor;
import com.preemptive.dasho.SupertypeRuleValidator;
import com.preemptive.dasho.SwingSupport;
import java.util.function.Predicate;

public final class OptionEditingModel
extends CompositePropertyEditor<ObfuscationEntry> {
    private BuilderPanel propertyModel = null;

    public OptionEditingModel(ObfuscationEntry param1) {
        super(param1);
    }

    @Override
    public void setPropertyModel(BuilderPanel param1) {
        super.setPropertyModel(param1);
        this.propertyModel = param1;
    }

    @Override
    public String getEditorName() {
        return "SpecialClassPropEditor";
    }

    private final void refresh() {
        this.propertyModel.refreshLayout();
        this.refreshModules();
        super.setPropertyModel(this.propertyModel);
        OkCancelDialog v1 = SwingSupport.findOkCancelDialogAncestor(this.propertyModel);
        if (v1 != null) {
            v1.pack();
        }
    }

    private static String getCellText(int param0, int param1) {
        if (param0 == 8) {
            switch (param1) {
                case 1: {
                    return "ep";
                }
                case 2: {
                    return "rpm";
                }
            }
            return "rep";
        }
        return "";
    }

    @Override
    public void registerColumnBinding() {
        FilteredEditorContainer<ObfuscationEntry> v1 = new FilteredEditorContainer<ObfuscationEntry>(RuleRowKind.MATCH_RULE_GROUP, this::matchesEvent);
        this.addModule(v1);
        this.addModule(new SubtitlePropertyEditor(RuleRowKind.LABEL));
        RegexChoiceEditor<ObfuscationEntry> v2 = new RegexChoiceEditor<ObfuscationEntry>(RuleRowKind.TYPE, PropertyAccessor.createa47(ObfuscationEntry::isRegex, ObfuscationEntry::setRegex));
        this.addModule(v2);
        PropertyAdapter<ObfuscationEntry, String> propertyAdapter = PropertyAccessor.createa47(ObfuscationEntry::getAnnotations, ObfuscationEntry::setAnnotations);
        AnnotationRuleValidator annotationRuleValidator = new AnnotationRuleValidator();
        v2.getClass();
        v1.addModule(new StringPropertyEditor<ObfuscationEntry>(RuleRowKind.ANNOTATIONS, propertyAdapter, annotationRuleValidator, v2::isRegexSelected));
        PropertyAdapter<ObfuscationEntry, String> propertyAdapter2 = PropertyAccessor.createa47(ObfuscationEntry::getSupertype, ObfuscationEntry::setSupertype);
        SupertypeRuleValidator supertypeRuleValidator = new SupertypeRuleValidator();
        v2.getClass();
        v1.addModule(new StringPropertyEditor<ObfuscationEntry>(RuleRowKind.SUPERTYPE, propertyAdapter2, supertypeRuleValidator, v2::isRegexSelected));
        v1.addModule(new StringPropertyEditor<ObfuscationEntry>(RuleRowKind.NAME, PropertyAccessor.createa47(ObfuscationEntry::getName, ObfuscationEntry::setName)));
        v1.addModule(new BooleanOptionFormatter(RuleRowKind.SPECIAL_TEXT_FIELD, PropertyAccessor.createa47(param0 -> {
            return param0.getAttribute(RuleRowKind.SPECIAL_TEXT_FIELD.getKey(), "");
        }, (param0, param1) -> {
            param0.putAttribute(RuleRowKind.SPECIAL_TEXT_FIELD.getKey(), (String)param1);
        })));
        this.addModule(new PredicatePropertyEditor<ObfuscationEntry>(RuleRowKind.RENAME_CLASS, PropertyAccessor.createa47(ObfuscationEntry::isDefaultPackage, ObfuscationEntry::setRenamePackage), param0 -> !param0.isRenameClass()));
        this.addModule(new StringOptionFormatter(RuleRowKind.RENAME_MEMBERS, PropertyAccessor.createa47(ObfuscationEntry::isRenamePackage, ObfuscationEntry::setDefaultPackage), param0 -> !param0.isRenameMembers()));
        this.addModule(new PropertyBindingCoordinator<ObfuscationEntry, EntryPointType, ElementTypeComboBox>(new ElementTypeComboBox(), RuleRowKind.CLASS_TYPE, PropertyAccessor.createa47(ObfuscationEntry::getType, ObfuscationEntry::setType), PropertyAccessor.createa47(ElementTypeComboBox::getSelectedType, ElementTypeComboBox::setSelectedType)));
        this.addModule(new StringOptionFormatter(RuleRowKind.SPECIAL_CHECK_BOX, PropertyAccessor.createa47(param0 -> {
            return param0.getFlagAttribute(RuleRowKind.SPECIAL_CHECK_BOX.getKey(), false);
        }, (param0, param1) -> {
            param0.setFlagAttribute(RuleRowKind.SPECIAL_CHECK_BOX.getKey(), (boolean)param1);
        })));
        this.addModule(new StringOptionFormatter(RuleRowKind.SPECIAL_CHECK_BOX_2, PropertyAccessor.createa47(param0 -> {
            return param0.getFlagAttribute(RuleRowKind.SPECIAL_CHECK_BOX_2.getKey(), false);
        }, (param0, param1) -> {
            param0.setFlagAttribute(RuleRowKind.SPECIAL_CHECK_BOX_2.getKey(), (boolean)param1);
        })));
        this.propertyChangeSupport.addPropertyChangeListener(param1 -> {
            if (param1.getPropertyName().equals(RuleRowKind.CLASS_TYPE.getKey())) {
                this.refresh();
            }
        });
    }

    @Override
    public boolean matchesEvent(PropertyModel<ObfuscationEntry> param1) {
        return !param1.isExtensible() || ((ObfuscationEntry)this.source).getType().getTypeId() == 8;
    }

    private static String getValueText(ObfuscationEntry param0) {
        if (param0.getType().getTypeId() == 8) {
            return "sb";
        }
        return null;
    }

    private static class BooleanOptionFormatter
    extends StringPropertyEditor<ObfuscationEntry> {
        public BooleanOptionFormatter(RuleRowKind param1, PropertyAdapter<ObfuscationEntry, String> param2) {
            super(param1, param2);
        }

        public String formatOption(ObfuscationEntry param1) {
            return OptionEditingModel.getValueText(param1);
        }
    }

    private static class StringOptionFormatter
    extends PredicatePropertyEditor<ObfuscationEntry> {
        public StringOptionFormatter(RuleRowKind param1, PropertyAdapter<ObfuscationEntry, Boolean> param2, Predicate<ObfuscationEntry> param3) {
            super(param1, param2, param3);
        }

        public StringOptionFormatter(RuleRowKind param1, PropertyAdapter<ObfuscationEntry, Boolean> param2) {
            super(param1, param2);
        }

        public String formatOption(ObfuscationEntry param1) {
            return OptionEditingModel.getValueText(param1);
        }
    }
}

