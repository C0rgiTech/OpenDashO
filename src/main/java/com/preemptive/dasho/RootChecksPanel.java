package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRuleView;
import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.ConstantValueNode;
import com.preemptive.dasho.ContextPopupMenu;
import com.preemptive.dasho.InjectorEditor;
import com.preemptive.dasho.PlainCheckItem;
import javax.swing.Action;
import javax.swing.JButton;

public final class RootChecksPanel
extends AbstractRuleView {

    @Override
    public void setModel(LibraryScanner param1) {
        this.setRules(param1);
    }
    @Override
    public String getCheckKey() {
        return "RootChecks";
    }

    @Override
    public ContextPopupMenu createAddButton(JButton param1) {
        ContextPopupMenu v2 = new ContextPopupMenu(param1);
        v2.add(RootChecksPanel.createToggle((String)"AddRootCheck", (Action)this.createRuleAction("AddRootCheckAction", InjectorEditor.InjectorFieldType.NUMBER_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new PlainCheckItem();
            }
        })));
        v2.add(RootChecksPanel.createToggle((String)"AddRootResponse", (Action)this.createRuleAction("AddRootResponseAction", InjectorEditor.InjectorFieldType.TEXT_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new ConstantValueNode();
            }
        })));
        return v2;
    }

    @Override
    public String[] getColumnTitles() {
        return new String[]{"RootCheck", "RootResponse"};
    }

    @Override
    public boolean isSupported() {
        return true;
    }
}

