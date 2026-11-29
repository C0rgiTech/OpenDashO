package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.AbstractHelpAction;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.gui.controls.BlankTableCellRenderer;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.DoubleClickMouseListener;
import com.preemptive.dasho.support.io.FileImportHandler;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.ListTableModel;
import com.preemptive.dasho.gui.controls.NonClassPropertyEditor;
import com.preemptive.dasho.gui.controls.PopupMenuMouseListener;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.TreeTransferHandler;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.dox.model.CopyType;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableColumn;

public final class NonClassFilesView
extends HelpContentView
implements ProjectListener {
    private static final String ADD_BROWSE_TITLE = ResourceBundleHelper.getString("NonClassFiles.AddBrowseTitle");
    private static final String ADD_BROWSE_OK = ResourceBundleHelper.getString("NonClassFiles.AddBrowseOK");
    private static final String COLUMN_SOURCE = ResourceBundleHelper.getString("NonClassFiles.Table.Col.Source");
    private static final String COLUMN_DESTINATION = ResourceBundleHelper.getString("NonClassFiles.Table.Col.Destination");
    private boolean initialized;
    private static final Comparator ROW_COMPARATOR = new Comparator(){

        public int compare(Object param1, Object param2) {
            return ((CopyType)param1).getSource().compareTo(((CopyType)param2).getSource());
        }
    };
    private final BlankTableCellRenderer blankRenderer = new BlankTableCellRenderer();
    private final NonClassFilesTableModel<CopyType> tableModel = new NonClassFilesTableModel();
    private final NonClassFilesTable table = new NonClassFilesTable(this.tableModel);
    private final PropertyChangeListener projectListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            NonClassFilesView.this.tableModel.fireElementUpdated(HelpContentView.getSelectedRow(NonClassFilesView.this.table));
            NonClassFilesView.this.updateActions();
        }
    };
    private Action addAction = new AbstractHelpAction(this, this.projectListener){

        @Override
        public AbstractPropertyModel access$createEditor() {
            return new NonClassPropertyEditor((CopyType)NonClassFilesView.this.tableModel.get(this.access$getRowCount()));
        }

        @Override
        public int access$getRowCount() {
            return HelpContentView.getSelectedRow(NonClassFilesView.this.table);
        }

        @Override
        public void access$updateButtons() {
        }
    };
    private final JTextField sourceField = new FilePathTextField(this);
    private final JTextField destinationField = new JTextField();
    private final Action removeAction = ResourceBundleHelper.localizeAction("NonClassFiles.NewAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            NonClassFilesView.scrollToRow((JTable)NonClassFilesView.this.table, (int)NonClassFilesView.this.tableModel.addAndGetIndex(NonClassFilesView.this.getProject().getSourceRelativedest("New Path", null)));
            NonClassFilesView.this.refresh();
            NonClassFilesView.this.updateActions();
            NonClassFilesView.this.addAction.actionPerformed(null);
        }
    });
    private final Action browseAction = ResourceBundleHelper.localizeAction("NonClassFiles.AddAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            NonClassFilesView.this.updateButtons();
        }
    });
    private final Action copyAction = ResourceBundleHelper.localizeAction("NonClassFiles.RemoveAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (HelpContentView.isListEditable((JTable)NonClassFilesView.this.table, (ListTableModel)NonClassFilesView.this.tableModel)) {
                NonClassFilesView.this.updateActions();
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & HelpContentView.getSelectedRow(NonClassFilesView.this.table) >= 0);
        }
    });

    public NonClassFilesView() {
        super(new GridBagLayout());
        this.table.setName("Table");
        this.sourceField.setName("Source");
        this.destinationField.setName("Destination");
        this.table.getSelectionModel().addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                NonClassFilesView.this.refresh();
            }
        });
        this.table.addMouseListener(new DoubleClickMouseListener(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                if (this.isDoubleClick(param1) && NonClassFilesView.this.addAction.isEnabled()) {
                    NonClassFilesView.this.addAction.actionPerformed(null);
                }
            }
        });
        ResourceBundleHelper.localizeAction("NonClassFiles.PropertiesAction", this.addAction);
        this.table.addKeyListener(new KeyAdapter(){

            @Override
            public void keyPressed(KeyEvent param1) {
                if (10 == param1.getKeyCode() && NonClassFilesView.this.addAction.isEnabled()) {
                    NonClassFilesView.this.addAction.actionPerformed(null);
                }
            }
        });
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.table.setPreferredScrollableViewportSize(new Dimension(16 * v1, v1));
        this.add((Component)NonClassFilesView.e((String)"NonClassFiles", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(3));
        this.add((Component)new JScrollPane(this.table), new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().gridSize(4, 2).insetLeft(v1));
        this.add((Component)NonClassFilesView.y((JComponent)HelpContentView.isTableEditable((String)"New", (Action)this.removeAction)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopCorner(v1));
        this.add((Component)NonClassFilesView.y((JComponent)HelpContentView.isTableEditable((String)"Add", (Action)this.browseAction)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetAll(v1));
        this.add((Component)NonClassFilesView.y((JComponent)HelpContentView.isTableEditable((String)"Edit", (Action)this.addAction)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopCorner(v1));
        this.add((Component)NonClassFilesView.y((JComponent)HelpContentView.isTableEditable((String)"Remove", (Action)this.copyAction)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopCorner(v1));
        this.table.getInputMap().put(KeyStroke.getKeyStroke(127, 0), "X-delete");
        this.table.getActionMap().put("X-delete", this.copyAction);
        ResourceBundleHelper.localizeComponent("NonClassFiles", this);
        this.removeSelectedEntry();
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.initialized = true;
            this.tableModel.clear();
            if (param1 != null) {
                this.tableModel.addAll(param1.getCopy());
            }
            this.refresh();
            return;
        }
        finally {
            this.initialized = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
        ArrayList<CopyType> v2 = new ArrayList<CopyType>();
        int[] v3 = this.table.getSelectedRows();
        for (int v4 = 0; v4 < v3.length; ++v4) {
            v2.add(this.tableModel.get(v3[v4]));
        }
        param1.setEmptyIncludenonclassfiles(v2);
    }

    @Override
    public void refresh() {
        boolean v1 = this.isWrapText();
        this.removeAction.setEnabled(v1);
        this.browseAction.setEnabled(v1);
        this.addAction.setEnabled(v1);
        boolean v2 = v1 && this.hasChanges();
        this.copyAction.setEnabled(v2);
        this.sourceField.setEnabled(v2);
        this.destinationField.setEnabled(v2);
    }

    private final void removeSelectedEntry() {
        JPopupMenu v1 = new JPopupMenu();
        v1.add(new JMenuItem(this.removeAction));
        JMenuItem v2 = new JMenuItem(this.addAction);
        AbstractRuleTreeView.registerMenuItem(v2);
        v1.add(v2);
        v1.addSeparator();
        v1.add(new JMenuItem(this.copyAction));
        this.table.addMouseListener(new PopupMenuMouseListener(v1));
    }

    private final boolean hasChanges() {
        return NonClassFilesView.getSelectedRow((JTable)this.table) >= 0;
    }

    private final void updateButtons() {
        Project v1 = this.getProject();
        String[] v2 = this.resolveLines(ADD_BROWSE_TITLE, DocumentFileType.DOX_SUB_K, true, ADD_BROWSE_OK);
        if (v2 != null && v2.length > 0) {
            boolean v3 = false;
            for (String v6 : v2) {
                v3 |= this.isDuplicate(v1, v6);
            }
            if (v3) {
                this.refresh();
                this.updateActions();
            }
        }
    }

    private final boolean isDuplicate(Project param1, String param2) {
        return this.tableModel.addIfAbsentUsing(param1.getSourceRelativedest(param2, null), ROW_COMPARATOR);
    }

    private static class NonClassFilesTableModel<E>
    extends ListTableModel<E> {
        private NonClassFilesTableModel() {
        }

        @Override
        public String getColumnName(int param1) {
            return param1 == 0 ? COLUMN_SOURCE : COLUMN_DESTINATION;
        }

        @Override
        public int getColumnCount() {
            return 2;
        }

        @Override
        public Object getValueAt(int param1, int param2) {
            CopyType v3 = (CopyType)super.getValueAt(param1, param2);
            return param2 == 0 ? v3.getSource() : v3.getRelativedest();
        }

        @Override
        public boolean isCellEditable(int param1, int param2) {
            return false;
        }

        @Override
        public void setValueAt(Object param1, int param2, int param3) {
            throw new UnsupportedOperationException();
        }

    }

    private class NonClassFilesTable
    extends JTable
    implements FileImportHandler {
        public NonClassFilesTable(NonClassFilesTableModel param2) {
            super(param2);
            this.getColumn(0).setCellRenderer(NonClassFilesView.this.blankRenderer);
            this.setTransferHandler(new TreeTransferHandler(this.getTransferHandler()));
            try {
                JTable.class.getDeclaredMethod("setAutoCreateRowSorter", Boolean.TYPE).invoke(this, Boolean.TRUE);
            }
            catch (Exception exception) {}
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return this.getPreferredSize().height < this.getParent().getHeight();
        }

        private final TableColumn getColumn(int param1) {
            Enumeration<TableColumn> v2 = this.getColumnModel().getColumns();
            while (v2.hasMoreElements()) {
                TableColumn v3 = v2.nextElement();
                if (v3.getModelIndex() != param1) continue;
                return v3;
            }
            return null;
        }

        @Override
        public void acceptDroppedFiles(List<File> param1) {
            Project v2 = NonClassFilesView.this.getProject();
            File v3 = v2.getDoxFile();
            boolean v4 = false;
            for (File v6 : param1) {
                v4 |= NonClassFilesView.this.isDuplicate(v2, FileUtils.getRelativePathOrAbsolute(v3, v6));
            }
            if (v4) {
                NonClassFilesView.this.refresh();
                NonClassFilesView.this.updateActions();
            }
        }
    }

    public static NonClassFilesView.NonClassFilesTable access$getTable(NonClassFilesView inst) {
        return inst.table;
    }

    public static NonClassFilesView.NonClassFilesTableModel access$getTableModel(NonClassFilesView inst) {
        return inst.tableModel;
    }

    public static BlankTableCellRenderer access$getBlankRenderer(NonClassFilesView inst) {
        return inst.blankRenderer;
    }

    public static Action access$getAddAction(NonClassFilesView inst) {
        return inst.addAction;
    }

    public static String access$getSourceColumnName() {
        return COLUMN_SOURCE;
    }

    public static String access$getDestinationColumnName() {
        return COLUMN_DESTINATION;
    }


    private static JComponent e(String param0, int param1, int param2) {
        JTextArea v3 = new JTextArea(param0, param1, param2);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        return new JScrollPane(v3);
    }
    private static JComponent y(JComponent param0) {
        return param0;
    }
}
