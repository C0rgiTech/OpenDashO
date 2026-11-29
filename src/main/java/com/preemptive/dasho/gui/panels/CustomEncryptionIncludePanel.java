package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.gui.controls.ProjectTree2;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.project.rules.NonEmptyFilter;
import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.actions.ProjectTaskAction;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.project.model.SupertypeClassesRow;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeListener;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class CustomEncryptionIncludePanel
extends NameResolvingAdapter<SupertypeClassesRow> {
    private final PropertyChangeListener PROPERTY_CHANGE_LISTENER = param1 -> {
        this.refresh();
        this.createPopupMenu();
        this.addListeners();
    };

    public CustomEncryptionIncludePanel() {
        super(new RuleFilteringVisitor(NonEmptyFilter.INSTANCE), new ProjectTaskAction(ObfuscationStep.CustomEncryption));
    }

    @Override
    public void initialize() {
        this.showError("CustomEncryptionIncl");
        super.initialize();
        this.printMessage("CustomEncryptionIncl");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.createButtonBar()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        this.handleContextMenu(null);
        ResourceBundleHelper.localizeComponent("CustomEncryptionIncl", this);
    }

    private final JPanel createButtonBar() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(5, 2).expandBoth().fillHorizontal());
        v2.add((Component)CustomEncryptionIncludePanel.wrapComponent((JComponent)CustomEncryptionIncludePanel.i((String)"NewClass", (Action)this.editItem.getAction())), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)CustomEncryptionIncludePanel.wrapComponent((JComponent)CustomEncryptionIncludePanel.i((String)"NewMethod", (Action)this.openItem.getAction())), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)CustomEncryptionIncludePanel.wrapComponent((JComponent)CustomEncryptionIncludePanel.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)CustomEncryptionIncludePanel.wrapComponent((JComponent)CustomEncryptionIncludePanel.i((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)CustomEncryptionIncludePanel.wrapComponent((JComponent)CustomEncryptionIncludePanel.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setIncludelistClassesIncludelist(((ModelTransferHandler)this.ruleTree).getSelectedNames(param1));
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("custEncryption", this.PROPERTY_CHANGE_LISTENER);
            param1.addPropertyChangeListener("custEncryption", this.PROPERTY_CHANGE_LISTENER);
        }
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ModelTransferHandler)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getCustomEncryptionIncludelistClasses());
            }
            this.refresh();
            ((ModelTransferHandler)this.ruleTree).clearSelection();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        if (this.isWrapText() && v1.isUseCustomEncryption() && v1.isOptionForDefault3()) {
            ((ModelTransferHandler)this.ruleTree).setEnabled(true);
        } else {
            ((ModelTransferHandler)this.ruleTree).clearSelection();
            ((ModelTransferHandler)this.ruleTree).setEnabled(false);
            this.ruleModel.clearState();
        }
    }


    private static JButton i(String param0, Action param1) {
        JButton v2 = new JButton(param0);
        v2.setAction(param1);
        return v2;
    }
}
