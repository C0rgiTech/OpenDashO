package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.bytecode.model.AnnotationRuleValidator;
import com.preemptive.dasho.bytecode.model.ModifierValidator;
import com.preemptive.dasho.project.rules.PropertyAccessor;
import com.preemptive.dasho.project.rules.PropertyModel;
import com.preemptive.dasho.project.rules.RuleRowKind;
import javax.swing.JTextField;

public abstract class TextFieldGroupBinding<T extends AbstractRuleEditor>
extends CompositePropertyEditor<T> {
    public StringPropertyEditor<T> primaryField;
    public RegexChoiceEditor<T> secondaryField;
    public FilteredEditorContainer<T> tertiaryField;
    public StringPropertyEditor<T> backupField;

    public TextFieldGroupBinding(T param1) {
        super(param1);
    }

    @Override
    public boolean matchesEvent(PropertyModel<T> param1) {
        return !((AbstractRuleEditor)this.source).isModified() || param1.isEditable();
    }

    @Override
    public JTextField getValueEditor() {
        return (JTextField)this.primaryField.getComponent();
    }

    @Override
    public void registerColumnBinding() {
        this.secondaryField = new RegexChoiceEditor<T>(RuleRowKind.TYPE, PropertyAccessor.createa47(RegexFilterItem::isEnabled, RegexFilterItem::setEnabled));
        this.addModule(this.secondaryField);
        this.tertiaryField = new FilteredEditorContainer<T>(RuleRowKind.MATCH_RULE_GROUP, this::matchesEvent);
        this.addModule(this.tertiaryField);
        this.primaryField = new StringPropertyEditor<T>(RuleRowKind.NAME, PropertyAccessor.createa47(RegexFilterItem::getMessage, RegexFilterItem::setMessage));
        this.tertiaryField.addModule(this.primaryField);
        this.tertiaryField.addModule(new StringPropertyEditor<T>(RuleRowKind.ANNOTATIONS, PropertyAccessor.createa47(AbstractRuleEditor::getMessage, AbstractRuleEditor::setMessage), new AnnotationRuleValidator(), () -> this.secondaryField.isRegexSelected()));
        this.backupField = new StringPropertyEditor<T>(RuleRowKind.MODIFIERS, PropertyAccessor.createa47(AbstractRuleEditor::getAnnotation, AbstractRuleEditor::setAnnotation), new ModifierValidator(), null);
        this.tertiaryField.addModule(this.backupField);
    }
}
