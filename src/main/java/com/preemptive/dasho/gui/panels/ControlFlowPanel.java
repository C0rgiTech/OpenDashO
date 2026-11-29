package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.gui.controls.FieldHighlighter;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.DefaultBoundedRangeModel;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;

public final class ControlFlowPanel
extends HelpContentView
implements ProjectListener {
    private boolean initializing;
    private final transient PropertyChangeListener projectChangeListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            ControlFlowPanel controlFlowPanel = ControlFlowPanel.this;
            controlFlowPanel.loadFromProject(controlFlowPanel.getProject());
        }
    };
    private final JCheckBox controlFlowCheckBox = new JCheckBox();
    private JCheckBox jumblingCheckBox = new JCheckBox();
    private JCheckBox blockSplittingCheckBox = new JCheckBox();
    private final JCheckBox tryCatchCheckBox = new JCheckBox();
    private final DefaultBoundedRangeModel tryCatchCountModel = new DefaultBoundedRangeModel(1, 0, 1, 10);
    private final JSlider tryCatchSlider = new JSlider(this.tryCatchCountModel);
    private JTextField blockSizeField = new JTextField();
    private JCheckBox dalvikCheckBox = new JCheckBox();
    private FieldHighlighter fieldValidator = new FieldHighlighter();
    private static final String BLOCK_MESSAGE = ResourceBundleHelper.getString("ControlFlow.Error.BlockMessage");

    public ControlFlowPanel() {
        super(new GridBagLayout());
        this.controlFlowCheckBox.setName("Controlflow");
        this.jumblingCheckBox.setName("Jumbling");
        this.blockSplittingCheckBox.setName("BlockSplitting");
        this.tryCatchCheckBox.setName("TryCatch");
        this.tryCatchSlider.setName("TryCatchNum");
        this.blockSizeField.setName("BlockSize");
        this.dalvikCheckBox.setName("Dalvik");
        ResourceBundleHelper.localizeComponent("ControlFlow", this.blockSizeField);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)ControlFlowPanel.e((String)"ControlFlow", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().expandX().gridWidth(5));
        this.add((Component)ControlFlowPanel.a((String)"ControlflowLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouthEast().insetTopLeftBottom(v1));
        this.add((Component)ControlFlowPanel.y((JComponent)this.controlFlowCheckBox), new GridBagConstraintsBuilder(1, 1).anchorSouthEast().insetTopLeftBottom(v1));
        this.add((Component)ControlFlowPanel.a((String)"DalvikLabel"), new GridBagConstraintsBuilder(1, 1).anchorSouth().insetVertical(v1));
        this.add((Component)ControlFlowPanel.y((JComponent)this.dalvikCheckBox), new GridBagConstraintsBuilder(1, 2).anchorSouthEast().insetTopLeftBottom(v1));
        this.add((Component)ControlFlowPanel.createContentPanel(), new GridBagConstraintsBuilder(1, 3).fillBoth().weightX(2.0));
        this.add((Component)ControlFlowPanel.a((String)"JumblingLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouthEast().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.y((JComponent)this.jumblingCheckBox), new GridBagConstraintsBuilder(2, 1).anchorSouthEast().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.a((String)"TryCatchLabel"), new GridBagConstraintsBuilder(3, 0).anchorSouthEast().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.y((JComponent)this.tryCatchCheckBox), new GridBagConstraintsBuilder(3, 1).anchorSouthEast().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.a((String)"TryCatchNumLabel"), new GridBagConstraintsBuilder(3, 1).anchorSouth().insetTop(v1));
        this.add((Component)ControlFlowPanel.y((JComponent)this.tryCatchSlider), new GridBagConstraintsBuilder(3, 2).anchorSouthEast().fillBoth().expandX().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.createContentPanel(), new GridBagConstraintsBuilder(3, 4).fillBoth().weightX(2.0).insetTopRight(v1));
        this.add((Component)ControlFlowPanel.a((String)"BlockSplittingLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouthEast().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.y((JComponent)this.blockSplittingCheckBox), new GridBagConstraintsBuilder(4, 1).anchorSouthEast().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.a((String)"BlockSplittingBlockSizeLabel"), new GridBagConstraintsBuilder(4, 1).anchorSouth().insetTop(v1));
        this.add((Component)this.blockSizeField, new GridBagConstraintsBuilder(4, 2).anchorSouthEast().insetTopLeft(v1));
        this.add((Component)ControlFlowPanel.createContentPanel(), new GridBagConstraintsBuilder(5, 1).fillHorizontal().expandBoth().insetBottom(v1));
        this.controlFlowCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ControlFlowPanel.this.initializing && (v2 = ControlFlowPanel.this.getProject()) != null) {
                    boolean v3 = ControlFlowPanel.this.controlFlowCheckBox.isSelected();
                    if (v2.isOptionForDefault4() != v3) {
                        v2.setOptionForBoolean2(v3);
                        ControlFlowPanel.this.refresh();
                        ControlFlowPanel.this.updateActions();
                    }
                }
            }
        });
        this.blockSplittingCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ControlFlowPanel.this.initializing && (v2 = ControlFlowPanel.this.getProject()) != null) {
                    boolean v3 = ControlFlowPanel.this.blockSplittingCheckBox.isSelected();
                    if (v2.isBlockSplitting() != v3) {
                        v2.setControlflow(v3);
                        ControlFlowPanel.this.refresh();
                        ControlFlowPanel.this.updateActions();
                        ControlFlowPanel.this.loadFromProject(ControlFlowPanel.this.getProject());
                    }
                }
            }
        });
        this.tryCatchCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ControlFlowPanel.this.initializing && (v2 = ControlFlowPanel.this.getProject()) != null) {
                    boolean v3 = ControlFlowPanel.this.tryCatchCheckBox.isSelected();
                    if (v2.isTryCatch() != v3) {
                        v2.setControlflowForBoolean(v3);
                        ControlFlowPanel.this.refresh();
                        ControlFlowPanel.this.updateActions();
                    }
                }
            }
        });
        this.jumblingCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ControlFlowPanel.this.initializing && (v2 = ControlFlowPanel.this.getProject()) != null) {
                    boolean v3 = ControlFlowPanel.this.jumblingCheckBox.isSelected();
                    if (v2.isJumbling() != v3) {
                        v2.setControlflowForBoolean4(v3);
                        ControlFlowPanel.this.refresh();
                        ControlFlowPanel.this.updateActions();
                        ControlFlowPanel.this.loadFromProject(ControlFlowPanel.this.getProject());
                    }
                }
            }
        });
        this.tryCatchSlider.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                Project v2;
                if (!ControlFlowPanel.this.initializing && (v2 = ControlFlowPanel.this.getProject()) != null) {
                    int v3 = ControlFlowPanel.this.tryCatchCountModel.getValue();
                    if (v2.getControlflow() != v3) {
                        v2.setControlflowForInt3(v3);
                        ControlFlowPanel.this.refresh();
                        ControlFlowPanel.this.updateActions();
                    }
                }
            }
        });
        this.blockSizeField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v3;
                String v2 = ControlFlowPanel.this.blockSizeField.getText();
                if (ControlFlowPanel.this.validateBlockSize(v2) && !ControlFlowPanel.this.initializing && (v3 = ControlFlowPanel.this.getProject()) != null) {
                    v3.setControlflowForInt(Integer.parseInt(v2));
                    ControlFlowPanel.this.refresh();
                    ControlFlowPanel.this.updateActions();
                }
            }
        });
        this.dalvikCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ControlFlowPanel.this.initializing && (v2 = ControlFlowPanel.this.getProject()) != null) {
                    boolean v3 = ControlFlowPanel.this.dalvikCheckBox.isSelected();
                    if (v2.hasOutputPath() != v3) {
                        v2.setPropertyForBoolean(v3);
                        ControlFlowPanel.this.refresh();
                        ControlFlowPanel.this.updateActions();
                        ControlFlowPanel.this.loadFromProject(ControlFlowPanel.this.getProject());
                    }
                }
            }
        });
        this.fieldValidator.rememberToolTip(this.blockSizeField);
        ResourceBundleHelper.localizeComponent("ControlFlow", this);
    }

    @Override
    public void refresh() {
        boolean v1 = this.isWrapText();
        boolean v2 = false;
        boolean v3 = false;
        this.controlFlowCheckBox.setEnabled(v1);
        if (v1) {
            v1 = this.getProject().isOptionForDefault4();
        }
        this.jumblingCheckBox.setEnabled(v1);
        this.tryCatchCheckBox.setEnabled(v1);
        this.blockSplittingCheckBox.setEnabled(v1);
        if (v1) {
            v2 = this.getProject().isTryCatch();
        }
        this.tryCatchSlider.setEnabled(v2);
        if (v1) {
            v3 = this.getProject().isBlockSplitting();
        }
        this.blockSizeField.setEnabled(v3);
        this.validateBlockSize(this.blockSizeField.getText());
        boolean v4 = this.getProject().hasOutputPath();
        if (v4 != this.dalvikCheckBox.isSelected()) {
            this.dalvikCheckBox.setSelected(v4);
        }
        this.dalvikCheckBox.setEnabled(v1);
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("controlFlow", this.projectChangeListener);
            param1.addPropertyChangeListener("controlFlow", this.projectChangeListener);
        }
        this.loadFromProject(param1);
    }

    private final void loadFromProject(Project param1) {
        try {
            this.initializing = true;
            if (param1 == null) {
                this.controlFlowCheckBox.setSelected(false);
                this.jumblingCheckBox.setSelected(true);
                this.tryCatchCheckBox.setSelected(true);
                this.blockSplittingCheckBox.setSelected(true);
                this.tryCatchCountModel.setValue(1);
                this.dalvikCheckBox.setSelected(false);
                this.blockSizeField.setText("3");
            } else {
                this.controlFlowCheckBox.setSelected(param1.isOptionForDefault4());
                this.jumblingCheckBox.setSelected(param1.isJumbling());
                this.tryCatchCheckBox.setSelected(param1.isTryCatch());
                this.blockSplittingCheckBox.setSelected(param1.isBlockSplitting());
                this.tryCatchCountModel.setValue(param1.getControlflow());
                this.dalvikCheckBox.setSelected(param1.hasOutputPath());
                this.blockSizeField.setText(Integer.toString(param1.getBlockSplittingBlockSize()));
            }
            this.refresh();
            return;
        }
        finally {
            this.initializing = false;
        }
    }

    public boolean validateBlockSize(String param1) {
        boolean v2 = false;
        if (StringUtils.isAllLowerCase(param1) && param1.length() <= 5 && Integer.valueOf(param1) >= 1 && Integer.valueOf(param1) <= Short.MAX_VALUE) {
            v2 = true;
            this.fieldValidator.restoreHighlight(this.blockSizeField);
        } else {
            this.fieldValidator.highlight(this.blockSizeField, BLOCK_MESSAGE);
        }
        return v2;
    }

    @Override
    public void projectClosed(Project param1) {
    }

    public static boolean accessInitializing(ControlFlowPanel inst) {
        return inst.initializing;
    }

    public static JCheckBox accessControlFlowCheckBox(ControlFlowPanel inst) {
        return inst.controlFlowCheckBox;
    }

    public static JCheckBox accessBlockSplittingCheckBox(ControlFlowPanel inst) {
        return inst.blockSplittingCheckBox;
    }

    public static JCheckBox accessTryCatchCheckBox(ControlFlowPanel inst) {
        return inst.tryCatchCheckBox;
    }

    public static JCheckBox accessJumblingCheckBox(ControlFlowPanel inst) {
        return inst.jumblingCheckBox;
    }

    public static DefaultBoundedRangeModel accessTryCatchCountModel(ControlFlowPanel inst) {
        return inst.tryCatchCountModel;
    }

    public static JTextField accessBlockSizeField(ControlFlowPanel inst) {
        return inst.blockSizeField;
    }

    public static JCheckBox accessDalvikCheckBox(ControlFlowPanel inst) {
        return inst.dalvikCheckBox;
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
