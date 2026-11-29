package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.support.collections.PredicateRegistry;
import com.preemptive.dasho.gui.controls.RegexTypeComboBox;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.http.server.TestAndSetAttachable;
import com.preemptive.dasho.gui.controls.ValidatingTextField;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

public class ClassMethodMatchingDialog
extends OkCancelDialog {
    private static final String TITLE = ResourceBundleHelper.getString("ClassMethodMatchingDialog.title");
    private static final String REGEX_LABEL = ResourceBundleHelper.getString("ClassMethodMatchingDialog.RegexLabel.text");
    private static final String REGEX_TOOLTIP = ResourceBundleHelper.getString("ClassMethodMatchingDialog.Regex.tooltip");
    private static final String CLASS_MOD_LABEL = ResourceBundleHelper.getString("ClassMethodMatchingDialog.ClassModLabel.text");
    private static final String CLASS_MOD_TOOLTIP = ResourceBundleHelper.getString("ClassMethodMatchingDialog.ClassMod.tooltip");
    private static final String CLASS_NAME_LABEL = ResourceBundleHelper.getString("ClassMethodMatchingDialog.ClassNameLabel.text");
    private static final String CLASS_NAME_TOOLTIP = ResourceBundleHelper.getString("ClassMethodMatchingDialog.ClassName.tooltip");
    private static final String METHOD_MOD_LABEL = ResourceBundleHelper.getString("ClassMethodMatchingDialog.MethodModLabel.text");
    private static final String METHOD_MOD_TOOLTIP = ResourceBundleHelper.getString("ClassMethodMatchingDialog.MethodMod.tooltip");
    private static final String METHOD_NAME_LABEL = ResourceBundleHelper.getString("ClassMethodMatchingDialog.MethodNameLabel.text");
    private static final String METHOD_NAME_TOOLTIP = ResourceBundleHelper.getString("ClassMethodMatchingDialog.MethodName.tooltip");
    private static final String METHOD_SIG_LABEL = ResourceBundleHelper.getString("ClassMethodMatchingDialog.MethodSigLabel.text");
    private static final String METHOD_SIG_TOOLTIP = ResourceBundleHelper.getString("ClassMethodMatchingDialog.MethodSig.tooltip");
    private String classModifiers;
    private String className;
    private String methodModifiers;
    private String methodName;
    private String methodSignature;
    private boolean regexMode;
    private ValidatingTextField classNameField;
    private ValidatingTextField methodNameField;
    private ValidatingTextField methodSignatureField;
    private ValidatingTextField classModifierField;
    private ValidatingTextField methodModifierField;
    private boolean accepted = false;
    private RegexTypeComboBox regexTypeCombo = new RegexTypeComboBox();
    private boolean changed = false;
    private String classModifierError = "";
    private String methodModifierError = "";
    private final Action CANCEL_ACTION = new AbstractAction(ResourceBundleHelper.getVersion()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (ClassMethodMatchingDialog.this.validateInputs()) {
                ClassMethodMatchingDialog.this.setVisible(false);
                ClassMethodMatchingDialog.this.dispose();
            }
        }
    };
    private final Action OK_ACTION = new AbstractAction(ResourceBundleHelper.getProductName()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            ClassMethodMatchingDialog.access$setChanged(ClassMethodMatchingDialog.this, false);
            ClassMethodMatchingDialog.access$setAccepted(ClassMethodMatchingDialog.this, true);
            ClassMethodMatchingDialog.this.setVisible(false);
            ClassMethodMatchingDialog.this.dispose();
        }
    };

    public ClassMethodMatchingDialog(Frame param1, ClassModel param2, JavaTypeProperty param3) {
        super(param1, TITLE, true);
        this.className = param2.getName();
        this.classModifiers = param2.getModifierText();
        this.methodModifiers = param3.getModifierText();
        this.methodName = param3.getName();
        this.methodSignature = param3.getSignature();
        this.regexMode = param2.isInterface();
        this.okButton.setAction(this.CANCEL_ACTION);
        this.cancelButton.setAction(this.OK_ACTION);
    }

    @Override
    public Action getOkAction() {
        return this.OK_ACTION;
    }

    @Override
    public void initializeContent(BuilderPanel param1) {
        BuilderPanel v2 = new BuilderPanel();
        BuilderPanel v3 = new BuilderPanel();
        JLabel v4 = new JLabel(REGEX_LABEL);
        v4.setHorizontalAlignment(4);
        param1.getPrimaryComponent().newRow().addComponentSpanned(v4).addComponentSpanned(this.regexTypeCombo).setColumnSpan(2).newRow().newRow();
        this.regexTypeCombo.setEntryValid(this.regexMode);
        this.regexTypeCombo.setToolTipText(REGEX_TOOLTIP);
        this.classModifierField = new ValidatingTextField(v2, CLASS_MOD_LABEL, CLASS_MOD_TOOLTIP, new TestAndSetAttachable<String>(){

            public boolean bridge$isValid(String param1) {
                return this.isValid(param1);
            }

            public void bridge$setValue(String param1) {
                this.setValue(param1);
            }

            public String bridge$getValue() {
                return this.getValue();
            }

            public String getValue() {
                return ClassMethodMatchingDialog.this.classModifiers;
            }

            public void setValue(String param1) {
                ClassMethodMatchingDialog.access$setClassModifiers(ClassMethodMatchingDialog.this, param1);
                ClassMethodMatchingDialog.access$setChanged(ClassMethodMatchingDialog.this, true);
            }

            public boolean isValid(String param1) {
                boolean v3;
                List<String> v2 = PredicateRegistry.find(param1, "Invalid modifier $1", "");
                ClassMethodMatchingDialog.access$setClassModifierError(ClassMethodMatchingDialog.this, String.join((CharSequence)", ", v2));
                boolean bl = v3 = v2.size() == 0;
                if (v3) {
                    ClassMethodMatchingDialog.this.classModifierField.applyTooltip(CLASS_MOD_TOOLTIP);
                } else {
                    ClassMethodMatchingDialog.this.classModifierField.applyTooltip(String.join((CharSequence)", ", v2));
                }
                return v3;
            }
        });
        this.classNameField = new ValidatingTextField(v2, CLASS_NAME_LABEL, CLASS_NAME_TOOLTIP, new TestAndSetAttachable<String>(){

            public boolean bridge$isValid(String param1) {
                return this.isValid(param1);
            }

            public void bridge$setValue(String param1) {
                this.setValue(param1);
            }

            public String bridge$getValue() {
                return this.getValue();
            }

            public String getValue() {
                return ClassMethodMatchingDialog.this.className;
            }

            public void setValue(String param1) {
                ClassMethodMatchingDialog.access$setClassName(ClassMethodMatchingDialog.this, param1);
                ClassMethodMatchingDialog.access$setChanged(ClassMethodMatchingDialog.this, true);
            }

            public boolean isValid(String param1) {
                return ClassMethodMatchingDialog.this.isValidPlainName(param1);
            }
        });
        this.methodModifierField = new ValidatingTextField(v3, METHOD_MOD_LABEL, METHOD_MOD_TOOLTIP, new TestAndSetAttachable<String>(){

            public boolean bridge$isValid(String param1) {
                return this.isValid(param1);
            }

            public void bridge$setValue(String param1) {
                this.setValue(param1);
            }

            public String bridge$getValue() {
                return this.getValue();
            }

            public String getValue() {
                return ClassMethodMatchingDialog.this.methodModifiers;
            }

            public void setValue(String param1) {
                ClassMethodMatchingDialog.access$setMethodModifiers(ClassMethodMatchingDialog.this, param1);
                ClassMethodMatchingDialog.access$setChanged(ClassMethodMatchingDialog.this, true);
            }

            public boolean isValid(String param1) {
                boolean v3;
                List<String> v2 = PredicateRegistry.find(param1, "Invalid modifier $1", "");
                ClassMethodMatchingDialog.access$setMethodModifierError(ClassMethodMatchingDialog.this, String.join((CharSequence)", ", v2));
                boolean bl = v3 = v2.size() == 0;
                if (v3) {
                    ClassMethodMatchingDialog.this.methodModifierField.applyTooltip(METHOD_MOD_TOOLTIP);
                } else {
                    ClassMethodMatchingDialog.this.methodModifierField.applyTooltip(String.join((CharSequence)", ", v2));
                }
                return v3;
            }
        });
        this.methodNameField = new ValidatingTextField(v3, METHOD_NAME_LABEL, METHOD_NAME_TOOLTIP, new TestAndSetAttachable<String>(){

            public boolean bridge$isValid(String param1) {
                return this.isValid(param1);
            }

            public void bridge$setValue(String param1) {
                this.setValue(param1);
            }

            public String bridge$getValue() {
                return this.getValue();
            }

            public String getValue() {
                return ClassMethodMatchingDialog.this.methodName;
            }

            public void setValue(String param1) {
                ClassMethodMatchingDialog.access$setMethodName(ClassMethodMatchingDialog.this, param1);
                ClassMethodMatchingDialog.access$setChanged(ClassMethodMatchingDialog.this, true);
            }

            public boolean isValid(String param1) {
                return ClassMethodMatchingDialog.this.isValidPlainName(param1);
            }
        });
        this.methodSignatureField = new ValidatingTextField(v3, METHOD_SIG_LABEL, METHOD_SIG_TOOLTIP, new TestAndSetAttachable<String>(){

            public boolean bridge$isValid(String param1) {
                return this.isValid(param1);
            }

            public void bridge$setValue(String param1) {
                this.setValue(param1);
            }

            public String bridge$getValue() {
                return this.getValue();
            }

            public String getValue() {
                return ClassMethodMatchingDialog.this.methodSignature;
            }

            public void setValue(String param1) {
                ClassMethodMatchingDialog.access$setMethodSignature(ClassMethodMatchingDialog.this, param1);
                ClassMethodMatchingDialog.access$setChanged(ClassMethodMatchingDialog.this, true);
            }

            public boolean isValid(String param1) {
                return ClassMethodMatchingDialog.this.isValidExpression(param1, true);
            }
        });
        param1.getPrimaryComponent().addComponentSpanned(v2).addComponentSpanned(v3);
        this.regexTypeCombo.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                ClassMethodMatchingDialog classMethodMatchingDialog = ClassMethodMatchingDialog.this;
                ClassMethodMatchingDialog.access$setRegexMode(classMethodMatchingDialog, classMethodMatchingDialog.regexTypeCombo.isEntryValid());
                ClassMethodMatchingDialog.this.validateAll();
                ClassMethodMatchingDialog.access$setChanged(ClassMethodMatchingDialog.this, true);
            }
        });
        KeyStroke v5 = KeyStroke.getKeyStroke(27, 0);
        KeyStroke v6 = KeyStroke.getKeyStroke(10, 0);
        this.getRootPane().registerKeyboardAction(this.OK_ACTION, v5, 2);
        this.getRootPane().registerKeyboardAction(this.CANCEL_ACTION, v6, 2);
    }

    private final void validateAll() {
        this.classNameField.validateInput();
        this.methodNameField.validateInput();
        this.methodSignatureField.validateInput();
        this.classModifierField.validateInput();
        this.methodModifierField.validateInput();
    }

    public String getClassModifiers() {
        return this.classModifiers;
    }

    public String getClassName() {
        return this.className;
    }

    public String getMethodModifiers() {
        return this.methodModifiers;
    }

    public String getMethodName() {
        return this.methodName;
    }

    public String getMethodSignature() {
        return this.methodSignature;
    }

    public boolean isRegexMode() {
        return this.regexMode;
    }

    public boolean isAccepted() {
        return this.accepted;
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            this.create();
            this.setMinimumSize(new Dimension(750, 250));
            this.setPreferredSize(new Dimension(750, 250));
            this.pack();
            this.setLocationRelativeTo(this.getParent());
            this.validateAll();
            this.okButton.grabFocus();
        }
        SwingUtilities.invokeLater(new Runnable(){

            public void run() {
                ClassMethodMatchingDialog.this.toFront();
            }
        });
        super.setVisible(param1);
    }

    public boolean isChanged() {
        return this.changed;
    }

    private final boolean isValidPlainName(String param1) {
        return this.isValidExpression(param1, false);
    }

    private final boolean isValidExpression(String param1, boolean param2) {
        if (this.regexMode) {
            if (param1.trim().length() > 0) {
                try {
                    Pattern.compile(param1);
                    return true;
                }
                catch (PatternSyntaxException patternSyntaxException) {}
            }
            return false;
        }
        return param2 || param1.trim().length() > 0;
    }

    private final String getPatternError(String param1) {
        try {
            Pattern.compile(param1);
            return null;
        }
        catch (PatternSyntaxException v2) {
            return v2.getMessage();
        }
    }

    private final boolean validateInputs() {
        return this.validateField(this.classNameField, this.className, "class name", null) && this.validateField(this.methodNameField, this.methodName, "method name", null) && this.validateField(this.methodSignatureField, this.methodSignature, "method signature", null) && this.validateField(this.classModifierField, this.classModifiers, "class modifiers", this.classModifierError) && this.validateField(this.methodModifierField, this.methodModifiers, "method modifiers", this.methodModifierError);
    }

    private final String escapeHtml(String param1) {
        param1 = param1.replaceAll("\n", "<br>");
        return param1.replaceAll("\\s", "&nbsp;");
    }

    private final boolean validateField(ValidatingTextField param1, String param2, String param3, String param4) {
        if (param1.validateInput()) {
            return true;
        }
        if (param4 != null) {
            JOptionPane.showMessageDialog(this, "<html>Please fix the " + param3 + ": <br><tt>" + this.escapeHtml(param4) + ".</tt></html>", "Error", 0);
        } else if (param2.trim().length() == 0) {
            JOptionPane.showMessageDialog(this, "Please enter a " + param3 + ".", "Error", 0);
        } else {
            String v5 = this.getPatternError(param2);
            JOptionPane.showMessageDialog(this, "<html>Please fix the invalid " + param3 + " expression: <br><tt>" + this.escapeHtml(v5) + ".</tt></html>", "Error", 0);
        }
        return false;
    }

    public static /* synthetic */ boolean access$setChanged(ClassMethodMatchingDialog param0, boolean param1) {
        param0.changed = param1;
        return param1;
    }

    public static /* synthetic */ boolean access$setAccepted(ClassMethodMatchingDialog param0, boolean param1) {
        param0.accepted = param1;
        return param1;
    }

    public static /* synthetic */ String access$setClassModifiers(ClassMethodMatchingDialog param0, String param1) {
        param0.classModifiers = param1;
        return param1;
    }

    public static /* synthetic */ String access$setClassModifierError(ClassMethodMatchingDialog param0, String param1) {
        param0.classModifierError = param1;
        return param1;
    }

    public static /* synthetic */ String access$setClassName(ClassMethodMatchingDialog param0, String param1) {
        param0.className = param1;
        return param1;
    }

    public static /* synthetic */ String access$setMethodModifiers(ClassMethodMatchingDialog param0, String param1) {
        param0.methodModifiers = param1;
        return param1;
    }

    public static /* synthetic */ String access$setMethodModifierError(ClassMethodMatchingDialog param0, String param1) {
        param0.methodModifierError = param1;
        return param1;
    }

    public static /* synthetic */ String access$setMethodName(ClassMethodMatchingDialog param0, String param1) {
        param0.methodName = param1;
        return param1;
    }

    public static /* synthetic */ String access$setMethodSignature(ClassMethodMatchingDialog param0, String param1) {
        param0.methodSignature = param1;
        return param1;
    }

    public static /* synthetic */ boolean access$setRegexMode(ClassMethodMatchingDialog param0, boolean param1) {
        param0.regexMode = param1;
        return param1;
    }

    public static String access$getClassModifiers(ClassMethodMatchingDialog inst) {
        return inst.classModifiers;
    }

    public static ValidatingTextField access$getClassNameField(ClassMethodMatchingDialog inst) {
        return inst.classModifierField;
    }

    public static String access$getClassName(ClassMethodMatchingDialog inst) {
        return inst.className;
    }

    public static String access$getMethodModifierError(ClassMethodMatchingDialog inst) {
        return inst.methodModifiers;
    }

    public static ValidatingTextField access$getMethodNameField(ClassMethodMatchingDialog inst) {
        return inst.methodModifierField;
    }

    public static String access$getClassModifiersValue(ClassMethodMatchingDialog inst) {
        return inst.methodName;
    }

    public static String access$getMethodModifiers(ClassMethodMatchingDialog inst) {
        return inst.methodSignature;
    }

    public static RegexTypeComboBox access$getRegexTypeCombo(ClassMethodMatchingDialog inst) {
        return inst.regexTypeCombo;
    }
}
