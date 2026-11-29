package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.engine.LibraryScanner;


import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.gui.controls.ContextPopupMenu;
import com.preemptive.dasho.project.rules.EmulatorResponsePolicy;
import com.preemptive.dasho.gui.controls.InjectorEditor;
import com.preemptive.dasho.support.http.SslHttpConnection;
import javax.swing.Action;
import javax.swing.JButton;

public final class EmulatorChecksPanel
extends AbstractRuleView {
    @Override
    public void setModel(LibraryScanner param1) {
        this.setRules(param1);
    }

    @Override
    public String getCheckKey() {
        return "EmulatorChecks";
    }

    @Override
    public ContextPopupMenu createAddButton(JButton param1) {
        ContextPopupMenu v2 = new ContextPopupMenu(param1);
        v2.add(EmulatorChecksPanel.createToggle((String)"AddEmulatorCheck", (Action)this.createRuleAction("AddEmulatorCheckAction", InjectorEditor.InjectorFieldType.NUMBER_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new SslHttpConnection();
            }
        })));
        v2.add(EmulatorChecksPanel.createToggle((String)"AddEmulatortResponse", (Action)this.createRuleAction("AddEmulatorResponseAction", InjectorEditor.InjectorFieldType.TEXT_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new EmulatorResponsePolicy();
            }
        })));
        return v2;
    }

    @Override
    public String[] getColumnTitles() {
        return new String[]{"EmulatorCheck", "EmulatorResponse"};
    }

    @Override
    public boolean isSupported() {
        return true;
    }
}
