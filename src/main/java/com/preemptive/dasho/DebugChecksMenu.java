package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRuleView;
import com.preemptive.dasho.BasicCheckItem;
import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.ContextPopupMenu;
import com.preemptive.dasho.InjectorEditor;
import com.preemptive.dasho.SimpleCheckItem;
import com.preemptive.dasho.TextValueNode;
import com.preemptive.dasho.ValueListNode;
import javax.swing.Action;
import javax.swing.JButton;

public final class DebugChecksMenu
extends AbstractRuleView {
    @Override
    public void setModel(LibraryScanner param1) {
        this.setRules(param1);
    }

    @Override
    public String getCheckKey() {
        return "DebugChecks";
    }

    @Override
    public ContextPopupMenu createAddButton(JButton param1) {
        ContextPopupMenu v2 = new ContextPopupMenu(param1);
        v2.add(DebugChecksMenu.createToggle((String)"AddDebuggingCheck", (Action)this.createRuleAction("AddDebuggingCheckAction", InjectorEditor.InjectorFieldType.NUMBER_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new BasicCheckItem();
            }
        })));
        v2.add(DebugChecksMenu.createToggle((String)"AddDebuggingResponse", (Action)this.createRuleAction("AddDebuggingResponseAction", InjectorEditor.InjectorFieldType.TEXT_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new ValueListNode();
            }
        })));
        v2.add(DebugChecksMenu.createToggle((String)"AddDebugEnabledCheck", (Action)this.createRuleAction("AddDebugEnabledCheckAction", InjectorEditor.InjectorFieldType.NUMBER_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new SimpleCheckItem();
            }
        })));
        v2.add(DebugChecksMenu.createToggle((String)"AddDebugEnabledResponse", (Action)this.createRuleAction("AddDebugEnabledResponseAction", InjectorEditor.InjectorFieldType.TEXT_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new TextValueNode();
            }
        })));
        return v2;
    }

    @Override
    public String[] getColumnTitles() {
        return new String[]{"DebuggingCheck", "DebuggingResponse", "DebugEnabledCheck", "DebugEnabledResponse"};
    }
}

