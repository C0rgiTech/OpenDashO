package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.actions.AbstractEditorAction;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.io.TreePathCollector;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.dox.model.ItemsMatchListType;
import com.preemptive.dasho.dox.model.ItemsMatchType;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public abstract class AbstractMatchListPanel
extends AbstractEditorAction {
    private final String includePath;
    private final String excludePath;
    private final PropertyChangeListener propertyListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            AbstractMatchListPanel.this.refresh();
            AbstractMatchListPanel.this.createPopupMenu();
            AbstractMatchListPanel.this.addListeners();
        }
    };

    public AbstractMatchListPanel(String param1, String param2, TreePathCollector param3) {
        super(new SortedTreeView(param3), new ProjectTree2(ProjectTree2.DisplayOptions.withDefaults()));
        this.includePath = param1;
        this.excludePath = param2;
    }

    @Override
    public void initialize() {
        this.showError(this.includePath);
        super.initialize();
        this.printMessage(this.includePath);
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.createPanel()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        ResourceBundleHelper.localizeComponent(this.includePath, this);
        this.handleContextMenu(null);
    }

    private final JPanel createPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(5, 2).expandBoth().fillHorizontal());
        v2.add((Component)AbstractMatchListPanel.y((JComponent)AbstractMatchListPanel.i((String)"NewItem", (Action)this.ruleTree.PATH_FLAVOR)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)AbstractMatchListPanel.y((JComponent)AbstractMatchListPanel.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)AbstractMatchListPanel.y((JComponent)AbstractMatchListPanel.i((String)"Delete", (Action)this.ruleTree.TEXT_FLAVOR)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)AbstractMatchListPanel.y((JComponent)AbstractMatchListPanel.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    public abstract boolean isEnabled(@NonNull Project var1);

    public abstract ItemsMatchListType getItems(@NonNull Project var1);

    public abstract void setItems(@NonNull Project var1, @NonNull List<ItemsMatchType> var2);

    @Override
    public void refresh() {
        if (this.isWrapText() && this.isEnabled(this.getProject())) {
            this.ruleTree.setEnabled(true);
        } else {
            this.ruleTree.clearSelection();
            this.ruleTree.setEnabled(false);
            this.ruleModel.clearState();
        }
        this.createPopupMenu();
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener(this.excludePath, this.propertyListener);
            param1.addPropertyChangeListener(this.excludePath, this.propertyListener);
        }
        try {
            this.dirty = true;
            if (param1 == null) {
                this.ruleTree.reload();
            } else {
                this.ruleTree.applyMatchList(this.getItems(param1));
            }
            this.refresh();
            this.ruleTree.clearSelection();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
        this.setItems(param1, this.ruleTree.getSelectedNodes());
    }


    private static JButton i(String param0, Action param1) {
        JButton v2 = new JButton(param0);
        v2.setAction(param1);
        return v2;
    }
    private static JComponent y(JComponent param0) {
        return param0;
    }
}
