package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FileChooserHelper;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.LookAndFeelHelper;
import com.preemptive.dasho.gui.controls.NameValueTableModel;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.engine.protection.ShelfLifeKeyReader;
import com.preemptive.dasho.project.model.ShelfLifeSettings;
import com.preemptive.dasho.engine.protection.ShelfLifeToken;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class GenerateTokenDialog
extends OkCancelDialog {
    private static final String TITLE = ResourceBundleHelper.getString("GenToken.Title");
    private final MainWindow owner;
    private static final String ACTION_NAME = ResourceBundleHelper.getBuildDate();
    private static final String KEY_BROWSE_TITLE = ResourceBundleHelper.getString("GenToken.KeyBrowse.title");
    private static final String SAVE_TITLE = ResourceBundleHelper.getString("GenToken.Save.title");
    private static final String PROPERTY_COLUMN = ResourceBundleHelper.getString("GenToken.Table.Property");
    private static final Color TEXT_BACKGROUND = LookAndFeelHelper.getColor("TextField.background");
    private static final String VALUE_COLUMN = ResourceBundleHelper.getString("GenToken.Table.Value");
    private ShelfLifeToken token;
    private final JTextField keyField = new FilePathTextField(null);
    private final Action browseKeyAction = ResourceBundleHelper.localizeAction("GenToken.KeyBrowseAction", new AbstractAction(ACTION_NAME){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v2 = GenerateTokenDialog.this.keyField.getText();
            File v3 = GenerateTokenDialog.this.owner.resolveOutputFile(KEY_BROWSE_TITLE, new File(v2), DocumentFileType.DOX_ENTRY_O, null, false);
            if (v3 != null) {
                GenerateTokenDialog.this.keyField.setText(FileUtils.getCanonicalFile(v3).getPath());
            }
        }
    });
    private final Action addPropertyAction = ResourceBundleHelper.localizeAction("GenToken.AddProperty", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            GenerateTokenDialog.this.propertiesModel.getColumnCount2();
        }
    });
    private final Action deletePropertyAction = ResourceBundleHelper.localizeAction("GenToken.DeleteProperty", new AbstractAction(){

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && GenerateTokenDialog.this.hasSelectedRow());
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = GenerateTokenDialog.this.propertiesTable.getSelectedRow();
            if (v2 >= 0) {
                GenerateTokenDialog.this.propertiesModel.addRow(v2);
            }
        }
    });
    private final Action saveAction = ResourceBundleHelper.localizeAction("GenToken.SaveAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            File v2 = FileChooserHelper.chooseSaveFileWithFilter(SAVE_TITLE, DocumentFileType.DOX_ENTRY, null, "dat", GenerateTokenDialog.this.owner);
            if (v2 != null) {
                GenerateTokenDialog.this.saveToken(FileUtils.appendSuffix(v2, "dat"));
            }
        }
    });
    private final Action copyAction = ResourceBundleHelper.localizeAction("GenToken.CopyAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            GenerateTokenDialog.this.copyTokenToClipboard();
        }
    });
    private final Action cancelAction = ResourceBundleHelper.localizeAction("GenToken.CancelAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            GenerateTokenDialog.this.setVisible(false);
            GenerateTokenDialog.this.dispose();
        }
    });
    private final NameValueTableModel propertiesModel = new NameValueTableModel(){

        @Override
        public String getColumnName(int param1) {
            return param1 == 0 ? PROPERTY_COLUMN : VALUE_COLUMN;
        }

        @Override
        public void setValueAt(int param1, int param2) {
            GenerateTokenDialog.this.applyTokenFields();
        }
    };
    private final JTable propertiesTable = new JTable(this.propertiesModel){

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return this.getPreferredSize().height < this.getParent().getHeight();
        }
    };
    private final JScrollPane propertiesScrollPane = new JScrollPane(this.propertiesTable);
    private final JTextField expiryField = new JTextField(12);
    private final JComboBox<String> expiryTypeCombo = new JComboBox();
    private final JTextField warningField = new JTextField(12);
    private final JComboBox<String> warningTypeCombo = new JComboBox();

    public GenerateTokenDialog(MainWindow param1) {
        super(param1, TITLE, true);
        this.owner = param1;
        this.setDefaultCloseOperation(2);
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            this.create();
            this.setLocationRelativeTo(this.owner);
            this.pack();
            this.updateEnabledState();
        }
        super.setVisible(param1);
    }

    @Override
    public void initializeContent(BuilderPanel param1) {
        super.initializeContent(param1);
        param1.setVerticalLayout(false);
        param1.setHorizontalLayout(false);
        param1.setBorder(new MatteBorder(0, 0, 1, 0, Color.black));
        param1.configureStretch(false, false);
        this.keyField.setName("Key");
        this.expiryField.setName("Expiry");
        this.expiryTypeCombo.setName("ExpiryType");
        this.warningField.setName("Warning");
        this.warningTypeCombo.setName("WarningType");
        this.expiryTypeCombo.addItem(ResourceBundleHelper.getString("GenToken.ExpiryType.Absolute"));
        this.expiryTypeCombo.addItem(ResourceBundleHelper.getString("GenToken.ExpiryType.Relative"));
        this.warningTypeCombo.addItem(ResourceBundleHelper.getString("GenToken.WarningType.Absolute"));
        this.warningTypeCombo.addItem(ResourceBundleHelper.getString("GenToken.WarningType.Relative"));
        try {
            JTable.class.getDeclaredMethod("setAutoCreateRowSorter", Boolean.TYPE).invoke(this.propertiesTable, Boolean.TRUE);
        }
        catch (Exception exception) {}
        param1.getPrimaryComponent().addComponentSpanned(this.createContentPanel()).newItem();
        ResourceBundleHelper.localizeComponent("GenToken", this);
    }

    @Override
    public Action getOkAction() {
        return this.cancelAction;
    }

    @Override
    public void addCenterComponent(JComponent param1) {
        this.okButton.setAction(this.saveAction);
        this.okButton.setOpaque(false);
        JButton v2 = new JButton(this.copyAction);
        v2.setOpaque(false);
        this.cancelButton.setAction(this.cancelAction);
        this.cancelButton.setOpaque(false);
        param1.add(this.okButton);
        param1.add(v2);
        param1.add(this.cancelButton);
    }

    public JPanel createContentPanel() {
        JPanel v1 = new JPanel(new GridBagLayout());
        int v2 = UiMetrics.getLineHeightOf(this);
        v1.add((Component)HelpContentView.createMenuItem("KeyLabel"), new GridBagConstraintsBuilder(0, 0).anchorSouth().insetTopLeft(v2));
        v1.add((Component)this.keyField, new GridBagConstraintsBuilder(0, 1).fillBoth().expandX().gridWidth(3).insetTopLeft(v2));
        v1.add((Component)HelpContentView.wrapComponent(new JButton(this.browseKeyAction)), new GridBagConstraintsBuilder(0, 4).fillBoth().insetTopCorner(v2));
        v1.add((Component)HelpContentView.createHeadingLabel("GenToken.DatesSection"), new GridBagConstraintsBuilder(1, 0).fillBoth().gridWidth(5).insetTopCorner(v2));
        v1.add((Component)HelpContentView.createMenuItem("ExpLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v2));
        v1.add((Component)this.expiryField, new GridBagConstraintsBuilder(2, 1).insetTopLeft(v2));
        v1.add((Component)HelpContentView.wrapComponent(this.expiryTypeCombo), new GridBagConstraintsBuilder(2, 2).fillBoth().insetTopLeft(v2));
        v1.add((Component)HelpContentView.createMenuItem("WarnLabel"), new GridBagConstraintsBuilder(3, 0).anchorSouth().insetTopLeft(v2));
        v1.add((Component)this.warningField, new GridBagConstraintsBuilder(3, 1).insetTopLeft(v2));
        v1.add((Component)HelpContentView.wrapComponent(this.warningTypeCombo), new GridBagConstraintsBuilder(3, 2).fillBoth().insetTopLeft(v2));
        v1.add((Component)HelpContentView.createHeadingLabel("GenToken.PropSection"), new GridBagConstraintsBuilder(4, 0).fillBoth().gridWidth(5).insetTopCorner(v2));
        v1.add((Component)this.propertiesScrollPane, new GridBagConstraintsBuilder(5, 1).fillHorizontal().expandBoth().gridHeight(2).gridWidth(3).insetTopLeftBottom(v2));
        v1.add((Component)HelpContentView.wrapComponent(HelpContentView.isTableEditable("Add", this.addPropertyAction)), new GridBagConstraintsBuilder(5, 4).fillBoth().anchorNorth().insetTopCorner(v2));
        v1.add((Component)HelpContentView.wrapComponent(HelpContentView.isTableEditable("Delete", this.deletePropertyAction)), new GridBagConstraintsBuilder(6, 4).fillBoth().anchorNorth().insetsAll(v2));
        this.propertiesTable.setPreferredScrollableViewportSize(new Dimension(16 * v2, v2));
        this.propertiesTable.setColumnSelectionAllowed(false);
        this.propertiesTable.setRowSelectionAllowed(true);
        this.propertiesTable.setSelectionMode(0);
        this.addPropertyAction.setEnabled(false);
        this.deletePropertyAction.setEnabled(false);
        this.installListeners();
        return v1;
    }

    private final void installListeners() {
        this.propertiesTable.getSelectionModel().addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                GenerateTokenDialog.this.updateEnabledState();
            }
        });
        this.keyField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                GenerateTokenDialog.this.validateKeyFile();
            }
        });
        this.expiryField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                GenerateTokenDialog.validateDateField(GenerateTokenDialog.this.expiryField, GenerateTokenDialog.this.expiryTypeCombo);
                GenerateTokenDialog.this.applyTokenFields();
                GenerateTokenDialog.this.updateEnabledState();
            }
        });
        this.expiryTypeCombo.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                GenerateTokenDialog.validateDateField(GenerateTokenDialog.this.expiryField, GenerateTokenDialog.this.expiryTypeCombo);
                GenerateTokenDialog.this.applyTokenFields();
                GenerateTokenDialog.this.updateEnabledState();
            }
        });
        this.warningField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                GenerateTokenDialog.validateDateField(GenerateTokenDialog.this.warningField, GenerateTokenDialog.this.warningTypeCombo);
                GenerateTokenDialog.this.applyTokenFields();
                GenerateTokenDialog.this.updateEnabledState();
            }
        });
        this.warningTypeCombo.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                GenerateTokenDialog.validateDateField(GenerateTokenDialog.this.warningField, GenerateTokenDialog.this.warningTypeCombo);
                GenerateTokenDialog.this.applyTokenFields();
                GenerateTokenDialog.this.updateEnabledState();
            }
        });
    }

    public void updateEnabledState() {
        boolean v1 = this.token != null;
        this.expiryField.setEnabled(v1);
        this.expiryTypeCombo.setEnabled(v1);
        this.warningField.setEnabled(v1);
        this.warningTypeCombo.setEnabled(v1);
        this.propertiesTable.setEnabled(v1);
        this.addPropertyAction.setEnabled(v1);
        this.deletePropertyAction.setEnabled(v1);
        if (v1) {
            v1 = this.token.isExpired();
        }
        this.saveAction.setEnabled(v1);
        this.copyAction.setEnabled(v1);
    }

    private final boolean hasSelectedRow() {
        return this.propertiesTable.getSelectedRow() >= 0;
    }

    private final void validateKeyFile() {
        String v1 = this.keyField.getText();
        if (StringUtils.isNumeric(v1)) {
            this.keyField.setBackground(TEXT_BACKGROUND);
        } else {
            try {
                ShelfLifeKeyReader v2 = new ShelfLifeKeyReader(new File(v1));
                this.token = v2.getKeyInfo();
                this.applyTokenFields();
            }
            catch (RuntimeException v2) {
                throw v2;
            }
            catch (Exception exception) {
                this.token = null;
            }
            this.keyField.setBackground(this.token != null ? TEXT_BACKGROUND : Color.YELLOW);
        }
        this.updateEnabledState();
    }

    private final void applyTokenFields() {
        if (this.token != null) {
            String v1 = this.expiryField.getText();
            if (this.expiryTypeCombo.getSelectedIndex() == 0) {
                this.token.setExpirationDate(ShelfLifeSettings.parseDate(v1));
            } else {
                this.token.setExpirationPeriod(ShelfLifeSettings.parsePeriod(v1));
            }
            v1 = this.warningField.getText();
            if (this.warningTypeCombo.getSelectedIndex() == 0) {
                this.token.setWarningDate(ShelfLifeSettings.parseDate(v1));
            } else {
                this.token.setWarningPeriod(ShelfLifeSettings.parsePeriod(v1));
            }
            this.token.setProperties(this.propertiesModel.getProperties());
        }
    }

    private static void validateDateField(JTextField param0, JComboBox param1) {
        String v2 = param0.getText();
        boolean v3 = param1.getSelectedIndex() == 0 ? ShelfLifeSettings.isValidDate(v2) : ShelfLifeSettings.isValidPeriod(v2);
        param0.setBackground(v3 ? TEXT_BACKGROUND : Color.YELLOW);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final void saveToken(File param1) {
        block10: {
            if (param1 != null) {
                FileWriter v2 = null;
                try {
                    try {
                        v2 = new FileWriter(param1);
                        v2.append(this.token.getShelfLifeId());
                        v2.close();
                        v2 = null;
                    }
                    catch (IOException v3) {
                        this.owner.LOG.printErrorException(v3);
                        this.owner.showInfo("Error Saving Token", "There was an error saving the file:\n" + v3.getMessage());
                        if (v2 == null) break block10;
                        try {
                            v2.close();
                        }
                        catch (IOException iOException) {}
                    }
                }
                catch (Throwable v4) {
                    if (v2 != null) {
                        try {
                            v2.close();
                        }
                        catch (IOException iOException) {}
                    }
                    throw v4;
                }
            }
        }
    }

    private final void copyTokenToClipboard() {
        StringSelection v1 = new StringSelection(this.token.getShelfLifeId());
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(v1, new ClipboardOwner(){

            @Override
            public void lostOwnership(Clipboard param1, Transferable param2) {
            }
        });
    }

    public static JTextField accessKeyField(GenerateTokenDialog inst) {
        return inst.keyField;
    }

    public static String accessKeyBrowseTitle() {
        return KEY_BROWSE_TITLE;
    }

    public static MainWindow accessOwner(GenerateTokenDialog inst) {
        return inst.owner;
    }

    public static NameValueTableModel accessPropertiesModel(GenerateTokenDialog inst) {
        return inst.propertiesModel;
    }

    public static JTable accessPropertiesTable(GenerateTokenDialog inst) {
        return inst.propertiesTable;
    }

    public static String accessSaveTitle() {
        return SAVE_TITLE;
    }

    public static String accessPropertyColumn() {
        return PROPERTY_COLUMN;
    }

    public static String accessValueColumn() {
        return VALUE_COLUMN;
    }

    public static JTextField accessExpiryField(GenerateTokenDialog inst) {
        return inst.expiryField;
    }

    public static JComboBox accessExpiryTypeCombo(GenerateTokenDialog inst) {
        return inst.expiryTypeCombo;
    }

    public static JTextField accessWarningField(GenerateTokenDialog inst) {
        return inst.warningField;
    }

    public static JComboBox accessWarningTypeCombo(GenerateTokenDialog inst) {
        return inst.warningTypeCombo;
    }
}
