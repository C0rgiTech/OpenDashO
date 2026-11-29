package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.AbstractInjectableRule;
import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.FieldHighlighter;
import com.preemptive.dasho.FilePathTextField;
import com.preemptive.dasho.HelpContentView;
import com.preemptive.dasho.LabelFactory;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.ProjectSettings;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.TamperResponse;
import com.preemptive.dasho.UiMetrics;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.event.DocumentEvent;

public class InjectorEditor
extends LabelFactory {
    private static final String actionLabelText = ResourceBundleHelper.getString("InjectorEditor.ActionLabel.text");
    private static final String actionTooltip = ResourceBundleHelper.getString("InjectorEditor.Action.tooltip");
    private static final String sourceLabelText = ResourceBundleHelper.getString("InjectorEditor.SourceLabel.text");
    private static final String sourceTooltip = ResourceBundleHelper.getString("InjectorEditor.Source.tooltip");
    private static final String responseLabelText = ResourceBundleHelper.getString("InjectorEditor.ResponseLabel.text");
    private static final String responseTooltip = ResourceBundleHelper.getString("InjectorEditor.Response.tooltip");
    private static final String whereLabelText = ResourceBundleHelper.getString("InjectorEditor.WhereLabel.text");
    private static final String whereTooltip = ResourceBundleHelper.getString("InjectorEditor.Where.tooltip");
    public FieldHighlighter nameAllocator = new FieldHighlighter();
    private final String ruleId;
    private final BuildContext ruleModel;
    private InjectorFieldType targetInjector;
    private boolean isSourceVisible = false;

    public InjectorEditor(BuildContext param1, InjectorFieldType param2) {
        this.ruleId = param1.getDisplayName();
        this.ruleModel = param1;
        this.targetInjector = param2;
    }

    public boolean isSourceVisible() {
        return this.ruleModel instanceof AbstractInjectableRule;
    }

    public BuildContext getRuleModel() {
        return this.ruleModel;
    }

    public String getEditorTitle() {
        return "InjectorEditor." + this.ruleId;
    }

    public BuilderPanel buildDescription() {
        BuilderPanel v1 = new BuilderPanel();
        v1.getPrimaryComponent().addComponentSpanned(new JLabel("<html><h3>" + ResourceBundleHelper.getString(this.getEditorTitle() + ".title") + "</h3></html>"));
        if (this.isSourceVisible()) {
            new AbstractFieldEditor(v1, actionLabelText, "action", this.getTooltip());
        } else {
            new AbstractFieldEditor(v1, sourceLabelText, "source", sourceTooltip);
        }
        this.buildLayout(v1);
        if (this.targetInjector.isRequired()) {
            new FloatFieldEditor(v1, "InjectorEditor.Probability", "probability", Float.valueOf(0.0f), Float.valueOf(1.0f));
        }
        new OptionComboBoxField(v1);
        return v1;
    }

    public String getTooltip() {
        return actionTooltip;
    }

    public void buildLayout(BuilderPanel param1) {
        new InjectorTypeFieldEditor(param1, true);
    }

    public boolean buildEditorPanel() {
        return this.isSourceVisible;
    }

    public static /* synthetic */ boolean hasSourceChanged(InjectorEditor param0, boolean param1) {
        param0.isSourceVisible = param1;
        return param1;
    }

    public final class PasswordFieldEditor {
        private final char echoChar;
        private final JPasswordField passwordField = new JPasswordField(24);
        private final JToggleButton revealToggle = new JToggleButton();

        public PasswordFieldEditor(BuilderPanel param2, String param3, String param4, final String param5, String param6) {
            this.revealToggle.setName(param3);
            ResourceBundleHelper.localizeComponent("InjectorEditor", this.revealToggle);
            this.revealToggle.setHorizontalAlignment(0);
            this.echoChar = this.passwordField.getEchoChar();
            param2.getPrimaryComponent().addComponent(InjectorEditor.createAlignedLabel((String)param4)).addComponentWithSpan(this.passwordField, 15).addSpannedComponent(this.revealToggle, 4, false, true);
            this.passwordField.setText(ProjectSettings.encrypt(InjectorEditor.this.ruleModel.getProperty(param5)));
            this.passwordField.setToolTipText(param6);
            this.passwordField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

                @Override
                public void onDocumentChanged(DocumentEvent param1) {
                    String v2 = new String(PasswordFieldEditor.this.passwordField.getPassword());
                    InjectorEditor.hasSourceChanged(InjectorEditor.this, true);
                    InjectorEditor.this.ruleModel.setProperty(param5, ProjectSettings.decrypt(v2));
                }
            });
            this.revealToggle.addActionListener(new ActionListener(){

                @Override
                public void actionPerformed(ActionEvent param1) {
                    PasswordFieldEditor.this.passwordField.setEchoChar(PasswordFieldEditor.this.revealToggle.isSelected() ? (char)'\u0000' : PasswordFieldEditor.this.echoChar);
                }
            });
        }
    }

    protected class ContentFieldEditor {
        private final HelpContentView helpView;
        private final FilePathTextField helpModel;
        private final JButton browseButton = new JButton();

        public ContentFieldEditor(BuilderPanel param2, final String param3, String param4, final String param5, String param6, HelpContentView param7, final DocumentFileType param8) {
            this.helpView = param7;
            this.browseButton.setText("\uf07c");
            this.browseButton.setFont(UiMetrics.getFont());
            this.browseButton.setForeground(new Color(248, 207, 81));
            this.helpModel = new FilePathTextField(param7);
            param2.getPrimaryComponent().addComponent(InjectorEditor.createAlignedLabel((String)param4)).addComponentWithSpan(this.helpModel, 15).addSpannedComponent(this.browseButton, 4, false, true);
            this.helpModel.setText(InjectorEditor.this.ruleModel.getProperty(param5));
            this.helpModel.setToolTipText(param6);
            InjectorEditor.this.nameAllocator.rememberToolTip(this.helpModel);
            this.helpModel.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

                @Override
                public void onDocumentChanged(DocumentEvent param1) {
                    String v2 = ContentFieldEditor.this.helpModel.getText();
                    InjectorEditor.hasSourceChanged(InjectorEditor.this, true);
                    InjectorEditor.this.ruleModel.setProperty(param5, v2);
                }
            });
            this.browseButton.addActionListener(new ActionListener(){

                @Override
                public void actionPerformed(ActionEvent param1) {
                    ContentFieldEditor.this.updateHelpText(param3, param8);
                }
            });
        }

        public void updateHelpText(String param1, DocumentFileType param2) {
            String v4;
            String v3 = this.helpModel.getText();
            if (HelpContentView.equalsIgnoreCase(v3, v4 = this.helpView.resolveTitle(param1, v3, param2))) {
                this.helpModel.setText(v4);
            }
        }
    }

    protected final class FloatFieldEditor
    extends NumberFieldEditor<Float> {
        public FloatFieldEditor(BuilderPanel param2, String param3, String param4, Float param5, Float param6) {
            super(param2, param3, param4, param5, param6);
        }

        public Float parseNumberValue(String param1) {
            return param1 == null ? null : Float.valueOf(param1);
        }

        public int compareNumbers(Float param1, Float param2) {
            return Float.compare(param1.floatValue(), param2.floatValue());
        }
    }

    private abstract class NumberFieldEditor<Type extends Number>
    extends AbstractFieldEditor {
        private final Type minimumValue;
        private final Type maximumValue;
        public final /* synthetic */ InjectorEditor labelKey;

        public NumberFieldEditor(BuilderPanel param2, String param3, String param4, Type param5, Type param6) {
            super(param2, param3, param4);
            this.labelKey = InjectorEditor.this;
            this.minimumValue = param5;
            this.maximumValue = param6;
            this.validateField();
        }

        public abstract Type parseNumberValue(String var1);

        public abstract int compareNumbers(Type var1, Type var2);

        @Override
        public boolean validateField() {
            Type v2;
            String v1 = this.textField.getText();
            if (StringUtils.isNumeric(v1) || HelpContentView.matchesKeyword(v1)) {
                this.labelKey.nameAllocator.restoreHighlight(this.textField);
                return true;
            }
            try {
                v2 = this.parseNumberValue(v1);
            }
            catch (NumberFormatException numberFormatException) {
                this.labelKey.nameAllocator.clearHighlight(this.textField);
                return false;
            }
            if (this.minimumValue != null && this.compareNumbers(v2, this.minimumValue) < 0 || this.maximumValue != null && this.compareNumbers(v2, this.maximumValue) > 0) {
                this.labelKey.nameAllocator.clearHighlight(this.textField);
                return false;
            }
            this.labelKey.nameAllocator.restoreHighlight(this.textField);
            return true;
        }
    }

    protected abstract class TextFieldEditor
    extends AbstractFieldEditor {
        public TextFieldEditor(BuilderPanel param2, String param3, String param4) {
            super(param2, param3, param4);
        }

        @Override
        public boolean validateField() {
            if (this.validate(this.textField.getText())) {
                InjectorEditor.this.nameAllocator.restoreHighlight(this.textField);
            } else {
                InjectorEditor.this.nameAllocator.clearHighlight(this.textField);
            }
            return true;
        }

        public abstract boolean validate(String var1);
    }

    protected class AbstractFieldEditor {
        public final JTextField textField = new JTextField(24);

        public AbstractFieldEditor(BuilderPanel param2, String param3, String param4) {
            this(param2, ResourceBundleHelper.getString(param3 + ".label"), param4, ResourceBundleHelper.getString(param3 + ".tooltip"));
        }

        public AbstractFieldEditor(BuilderPanel param2, String param3, final String param4, String param5) {
            param2.getPrimaryComponent().addComponent(InjectorEditor.createAlignedLabel((String)param3)).addComponentSpanned(this.textField);
            this.textField.setText(InjectorEditor.this.ruleModel.getProperty(param4));
            this.validateField();
            this.textField.setToolTipText(param5);
            InjectorEditor.this.nameAllocator.rememberToolTip(this.textField);
            this.textField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

                @Override
                public void onDocumentChanged(DocumentEvent param1) {
                    if (AbstractFieldEditor.this.validateField()) {
                        InjectorEditor.this.ruleModel.setProperty(param4, AbstractFieldEditor.this.textField.getText());
                        InjectorEditor.hasSourceChanged(InjectorEditor.this, true);
                    }
                }
            });
        }

        public boolean validateField() {
            return true;
        }
    }

    protected final class InjectorTypeFieldEditor {
        private final JComboBox<TamperResponse> typeComboBox = new JComboBox();

        public InjectorTypeFieldEditor(BuilderPanel param2, boolean param3) {
            param2.getPrimaryComponent().addComponent(InjectorEditor.createAlignedLabel((String)responseLabelText)).addComponentSpanned(InjectorEditor.makeTransparent((JComponent)this.typeComboBox));
            for (TamperResponse v7 : TamperResponse.values()) {
                if (!param3 && v7 == TamperResponse.NONE) continue;
                this.typeComboBox.addItem(v7);
            }
            this.typeComboBox.setSelectedItem((Object)InjectorEditor.this.ruleModel.getResponse());
            this.typeComboBox.setToolTipText(responseTooltip);
            this.typeComboBox.addActionListener(new ActionListener(){

                @Override
                public void actionPerformed(ActionEvent param1) {
                    if (InjectorTypeFieldEditor.this.typeComboBox.getSelectedIndex() >= 0) {
                        InjectorEditor.this.ruleModel.setResponse((TamperResponse)((Object)InjectorTypeFieldEditor.this.typeComboBox.getSelectedItem()));
                        InjectorEditor.hasSourceChanged(InjectorEditor.this, true);
                    }
                }
            });
        }
    }

    protected final class OptionComboBoxField {
        private final JComboBox<MatchPlacement> optionComboBox = new JComboBox();

        public OptionComboBoxField(BuilderPanel param2) {
            param2.getPrimaryComponent().addComponent(InjectorEditor.createAlignedLabel((String)whereLabelText)).addComponentSpanned(InjectorEditor.makeTransparent((JComponent)this.optionComboBox));
            for (MatchPlacement v6 : MatchPlacement.values()) {
                this.optionComboBox.addItem(v6);
            }
            this.optionComboBox.setSelectedItem((Object)InjectorEditor.this.ruleModel.getScope());
            this.optionComboBox.setToolTipText(whereTooltip);
            this.optionComboBox.addActionListener(new ActionListener(){

                @Override
                public void actionPerformed(ActionEvent param1) {
                    if (OptionComboBoxField.this.optionComboBox.getSelectedIndex() >= 0) {
                        InjectorEditor.this.ruleModel.setScope((MatchPlacement)((Object)OptionComboBoxField.this.optionComboBox.getSelectedItem()));
                        InjectorEditor.hasSourceChanged(InjectorEditor.this, true);
                    }
                }
            });
        }
    }

    public static enum InjectorFieldType {
        TEXT_TYPE(true),
        NUMBER_TYPE(false);

        private boolean CONTENT_TYPE;

        private InjectorFieldType(boolean param3) {
            this.CONTENT_TYPE = param3;
        }

        public final boolean isRequired() {
            return this.CONTENT_TYPE;
        }
    }
}

