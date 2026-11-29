package com.preemptive.dasho.gui.panels;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FieldHighlighter;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.project.model.ProjectSettings;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.event.DocumentEvent;
import javax.swing.JLabel;

public class SigningSettingsView
extends HelpContentView
implements ProjectListener {
    /** CFR dropped this helper; rebuild the label used in grid layouts. */
    private static final String ALIAS_REQUIRED_MESSAGE = ResourceBundleHelper.getString("Signing.Error.AliasReq");
    private static final String STORE_PASSWORD_REQUIRED_MESSAGE = ResourceBundleHelper.getString("Signing.Error.StorePasswordReq");
    private static final String SIG_FILE_INVALID_MESSAGE = ResourceBundleHelper.getString("Signing.Error.SigBadChar");
    private boolean updating;
    private final JCheckBox enabledCheckBox = new JCheckBox();
    private final JTextField customPathField = new FilePathTextField(this);
    private final Action customPathBrowseAction = ResourceBundleHelper.localizeAction("Signing.CustomPathBrowseAction", new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = SigningSettingsView.this.customPathField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = SigningSettingsView.this.resolveText(ResourceBundleHelper.getString("Signing.CustomPathBrowseTitle"), SigningSettingsView.this.customPathField.getText(), SigningSettingsView.this.getProject().isSpring() ? DocumentFileType.SIGNING_ANDROID_CONFIG : DocumentFileType.SIGNING_JAVA_CONFIG, false, false))) {
                SigningSettingsView.this.customPathField.setText(v3);
            }
        }
    });
    private final JTextField keystoreField = new FilePathTextField(this);
    private final Action keystoreBrowseAction = ResourceBundleHelper.localizeAction("Signing.KeystoreBrowseAction", new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = SigningSettingsView.this.keystoreField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = SigningSettingsView.this.resolveTitle(ResourceBundleHelper.getString("Signing.KeystoreBrowseTitle"), SigningSettingsView.this.keystoreField.getText(), DocumentFileType.DOX_ENTRY_ALT))) {
                SigningSettingsView.this.keystoreField.setText(v3);
            }
        }
    });
    private final JPasswordField keystorePasswordField = new JPasswordField();
    private final JToggleButton showKeystorePasswordToggle = new JToggleButton();
    private final JTextField keystoreTypeField = new JTextField();
    private final JTextField keyAliasField = new JTextField();
    private final JPasswordField keyPasswordField = new JPasswordField();
    private final JToggleButton showKeyPasswordToggle = new JToggleButton();
    private final JTextField sigFileField = new JTextField();
    private final JCheckBox internalSigFileCheckBox = new JCheckBox();
    private final JCheckBox sectionsOnlyCheckBox = new JCheckBox();
    private final JTextField addArgsField = new JTextField();
    private final char keystoreEchoChar;
    private final char keyEchoChar;
    private final FieldHighlighter validationSupport = new FieldHighlighter();

    public SigningSettingsView() {
        super(new GridBagLayout());
        this.enabledCheckBox.setName("Enabled");
        this.customPathField.setName("CustomPath");
        this.keystoreField.setName("Keystore");
        this.keystorePasswordField.setName("KeystorePassword");
        this.showKeystorePasswordToggle.setName("ShowKeystorePassword");
        this.keystoreTypeField.setName("KeystoreType");
        this.keyAliasField.setName("KeyAlias");
        this.keyPasswordField.setName("KeyPassword");
        this.showKeyPasswordToggle.setName("ShowKeyPassword");
        this.sigFileField.setName("SigFile");
        this.internalSigFileCheckBox.setName("IntSigFile");
        this.sectionsOnlyCheckBox.setName("SectionsOnly");
        this.addArgsField.setName("AddArgs");
        this.keystoreEchoChar = this.keystorePasswordField.getEchoChar();
        this.keyEchoChar = this.keyPasswordField.getEchoChar();
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        this.add((Component)SigningSettingsView.a("Signing"), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(5));
        this.add((Component)SigningSettingsView.a((String)"EnableLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.enabledCheckBox, new GridBagConstraintsBuilder(1, 1).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)SigningSettingsView.a((String)"CustomPathLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.customPathField, new GridBagConstraintsBuilder(2, 1).fillBoth().gridWidth(3).insetsEach(v2, 0, 0, v1));
        this.add((Component)new JButton(this.customPathBrowseAction), new GridBagConstraintsBuilder(2, 4).fillBoth().insetsEach(v2, v1, 0, v1));
        this.add((Component)SigningSettingsView.createHeadingLabel((String)"Signing.KeystoreSection"), new GridBagConstraintsBuilder(3, 0).fillBoth().gridWidth(5).insetTopCorner(v1));
        this.add((Component)SigningSettingsView.a((String)"KeystoreLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.keystoreField, new GridBagConstraintsBuilder(4, 1).fillBoth().gridWidth(3).insetsEach(v2, 0, 0, v1));
        this.add((Component)new JButton(this.keystoreBrowseAction), new GridBagConstraintsBuilder(4, 4).fillBoth().insetsEach(v2, v1, 0, v1));
        this.add((Component)SigningSettingsView.a((String)"KeystoreTypeLabel"), new GridBagConstraintsBuilder(5, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.keystoreTypeField, new GridBagConstraintsBuilder(5, 1).fillBoth().insetsEach(v2, 0, 0, v1));
        this.add((Component)SigningSettingsView.a((String)"KeystorePasswordLabel"), new GridBagConstraintsBuilder(5, 2).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.keystorePasswordField, new GridBagConstraintsBuilder(5, 3).fillBoth().expandX().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.showKeystorePasswordToggle, new GridBagConstraintsBuilder(5, 4).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)SigningSettingsView.createHeadingLabel((String)"Signing.KeySection"), new GridBagConstraintsBuilder(6, 0).fillBoth().gridWidth(5).insetTopCorner(v1));
        this.add((Component)SigningSettingsView.a((String)"KeyAliasLabel"), new GridBagConstraintsBuilder(7, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.keyAliasField, new GridBagConstraintsBuilder(7, 1).fillBoth().insetsEach(v2, 0, 0, v1));
        this.add((Component)SigningSettingsView.a((String)"KeyPasswordLabel"), new GridBagConstraintsBuilder(7, 2).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.keyPasswordField, new GridBagConstraintsBuilder(7, 3).fillBoth().expandX().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.showKeyPasswordToggle, new GridBagConstraintsBuilder(7, 4).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)SigningSettingsView.createHeadingLabel((String)"Signing.OptionsSection"), new GridBagConstraintsBuilder(10, 0).fillBoth().gridWidth(5).insetTopCorner(v1));
        this.add((Component)SigningSettingsView.a((String)"SigFileLabel"), new GridBagConstraintsBuilder(11, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.sigFileField, new GridBagConstraintsBuilder(11, 1).fillBoth().insetsEach(v2, 0, 0, v1));
        this.add((Component)SigningSettingsView.a((String)"IntSigFileLabel"), new GridBagConstraintsBuilder(12, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.internalSigFileCheckBox, new GridBagConstraintsBuilder(12, 1).anchorSouthEast().insetsEach(v2, 0, 0, v1));
        this.add((Component)SigningSettingsView.a((String)"SectionsOnlyLabel"), new GridBagConstraintsBuilder(12, 2).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.sectionsOnlyCheckBox, new GridBagConstraintsBuilder(12, 3).anchorSouthEast().insetsEach(v2, 0, 0, v1));
        this.add((Component)SigningSettingsView.a((String)"AddArgsLabel"), new GridBagConstraintsBuilder(13, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)this.addArgsField, new GridBagConstraintsBuilder(13, 1).fillBoth().expandX().insetsEach(v2, 0, 0, v1));
        this.add((Component)SigningSettingsView.createContentPanel(), new GridBagConstraintsBuilder(14, 1).expandBoth().gridWidth(3).insetBottom(v1));
        this.installListeners();
        ResourceBundleHelper.localizeComponent("Signing", this);
        this.validationSupport.rememberToolTip(this.keystorePasswordField);
        this.validationSupport.rememberToolTip(this.keyAliasField);
        this.validationSupport.rememberToolTip(this.sigFileField);
    }

    @Override
    public void setProject2(Project param1) {
        this.populateKeystoreFields(param1);
        try {
            this.updating = true;
            if (param1 == null) {
                this.enabledCheckBox.setEnabled(false);
                this.enabledCheckBox.setSelected(false);
                this.customPathField.setText(null);
                this.keyPasswordField.setText(null);
                this.internalSigFileCheckBox.setSelected(false);
                this.sectionsOnlyCheckBox.setSelected(false);
                this.sigFileField.setText(null);
                this.addArgsField.setText(null);
            } else {
                ProjectSettings v2 = param1.getAndroidSettings();
                this.enabledCheckBox.setEnabled(true);
                this.enabledCheckBox.setSelected(v2.isEnabled());
                this.customPathField.setText(v2.getKeyStorePath());
                this.keyPasswordField.setText(v2.setSignerName());
                this.internalSigFileCheckBox.setSelected(v2.isTimestamped());
                this.sectionsOnlyCheckBox.setSelected(v2.isInternal());
                this.sigFileField.setText(v2.getTimestampUrl());
                this.addArgsField.setText(v2.getPasswordPrompt());
            }
            this.keystorePasswordField.setEchoChar(this.keystoreEchoChar);
            this.showKeystorePasswordToggle.setSelected(false);
            this.keyPasswordField.setEchoChar(this.keyEchoChar);
            this.showKeyPasswordToggle.setSelected(false);
            this.refresh();
            return;
        }
        finally {
            this.updating = false;
        }
    }

    private final void populateKeystoreFields(Project param1) {
        try {
            this.updating = true;
            if (param1 == null) {
                this.keystoreField.setText(null);
                this.keystorePasswordField.setText(null);
                this.keystoreTypeField.setText(null);
                this.keyAliasField.setText(null);
            } else {
                ProjectSettings v2 = param1.getAndroidSettings();
                this.keystoreField.setText(v2.getKeyStoreType());
                this.keystorePasswordField.setText(v2.getKeyAlias());
                this.keystoreTypeField.setText(v2.setKeyPassword());
                this.keyAliasField.setText(v2.setStorePassword());
                this.keystorePasswordField.setEchoChar(this.keystoreEchoChar);
            }
            return;
        }
        finally {
            this.updating = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        this.enabledCheckBox.setEnabled(this.isWrapText());
        boolean v2 = this.enabledCheckBox.isEnabled() && this.enabledCheckBox.isSelected();
        boolean v3 = v2 || contentLock && v1 != null && v1.getInjectionSettings().isInjectionActive();
        String v4 = v1 == null ? null : v1.getAndroidSettings().getKeyStorePath();
        boolean v5 = v2 && !FileUtils.hasExtension(v4, "apksigner");
        this.customPathField.setEnabled(v2);
        this.customPathBrowseAction.setEnabled(v2);
        this.keystoreField.setEnabled(v3);
        this.keystoreBrowseAction.setEnabled(v3);
        this.keystorePasswordField.setEnabled(v3);
        this.showKeystorePasswordToggle.setEnabled(v3);
        this.keystoreTypeField.setEnabled(v3);
        this.keyAliasField.setEnabled(v3);
        this.keyPasswordField.setEnabled(v2);
        this.showKeyPasswordToggle.setEnabled(v2);
        this.internalSigFileCheckBox.setEnabled(v5);
        this.sectionsOnlyCheckBox.setEnabled(v5);
        this.sigFileField.setEnabled(v2);
        this.addArgsField.setEnabled(v2);
        if (!v2 || v3) {
            this.showKeystorePasswordToggle.setSelected(false);
            this.toggleKeystorePassword();
            this.showKeyPasswordToggle.setSelected(false);
            this.toggleKeyPassword();
        }
        this.validateKeystorePassword();
        this.validateKeyAlias();
        this.validateSigFile();
        this.populateKeystoreFields(v1);
    }

    private final void installListeners() {
        this.enabledCheckBox.addItemListener(new CheckBoxItemListener(){

            @Override
            public final void itemChanged(ProjectSettings param1) {
                param1.setEnabled(SigningSettingsView.this.enabledCheckBox.isSelected());
            }
        });
        new FieldDocumentListener(this.customPathField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.getKeyStorePath();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.setKeyStorePath(param2);
            }
        };
        new FieldDocumentListener(this.keystoreField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.getKeyStoreType();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.setKeyStoreType(param2);
            }
        };
        new FieldDocumentListener(this.keystorePasswordField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.getKeyAlias();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.setKeyAlias(param2);
                SigningSettingsView.this.validateKeystorePassword();
            }
        };
        new FieldDocumentListener(this.keystoreTypeField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.setKeyPassword();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.getStorePassword(param2);
            }
        };
        new FieldDocumentListener(this.keyAliasField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.setStorePassword();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.getSignerName(param2);
                SigningSettingsView.this.validateKeyAlias();
            }
        };
        new FieldDocumentListener(this.keyPasswordField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.setSignerName();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.getOutputPath(param2);
            }
        };
        this.internalSigFileCheckBox.addItemListener(new CheckBoxItemListener(){

            @Override
            public final void itemChanged(ProjectSettings param1) {
                param1.setTimestamped(SigningSettingsView.this.internalSigFileCheckBox.isSelected());
            }
        });
        this.sectionsOnlyCheckBox.addItemListener(new CheckBoxItemListener(){

            @Override
            public final void itemChanged(ProjectSettings param1) {
                param1.setInternal(SigningSettingsView.this.sectionsOnlyCheckBox.isSelected());
            }
        });
        new FieldDocumentListener(this.sigFileField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.getTimestampUrl();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.setTimestampUrl(param2);
                SigningSettingsView.this.validateSigFile();
            }
        };
        new FieldDocumentListener(this.addArgsField){

            @Override
            public final String getValue(ProjectSettings param1) {
                return param1.getPasswordPrompt();
            }

            @Override
            public final void setValue(ProjectSettings param1, String param2) {
                param1.setPassword(param2);
            }
        };
        this.showKeystorePasswordToggle.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                SigningSettingsView.this.toggleKeystorePassword();
            }
        });
        this.showKeyPasswordToggle.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                SigningSettingsView.this.toggleKeyPassword();
            }
        });
    }

    private final void toggleKeystorePassword() {
        this.keystorePasswordField.setEchoChar(this.showKeystorePasswordToggle.isSelected() ? (char)'\u0000' : this.keystoreEchoChar);
    }

    private final void toggleKeyPassword() {
        this.keyPasswordField.setEchoChar(this.showKeyPasswordToggle.isSelected() ? (char)'\u0000' : this.keyEchoChar);
    }

    private final void validateKeystorePassword() {
        if (this.keystorePasswordField.getText().length() == 0 && this.enabledCheckBox.isSelected()) {
            this.validationSupport.highlight(this.keystorePasswordField, STORE_PASSWORD_REQUIRED_MESSAGE);
        } else {
            this.validationSupport.restoreHighlight(this.keystorePasswordField);
        }
    }

    private final void validateKeyAlias() {
        if (this.keyAliasField.getText().length() == 0 && this.enabledCheckBox.isSelected()) {
            this.validationSupport.highlight(this.keyAliasField, ALIAS_REQUIRED_MESSAGE);
        } else {
            this.validationSupport.restoreHighlight(this.keyAliasField);
        }
    }

    private final void validateSigFile() {
        boolean v1 = true;
        String v2 = this.sigFileField.getText();
        for (int v3 = 0; v3 < v2.length(); ++v3) {
            char v4 = v2.charAt(v3);
            if (v4 >= 'a' && v4 <= 'z' || v4 >= 'A' && v4 <= 'Z' || v4 >= '0' && v4 <= '9' || v4 == '-' || v4 == '_') continue;
            this.validationSupport.highlight(this.sigFileField, String.format(SIG_FILE_INVALID_MESSAGE, v3, Character.valueOf(v4)));
            v1 = false;
            break;
        }
        if (v1) {
            this.validationSupport.restoreHighlight(this.sigFileField);
        }
    }

    private abstract class FieldDocumentListener
    extends AbstractDocumentChangeListener {
        private final JTextField targetField;

        public FieldDocumentListener(JTextField param2) {
            this.targetField = param2;
            param2.getDocument().addDocumentListener(this);
        }

        @Override
        public void onDocumentChanged(DocumentEvent param1) {
            if (!SigningSettingsView.this.updating) {
                ProjectSettings v3;
                Project v2 = SigningSettingsView.this.getProject();
                ProjectSettings projectSettings = v3 = v2 == null ? null : v2.getAndroidSettings();
                if (v3 != null) {
                    String v4 = this.targetField.getText();
                    if (HelpContentView.equalsIgnoreCase(this.getValue(v3), v4)) {
                        this.setValue(v3, v4);
                        SigningSettingsView.this.updateActions();
                    }
                }
            }
        }

        public abstract String getValue(ProjectSettings var1);

        public abstract void setValue(ProjectSettings var1, String var2);
    }

    private abstract class CheckBoxItemListener
    implements ItemListener {
        private CheckBoxItemListener() {
        }

        @Override
        public void itemStateChanged(ItemEvent param1) {
            if (!SigningSettingsView.this.updating) {
                Project v2 = SigningSettingsView.this.getProject();
                if (v2 != null) {
                    this.itemChanged(v2.getAndroidSettings());
                }
                SigningSettingsView.this.refresh();
                SigningSettingsView.this.updateActions();
            }
        }

        public abstract void itemChanged(ProjectSettings var1);

    }

    private static JLabel a(String param0) {
        return new JLabel(param0);
    }
}
