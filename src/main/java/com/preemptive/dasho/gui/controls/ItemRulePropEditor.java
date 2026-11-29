package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PropertyAccessor;
import com.preemptive.dasho.project.rules.PropertyModel;
import com.preemptive.dasho.project.rules.RuleRowKind;

public class ItemRulePropEditor
extends CompositePropertyEditor<TreeViewAction> {
    public ItemRulePropEditor(TreeViewAction param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        this.addModule(new SubtitlePropertyEditor(RuleRowKind.LABEL));
        FilteredEditorContainer<TreeViewAction> v1 = new FilteredEditorContainer<TreeViewAction>(RuleRowKind.MATCH_RULE_GROUP, this::matchesEvent);
        this.addModule(v1);
        v1.addModule(new StringPropertyEditor<TreeViewAction>(RuleRowKind.NAME, PropertyAccessor.createa47(RegexFilterItem::getMessage, RegexFilterItem::setMessage)));
        this.addModule(new RegexChoiceEditor<TreeViewAction>(RuleRowKind.TYPE, PropertyAccessor.createa47(RegexFilterItem::isEnabled, RegexFilterItem::setEnabled)));
    }

    @Override
    public boolean matchesEvent(PropertyModel<TreeViewAction> param1) {
        return true;
    }

    @Override
    public String getEditorName() {
        return "ItemRulePropEditor";
    }
}
