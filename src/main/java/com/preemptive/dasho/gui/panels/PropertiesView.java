package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.DoubleClickMouseListener;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.collections.NameValueRow;
import com.preemptive.dasho.gui.controls.NameValueTableModel;
import com.preemptive.dasho.gui.controls.PopupMenuMouseListener;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.support.concurrent.RefreshListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.gui.controls.UserPropertiesPropEditor;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Collections;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.DefaultRowSorter;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableModel;

public final class PropertiesView
extends HelpContentView
implements ProjectListener,
RefreshListener {
    private static final String propertyTable = ResourceBundleHelper.getString("Properties.Table.Property");
    private static final String tableModel = ResourceBundleHelper.getString("Properties.Table.Value");
    private final Action project = ResourceBundleHelper.localizeAction("Properties.NewAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = PropertiesView.this.addAction.convertRowIndexToView(PropertiesView.this.propertyList.getColumnCount2());
            PropertiesView.this.removeProperty();
            PropertiesView.this.updateActions();
            PropertiesView.this.addAction.setRowSelectionInterval(v2, v2);
            PropertiesView.this.editAction.actionPerformed(null);
        }
    });
    private final Action listModel = ResourceBundleHelper.localizeAction("Properties.DeleteAction", new AbstractAction(){

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && PropertiesView.this.getProject() != null && PropertiesView.this.isModified());
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = PropertiesView.this.addAction.convertRowIndexToModel(PropertiesView.this.addAction.getSelectedRow());
            if (v2 >= 0) {
                PropertiesView.this.addAction.clearSelection();
                PropertiesView.this.propertyList.addRow(v2);
                PropertiesView.this.removeProperty();
                PropertiesView.this.updateActions();
            }
        }
    });
    private final NameValueTableModel propertyList = new NameValueTableModel(){

        @Override
        public String getColumnName(int param1) {
            return param1 == 0 ? propertyTable : tableModel;
        }

        @Override
        public void setValueAt(int param1, int param2) {
            PropertiesView.this.removeProperty();
            PropertiesView.this.updateActions();
        }

        @Override
        public boolean isCellEditable(int param1, int param2) {
            return false;
        }
    };
    private final JTable addAction = new JTable(this.propertyList){

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return this.getPreferredSize().height < this.getParent().getHeight();
        }
    };
    private final PropertyChangeListener deleteAction = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            PropertiesView.this.updateActions();
            int v2 = HelpContentView.getSelectedRow(PropertiesView.this.addAction);
            PropertiesView.this.addAction.getRowSorter().rowsUpdated(v2, v2);
        }
    };
    private final Action editAction = ResourceBundleHelper.localizeAction("Properties.PropertiesAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = HelpContentView.getSelectedRow(PropertiesView.this.addAction);
            if (v2 >= 0) {
                UserPropertiesPropEditor v3 = new UserPropertiesPropEditor(PropertiesView.this.createSelectedRow(), PropertiesView.this.getProject());
                v3.addPropertyChangeListener(PropertiesView.this.deleteAction);
                new TextInputDialog(PropertiesView.this.getMainWindow(), v3).setVisible(true);
                v3.removePropertyChangeListener(PropertiesView.this.deleteAction);
                if (PropertiesView.this.propertyList.isCellEditable()) {
                    PropertiesView.this.addProperty();
                }
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && HelpContentView.getSelectedRow(PropertiesView.this.addAction) >= 0);
        }
    });
    private final JScrollPane modified = new JScrollPane(this.addAction);

    public PropertiesView() {
        super(new GridBagLayout());
        this.addAction.setAutoCreateRowSorter(true);
        RowSorter<? extends TableModel> v1 = this.addAction.getRowSorter();
        v1.setSortKeys(Collections.singletonList(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
        if (v1 instanceof DefaultRowSorter) {
            ((DefaultRowSorter)v1).setSortsOnUpdates(true);
        }
        this.addAction.addMouseListener(new DoubleClickMouseListener(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                if (this.isDoubleClick(param1) && PropertiesView.this.editAction.isEnabled()) {
                    PropertiesView.this.editAction.actionPerformed(null);
                }
            }
        });
        this.addAction.addKeyListener(new KeyAdapter(){

            @Override
            public void keyPressed(KeyEvent param1) {
                if (10 == param1.getKeyCode() && PropertiesView.this.editAction.isEnabled()) {
                    PropertiesView.this.editAction.actionPerformed(null);
                }
            }
        });
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)PropertiesView.createFieldLabel((String)"Properties", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(2));
        this.add((Component)this.modified, new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().gridHeight(3).insetBottomLeft(v1));
        this.add((Component)PropertiesView.y((JComponent)PropertiesView.i((String)"Add", (Action)this.project)), new GridBagConstraintsBuilder(1, 1).fillBoth().anchorNorth().insetAll(v1));
        this.add((Component)PropertiesView.y((JComponent)PropertiesView.i((String)"Edit", (Action)this.editAction)), new GridBagConstraintsBuilder(2, 1).fillBoth().anchorNorth().insetTopCorner(v1));
        this.add((Component)PropertiesView.y((JComponent)PropertiesView.i((String)"Delete", (Action)this.listModel)), new GridBagConstraintsBuilder(3, 1).fillBoth().anchorNorth().insetTopCorner(v1));
        this.addAction.setPreferredScrollableViewportSize(new Dimension(16 * v1, v1));
        this.addAction.setColumnSelectionAllowed(false);
        this.addAction.setRowSelectionAllowed(true);
        this.addAction.setSelectionMode(0);
        this.addAction.getSelectionModel().addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                PropertiesView.this.refresh();
            }
        });
        this.project.setEnabled(false);
        this.listModel.setEnabled(false);
        this.editAction.setEnabled(false);
        ResourceBundleHelper.localizeComponent("Properties", this);
        this.reset();
    }

    private final void reset() {
        JPopupMenu v1 = new JPopupMenu();
        v1.add(new JMenuItem(this.project));
        JMenuItem v2 = new JMenuItem(this.editAction);
        AbstractRuleTreeView.registerMenuItem(v2);
        v1.add(v2);
        v1.addSeparator();
        v1.add(new JMenuItem(this.listModel));
        this.addAction.addMouseListener(new PopupMenuMouseListener(v1));
    }

    private final NameValueRow createSelectedRow() {
        JTable jTable = this.addAction;
        int v1 = jTable.convertRowIndexToModel(PropertiesView.getSelectedRow(jTable));
        return new NameValueRow(v1, this.propertyList);
    }

    @Override
    public void setProject2(Project param1) {
        this.propertyList.setProperties(param1 == null ? null : param1.getPropertyNameValue());
        this.refresh();
    }

    @Override
    public void addProperty() {
        this.setProject2(this.getProject());
    }

    private final void removeProperty() {
        this.getProject().setEmptyNameValueProperty(this.propertyList.getProperties());
    }

    @Override
    public void projectClosed(Project param1) {
    }

    @Override
    public void refresh() {
        boolean v1 = contentLock && this.getProject() != null;
        this.project.setEnabled(v1);
        this.listModel.setEnabled(v1);
        this.editAction.setEnabled(v1);
    }

    private final boolean isModified() {
        return this.addAction.getSelectedRow() >= 0;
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
