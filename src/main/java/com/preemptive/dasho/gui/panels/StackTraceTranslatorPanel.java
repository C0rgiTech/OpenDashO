package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FileChooserHelper;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.bytecode.analysis.StackTraceTranslator;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.app.UserPreferences;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;

public final class StackTraceTranslatorPanel
extends JPanel {
    private final int tabCount;
    private boolean initialized;
    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final JTextField mappingFileField = new FilePathTextField(null);
    private final JTextArea inputArea = new JTextArea();
    private final JTextField classField = new JTextField();
    private final JTextField methodField = new JTextField();
    private final JTextArea outputArea = new JTextArea();
    private final Action decodeAction = ResourceBundleHelper.localizeAction("Translator.StackDecodeAction", new AbstractAction(){

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && StackTraceTranslatorPanel.this.mappingFileField.getText().length() > 0 && StackTraceTranslatorPanel.this.inputArea.getText().length() > 0);
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            TaskProgressReporter.reportError(Messages.DECODE_STACK_LINES);
            try {
                StackTraceTranslator v2 = new StackTraceTranslator(StackTraceTranslatorPanel.this.mappingFileField.getText());
                String v3 = v2.translateLine(StackTraceTranslatorPanel.this.inputArea.getText());
                StackTraceTranslatorPanel.this.outputArea.setText(v3);
            }
            catch (IOException v2) {
                StackTraceTranslatorPanel.this.outputArea.setText("Failed to translate stack trace: " + v2.getLocalizedMessage());
            }
            StackTraceTranslatorPanel.this.tabbedPane.setSelectedIndex(2);
        }
    });
    private final Action loadAction = ResourceBundleHelper.localizeAction("Translator.ElementDecodeAction", new AbstractAction(){

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && StackTraceTranslatorPanel.this.mappingFileField.getText().length() > 0 && StackTraceTranslatorPanel.this.classField.getText().length() > 0);
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            TaskProgressReporter.reportError(Messages.DECODE_STACK_ELEMENTS);
            try {
                String v2 = StackTraceTranslatorPanel.this.mappingFileField.getText();
                StackTraceTranslator v3 = new StackTraceTranslator(v2);
                String v4 = v3.translateCause(StackTraceTranslatorPanel.this.classField.getText(), StackTraceTranslatorPanel.this.methodField.getText());
                StackTraceTranslatorPanel.this.outputArea.setText(v4);
            }
            catch (IOException v2) {
                StackTraceTranslatorPanel.this.outputArea.setText("Failed to translate stack trace: " + v2.getLocalizedMessage());
            }
            StackTraceTranslatorPanel.this.tabbedPane.setSelectedIndex(2);
        }
    });
    private final transient CaretListener caretListener = new CaretListener(){

        @Override
        public void caretUpdate(CaretEvent param1) {
            StackTraceTranslatorPanel.this.updateState();
        }
    };

    public StackTraceTranslatorPanel(boolean param1) {
        super(new GridBagLayout());
        this.initialized = param1;
        this.tabCount = UiMetrics.getLineHeightOf(this);
        this.tabbedPane.add(ResourceBundleHelper.getString("Translator.StackTab.title"), this.createMappingPanel());
        this.tabbedPane.add(ResourceBundleHelper.getString("Translator.ElementTab.title"), this.createOutputPanel());
        this.tabbedPane.add(ResourceBundleHelper.getString("Translator.ReportTab.title"), this.createTracePanel());
        this.mappingFileField.setName("MapfileName");
        this.inputArea.setName("StackInput");
        this.classField.setName("ClassName");
        this.methodField.setName("MethodName");
        this.outputArea.setName("Report");
        this.setPreferredSize(new Dimension(800, 600));
        this.add((Component)this.createInputPanel(), new GridBagConstraintsBuilder(0, 0).fillHorizontal().expandX().insetTopCorner(this.tabCount));
        this.add((Component)this.tabbedPane, new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().insetTop(this.tabCount));
        ResourceBundleHelper.localizeComponent("Translator", this);
    }

    public void initComponents() {
        this.classField.setText(null);
        this.methodField.setText(null);
        this.inputArea.setText(null);
        this.outputArea.setText(null);
        this.updateState();
    }

    public void loadMappingFile(File param1) {
        this.mappingFileField.setText(param1 == null ? null : param1.getPath());
        this.updateState();
    }

    private final void updateState() {
        this.decodeAction.setEnabled(true);
        this.loadAction.setEnabled(true);
    }

    private static JComponent wrapWithScrollPane(JComponent param0) {
        param0.setOpaque(false);
        return param0;
    }

    private final JLabel createLabel(String param1) {
        JLabel v2 = new JLabel();
        v2.setName(param1);
        return v2;
    }

    private final JButton createButton(String param1, Action param2) {
        JButton v3 = new JButton(param2);
        v3.setName(param1);
        return v3;
    }

    private final JPanel createInputPanel() {
        JButton v1 = new JButton(new AbstractAction(ResourceBundleHelper.getBuildDate()){

            @Override
            public void actionPerformed(ActionEvent param1) {
                File v2 = FileChooserHelper.chooseSaveFile(ResourceBundleHelper.getString("Translator.MapfileBrowseTitle"), ResourceBundleHelper.getString("Translator.MapfileBrowseOK"), StackTraceTranslatorPanel.this.initialized ? DocumentFileType.LUCIDATOR_PROJECT : DocumentFileType.PROPERTY_CLASS, new File(StackTraceTranslatorPanel.this.mappingFileField.getText()), StackTraceTranslatorPanel.this.getParent());
                if (v2 != null) {
                    StackTraceTranslatorPanel.this.mappingFileField.setText(v2.getAbsolutePath());
                    if (StackTraceTranslatorPanel.this.initialized) {
                        UserPreferences.putLastFile(v2.getParentFile());
                    }
                    StackTraceTranslatorPanel.this.updateState();
                }
            }
        });
        v1.setName("MapfileBrowse");
        this.mappingFileField.addCaretListener(this.caretListener);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.add((Component)this.createLabel("MapfileNameLabel"), new GridBagConstraintsBuilder(0, 0).anchorSouth());
        v2.add((Component)this.mappingFileField, new GridBagConstraintsBuilder(0, 1).fillBoth().expandX().insetLeft(this.tabCount));
        v2.add((Component)StackTraceTranslatorPanel.wrapWithScrollPane(v1), new GridBagConstraintsBuilder(0, 2).fillBoth().insetLeft(this.tabCount));
        return v2;
    }

    private final JPanel createOutputPanel() {
        this.classField.addCaretListener(this.caretListener);
        this.methodField.addCaretListener(this.caretListener);
        JPanel v1 = new JPanel(new GridBagLayout());
        v1.add((Component)this.createLabel("ClassNameLabel"), new GridBagConstraintsBuilder(0, 0).anchorSouth().insetTopLeft(this.tabCount));
        v1.add((Component)this.classField, new GridBagConstraintsBuilder(0, 1).fillBoth().insetTopCorner(this.tabCount));
        v1.add((Component)StackTraceTranslatorPanel.wrapWithScrollPane(this.createButton("ElementDecode", this.loadAction)), new GridBagConstraintsBuilder(0, 2).fillBoth().gridHeight(2).anchorEast().insetVerticalRight(this.tabCount));
        v1.add((Component)this.createLabel("MethodNameLabel"), new GridBagConstraintsBuilder(1, 0).anchorEast().insetTopLeft(this.tabCount));
        v1.add((Component)this.methodField, new GridBagConstraintsBuilder(1, 1).anchorNorth().fillBoth().expandBoth().insetTopCorner(this.tabCount));
        return v1;
    }

    private final JPanel createMappingPanel() {
        this.inputArea.addCaretListener(this.caretListener);
        JPanel v1 = new JPanel(new GridBagLayout());
        this.inputArea.setLineWrap(true);
        this.inputArea.setWrapStyleWord(true);
        JScrollPane v2 = new JScrollPane(this.inputArea);
        v1.add((Component)v2, new GridBagConstraintsBuilder(0, 0).fillHorizontal().expandBoth().insetsAll(this.tabCount));
        v1.add((Component)StackTraceTranslatorPanel.wrapWithScrollPane(this.createButton("StackDecode", this.decodeAction)), new GridBagConstraintsBuilder(0, 1).fillBoth().anchorNorth().insetVerticalRight(this.tabCount));
        return v1;
    }

    private final JPanel createTracePanel() {
        this.outputArea.setLineWrap(true);
        this.outputArea.setWrapStyleWord(true);
        this.outputArea.setEditable(false);
        JScrollPane v1 = new JScrollPane(this.outputArea);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.add((Component)v1, new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().insetsAll(this.tabCount));
        return v2;
    }

    public static JTextField access$getMappingFileField(StackTraceTranslatorPanel inst) {
        return inst.mappingFileField;
    }

    public static JTextArea access$getInputArea(StackTraceTranslatorPanel inst) {
        return inst.inputArea;
    }

    public static JTextArea access$getOutputArea(StackTraceTranslatorPanel inst) {
        return inst.outputArea;
    }

    public static JTabbedPane access$getTabbedPane(StackTraceTranslatorPanel inst) {
        return inst.tabbedPane;
    }

    public static JTextField access$getClassField(StackTraceTranslatorPanel inst) {
        return inst.classField;
    }

    public static JTextField access$getMethodField(StackTraceTranslatorPanel inst) {
        return inst.methodField;
    }

    public static boolean access$isInitialized(StackTraceTranslatorPanel inst) {
        return inst.initialized;
    }
}
