package com.preemptive.dasho;

import com.preemptive.dasho.CompositePropertyEditor;
import com.preemptive.dasho.FilteredEditorContainer;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.PropertyModel;
import com.preemptive.dasho.RegexChoiceEditor;
import com.preemptive.dasho.RegexFilterItem;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.StringPropertyEditor;
import com.preemptive.dasho.SubtitlePropertyEditor;
import com.preemptive.dasho.TreeViewAction;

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

