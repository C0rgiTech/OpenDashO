package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.engine.LibraryScanner;


import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.gui.controls.ContextPopupMenu;
import com.preemptive.dasho.support.logging.DiagnosticMessage;
import com.preemptive.dasho.gui.controls.InjectorEditor;
import com.preemptive.dasho.app.ProgramExecutionTask;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.project.rules.RuleElement;
import java.util.List;
import javax.swing.Action;
import javax.swing.JButton;

public final class TamperCheckPanel
extends AbstractRuleView {

    @Override
    public void setModel(LibraryScanner param1) {
        this.setRules(param1);
    }
    @Override
    public String getCheckKey() {
        return "Tamper";
    }

    @Override
    public ContextPopupMenu createAddButton(JButton param1) {
        ContextPopupMenu v2 = new ContextPopupMenu(param1);
        v2.add(TamperCheckPanel.createToggle((String)"AddTamperCheck", (Action)this.createRuleAction("AddTamperCheckAction", InjectorEditor.InjectorFieldType.NUMBER_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new ProgramExecutionTask();
            }
        })));
        v2.add(TamperCheckPanel.createToggle((String)"AddTamperResponse", (Action)this.createRuleAction("AddTamperResponseAction", InjectorEditor.InjectorFieldType.TEXT_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new RuleElement();
            }
        })));
        return v2;
    }

    @Override
    public String[] getColumnTitles() {
        return new String[]{"TamperCheck", "TamperResponse"};
    }

    @Override
    public List<DiagnosticMessage> getPropertyList() {
        List<DiagnosticMessage> v1 = super.getPropertyList();
        v1.add(new DiagnosticMessage("alias", ResourceBundleHelper.getString("TamperCheck.alias"), false));
        v1.add(new DiagnosticMessage("storepass", ResourceBundleHelper.getString("TamperCheck.storepass"), ResourceBundleHelper.getString("TamperCheck.passSet")));
        v1.add(new DiagnosticMessage("keystore", ResourceBundleHelper.getString("TamperCheck.keystore"), false));
        v1.add(new DiagnosticMessage("storetype", ResourceBundleHelper.getString("TamperCheck.storetype"), false));
        return v1;
    }

    @Override
    public InjectorEditor createEditorDialog(BuildContext param1, InjectorEditor.InjectorFieldType param2) {
        if (param1 instanceof ProgramExecutionTask) {
            return new TamperCheckEditorPanel(param1, this);
        }
        return super.createEditorDialog(param1, param2);
    }
}
