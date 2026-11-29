package com.preemptive.dasho;

import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.FileChooserHelper;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.JdkHomeLayout;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.PropertyResolver;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.ToolType;
import com.preemptive.exception.PropertyException;
import java.awt.Component;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

public abstract class FilterTextField
extends ProjectWizardPage {
    public JTextField textField;
    private final PropertyResolver documentFilter;
    public AbstractAction action = new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v2 = FilterTextField.this.textField.getText();
            String v3 = FilterTextField.this.documentFilter.getProperty(v2, PropertyResolver.JDK_HOME_KEYS);
            String v4 = FilterTextField.this.resolveLibraryPath("Select JDK Location", v3, DocumentFileType.JDK_CONFIG, v2);
            FilterTextField.this.textField.setText(v4);
        }
    };

    public FilterTextField(String param1, String param2) {
        super(param1, param2);
        this.documentFilter = new PropertyResolver(PlatformUtils.getInstance());
        this.textField = new JTextField(32);
        this.textField.setText("${JDK_HOME:-}");
        this.textField.setName("jdkHome");
    }

    public int getColumnWidth(int param1, int param2) {
        this.add(new JLabel("<html><p>Enter your JDK's location:</p></html>"), new GridBagConstraintsBuilder(param1++, 0).gridWidth(2).fillBoth());
        this.add(this.textField, new GridBagConstraintsBuilder(param1, 0).fillBoth().expandX().insetsVerticalSymmetric(0, param2, 0));
        this.add(new JButton(this.action), new GridBagConstraintsBuilder(param1++, 1).anchorSouth().insetsEach(0, param2, 0, 0));
        return param1;
    }

    public String validateContents(Component param1, Object param2) {
        boolean v5;
        String v3 = this.textField.getText();
        String v4 = null;
        try {
            v4 = this.documentFilter.getProperty(v3, PropertyResolver.JDK_HOME_KEYS);
            v5 = JdkHomeLayout.isJdkHome(v4);
        }
        catch (PropertyException propertyException) {
            v5 = false;
        }
        this.setJdkHomeValid(v5);
        if (!v5) {
            return "The specified JDK location is not valid.";
        }
        FileChooserHelper.showError(ToolType.WIZARD_SYSTEM_JAVA, v4);
        return super.validateContents(param1, param2);
    }
}

