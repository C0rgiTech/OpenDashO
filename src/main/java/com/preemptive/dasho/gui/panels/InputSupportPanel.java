package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.gui.controls.AbstractHelpAction;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.gui.controls.ClassPathEditor;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.DoubleClickMouseListener;
import com.preemptive.dasho.gui.controls.FieldHighlighter;
import com.preemptive.dasho.gui.controls.FileChooserHelper;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.HelpFileList;
import com.preemptive.dasho.support.io.JdkHomeLayout;
import com.preemptive.dasho.app.JdkPreferenceSaver;
import com.preemptive.dasho.gui.controls.ListModelAdapter;
import com.preemptive.dasho.gui.controls.PopupMenuMouseListener;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ProjectPropertySource;
import com.preemptive.dasho.project.rules.PropertyEntry;
import com.preemptive.dasho.project.rules.PropertyResolver;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.app.ToolType;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.exception.PropertyException;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Collection;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public final class InputSupportPanel
extends HelpContentView
implements ProjectListener {
    private boolean dirty;
    private final JCheckBox showCheckBox = new JCheckBox();
    private final JCheckBox hideCheckBox = new JCheckBox();
    private final JTextField inputField = new JTextField();
    private final FieldHighlighter preference = new FieldHighlighter();
    private final ListModelAdapter<String> listModel = new ListModelAdapter();
    private final HelpFileList tableModel = new HelpFileList(this, this.listModel);
    private final ProjectPropertySource fileFilter = new ProjectPropertySource(true);
    private static final String TITLE_KEY = ResourceBundleHelper.getString("InputSupport.JDKHome.MissingError");
    private final Action addAction = ResourceBundleHelper.localizeAction("InputSupport.UpAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = InputSupportPanel.this.listModel.moveUp(InputSupportPanel.this.tableModel.getSelectedIndex());
            InputSupportPanel.this.tableModel.setSelectedIndex(v2);
            InputSupportPanel.this.tableModel.ensureIndexIsVisible(v2);
            InputSupportPanel.this.refresh();
            InputSupportPanel.this.updateActions();
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & InputSupportPanel.scrollToList((JList)InputSupportPanel.this.tableModel) > 0);
        }
    });
    private final Action removeAction = ResourceBundleHelper.localizeAction("InputSupport.DownAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = InputSupportPanel.this.listModel.moveDown(InputSupportPanel.this.tableModel.getSelectedIndex());
            InputSupportPanel.this.tableModel.setSelectedIndex(v2);
            InputSupportPanel.this.tableModel.ensureIndexIsVisible(v2);
            InputSupportPanel.this.refresh();
            InputSupportPanel.this.updateActions();
        }

        @Override
        public void setEnabled(boolean param1) {
            int v2 = InputSupportPanel.scrollToList((JList)InputSupportPanel.this.tableModel);
            super.setEnabled(param1 & v2 >= 0 && v2 != InputSupportPanel.this.listModel.size() - 1);
        }
    });
    private final Action upAction = ResourceBundleHelper.localizeAction("InputSupport.NewAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = InputSupportPanel.this.listModel.addAndGetIndex("New Path");
            InputSupportPanel.this.tableModel.setSelectedIndex(v2);
            InputSupportPanel.this.tableModel.ensureIndexIsVisible(v2);
            InputSupportPanel.this.refresh();
            InputSupportPanel.this.updateActions();
            InputSupportPanel.this.browseAction.actionPerformed(null);
        }
    });
    private final Action downAction = ResourceBundleHelper.localizeAction("InputSupport.AddAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            InputSupportPanel.this.browseInputs();
        }
    });
    private final Action clearAction = ResourceBundleHelper.localizeAction("InputSupport.RemoveAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (InputSupportPanel.getSelectedListIndex((JList)InputSupportPanel.this.tableModel, (ListModelAdapter)InputSupportPanel.this.listModel)) {
                InputSupportPanel.this.updateActions();
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & InputSupportPanel.this.tableModel.getSelectedIndex() >= 0);
        }
    });
    private final PropertyChangeListener changeListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            InputSupportPanel.this.updateActions();
        }
    };
    private Action browseAction = new AbstractHelpAction(this, this.changeListener){

        @Override
        public AbstractPropertyModel access$createEditor() {
            return new ClassPathEditor(InputSupportPanel.this.getSelection());
        }

        @Override
        public int access$getRowCount() {
            return InputSupportPanel.this.tableModel.getSelectedIndex();
        }

        @Override
        public void access$updateButtons() {
        }
    };
    private final Action resetAction = ResourceBundleHelper.localizeAction("InputSupport.JDKHomeBrowseAction", new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = InputSupportPanel.this.inputField.getText();
            try {
                v3 = InputSupportPanel.this.getProject().getPropertyResolver().getProperty(v2, PropertyResolver.JDK_HOME_KEYS);
            }
            catch (PropertyException propertyException) {
                v3 = "";
            }
            String v4 = InputSupportPanel.this.resolveDetail(ResourceBundleHelper.getString("InputSupport.JDKHomeBrowseTitle"), v3, DocumentFileType.JDK_CONFIG, false, false, v2);
            if (HelpContentView.equalsIgnoreCase(v2, v4)) {
                InputSupportPanel.this.inputField.setText(v4);
                FileChooserHelper.showError(ToolType.JDK, v4);
            }
        }
    });

    public InputSupportPanel() {
        super(new GridBagLayout());
        this.tableModel.setCellRenderer(this.fileFilter);
        this.showCheckBox.setName("UseJDKHome");
        this.inputField.setName("JDKHome");
        this.hideCheckBox.setName("SetJDKHomeProperties");
        this.tableModel.addMouseListener(new DoubleClickMouseListener(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                if (this.isDoubleClick(param1)) {
                    InputSupportPanel.this.browseAction.actionPerformed(null);
                }
            }
        });
        this.tableModel.addKeyListener(new KeyAdapter(){

            @Override
            public void keyPressed(KeyEvent param1) {
                if (10 == param1.getKeyCode()) {
                    InputSupportPanel.this.browseAction.actionPerformed(null);
                }
            }
        });
        ResourceBundleHelper.localizeAction("InputSupport.PropertiesAction", this.browseAction);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        this.add((Component)InputSupportPanel.createFieldLabel((String)"InputSupport", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(3));
        this.add((Component)new JScrollPane(this.tableModel), new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().gridSize(5, 2).insetHorizontal(v1));
        this.add((Component)InputSupportPanel.wrapComponent((JComponent)InputSupportPanel.isTableEditable((String)"New", (Action)this.upAction)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopCorner(v1));
        this.add((Component)InputSupportPanel.wrapComponent((JComponent)InputSupportPanel.isTableEditable((String)"Add", (Action)this.downAction)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetsAll(v1));
        this.add((Component)InputSupportPanel.createRowPanel((JButton)InputSupportPanel.isTableEditable((String)"Up", (Action)this.addAction), (JButton)InputSupportPanel.isTableEditable((String)"Down", (Action)this.removeAction), (int)v2), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetsAll(v1));
        this.add((Component)InputSupportPanel.wrapComponent((JComponent)InputSupportPanel.isTableEditable((String)"Edit", (Action)this.browseAction)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopCorner(v1));
        this.add((Component)InputSupportPanel.wrapComponent((JComponent)InputSupportPanel.isTableEditable((String)"Remove", (Action)this.clearAction)), new GridBagConstraintsBuilder(5, 2).fillBoth().anchorNorth().insetsAll(v1));
        this.add((Component)this.createSeparator(), new GridBagConstraintsBuilder(6, 0).fillBoth().gridWidth(2).insetTopLeft(v1));
        this.add((Component)InputSupportPanel.wrapComponent((JComponent)this.showCheckBox), new GridBagConstraintsBuilder(7, 0).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)this.inputField, new GridBagConstraintsBuilder(7, 1).fillBoth().insetTopLeft(v1));
        this.add((Component)InputSupportPanel.wrapComponent((JComponent)new JButton(this.resetAction)), new GridBagConstraintsBuilder(7, 2).fillBoth().insetTopCorner(v1));
        this.add((Component)InputSupportPanel.wrapComponent((JComponent)this.hideCheckBox), new GridBagConstraintsBuilder(8, 0).gridWidth(2).anchorSouthEast().insetsEach(0, v1, v1, 3 * v1));
        this.fileFilter.setIconTextGap(UiMetrics.getLineHeightOf(this.tableModel));
        this.showCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (!InputSupportPanel.this.dirty) {
                    InputSupportPanel.this.moveDown();
                    InputSupportPanel.this.refresh();
                    InputSupportPanel.this.updateEnablement();
                    InputSupportPanel.this.updateActions();
                    InputSupportPanel.this.resetInputs();
                }
            }
        });
        this.hideCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (!InputSupportPanel.this.dirty) {
                    InputSupportPanel.this.clearFiles();
                    InputSupportPanel.this.refresh();
                    InputSupportPanel.this.updateActions();
                    InputSupportPanel.this.resetInputs();
                }
            }
        });
        this.tableModel.getInputMap().put(KeyStroke.getKeyStroke(127, 0), "X-delete");
        this.tableModel.getActionMap().put("X-delete", this.clearAction);
        this.tableModel.addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                InputSupportPanel.this.refresh();
            }
        });
        this.inputField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                if (!InputSupportPanel.this.dirty) {
                    String v4;
                    String v3;
                    Project v2 = InputSupportPanel.this.getProject();
                    if (v2 != null && HelpContentView.equalsIgnoreCase(v3 = v2.getClasspath(), v4 = InputSupportPanel.this.inputField.getText())) {
                        v2.setJDKHome(v4);
                        JdkPreferenceSaver.saveJdk(v2);
                        InputSupportPanel.this.refresh();
                        InputSupportPanel.this.updateActions();
                        InputSupportPanel.this.resetInputs();
                    }
                    InputSupportPanel.this.updateEnablement();
                }
            }
        });
        JPopupMenu v3 = new JPopupMenu();
        v3.add(new JMenuItem(this.upAction));
        v3.add(new JMenuItem(this.downAction));
        JMenuItem v4 = new JMenuItem(this.browseAction);
        AbstractRuleTreeView.registerMenuItem(v4);
        v3.add(v4);
        v3.addSeparator();
        v3.add(new JMenuItem(this.addAction));
        v3.add(new JMenuItem(this.removeAction));
        v3.add(new JMenuItem(this.clearAction));
        this.tableModel.addMouseListener(new PopupMenuMouseListener(v3));
        ResourceBundleHelper.localizeComponent("InputSupport", this);
        this.preference.rememberToolTip(this.inputField);
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setEmptyClasspath(this.listModel.snapshot());
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.dirty = true;
            this.fileFilter.setProject(param1);
            if (param1 == null) {
                this.tableModel.setEnabled(false);
                this.listModel.clear();
                this.showCheckBox.setSelected(false);
                this.hideCheckBox.setSelected(true);
                this.inputField.setText(null);
            } else {
                this.tableModel.setEnabled(true);
                this.listModel.clear();
                this.listModel.addAll((Collection)param1.getPathelementOrDirOrJarLocation());
                this.showCheckBox.setSelected(param1.isUseJDKHome());
                this.hideCheckBox.setSelected(param1.isSetJDKHomeProperties());
                this.inputField.setText(param1.getClasspath());
                this.updateEnablement();
            }
            this.refresh();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    private final void updateEnablement() {
        Project v1 = this.getProject();
        if (this.showCheckBox.isSelected()) {
            String v2 = this.inputField.getText();
            try {
                v2 = v1.getPropertyResolver().getProperty(v2, PropertyResolver.JDK_HOME_KEYS);
            }
            catch (PropertyException propertyException) {}
            if (!JdkHomeLayout.isJdkHome(v2)) {
                this.preference.highlight(this.inputField, TITLE_KEY);
                return;
            }
        }
        this.preference.restoreHighlight(this.inputField);
    }

    @Override
    public void updateActions() {
        if (!this.dirty) {
            super.updateActions();
        }
    }

    @Override
    public void refresh() {
        this.tableModel.setEnabled(this.isWrapText());
        boolean v1 = this.tableModel.isEnabled();
        this.upAction.setEnabled(v1);
        this.downAction.setEnabled(v1);
        this.addAction.setEnabled(v1);
        this.removeAction.setEnabled(v1);
        this.clearAction.setEnabled(v1);
        this.browseAction.setEnabled(v1);
        if (v1 && this.tableModel.getSelectedIndex() >= 0 && this.listModel.size() > this.tableModel.getSelectedIndex() && ((String)this.listModel.get(this.tableModel.getSelectedIndex())).startsWith("${input}")) {
            this.clearAction.setEnabled(false);
            this.browseAction.setEnabled(false);
        }
        this.showCheckBox.setEnabled(v1);
        this.inputField.setEnabled(v1 && this.showCheckBox.isSelected());
        this.resetAction.setEnabled(v1 && this.showCheckBox.isSelected());
        this.hideCheckBox.setEnabled(v1 && this.showCheckBox.isSelected());
    }

    public void moveUp() {
        this.inputField.grabFocus();
    }

    private final void moveDown() {
        Project v1 = this.getProject();
        if (v1 != null) {
            v1.setUseJDKHome(this.showCheckBox.isSelected());
        }
    }

    private final void clearFiles() {
        Project v1 = this.getProject();
        if (v1 != null) {
            v1.setSetJDKHomeProperties(this.hideCheckBox.isSelected());
        }
    }

    private final void browseInputs() {
        String[] v1 = this.resolveSection(ResourceBundleHelper.getString("InputSupport.AddBrowser"), DocumentFileType.DOX_SUB_H);
        if (v1 != null) {
            int v2 = -1;
            boolean v3 = false;
            for (String v6 : v1) {
                v3 |= this.listModel.addIfAbsent(v6);
                v2 = this.listModel.indexOf(v6);
            }
            if (v2 >= 0) {
                this.tableModel.setSelectedIndex(v2);
                this.tableModel.ensureIndexIsVisible(v2);
            }
            if (v3) {
                this.refresh();
                this.updateActions();
            }
        }
    }

    private final PropertyEntry getSelection() {
        int v1 = this.tableModel.getSelectedIndex();
        return new PropertyEntry(v1, this.listModel);
    }

    private final void resetInputs() {
        this.tableModel.repaint();
    }
}
