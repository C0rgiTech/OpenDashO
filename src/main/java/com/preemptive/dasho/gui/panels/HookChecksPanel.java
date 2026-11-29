package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.engine.LibraryScanner;


import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.gui.controls.ContextPopupMenu;
import com.preemptive.dasho.project.rules.FridaDetectionConfig;
import com.preemptive.dasho.gui.controls.InjectorEditor;
import com.preemptive.dasho.engine.protection.TamperResponsePolicy;
import javax.swing.Action;
import javax.swing.JButton;

public final class HookChecksPanel
extends AbstractRuleView {
    private LibraryScanner scanner;

    @Override
    public String getCheckKey() {
        return "HookChecks";
    }

    @Override
    public ContextPopupMenu createAddButton(JButton param1) {
        ContextPopupMenu v2 = new ContextPopupMenu(param1);
        v2.add(HookChecksPanel.createToggle((String)"AddHookCheck", (Action)this.createRuleAction("AddHookCheckAction", InjectorEditor.InjectorFieldType.NUMBER_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new FridaDetectionConfig();
            }
        })));
        v2.add(HookChecksPanel.createToggle((String)"AddHookResponse", (Action)this.createRuleAction("AddHookResponseAction", InjectorEditor.InjectorFieldType.TEXT_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new TamperResponsePolicy();
            }
        })));
        return v2;
    }

    @Override
    public String[] getColumnTitles() {
        return new String[]{"HookCheck", "HookResponse"};
    }

    @Override
    public boolean isSupported() {
        return true;
    }

    @Override
    public void setModel(LibraryScanner param1) {
        this.scanner = param1;
    }
}
