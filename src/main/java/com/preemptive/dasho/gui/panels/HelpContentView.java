package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.ListModelAdapter;
import com.preemptive.dasho.gui.controls.ListTableModel;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.gui.controls.LookAndFeelHelper;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.SegmentedButtonFactory;
import com.preemptive.dasho.support.text.StringUtils;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.io.File;
import javax.annotation.Nullable;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

public abstract class HelpContentView
extends JPanel
implements FilePathTextField.FileProvider {
    public static final MatteBorder CONTENT_PANEL_KEY = new MatteBorder(0, 0, 1, 0, LookAndFeelHelper.getColor("controlText"));
    private MainWindow currentContent;
    public static boolean contentLock = false;

    public HelpContentView(LayoutManager param1) {
        super(param1);
        this.setOpaque(false);
        this.addHierarchyListener(new HierarchyListener(){

            @Override
            public void hierarchyChanged(HierarchyEvent param1) {
                if (param1.getID() == 1400 && (param1.getChangeFlags() & 1L) != 0L) {
                    if (param1.getChanged().equals(HelpContentView.this)) {
                        HelpContentView.this.initialize();
                    }
                    if (HelpContentView.this.getMainWindow() != null) {
                        if (HelpContentView.this instanceof ProjectListener) {
                            HelpContentView.this.currentContent.addProjectListener((ProjectListener)((Object)HelpContentView.this));
                        }
                        HelpContentView.this.removeHierarchyListener(this);
                    }
                }
            }
        });
    }

    public abstract void initialize();

    public abstract void refresh();

    public static void setWrapText(boolean param0) {
        contentLock = param0;
    }

    public boolean isWrapText() {
        return contentLock && this.getProject() != null && !this.getProject().isInitialized();
    }

    @Override
    public File getBaseDirectory() {
        return this.getProject().getDoxFile();
    }

    public static JComponent wrapComponent(JComponent param0) {
        param0.setOpaque(false);
        return param0;
    }

    public static JLabel createHeadingLabel(String param0) {
        JLabel v1 = new JLabel("<html><body><h3>" + ResourceBundleHelper.getString(param0 + ".text").replaceAll(" ", "&nbsp;") + "</h3></body></html>");
        v1.setBorder(CONTENT_PANEL_KEY);
        return v1;
    }

    public static JLabel createFieldLabel(String param0, int param1, int param2) {
        AbstractBorder v3 = new EmptyBorder(0, param1, 0, param1);
        v3 = new CompoundBorder(CONTENT_PANEL_KEY, v3);
        v3 = new CompoundBorder(new EmptyBorder(0, 0, param2, 0), v3);
        JLabel v4 = new JLabel(HelpContentView.trimContent(ResourceBundleHelper.getString(param0 + ".title")));
        v4.setBorder(v3);
        return v4;
    }

    public static String trimContent(String param0) {
        return "<html><body><h2>" + param0.replaceAll(" ", "&nbsp;") + "</h2></body></html>";
    }

    public JSeparator createSeparator() {
        return new JSeparator(0);
    }

    public static JPanel createContentPanel() {
        JPanel v0 = new JPanel();
        v0.setMinimumSize(new Dimension(0, 0));
        v0.setPreferredSize(v0.getMinimumSize());
        v0.setOpaque(false);
        return v0;
    }

    public static void installContextMenu(JPopupMenu param0) {
        while (param0.getComponentCount() > 0) {
            param0.remove(0);
        }
    }

    @Override
    public void setVisible(boolean param1) {
        super.setVisible(param1);
        if (param1) {
            this.refresh();
        }
    }

    public void updateActions() {
        this.setEditable(false);
    }

    public void setEditable(boolean param1) {
        MainWindow v2 = this.getMainWindow();
        if (v2 != null) {
            v2.updateBusyState(true, param1);
        }
    }

    public void clearContent() {
        MainWindow v1 = this.getMainWindow();
        if (v1 != null) {
            v1.handleWindowClosing();
        }
    }

    public final Project getProject() {
        MainWindow v1 = this.getMainWindow();
        return v1 == null ? null : v1.getProject();
    }

    public String resolveTitle(String param1, String param2, DocumentFileType param3) {
        return this.resolveDescription(param1, param2, param3, true, false);
    }

    public String resolveDescription(String param1, String param2, DocumentFileType param3, boolean param4, boolean param5) {
        File v6 = this.getProject().getDoxFile();
        File v7 = this.getMainWindow().resolveOutputFile(param1, FileUtils.getFileOrNull(v6, param2), param3, null, param5);
        return v7 == null ? param2 : (param4 ? FileUtils.getRelativePathOrAbsolute(v6, v7) : FileUtils.getCanonicalFile(v7).getPath());
    }

    public String[] resolveLines(String param1, DocumentFileType param2, boolean param3, String param4) {
        File[] v5 = this.getMainWindow().resolveOutputFiles(param1, null, param2, param3, param4);
        if (v5 == null) {
            return null;
        }
        File v6 = this.getProject().getDoxFile();
        String[] v7 = new String[v5.length];
        for (int v8 = 0; v8 < v7.length; ++v8) {
            v7[v8] = FileUtils.getRelativePathOrAbsolute(v6, v5[v8]);
        }
        return v7;
    }

    public String resolveText(String param1, String param2, DocumentFileType param3, boolean param4, boolean param5) {
        return this.resolveDetail(param1, param2, param3, param4, param5, param2);
    }

    public String resolveDetail(String param1, String param2, DocumentFileType param3, boolean param4, boolean param5, String param6) {
        File v7 = param4 ? this.getProject().getDoxFile() : null;
        File v8 = this.getMainWindow().resolveInputFile(param1, FileUtils.getFileOrNull(v7, param2), param3, param5);
        return v8 == null ? param6 : FileUtils.getRelativePathOrAbsolute(v7, v8);
    }

    public String[] resolveSection(String param1, DocumentFileType param2) {
        File[] v3 = this.getMainWindow().resolveOutputFiles(param1, null, param2, true, "Add");
        if (v3 == null) {
            return null;
        }
        String[] v4 = new String[v3.length];
        File v5 = this.getProject().getDoxFile();
        for (int v6 = 0; v6 < v4.length; ++v6) {
            v4[v6] = FileUtils.getRelativePathOrAbsolute(v5, v3[v6]);
        }
        return v4;
    }

    public MainWindow getMainWindow() {
        Frame v1;
        if (this.currentContent == null && (v1 = this.getParentFrame()) instanceof MainWindow) {
            this.currentContent = (MainWindow)v1;
        }
        return this.currentContent;
    }

    public Frame getParentFrame() {
        for (Container v1 = this; v1 != null; v1 = v1.getParent()) {
            if (!(v1 instanceof Frame)) continue;
            return (Frame)v1;
        }
        return null;
    }

    public static boolean equalsIgnoreCase(String param0, String param1) {
        if (param0 == null) {
            return param1 != null;
        }
        return !param0.equals(param1);
    }

    public static boolean matchesKeyword(String param0) {
        return StringUtils.isNumeric(param0) ? false : param0.contains("${");
    }

    public static void scrollToRow(JTable param0, int param1) {
        if (param1 >= 0) {
            param0.getSelectionModel().setSelectionInterval(param1, param1);
        }
    }

    public static int scrollToList(JList param0) {
        int[] v1 = param0.getSelectedIndices();
        return v1.length == 1 ? v1[0] : -1;
    }

    public static int getSelectedRow(JTable param0) {
        return param0.getSelectedRowCount() != 1 ? -1 : param0.getSelectedRow();
    }

    public static boolean getSelectedListIndex(JList param0, ListModelAdapter param1) {
        int v3;
        int[] v2 = param0.getSelectedIndices();
        if (v2.length == 0) {
            return false;
        }
        for (v3 = v2.length - 1; v3 >= 0; v3 += -1) {
            param1.remove(v2[v3]);
        }
        v3 = v2[v2.length - 1];
        if (param1.size() > 0) {
            int v4 = v3 < param1.size() - 1 ? v3 : param1.size() - 1;
            param0.setSelectedIndex(v4);
            param0.ensureIndexIsVisible(v4);
        }
        return true;
    }

    public static boolean isListEditable(JTable param0, ListTableModel param1) {
        int v3;
        int[] v2 = param0.getSelectedRows();
        if (v2.length == 0) {
            return false;
        }
        for (v3 = v2.length - 1; v3 >= 0; v3 += -1) {
            param1.remove(v2[v3]);
        }
        v3 = v2[v2.length - 1];
        if (param1.getRowCount() > 0) {
            if (v3 < param1.getRowCount() - 1) {
                HelpContentView.scrollToRow(param0, v3);
            } else {
                HelpContentView.scrollToRow(param0, param1.getRowCount() - 1);
            }
        }
        return true;
    }

    public static JButton isTableEditable(String param0, Action param1) {
        JButton v2 = new JButton(param1);
        v2.setName(param0);
        return v2;
    }

    public static JCheckBox createActionButton(String param0, Action param1) {
        JCheckBox v2 = new JCheckBox(param1);
        v2.setName(param0);
        return v2;
    }

    public static JMenuItem createToggle(String param0, Action param1) {
        JMenuItem v2 = new JMenuItem(param1);
        v2.setName(param0);
        return v2;
    }

    public static JLabel createMenuItem(String param0) {
        JLabel v1 = new JLabel();
        v1.setName(param0);
        return v1;
    }

    public static JPanel createLabel(JComponent param0, JComponent param1, int param2) {
        GridLayout v3 = new GridLayout(1, 2);
        JPanel v4 = new JPanel(v3);
        v3.setHgap(param2);
        v4.add(HelpContentView.wrapComponent(param0));
        v4.add(HelpContentView.wrapComponent(param1));
        HelpContentView.wrapComponent(v4);
        return v4;
    }

    public static JPanel createRowPanel(JButton param0, JButton param1, int param2) {
        if (!PlatformUtils.getInstance().isMacOs() && !LookAndFeelHelper.isSystemLookAndFeel()) {
            return HelpContentView.createLabel(param0, param1, param2);
        }
        GridLayout v3 = new GridLayout(1, 2);
        JPanel v4 = new JPanel(v3);
        v4.add(HelpContentView.wrapComponent(SegmentedButtonFactory.createSegmentedButton(param0, 1)));
        v4.add(HelpContentView.wrapComponent(SegmentedButtonFactory.createSegmentedButton(param1, 3)));
        HelpContentView.wrapComponent(v4);
        return v4;
    }

    public void createButtonRow(String param1, JCheckBox param2, int param3, int param4, int param5) {
        this.addToggleRow(HelpContentView.createMenuItem(param1), param2, param3, param4, param5);
    }

    public void addToggleRow(JLabel param1, JCheckBox param2, int param3, int param4, int param5) {
        this.add((Component)param1, new GridBagConstraintsBuilder(param3, 0).anchorSouth().insetsEach(param5, 0, 0, param4));
        this.add((Component)HelpContentView.wrapComponent(param2), new GridBagConstraintsBuilder(param3, 1).anchorSouthEast().insetsEach(param5, param5, 0, param4));
    }

    @Nullable
    public LogPrintStream addLabeledToggleRow() {
        if (this.currentContent == null) {
            return null;
        }
        return this.currentContent.getLogStream();
    }
}
