package com.preemptive.dasho.gui.panels;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.gui.controls.ClassModelInfo;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.GroupNodeRef;
import com.preemptive.dasho.gui.controls.IconLoader;
import com.preemptive.dasho.gui.controls.InfoModule;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleCheckDescriptor;
import com.preemptive.dasho.gui.controls.UiEventCallback;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public class CustomEncryptionHelpView
extends HelpContentView
implements ProjectListener,
UiEventCallback {

    @Override
    public void setModel(LibraryScanner param1) {
    }
    private LibraryScanner properties;
    private boolean modified;
    private final JCheckBox enableCheckBox = new JCheckBox();
    private final JTextField encipherMethodField = new FilePathTextField(this);
    private final JTextField encipherValueField = new JTextField();
    private final JTextField decipherMethodField = new JTextField();
    private final ImageIcon lockIcon = IconLoader.loadIcon("lock.png");
    private final ImageIcon unlockIcon = IconLoader.loadIcon("unlock.png");
    private final CustomEncryptionIncludePanel fileChooser;
    private static final String DIALOG_TITLE = ResourceBundleHelper.getBuildDate();
    private static final String BROWSE_TITLE = ResourceBundleHelper.getString("CustomEncryption.EncipherBrowse.title");
    private final Action encipherBrowseAction = ResourceBundleHelper.localizeAction("CustomEncryption.EncipherBrowseAction", new AbstractAction(DIALOG_TITLE){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = CustomEncryptionHelpView.this.encipherMethodField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = CustomEncryptionHelpView.this.resolveTitle(BROWSE_TITLE, v2, DocumentFileType.DOX_SUB_G))) {
                CustomEncryptionHelpView.this.encipherMethodField.setText(v3);
                Objects.requireNonNull(CustomEncryptionHelpView.this.getProject()).setEncryptionJarStringencrypt(v3);
            }
        }
    });
    private final Action encipherValueBrowseAction = ResourceBundleHelper.localizeAction("CustomEncryption.EncipherMethodBrowseAction", new AbstractAction(DIALOG_TITLE){

        @Override
        public void actionPerformed(ActionEvent param1) {
            CustomEncryptionHelpView.this.browseEncipherValue();
        }
    });
    private final Action decipherBrowseAction = ResourceBundleHelper.localizeAction("CustomEncryption.DecipherMethodBrowseAction", new AbstractAction(DIALOG_TITLE){

        @Override
        public void actionPerformed(ActionEvent param1) {
            CustomEncryptionHelpView.this.browseDecipherMethod();
        }
    });
    private final AbstractDocumentChangeListener documentListener = new AbstractDocumentChangeListener(){

        @Override
        public void onDocumentChanged(DocumentEvent param1) {
            CustomEncryptionHelpView.this.updateActions();
            CustomEncryptionHelpView.this.refresh();
        }
    };

    public CustomEncryptionHelpView() {
        super(new GridBagLayout());
        this.enableCheckBox.setName("UseCustom");
        this.encipherValueField.setName("Encipher");
        this.decipherMethodField.setName("Decipher");
        this.fileChooser = new CustomEncryptionIncludePanel();
    }

    public void setProperties(LibraryScanner param1) {
        this.properties = param1;
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setEncryptionJarStringencrypt(this.encipherMethodField.getText());
        String[] v2 = this.splitMethodName(this.encipherValueField.getText());
        param1.setEncryptionClassStringencrypt(v2[0]);
        param1.setEncryptionMethodStringencrypt(v2[1]);
        String[] v3 = this.splitMethodName(this.decipherMethodField.getText());
        param1.setDecryptionClassStringencrypt(v3[0]);
        param1.setDecryptionMethodStringencrypt(v3[1]);
        this.fileChooser.projectClosed(param1);
    }

    @Override
    public void setProject2(Project param1) {
        this.modified = true;
        this.enableCheckBox.setSelected(param1.isUseCustomEncryption());
        this.encipherMethodField.setText(param1.getEncryptionJar());
        this.encipherValueField.setText(this.chooseEncipherMethod(param1.getConstantPoolTag(), param1.getEncryptionMethod()));
        this.decipherMethodField.setText(this.chooseEncipherMethod(param1.getConstantPoolTag2(), param1.getDecryptionMethod()));
        this.modified = false;
        this.fileChooser.setProject2(param1);
    }

    private final String chooseEncipherMethod(String param1, String param2) {
        StringBuilder v3 = new StringBuilder();
        boolean v4 = false;
        if (param1 != null && param1.trim().length() > 1) {
            v3.append(param1.trim());
            v4 = true;
        }
        if (param2 != null && param2.trim().length() > 1) {
            if (v4) {
                v3.append('.');
            }
            v3.append(param2.trim());
        }
        return v3.toString();
    }

    private final String[] splitMethodName(String param1) {
        String v2 = "";
        String v3 = "";
        if (param1 != null) {
            int v4 = param1.lastIndexOf(46);
            if (v4 == -1) {
                v2 = param1;
            } else {
                v2 = param1.substring(0, v4);
                v3 = param1.substring(v4 + 1);
            }
        }
        return new String[]{v2, v3};
    }

    private final void browseEncipherValue() {
        ProjectConfig v1 = new ProjectConfig(this.getProject());
        File v2 = FileUtils.getFileOrNull(v1.getProjectFile(), v1.getProperty(this.encipherMethodField.getText()));
        if (v2 == null || !v2.exists() || !v2.canRead()) {
            JOptionPane.showMessageDialog(this, "Unable to read jar " + (v2 == null ? "." : v2.getAbsolutePath() + "."), "Encryption", 0);
            return;
        }
        LibraryScanner v3 = new LibraryScanner(new LogPrintStream(System.out), v1, null);
        v3.scan(v2);
        Object[] v4 = this.createMethodOptions(v3, "java.lang.String", "java.lang.String[]");
        if (v4.length == 0) {
            JOptionPane.showMessageDialog(this, "<html>No methods found with the required signature:<br>public static String[] <i>methodName</i>(String).</html>", "Encryption", 0);
            return;
        }
        var v5 = JOptionPane.showInputDialog(this, "Choose Encryption Method:", "Encryption", 3, this.lockIcon, v4, this.encipherValueField.getText());
        if (v5 instanceof String) {
            this.encipherValueField.setText((String)v5);
        }
    }

    private final void browseDecipherMethod() {
        Object[] v1 = this.createMethodOptions(this.properties, "java.lang.String,java.lang.String", "java.lang.String");
        if (v1.length == 0) {
            JOptionPane.showMessageDialog(this, "<html>No methods found with the required signature:<br>public static String <i>methodName</i>(String, String).</html>", "Decryption", 0);
            return;
        }
        var v2 = JOptionPane.showInputDialog(this, "Choose Decryption Method:", "Decryption", 3, this.unlockIcon, v1, this.decipherMethodField.getText());
        if (v2 instanceof String) {
            this.decipherMethodField.setText((String)v2);
        }
    }

    private final Object[] createMethodOptions(LibraryScanner param1, String param2, String param3) {
        ArrayList<String> v4 = new ArrayList<String>();
        for (InfoModule v6 : param1) {
            for (GroupNodeRef v8 : v6) {
                for (ClassModelInfo v10 : v8) {
                    for (RuleCheckDescriptor v12 : v10) {
                        if (!v12.isStatic() || !v12.isPublic() || !v12.getDisplayName().equals(param2) || !v12.getDetailText().equals(param3)) continue;
                        v4.add(v10.getName() + "." + v12.getName());
                    }
                }
            }
        }
        Collections.sort(v4);
        return v4.toArray();
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)CustomEncryptionHelpView.e((String)"CustomEncryption", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).gridWidth(4).fillBoth());
        this.add((Component)CustomEncryptionHelpView.a((String)"UseCustomLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)CustomEncryptionHelpView.y((JComponent)this.enableCheckBox), new GridBagConstraintsBuilder(2, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)CustomEncryptionHelpView.a((String)"EncipherJar"), new GridBagConstraintsBuilder(3, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.encipherMethodField, new GridBagConstraintsBuilder(3, 1).fillBoth().gridWidth(2).insetTopLeft(v1));
        this.add((Component)CustomEncryptionHelpView.y((JComponent)new JButton(this.encipherBrowseAction)), new GridBagConstraintsBuilder(3, 3).fillBoth().insetTopCorner(v1));
        this.add((Component)CustomEncryptionHelpView.a((String)"EncipherLabel"), new GridBagConstraintsBuilder(4, 0).fillBoth().anchorSouth().insetTopLeft(v1));
        this.add((Component)this.encipherValueField, new GridBagConstraintsBuilder(4, 1).fillBoth().gridWidth(2).insetTopLeft(v1));
        this.add((Component)CustomEncryptionHelpView.y((JComponent)new JButton(this.encipherValueBrowseAction)), new GridBagConstraintsBuilder(4, 3).fillBoth().insetTopCorner(v1));
        this.add((Component)CustomEncryptionHelpView.a((String)"DecipherLabel"), new GridBagConstraintsBuilder(5, 0).fillBoth().anchorSouth().insetTopLeft(v1));
        this.add((Component)this.decipherMethodField, new GridBagConstraintsBuilder(5, 1).fillBoth().gridWidth(2).insetTopLeft(v1));
        this.add((Component)CustomEncryptionHelpView.y((JComponent)new JButton(this.decipherBrowseAction)), new GridBagConstraintsBuilder(5, 3).fillBoth().insetTopCorner(v1));
        this.add((Component)this.fileChooser, new GridBagConstraintsBuilder(6, 0).fillBoth().gridWidth(4).gridHeight(5).anchorSouth());
        this.add((Component)CustomEncryptionHelpView.createContentPanel(), new GridBagConstraintsBuilder(7, 1).fillHorizontal().expandBoth().gridWidth(2).insetBottom(v1));
        this.layoutExtras();
        ResourceBundleHelper.localizeComponent("CustomEncryption", this);
    }

    private final void layoutExtras() {
        this.enableCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!CustomEncryptionHelpView.this.modified && (v2 = CustomEncryptionHelpView.this.getProject()) != null) {
                    boolean v3 = CustomEncryptionHelpView.this.enableCheckBox.isSelected();
                    if (v2.isUseCustomEncryption() != v3) {
                        v2.setUseCustomEncryptionStringencrypt(v3);
                        CustomEncryptionHelpView.this.refresh();
                        CustomEncryptionHelpView.this.updateActions();
                    }
                }
            }
        });
        this.encipherValueField.getDocument().addDocumentListener(this.documentListener);
        this.decipherMethodField.getDocument().addDocumentListener(this.documentListener);
        this.encipherMethodField.getDocument().addDocumentListener(this.documentListener);
    }

    @Override
    public void refresh() {
        boolean v1 = this.isWrapText() && this.getProject().isOptionForDefault3();
        this.enableCheckBox.setEnabled(v1);
        this.encipherBrowseAction.setEnabled(v1 &= this.enableCheckBox.isSelected());
        this.encipherMethodField.setEnabled(v1);
        this.encipherValueField.setEnabled(v1);
        this.decipherMethodField.setEnabled(v1);
        this.encipherValueBrowseAction.setEnabled(v1 && this.encipherMethodField.getText().trim().length() > 0);
        this.decipherBrowseAction.setEnabled(v1);
        this.fileChooser.refresh();
    }


    private static JLabel a(String param0) {
        return new JLabel(param0);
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
