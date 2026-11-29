package com.preemptive.dasho.gui.panels;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.project.rules.AbstractInjectableRule;
import com.preemptive.dasho.project.rules.AbstractInstrumentationResponse;
import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.project.model.ChecksModelBuilder;
import com.preemptive.dasho.gui.controls.ContextPopupMenu;
import com.preemptive.dasho.support.logging.DiagnosticMessage;
import com.preemptive.dasho.gui.controls.ExcludeEntryTableModel;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.InjectorEditor;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.app.licensing.LicenseRecord;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.support.concurrent.RefreshListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.engine.protection.ShelfLifeTarget;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.gui.controls.TooltipTableCellRenderer;
import com.preemptive.dasho.gui.controls.UiEventCallback;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableColumnModel;

public abstract class AbstractRuleView
extends HelpContentView
implements ProjectListener,
RefreshListener,
UiEventCallback {
    private final String TYPE_HEADER = ResourceBundleHelper.getString(this.getCheckKey() + ".Table.Type");
    private final String DESCRIPTION_HEADER = ResourceBundleHelper.getString(this.getCheckKey() + ".Table.Desc");
    private final String PROPERTIES_HEADER = ResourceBundleHelper.getString(this.getCheckKey() + ".Table.Properties");
    public LibraryScanner rules;
    private ContextPopupMenu buttonBar;
    private final Action addAction = ResourceBundleHelper.localizeAction(this.getCheckKey() + ".AddAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleView.this.buttonBar.showAboveComponent();
        }
    });
    private final Action removeAction = ResourceBundleHelper.localizeAction(this.getCheckKey() + ".DeleteAction", new AbstractAction(){

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && AbstractRuleView.this.getProject() != null && AbstractRuleView.this.isModified());
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = AbstractRuleView.this.table.getSelectedRow();
            if (v2 >= 0) {
                BuildContext v4;
                LicenseRecord v3 = AbstractRuleView.this.tableModel.getEntryAt(AbstractRuleView.this.table.convertRowIndexToModel(v2));
                BuildContext buildContext = v4 = v3 == null ? null : v3.getMemberReference();
                if (v4 != null) {
                    TaskProgressReporter.onRuleSkipped(v4);
                }
                AbstractRuleView.this.updateActions();
                int v5 = Math.max(v2 - 1, 0);
                if (AbstractRuleView.this.table.getRowCount() > 0) {
                    AbstractRuleView.this.table.getSelectionModel().setSelectionInterval(v5, v5);
                }
                AbstractRuleView.this.table.grabFocus();
            }
        }
    });
    private final Action editAction = ResourceBundleHelper.localizeAction(this.getCheckKey() + ".EditAction", new AbstractAction(){

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && AbstractRuleView.this.getProject() != null && AbstractRuleView.this.isModified() && !AbstractRuleView.this.isDirty());
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            InjectorEditor.InjectorFieldType v5;
            int v2 = AbstractRuleView.this.table.getSelectedRow();
            if (v2 < 0) {
                return;
            }
            LicenseRecord v3 = AbstractRuleView.this.tableModel.getExcludeAt(AbstractRuleView.this.table.convertRowIndexToModel(v2));
            if (v3 == null) {
                return;
            }
            BuildContext v4 = v3.getMemberReference();
            if (v4 instanceof AbstractInjectableRule) {
                v5 = InjectorEditor.InjectorFieldType.NUMBER_TYPE;
            } else if (v4 instanceof AbstractInstrumentationResponse) {
                v5 = InjectorEditor.InjectorFieldType.TEXT_TYPE;
            } else {
                return;
            }
            AdvancedRuleDialog v6 = AbstractRuleView.this.createRuleDialog(v4, v5, false);
            v6.setVisible(true);
            if (v6.isRuleModified()) {
                TaskProgressReporter.onRuleRemoved(v4);
                AbstractRuleView.this.updateActions();
            }
            AbstractRuleView.this.table.getSelectionModel().setSelectionInterval(v2, v2);
            AbstractRuleView.this.table.grabFocus();
        }
    });
    public final ExcludeEntryTableModel tableModel = new ExcludeEntryTableModel(this.getPropertyList()){

        @Override
        public String getColumnName(int param1) {
            switch (param1) {
                case 0: {
                    return AbstractRuleView.this.TYPE_HEADER;
                }
                case 1: {
                    return AbstractRuleView.this.DESCRIPTION_HEADER;
                }
                case 2: {
                    return AbstractRuleView.this.PROPERTIES_HEADER;
                }
            }
            return "";
        }
    };
    public final JTable table = new JTable(this.tableModel){

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return this.getPreferredSize().height < this.getParent().getHeight();
        }
    };
    private final JScrollPane scrollPane = new JScrollPane(this.table);

    public abstract String getCheckKey();

    public abstract ContextPopupMenu createAddButton(JButton var1);

    public abstract String[] getColumnTitles();

    public AdvancedRuleDialog createRuleDialog(BuildContext param1, InjectorEditor.InjectorFieldType param2, boolean param3) {
        InjectorEditor v4 = this.createEditorDialog(param1, param2);
        ChecksModelBuilder v5 = this.getProject().getClassRules();
        return new AdvancedRuleDialog(this.getMainWindow(), this.rules, v4, param3, v5);
    }

    public List<DiagnosticMessage> getPropertyList() {
        ArrayList<DiagnosticMessage> v1 = new ArrayList<DiagnosticMessage>();
        v1.add(new DiagnosticMessage("action", ResourceBundleHelper.getString("Injectable.action"), false));
        v1.add(new DiagnosticMessage("response", ResourceBundleHelper.getString("Injectable.response"), true));
        v1.add(new DiagnosticMessage("source", ResourceBundleHelper.getString("Injectable.source"), false));
        v1.add(new DiagnosticMessage("probability", ResourceBundleHelper.getString("Injectable.probability"), false));
        v1.add(new DiagnosticMessage("where", ResourceBundleHelper.getString("Injectable.where"), true));
        return v1;
    }

    public AbstractRuleView() {
        super(new GridBagLayout());
        this.table.setAutoCreateRowSorter(true);
        this.table.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                if (param1.getClickCount() % 2 == 0) {
                    AbstractRuleView.this.editAction.actionPerformed(null);
                }
            }
        });
        this.table.getInputMap().put(KeyStroke.getKeyStroke(127, 0), "X-delete");
        this.table.getActionMap().put("X-delete", this.removeAction);
        this.table.getInputMap().put(KeyStroke.getKeyStroke(10, 0), "X-edit");
        this.table.getActionMap().put("X-edit", this.editAction);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)AbstractRuleView.e((String)this.getCheckKey(), (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(5));
        this.add((Component)this.scrollPane, new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().gridHeight(6).gridWidth(4).insetBottomLeft(v1));
        JButton v2 = AbstractRuleView.i((String)"Add", (Action)this.addAction);
        this.buttonBar = this.createAddButton(v2);
        this.add((Component)v2, new GridBagConstraintsBuilder(1, 4).fillBoth().anchorNorth().insetHorizontal(v1));
        this.add((Component)AbstractRuleView.i((String)"Edit", (Action)this.editAction), new GridBagConstraintsBuilder(2, 4).fillBoth().anchorNorth().insetsAll(v1));
        this.add((Component)AbstractRuleView.i((String)"Delete", (Action)this.removeAction), new GridBagConstraintsBuilder(3, 4).fillBoth().anchorNorth().insetsAll(v1));
        this.table.setPreferredScrollableViewportSize(new Dimension(16 * v1, v1));
        this.table.setColumnSelectionAllowed(false);
        this.table.setRowSelectionAllowed(true);
        this.table.setSelectionMode(0);
        this.table.getSelectionModel().addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                AbstractRuleView.this.updateButtons();
            }
        });
        TableColumnModel v3 = this.table.getColumnModel();
        v3.getColumn(0).setPreferredWidth(100);
        v3.getColumn(1).setPreferredWidth(300);
        v3.getColumn(2).setPreferredWidth(300);
        this.addAction.setEnabled(false);
        this.editAction.setEnabled(false);
        this.removeAction.setEnabled(false);
        ResourceBundleHelper.localizeComponent(this.getCheckKey(), this);
        TooltipTableCellRenderer v4 = new TooltipTableCellRenderer(this.tableModel);
        v3.getColumn(0).setCellRenderer(v4);
        v3.getColumn(1).setCellRenderer(v4);
        v3.getColumn(2).setCellRenderer(v4);
        this.setSelectedRow(7);
    }

    public void setSelectedRow(int param1) {
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 == null || param1.getClassRules() == null) {
            this.tableModel.fireTableChanged();
        } else {
            this.tableModel.setRows(param1.getClassRules(), this.getColumnTitles());
        }
        this.refresh();
    }

    @Override
    public void addProperty() {
        this.setProject2(this.getProject());
    }

    @Override
    public void projectClosed(Project param1) {
        param1.getClassRules().refresh();
    }

    @Override
    public void refresh() {
        this.updateButtons();
    }

    private final void updateButtons() {
        boolean v1 = this.canAdd();
        this.addAction.setEnabled(v1);
        this.editAction.setEnabled(v1);
        this.removeAction.setEnabled(v1);
        this.table.setEnabled(v1);
    }

    public boolean canAdd() {
        if (!contentLock) {
            return false;
        }
        Project v1 = this.getProject();
        if (v1 == null) {
            return false;
        }
        if (this.isSupported() && !v1.isMode() && v1.getInjectionSettings().getTarget() != ShelfLifeTarget.ANDROID) {
            return false;
        }
        return v1.getInjectionSettings().isInjectionActive() && !v1.isInitialized();
    }

    public boolean isSupported() {
        return false;
    }

    @Override
    public void updateActions() {
        super.updateActions();
        this.tableModel.clearRows();
    }

    public void setRules(LibraryScanner param1) {
        this.rules = param1;
    }

    private boolean isModified() {
        int v1 = this.table.getSelectedRow();
        return v1 >= 0 && v1 < this.table.getModel().getRowCount();
    }

    private final boolean isDirty() {
        if (!this.isModified()) return false;
        JTable jTable = this.table;
        if (!this.tableModel.getExcludeAt(jTable.convertRowIndexToModel(jTable.getSelectedRow())).isValid()) return false;
        return true;
    }

    public Action createRuleAction(String param1, final InjectorEditor.InjectorFieldType param2, final RuleCreator param3) {
        return ResourceBundleHelper.localizeAction(this.getCheckKey() + "." + param1, new AbstractAction(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                BuildContext v2 = param3.createCheck();
                AdvancedRuleDialog v3 = AbstractRuleView.this.createRuleDialog(v2, param2, true);
                v3.setVisible(true);
                AbstractRuleView.this.tableModel.removeExclude(new LicenseRecord(v2));
                TaskProgressReporter.onRuleAdded(v2);
                AbstractRuleView.this.updateActions();
                int v4 = AbstractRuleView.this.table.convertRowIndexToView(AbstractRuleView.this.tableModel.getRowCount() - 1);
                if (v4 > -1) {
                    AbstractRuleView.this.table.getSelectionModel().setSelectionInterval(v4, v4);
                }
                AbstractRuleView.this.table.grabFocus();
            }
        });
    }

    public InjectorEditor createEditorDialog(BuildContext param1, InjectorEditor.InjectorFieldType param2) {
        return new InjectorEditor(param1, param2);
    }

    public static interface RuleCreator {
        public BuildContext createCheck();
    }

    public static ContextPopupMenu access$getButtonBar(AbstractRuleView inst) {
        return inst.buttonBar;
    }

    public static String access$getTypeHeader(AbstractRuleView inst) {
        return inst.TYPE_HEADER;
    }

    public static String access$getDescriptionHeader(AbstractRuleView inst) {
        return inst.DESCRIPTION_HEADER;
    }

    public static String access$getPropertiesHeader(AbstractRuleView inst) {
        return inst.PROPERTIES_HEADER;
    }

    public static Action access$getEditAction(AbstractRuleView inst) {
        return inst.editAction;
    }


    private static JComponent e(String param0, int param1, int param2) {
        JTextArea v3 = new JTextArea(param0, param1, param2);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        return new JScrollPane(v3);
    }
    private static JButton i(String param0, Action param1) {
        JButton v2 = new JButton(param0);
        v2.setAction(param1);
        return v2;
    }
}
