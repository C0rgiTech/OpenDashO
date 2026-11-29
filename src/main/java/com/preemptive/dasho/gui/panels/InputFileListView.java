package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.support.io.JarFileReference;

import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.wizard.AndroidWizardAction;
import com.preemptive.dasho.gui.controls.ClasspathLabelProvider;
import com.preemptive.dasho.app.DocsUriHandler;
import com.preemptive.dasho.project.rules.FileLibraryEntry;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.HelpFileList;
import com.preemptive.dasho.gui.controls.HyperlinkActionListener;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.gui.controls.LinkTextPane;
import com.preemptive.dasho.gui.controls.ListModelAdapter;
import com.preemptive.dasho.support.io.PathMapCache;
import com.preemptive.dasho.gui.controls.PopupMenuMouseListener;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.ProjectFileProvider;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.gui.controls.UiEventCallback;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class InputFileListView
extends HelpContentView
implements ProjectListener,
UiEventCallback {

    @Override
    public void setModel(LibraryScanner param1) {
    }
    private static final Color HEADER_BACKGROUND = new Color(14282231);
    private static final Color HEADER_FOREGROUND = new Color(12380401);
    private static final Color BANNER_BACKGROUND = new Color(16578787);
    private static final Color BANNER_BORDER = new Color(16510677);
    private final ListModelAdapter<ProjectFileProvider> nameModeModel = new ListModelAdapter();
    private final HelpFileList pathModeModel = new HelpFileList(this, this.nameModeModel);
    private final ListModelAdapter<ProjectFileProvider> nameModeButton = new ListModelAdapter();
    private final HelpFileList pathModeButton = new HelpFileList(this, this.nameModeButton);
    private final BuilderPanel font = new BuilderPanel();
    private final MessageTextPane nameCountLabel = new MessageTextPane("Not Found");
    private final MessageTextPane pathCountLabel = new MessageTextPane("Not Found");
    private JPanel namesPanel = new JPanel();
    private JPanel pathsPanel;
    private JPanel contentPanel;
    private MessageBanner namesBanner;
    private MessageBanner pathsBanner;
    private ClasspathLabelProvider gridBagConstraintsBuilder;
    private final JComboBox<String> modeComboBox = new JComboBox();
    private boolean namesLoaded = false;
    private boolean pathsLoaded = false;
    private final Action copyNamesAction = ResourceBundleHelper.localizeAction("AndroidModeInputs.CopyNamesAction", new ModeSwitchAction(this.pathModeModel, DisplayMode.NAMES));
    private final Action copyPathsAction = ResourceBundleHelper.localizeAction("AndroidModeInputs.CopyPathsAction", new ModeSwitchAction(this.pathModeModel, DisplayMode.PATHS));
    private final Action refreshNamesAction = ResourceBundleHelper.localizeAction("AndroidModeInputs.CopyNamesAction", new ModeSwitchAction(this.pathModeButton, DisplayMode.NAMES));
    private final Action refreshPathsAction = ResourceBundleHelper.localizeAction("AndroidModeInputs.CopyPathsAction", new ModeSwitchAction(this.pathModeButton, DisplayMode.PATHS));
    private static final List<String> entries = Collections.unmodifiableList(Arrays.asList("BOOT", "PROJECT", "SUB_PROJECTS", "EXTERNAL_LIBRARIES"));
    private static final Comparator<ProjectFileProvider> entryComparator = new Comparator<ProjectFileProvider>(){

        @Override
        public int compare(ProjectFileProvider param1, ProjectFileProvider param2) {
            Set<String> v3 = param1.getLibraryTypes();
            Set<String> v4 = param2.getLibraryTypes();
            for (String v6 : entries) {
                if (v3 == null || v4 == null) {
                    if (v3 == null) {
                        if (v4 == null) {
                            return 0;
                        }
                        return 1;
                    }
                    return -1;
                }
                if (v3.contains(v6)) {
                    if (v4.contains(v6)) continue;
                    return -1;
                }
                if (!v4.contains(v6)) continue;
                return 1;
            }
            if (v3.contains("BOOT")) {
                return 0;
            }
            return StringUtils.indexOf(InputFileListView.formatEntry(param1), InputFileListView.formatEntry(param2));
        }
    };

    private static String formatEntry(ProjectFileProvider param0) {
        String v1 = param0.getDisplayName();
        if (v1 == null) {
            File v2 = param0.getLibraryFile();
            if (v2 != null) {
                return v2.getPath();
            }
            return null;
        }
        return v1;
    }

    public InputFileListView() {
        super(new BorderLayout());
        this.gridBagConstraintsBuilder = new ClasspathLabelProvider();
        this.pathModeModel.setCellRenderer(this.gridBagConstraintsBuilder);
        this.pathModeButton.setCellRenderer(this.gridBagConstraintsBuilder);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.font.setGap(v1);
        this.font.setBorder(new EmptyBorder(v1, v1, v1, v1));
        this.font.setHorizontalLayout(false);
        this.font.setVerticalLayout(false);
        this.add((Component)this.font, "Center");
        this.namesPanel.setLayout(new GridBagLayout());
        this.namesPanel.add((Component)new JLabel("<html><b>Current Build Variant:</b></html>"), new GridBagConstraintsBuilder(0, 0).fillBoth());
        this.namesPanel.add(this.modeComboBox, new GridBagConstraintsBuilder(0, 1).anchorSouthEast());
        this.namesPanel.add((Component)new JLabel("<html><b>Cache Directory:</b></html>"), new GridBagConstraintsBuilder(1, 0).fillBoth());
        this.namesPanel.add((Component)this.nameCountLabel, new GridBagConstraintsBuilder(1, 1).expandX().fillBoth().insetLeft(v1));
        this.namesPanel.add((Component)new JLabel("<html><b>Path Map:</b></html>"), new GridBagConstraintsBuilder(2, 0).fillBoth());
        this.namesPanel.add((Component)this.pathCountLabel, new GridBagConstraintsBuilder(2, 1).expandX().fillBoth().insetLeft(v1));
        this.namesPanel.setAlignmentX(0.0f);
        this.pathsPanel = this.createMessagePanel("Inputs", this.pathModeModel);
        this.pathModeModel.setSelectionMode(2);
        this.contentPanel = this.createMessagePanel("Dependencies", this.pathModeButton);
        this.pathModeButton.setSelectionMode(2);
        this.namesBanner = new MessageBanner("<html>This is DashO's <a href=\"docs:/ref_android_mode.html\">Android Mode</a>. To start a new Android Mode project, <a href=\"dasho:androidWizard\">run the wizard</a> or <a href=\"docs:/getting_started_android.html\">read the Android Getting Started page</a>.</html>", new LinkTextPane("AndroidModeIntro", new HyperlinkActionListener(new AndroidWizardAction(this.getMainWindow()), new DocsUriHandler())), HEADER_BACKGROUND, HEADER_FOREGROUND);
        this.pathsBanner = new MessageBanner("<html>Your inputs could not be located. Please run a build that uses this project file and refresh the list of classes.</html>", new LinkTextPane("AndroidModeNoInputs"), BANNER_BACKGROUND, BANNER_BORDER);
        this.pathsLoaded = false;
        this.copyNamesToClipboard();
        this.refreshPaths();
        this.add((Component)InputFileListView.e((String)"AndroidModeInputs", (int)v1, (int)v1), "North");
        ResourceBundleHelper.localizeComponent("AndroidModeInputs", this.font);
        this.modeComboBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (InputFileListView.this.namesLoaded) {
                    return;
                }
                if (param1.getStateChange() == 1) {
                    String v2 = (String)param1.getItem();
                    PathMapCache.PathMapEntrySet v3 = InputFileListView.this.getMainWindow().getBuildRunner();
                    v3.readLine(v2);
                    InputFileListView.this.clearContent();
                }
            }
        });
    }

    private final void copyNamesToClipboard() {
        this.font.refreshLayout();
        if (this.pathsLoaded) {
            this.font.getPrimaryComponent().addComponentSpanned(this.pathsBanner);
        }
        this.font.getPrimaryComponent().addComponentSpanned(this.namesBanner);
        this.font.getPrimaryComponent().addComponentSpanned(this.namesPanel).finishRow();
        JPanel v1 = new JPanel();
        v1.setLayout(new BoxLayout(v1, 1));
        this.font.getPrimaryComponent().newItem().addComponentSpanned(this.pathsPanel).addComponentSpanned(this.contentPanel).finishRow();
        this.font.revalidate();
        this.font.repaint();
    }

    private final void refreshPaths() {
        JPopupMenu v1 = new JPopupMenu();
        v1.add(new JMenuItem(this.copyNamesAction));
        v1.add(new JMenuItem(this.copyPathsAction));
        this.pathModeModel.addMouseListener(new PopupMenuMouseListener(v1));
        JPopupMenu v2 = new JPopupMenu();
        v2.add(new JMenuItem(this.refreshNamesAction));
        v2.add(new JMenuItem(this.refreshPathsAction));
        this.pathModeButton.addMouseListener(new PopupMenuMouseListener(v2));
    }

    private final JPanel createMessagePanel(String param1, Component param2) {
        JPanel v3 = new JPanel();
        v3.setLayout(new BoxLayout(v3, 1));
        JLabel v4 = new JLabel("<html><h3>" + param1 + "</h3></html>");
        v4.setAlignmentX(1.0f);
        v3.add(v4);
        v3.add(new JScrollPane(param2));
        return v3;
    }

    @Override
    public void refresh() {
    }

    @Override
    public void projectClosed(Project param1) {
    }

    @Override
    public void setProject2(Project param1) {
        File v2;
        File file = v2 = param1 == null ? null : param1.getProjectDirectory();
        if (v2 == null) {
            this.pathsLoaded = false;
            this.copyNamesToClipboard();
        }
    }

    public void entryAdded(LibraryScanner param1) {
        this.entryRemoved(param1);
        if (param1.getClassPath() == null) {
            this.loadFromFile(null);
        } else {
            this.loadFromFile(PathMapCache.getCacheDirectory(param1.getClassPath().getProject()));
        }
    }

    private final void entryRemoved(LibraryScanner param1) {
        List<ProjectFileProvider> v6;
        ProjectConfig v2 = param1.getClassPath();
        this.nameModeModel.clear();
        this.nameModeButton.clear();
        PathMapCache.PathMapEntrySet v3 = this.getMainWindow().getBuildRunner();
        boolean bl = this.pathsLoaded = v2 != null && v2.getProject().getProjectDirectory() != null && v3 == null;
        if (v2 == null || v3 == null || v3.getLatestEntry() == null) {
            this.applyFont(null);
            this.loadFromFiles(null, null);
            this.copyNamesToClipboard();
            return;
        }
        PathMapCache.PathMapEntry v4 = v3.getLatestEntry();
        this.loadFromFiles(v4.getFile(), v2.getProjectFile());
        this.applyFont(v3);
      Collection<FileLibraryEntry> v5 = param1.getEntries();
      if (v5 != null) {
         List<FileLibraryEntry> v8 = new ArrayList<FileLibraryEntry>(v5);
         Collections.sort(v8, entryComparator);
         this.nameModeModel.addAll(v8);
      }
      this.pathsLoaded = this.nameModeModel.isEmpty();
      this.copyNamesToClipboard();
      List<JarFileReference> v9 = param1.getClassNames();
      if (v9 != null) {
         ArrayList<JarFileReference> v10 = new ArrayList<JarFileReference>(v9);
         Collections.sort(v10, (Comparator<JarFileReference>)(Comparator<?>)entryComparator);
         this.nameModeButton.addAll(v10);
      }
   }

    private final void loadFromFile(File param1) {
        if (param1 != null) {
            this.nameCountLabel.setText(param1.getAbsolutePath());
        } else {
            this.nameCountLabel.refresh();
        }
    }

    private final void loadFromFiles(File param1, File param2) {
        if (param1 != null && param2 != null) {
            this.pathCountLabel.setText(FileUtils.getRelativePathOrAbsolute(param2, param1));
            this.gridBagConstraintsBuilder.setProjectDirectory(param1.getParentFile());
        } else {
            this.pathCountLabel.refresh();
            this.gridBagConstraintsBuilder.setProjectDirectory(null);
        }
        this.namesPanel.revalidate();
        this.namesPanel.repaint();
    }

    private final void applyFont(PathMapCache.PathMapEntrySet param1) {
        this.namesLoaded = true;
        if (param1 == null || param1.getLatestEntry() == null) {
            this.modeComboBox.removeAllItems();
            this.modeComboBox.addItem("Unknown");
            this.modeComboBox.setEnabled(false);
        } else {
            this.modeComboBox.removeAllItems();
            this.modeComboBox.setEnabled(true);
            for (PathMapCache.PathMapEntry v3 : param1.getEntries()) {
                this.modeComboBox.addItem(v3.getPathKey());
            }
            PathMapCache.PathMapEntry v2 = param1.getLatestEntry();
            this.modeComboBox.setSelectedItem(v2.getPathKey());
        }
        this.namesLoaded = false;
    }

    private static void switchMode(HelpFileList param0, DisplayMode param1) {
        List v2 = param0.getSelectedValuesList();
        StringBuilder v3 = new StringBuilder();
        for (Object v52 : v2) {
            String v7;
            if (!(v52 instanceof ProjectFileProvider)) continue;
            ProjectFileProvider v6 = (ProjectFileProvider)v52;
            String string = v7 = param1 == DisplayMode.NAMES ? v6.getDisplayName() : v6.getLibraryFile().getPath();
            if (v7 == null) {
                v7 = v6.toString();
            }
            v3.append(v7).append("\n");
        }
        var v4 = v3.toString();
        if (((String)v4).length() > 0 && ((String)v4).lastIndexOf(10) == ((String)v4).length() - 1) {
            v4 = ((String)v4).substring(0, ((String)v4).length() - 1);
        }
        Object v52 = Toolkit.getDefaultToolkit().getSystemClipboard();
        ((Clipboard)v52).setContents(new StringSelection((String)v4), null);
    }

    private static class ModeSwitchAction
    extends AbstractAction {
        private final HelpFileList view;
        private final DisplayMode mode;

        public ModeSwitchAction(HelpFileList param1, DisplayMode param2) {
            this.view = param1;
            this.mode = param2;
        }

        @Override
        public void actionPerformed(ActionEvent param1) {
            InputFileListView.switchMode(this.view, this.mode);
        }
    }

    private static class MessageTextPane
    extends JTextPane {
        private final String message;

        public MessageTextPane(String param1) {
            this.message = param1;
            this.refresh();
            this.setOpaque(false);
            this.setEditable(false);
        }

        public void refresh() {
            this.setText(this.message);
        }
    }

    private static class MessageBanner
    extends JPanel {
        public MessageBanner(String param1, JTextPane param2, Color param3, Color param4) {
            this.setOpaque(true);
            this.setBackground(param3);
            this.setBorder(new LineBorder(param4));
            int v5 = UiMetrics.getLineHeightOf(this);
            param2.setText(param1);
            param2.setAlignmentX(1.0f);
            param2.setBorder(new EmptyBorder(v5, v5, v5, v5));
            this.add(param2);
            this.setAlignmentX(0.0f);
            BoxLayout v6 = new BoxLayout(this, 1);
            this.setLayout(v6);
        }
    }

    private static enum DisplayMode {
        NAMES,
        PATHS;

    }


    private static JComponent e(String param0, int param1, int param2) {
        JTextArea v3 = new JTextArea(param0, param1, param2);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        return new JScrollPane(v3);
    }
}
