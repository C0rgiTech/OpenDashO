package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.engine.LibraryScanner;

import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.gui.controls.ContextPopupMenu;
import com.preemptive.dasho.support.logging.DiagnosticMessage;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FieldHighlighter;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.InjectorEditor;
import com.preemptive.dasho.gui.controls.NameValueTableModel;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.actions.ShelfLifeCheckAction;
import com.preemptive.dasho.engine.protection.ShelfLifeConfig;
import com.preemptive.dasho.engine.protection.ShelfLifeKeyReader;
import com.preemptive.dasho.project.model.ShelfLifeSettings;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public final class ShelfLifePanel
extends AbstractRuleView {
    private static final String keyPath = ResourceBundleHelper.getBuildDate();
    private static final String expirationDate = ResourceBundleHelper.getString("ShelfLife.KeyBrowse.title");
    private static final String warningDate = ResourceBundleHelper.getString("ShelfLife.Table.Property");
    private static final String tokenSource = ResourceBundleHelper.getString("ShelfLife.Table.Value");
    private final JTextField keyField = new FilePathTextField(this);
    private final Action keyBrowseAction = ResourceBundleHelper.localizeAction("ShelfLife.KeyBrowseAction", new AbstractAction(keyPath){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = ShelfLifePanel.this.keyField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = ShelfLifePanel.this.resolveTitle(expirationDate, v2, DocumentFileType.DOX_ENTRY_O))) {
                ShelfLifePanel.this.keyField.setText(v3);
            }
        }
    });
    private final Action addPropertyAction = ResourceBundleHelper.localizeAction("ShelfLife.AddProperty", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            ShelfLifePanel.this.propertyTableModel.getColumnCount2();
            ShelfLifePanel.this.updateActions();
        }
    });
    private final Action deletePropertyAction = ResourceBundleHelper.localizeAction("ShelfLife.DeleteProperty", new AbstractAction(){

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && ShelfLifePanel.this.getProject() != null && ShelfLifePanel.this.isCheckEnabled());
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = ShelfLifePanel.this.propertyTable.getSelectedRow();
            if (v2 >= 0) {
                ShelfLifePanel.this.propertyTableModel.addRow(v2);
                ShelfLifePanel.this.updateActions();
            }
        }
    });
    private final NameValueTableModel propertyTableModel = new NameValueTableModel(){

        @Override
        public String getColumnName(int param1) {
            return param1 == 0 ? warningDate : tokenSource;
        }

        @Override
        public void setValueAt(int param1, int param2) {
            ShelfLifePanel.this.updateActions();
        }
    };
    private final JTable propertyTable = new JTable(this.propertyTableModel){

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return this.getPreferredSize().height < this.getParent().getHeight();
        }
    };
    private final JScrollPane propertyScrollPane = new JScrollPane(this.propertyTable);
    private final PropertyChangeListener propertyChangeListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            ShelfLifePanel.this.refresh();
        }
    };
    private final JTextField expirationPeriodField = new JTextField(12);
    private final JComboBox<String> expirationTypeCombo = new JComboBox();
    private final JTextField warningPeriodField = new JTextField(12);
    private final JComboBox<String> warningTypeCombo = new JComboBox();
    private boolean checkEnabled;
    private final FieldHighlighter shelfLifeConfig = new FieldHighlighter();

    public static boolean isValidKey(String param0) {
        return ShelfLifeSettings.isValidPeriod(param0) || ShelfLifeSettings.isValidDate(param0);
    }

    public static boolean isKnownProperty(String param0) {
        try {
            return StringUtils.isNumeric(param0) || ShelfLifeSettings.isValidPeriod(param0) || Integer.parseInt(param0) >= 0;
        }
        catch (NumberFormatException numberFormatException) {
            return false;
        }
    }

    @Override
    public String getCheckKey() {
        return "ShelfLife";
    }

    public ShelfLifePanel() {
        this.keyField.setName("Key");
        this.expirationPeriodField.setName("Expiry");
        this.expirationTypeCombo.setName("ExpiryType");
        this.warningPeriodField.setName("Warning");
        this.warningTypeCombo.setName("WarningType");
        this.expirationTypeCombo.addItem(ResourceBundleHelper.getString("ShelfLife.ExpiryType.Absolute"));
        this.expirationTypeCombo.addItem(ResourceBundleHelper.getString("ShelfLife.ExpiryType.Relative"));
        this.warningTypeCombo.addItem(ResourceBundleHelper.getString("ShelfLife.WarningType.Absolute"));
        this.warningTypeCombo.addItem(ResourceBundleHelper.getString("ShelfLife.WarningType.Relative"));
        this.propertyTable.setAutoCreateRowSorter(true);
    }

    @Override
    public ContextPopupMenu createAddButton(JButton param1) {
        ContextPopupMenu v2 = new ContextPopupMenu(param1);
        Action v3 = this.createRuleAction("AddShelfLifeCheckAction", InjectorEditor.InjectorFieldType.NUMBER_TYPE, new AbstractRuleView.RuleCreator(){

            @Override
            public BuildContext createCheck() {
                return new ShelfLifeConfig();
            }
        });
        v2.add(ShelfLifePanel.i("AddShelfLifeCheck", (Action)v3));
        return v2;
    }

    @Override
    public InjectorEditor createEditorDialog(BuildContext param1, InjectorEditor.InjectorFieldType param2) {
        return new ShelfLifeCheckAction(param1);
    }

    @Override
    public String[] getColumnTitles() {
        return new String[]{ShelfLifeConfig.CHECK_NAME};
    }

    @Override
    public void setSelectedRow(int param1) {
        int v2 = UiMetrics.getLineHeightOf(this);
        this.add((Component)ShelfLifePanel.a("ShelfLife.DefaultsSection"), new GridBagConstraintsBuilder(param1++, 0).fillBoth().gridWidth(5).insetHorizontal(v2));
        this.add((Component)ShelfLifePanel.a((String)"KeyLabel"), new GridBagConstraintsBuilder(param1, 0).anchorSouth().insetTopLeft(v2));
        this.add((Component)this.keyField, new GridBagConstraintsBuilder(param1, 1).fillBoth().expandX().gridWidth(3).insetTopLeft(v2));
        this.add((Component)ShelfLifePanel.y((JComponent)new JButton(this.keyBrowseAction)), new GridBagConstraintsBuilder(param1++, 4).fillBoth().insetTopCorner(v2));
        this.add((Component)ShelfLifePanel.a((String)"ExpLabel"), new GridBagConstraintsBuilder(param1, 0).anchorSouth().insetTopLeft(v2));
        this.add((Component)this.expirationPeriodField, new GridBagConstraintsBuilder(param1, 1).insetTopLeft(v2));
        this.add((Component)ShelfLifePanel.y(this.expirationTypeCombo), new GridBagConstraintsBuilder(param1++, 2).fillBoth().insetTopLeft(v2));
        this.add((Component)ShelfLifePanel.a((String)"WarnLabel"), new GridBagConstraintsBuilder(param1, 0).anchorSouth().insetTopLeft(v2));
        this.add((Component)this.warningPeriodField, new GridBagConstraintsBuilder(param1, 1).insetTopLeft(v2));
        this.add((Component)ShelfLifePanel.y(this.warningTypeCombo), new GridBagConstraintsBuilder(param1++, 2).fillBoth().insetTopLeft(v2));
        this.add((Component)this.propertyScrollPane, new GridBagConstraintsBuilder(param1, 0).fillHorizontal().gridHeight(3).gridWidth(4).insetTopLeftBottom(v2));
        this.add((Component)ShelfLifePanel.y((JComponent)ShelfLifePanel.i((String)"Add", (Action)this.addPropertyAction)), new GridBagConstraintsBuilder(param1++, 4).fillBoth().anchorNorth().insetTopCorner(v2));
        this.add((Component)ShelfLifePanel.y((JComponent)ShelfLifePanel.i((String)"Delete", (Action)this.deletePropertyAction)), new GridBagConstraintsBuilder(param1++, 4).fillBoth().anchorNorth().insetsAll(v2));
        this.add((Component)ShelfLifePanel.createContentPanel(), new GridBagConstraintsBuilder(param1, 4).expandY().insetTopLeft(v2));
        this.propertyTable.setPreferredScrollableViewportSize(new Dimension(16 * v2, v2));
        this.propertyTable.setColumnSelectionAllowed(false);
        this.propertyTable.setRowSelectionAllowed(true);
        this.propertyTable.setSelectionMode(0);
        this.addPropertyAction.setEnabled(false);
        this.deletePropertyAction.setEnabled(false);
        this.addPropertyRow();
        ResourceBundleHelper.localizeComponent("ShelfLife", this);
        this.shelfLifeConfig.rememberToolTip(this.expirationPeriodField);
        this.shelfLifeConfig.rememberToolTip(this.warningPeriodField);
        this.shelfLifeConfig.rememberToolTip(this.keyField);
    }

    private final void addPropertyRow() {
        this.propertyTable.getSelectionModel().addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                ShelfLifePanel.this.refresh();
            }
        });
        this.keyField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!ShelfLifePanel.this.checkEnabled && (v2 = ShelfLifePanel.this.getProject()) != null) {
                    ShelfLifeSettings v3 = v2.getShelfLifeSettings();
                    String v4 = ShelfLifePanel.this.keyField.getText();
                    if (HelpContentView.equalsIgnoreCase(v3.getKey(), v4)) {
                        v3.setKey(v4);
                        ShelfLifePanel.this.refreshTable();
                        ShelfLifePanel.this.updateActions();
                    }
                }
            }
        });
        this.expirationPeriodField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!ShelfLifePanel.this.checkEnabled && (v2 = ShelfLifePanel.this.getProject()) != null) {
                    ShelfLifeSettings v3 = v2.getShelfLifeSettings();
                    String v4 = ShelfLifePanel.this.expirationPeriodField.getText();
                    if (HelpContentView.equalsIgnoreCase(ShelfLifePanel.this.readExpirationDate(v3), v4)) {
                        ShelfLifePanel.this.writeCheckSettings(v3);
                        ShelfLifePanel.this.updateActions();
                    }
                }
            }
        });
        this.expirationTypeCombo.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ShelfLifePanel.this.checkEnabled && (v2 = ShelfLifePanel.this.getProject()) != null) {
                    ShelfLifePanel.this.writeCheckSettings(v2.getShelfLifeSettings());
                    ShelfLifePanel.this.refresh();
                    ShelfLifePanel.this.updateActions();
                }
            }
        });
        this.warningPeriodField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!ShelfLifePanel.this.checkEnabled && (v2 = ShelfLifePanel.this.getProject()) != null) {
                    ShelfLifeSettings v3 = v2.getShelfLifeSettings();
                    String v4 = ShelfLifePanel.this.warningPeriodField.getText();
                    if (HelpContentView.equalsIgnoreCase(ShelfLifePanel.this.readWarningDate(v3), v4)) {
                        ShelfLifePanel.this.loadCheckSettings(v3);
                        ShelfLifePanel.this.updateActions();
                    }
                }
            }
        });
        this.warningTypeCombo.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ShelfLifePanel.this.checkEnabled && (v2 = ShelfLifePanel.this.getProject()) != null) {
                    ShelfLifePanel.this.loadCheckSettings(v2.getShelfLifeSettings());
                    ShelfLifePanel.this.refresh();
                    ShelfLifePanel.this.updateActions();
                }
            }
        });
    }

    @Override
    public void refresh() {
        super.refresh();
        boolean v1 = this.isWrapText() && this.getProject().getInjectionSettings().isInjectionActive();
        this.keyField.setEnabled(v1);
        this.keyBrowseAction.setEnabled(v1);
        this.expirationPeriodField.setEnabled(v1);
        this.expirationTypeCombo.setEnabled(v1);
        this.warningPeriodField.setEnabled(v1);
        this.warningTypeCombo.setEnabled(v1);
        this.propertyTable.setEnabled(v1);
        this.addPropertyAction.setEnabled(v1);
        this.deletePropertyAction.setEnabled(v1);
    }

    @Override
    public void setProject2(Project param1) {
        super.setProject2(param1);
        if (param1 != null) {
            param1.removePropertyChangeListener("inst.enabled", this.propertyChangeListener);
            param1.addPropertyChangeListener("inst.enabled", this.propertyChangeListener);
        }
        ShelfLifeSettings v2 = param1 == null ? null : param1.getShelfLifeSettings();
        this.readFromConfig(v2);
        this.writeExpirationDate(v2);
        this.writeWarningDate(v2);
        this.loadSettings(v2);
    }

    private final void loadSettings(ShelfLifeSettings param1) {
        try {
            this.checkEnabled = true;
            this.propertyTableModel.setProperties(param1 == null ? null : param1.getProperties());
            return;
        }
        finally {
            this.checkEnabled = false;
        }
    }

    private final String readExpirationDate(ShelfLifeSettings param1) {
        String v2 = param1.getDate();
        return v2 == null ? param1.getPeriod() : v2;
    }

    private final void writeExpirationDate(ShelfLifeSettings param1) {
        int v2 = 0;
        String v3 = null;
        if (param1 != null && (v3 = param1.getDate()) == null && (v3 = param1.getPeriod()) != null) {
            v2 = 1;
        }
        this.applyRowValues(v2, v3, this.expirationPeriodField, this.expirationTypeCombo);
    }

    private final void writeCheckSettings(ShelfLifeSettings param1) {
        String v2 = this.expirationPeriodField.getText();
        switch (this.expirationTypeCombo.getSelectedIndex()) {
            case 0: {
                param1.setDate(v2);
                break;
            }
            case 1: {
                param1.setPeriod(v2);
                break;
            }
            default: {
                throw new RuntimeException(); // no message in bytecode
            }
        }
        this.syncComboWithField(this.expirationPeriodField, this.expirationTypeCombo);
    }

    private final String readWarningDate(ShelfLifeSettings param1) {
        String v2 = param1.getWarningDate();
        return v2 == null ? param1.getWarningPeriod() : v2;
    }

    private final void writeWarningDate(ShelfLifeSettings param1) {
        int v2 = 0;
        String v3 = null;
        if (param1 != null && (v3 = param1.getWarningDate()) == null && (v3 = param1.getWarningPeriod()) != null) {
            v2 = 1;
        }
        this.applyRowValues(v2, v3, this.warningPeriodField, this.warningTypeCombo);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final void applyRowValues(int param1, String param2, JTextField param3, JComboBox<String> param4) {
        try {
            this.checkEnabled = true;
            param3.setText(param2);
            param4.setSelectedIndex(param1);
            this.syncComboWithField(param3, param4);
            return;
        }
        finally {
            this.checkEnabled = false;
        }
    }

    private final void loadCheckSettings(ShelfLifeSettings param1) {
        String v2 = this.warningPeriodField.getText();
        switch (this.warningTypeCombo.getSelectedIndex()) {
            case 0: {
                param1.setWarningDate(v2);
                break;
            }
            case 1: {
                param1.setWarningPeriod(v2);
                break;
            }
            default: {
                throw new RuntimeException(); // no message in bytecode
            }
        }
        this.syncComboWithField(this.warningPeriodField, this.warningTypeCombo);
    }

    private final void readFromConfig(ShelfLifeSettings param1) {
        try {
            this.checkEnabled = true;
            this.keyField.setText(param1 == null ? null : param1.getKey());
            this.refreshTable();
            return;
        }
        finally {
            this.checkEnabled = false;
        }
    }

    private final void refreshTable() {
        String v1 = this.keyField.getText();
        if (StringUtils.isNumeric(v1) || ShelfLifeSettings.isValidPeriod(v1)) {
            this.shelfLifeConfig.restoreHighlight(this.keyField);
        } else {
            File v2 = new File(v1);
            try {
                if (!v2.isAbsolute()) {
                    File v4;
                    Project v3 = this.getProject();
                    File file = v4 = v3 == null ? null : v3.getProjectDirectory();
                    if (v4 != null) {
                        v2 = new File(v4.getParentFile(), v1);
                    }
                }
                new ShelfLifeKeyReader(v2);
                this.shelfLifeConfig.restoreHighlight(this.keyField);
            }
            catch (RuntimeException v3) {
                throw v3;
            }
            catch (Exception exception) {
                this.shelfLifeConfig.highlight(this.keyField, null);
            }
        }
    }

    @Override
    public void projectClosed(Project param1) {
        super.projectClosed(param1);
        param1.getShelfLifeSettings().setProperties(this.propertyTableModel.getProperties());
    }

    private final boolean isCheckEnabled() {
        return this.propertyTable.getSelectedRow() >= 0;
    }

    private final void syncComboWithField(JTextField param1, JComboBox param2) {
        boolean v4;
        String v3 = param1.getText();
        switch (param2.getSelectedIndex()) {
            case 0: {
                v4 = ShelfLifePanel.isValidKey(v3);
                break;
            }
            case 1: {
                v4 = ShelfLifePanel.isKnownProperty(v3);
                break;
            }
            default: {
                throw new RuntimeException(); // no message in bytecode
            }
        }
        if (v4) {
            this.shelfLifeConfig.restoreHighlight(param1);
        } else {
            this.shelfLifeConfig.highlight(param1, null);
        }
    }

    private final DiagnosticMessage parseDate(String param1) {
        String v2 = ResourceBundleHelper.getString("ShelfLife." + param1);
        return new DiagnosticMessage(param1, v2, false);
    }

    @Override
    public List<DiagnosticMessage> getPropertyList() {
        List<DiagnosticMessage> v1 = super.getPropertyList();
        v1.add(this.parseDate("expirationDate"));
        v1.add(this.parseDate("warningDate"));
        v1.add(this.parseDate("startDateSource"));
        v1.add(this.parseDate("expirationPeriod"));
        v1.add(this.parseDate("warningPeriod"));
        v1.add(this.parseDate("tokenSource"));
        for (int v2 = 0; v2 < v1.size(); ++v2) {
            if (!v1.get(v2).getKey().equals("response")) continue;
            v1.remove(v2);
            break;
        }
        return v1;
    }

    @Override
    public void setModel(LibraryScanner param1) {
        this.setRules(param1);
    }


    private static JLabel a(String param0) {
        return new JLabel(param0);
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
