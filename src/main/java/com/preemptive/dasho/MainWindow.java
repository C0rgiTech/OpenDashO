package com.preemptive.dasho;

import com.preemptive.dasho.AboutDialog;
import com.preemptive.dasho.AbstractEditorAction;
import com.preemptive.dasho.AnalyticsEventSender;
import com.preemptive.dasho.ApkOutputOptionsView;
import com.preemptive.dasho.ApplicationIcons;
import com.preemptive.dasho.ApplicationLauncher;
import com.preemptive.dasho.ArchiveEntryType;
import com.preemptive.dasho.ArchiveType;
import com.preemptive.dasho.AssetEncryptionExcludeSetting;
import com.preemptive.dasho.AssetEncryptionIncludeSetting;
import com.preemptive.dasho.AssetEncryptionOption;
import com.preemptive.dasho.BuildThread;
import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.ClassTreePanel;
import com.preemptive.dasho.CommandLineArguments;
import com.preemptive.dasho.ControlFlowExclusionPanel;
import com.preemptive.dasho.ControlFlowInclusionPanel;
import com.preemptive.dasho.ControlFlowPanel;
import com.preemptive.dasho.CurrentDateProvider;
import com.preemptive.dasho.CustomEncryptionHelpView;
import com.preemptive.dasho.DashoInstallation;
import com.preemptive.dasho.DebugChecksMenu;
import com.preemptive.dasho.DescriptionTableModel;
import com.preemptive.dasho.DgpMigrationPage;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.EmulatorChecksPanel;
import com.preemptive.dasho.EventDispatchRunnable;
import com.preemptive.dasho.ExternalEditorLauncher;
import com.preemptive.dasho.FileAccessFactory;
import com.preemptive.dasho.FileChooserHelper;
import com.preemptive.dasho.FileScopeTask;
import com.preemptive.dasho.FileSelector;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.GenerateTokenDialog;
import com.preemptive.dasho.GlobalExcludeEditorPanel;
import com.preemptive.dasho.GradleConfigMigrator;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.HelpAction;
import com.preemptive.dasho.HelpContentView;
import com.preemptive.dasho.HelpSettingsView;
import com.preemptive.dasho.HelpTopicPanel;
import com.preemptive.dasho.HookChecksPanel;
import com.preemptive.dasho.HtmlMessageRenderer;
import com.preemptive.dasho.HttpRequestBuilder;
import com.preemptive.dasho.Icons;
import com.preemptive.dasho.InjectionHelpView;
import com.preemptive.dasho.InputFileListView;
import com.preemptive.dasho.InputOptionsView;
import com.preemptive.dasho.InputSupportPanel;
import com.preemptive.dasho.InputSupportPanel2;
import com.preemptive.dasho.JavaCompatibilityChecker;
import com.preemptive.dasho.JdkHomeLayout;
import com.preemptive.dasho.LibraryDetector;
import com.preemptive.dasho.LibraryScanner;
import com.preemptive.dasho.LibrarySetLoader;
import com.preemptive.dasho.License;
import com.preemptive.dasho.LicenseBannerPrinter;
import com.preemptive.dasho.LicenseManager;
import com.preemptive.dasho.LicenseVerifier;
import com.preemptive.dasho.LinkTextPane;
import com.preemptive.dasho.ListenerRegistry;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.LoggingThreadGroup;
import com.preemptive.dasho.LookAndFeelHelper;
import com.preemptive.dasho.MacApplicationAdapter;
import com.preemptive.dasho.MapFileSettingsPanel;
import com.preemptive.dasho.MemberRuleEditorPanel;
import com.preemptive.dasho.MenuActionInvoker;
import com.preemptive.dasho.MessageCountModel;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.MigrationSummaryPage;
import com.preemptive.dasho.NameResolvingAdapter;
import com.preemptive.dasho.NewProjectWizardController;
import com.preemptive.dasho.NonClassFilesView;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OptInDialog;
import com.preemptive.dasho.OptimizationPanel;
import com.preemptive.dasho.OptimizationRulePanel;
import com.preemptive.dasho.OptionsPanel;
import com.preemptive.dasho.OptionsToolBarMouseListener;
import com.preemptive.dasho.OutputArea;
import com.preemptive.dasho.OutputOptionsPanel;
import com.preemptive.dasho.PathMapCache;
import com.preemptive.dasho.PathMapConfig;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.PreferencesDialog;
import com.preemptive.dasho.PreverificationPanel;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectClassCollector;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ProjectEventThread;
import com.preemptive.dasho.ProjectHelpContentView;
import com.preemptive.dasho.ProjectListener;
import com.preemptive.dasho.ProjectLoadTask;
import com.preemptive.dasho.ProjectOptionsPanel;
import com.preemptive.dasho.ProjectPlatform;
import com.preemptive.dasho.ProjectSettingsPanel;
import com.preemptive.dasho.PropertiesView;
import com.preemptive.dasho.RawResourceEncryptionExcludeSetting;
import com.preemptive.dasho.RawResourceEncryptionIncludeSetting;
import com.preemptive.dasho.RawResourceEncryptionOption;
import com.preemptive.dasho.RemovalClassesPanel;
import com.preemptive.dasho.RemovalEditorPanel;
import com.preemptive.dasho.RemovalExcludesPanel;
import com.preemptive.dasho.RemovalOptionsPanel;
import com.preemptive.dasho.RenamingRuleEditor;
import com.preemptive.dasho.ReportsSettingsView;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.ResourceEncryptionOption;
import com.preemptive.dasho.RootChecksPanel;
import com.preemptive.dasho.SeverityMessage;
import com.preemptive.dasho.ShelfLifePanel;
import com.preemptive.dasho.SigningSettingsView;
import com.preemptive.dasho.StacklessException;
import com.preemptive.dasho.StringEncryptExcludePanel;
import com.preemptive.dasho.StringEncryptIncludePanel;
import com.preemptive.dasho.StringEncryptionPanel;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.SupportJarWizard;
import com.preemptive.dasho.SupportJarWizardFactory;
import com.preemptive.dasho.SyntheticExclusionPanel;
import com.preemptive.dasho.SystemArchitectureMessage;
import com.preemptive.dasho.TamperCheckPanel;
import com.preemptive.dasho.TaskProgressReporter;
import com.preemptive.dasho.ToolType;
import com.preemptive.dasho.TranslatorDialog;
import com.preemptive.dasho.UiEventCallback;
import com.preemptive.dasho.UiSyncThread;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.UrlLauncher;
import com.preemptive.dasho.UserMessageListener;
import com.preemptive.dasho.UserPreferences;
import com.preemptive.dasho.WarArchive;
import com.preemptive.dasho.WizardDialog;
import com.preemptive.dasho.WizardFrame;
import com.preemptive.dasho.WizardPanel;
import com.preemptive.exception.PropertyException;
import com.preemptive.exception.SchemaException;
import com.preemptive.exception.ViewerException;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.GridBagLayout;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.cert.Certificate;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.tree.DefaultMutableTreeNode;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPage;

public class MainWindow
extends JFrame {
    private static ThreadGroup threadGroup = new LoggingThreadGroup(System.err);
    private static final CommandLineArguments arguments = new CommandLineArguments();
    private final ProjectClassCollector appState;
    private final ProductInfo productInfo;
    private final PrintStream stdout;
    private final PrintStream stderr;
    private final CurrentDateProvider configuration;
    private PathMapCache.PathMapEntrySet buildRunner;
    private static TranslatorDialog translatorDialog;
    private boolean initialized;
    private Project project;
    private DefaultMutableTreeNode rootNode;
    private DefaultMutableTreeNode projectNode;
    private BuildThread buildThread;
    private ProjectEventThread eventThread;
    private FileScopeTask projectFileManager;
    private Icons icons;
    private FileSelector windowState;
    private MenuActionInvoker menuActionInvoker;
    private final List<JComponent> MENU_ACTIONS;
    private JMenuItem exitMenuItem;
    private JButton buildButton;
    private final List<ProjectListener> RECENT_PROJECTS;
    private final MenuAction NEW_PROJECT_ACTION;
    private final MenuAction OPEN_PROJECT_ACTION;
    private final MenuAction SAVE_PROJECT_ACTION;
    private final MenuAction SAVE_PROJECT_AS_ACTION;
    private final MenuAction CLOSE_PROJECT_ACTION;
    private final MenuAction REOPEN_RECENT_ACTION;
    private final MenuAction BUILD_ACTION;
    private final MenuAction REBUILD_ACTION;
    private final MenuAction CANCEL_BUILD_ACTION;
    private final MenuAction CLEAN_ACTION;
    private final MenuAction OPTIONS_ACTION;
    private final MenuAction PYTHON_SETTINGS_ACTION;
    private final MenuAction TRANSLATOR_ACTION;
    private final MenuAction SUPPORT_JARS_ACTION;
    private final MenuAction JAVA_SETTINGS_ACTION;
    private final MenuAction EXIT_ACTION;
    private final MenuAction ABOUT_ACTION;
    private final MenuAction HELP_ACTION;
    private final MenuAction LICENSE_ACTION;
    private final MenuAction CHECK_UPDATES_ACTION;
    private final MenuAction PROTECTION_SETTINGS_ACTION;
    private final MenuAction MESSAGES_ACTION;
    private static File lastProjectFile;
    private boolean building;
    private boolean dirty;
    private boolean busy;
    private final DescriptionTableModel descriptionTableModel;
    private final OutputArea outputArea;
    private final OptionsPanel optionsPanel;
    private final JToolBar toolBar;
    private final JPanel contentPanel;
    public final LogPrintStream LOG;
    private final ClassTreePanel classTreePanel;
    private final InputSupportPanel inputSupportPanel;
    private final OptionsToolBarMouseListener classTreeModel;
    private LinkTextPane descriptionPane;
    private DefaultMutableTreeNode classesNode;
    private DefaultMutableTreeNode fieldsNode;
    private DefaultMutableTreeNode methodsNode;
    private JMenu recentMenu;
    private final UserMessageListener projectListenerAdapter;

    private MainWindow(ProductInfo param12) {
        LookAndFeelHelper.setAntialiasing(true);
        LookAndFeelHelper.installSystemLookAndFeel();
        LookAndFeelHelper.installMacMenuBar();
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
        this.stdout = System.out;
        this.stderr = System.err;
        this.buildRunner = new PathMapCache.PathMapEntrySet();
        this.initialized = true;
        this.MENU_ACTIONS = new ArrayList<JComponent>();
        this.RECENT_PROJECTS = new ArrayList<ProjectListener>();
        this.NEW_PROJECT_ACTION = ResourceBundleHelper.localizeAction("NewStandardAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                TaskProgressReporter.reportError(Messages.NEW_PROJECT_ADVANCED);
                if (MainWindow.this.isLicenseExpired()) {
                    MainWindow.this.outputArea.clearDescriptions();
                    MainWindow.this.addProgressListener(ProjectPlatform.STANDARD);
                }
            }
        });
        this.OPEN_PROJECT_ACTION = ResourceBundleHelper.localizeAction("NewAndroidAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                TaskProgressReporter.reportError(Messages.NEW_PROJECT_ANDROID);
                if (MainWindow.this.isLicenseExpired()) {
                    MainWindow.this.outputArea.clearDescriptions();
                    MainWindow.this.addProgressListener(ProjectPlatform.ANDROID);
                }
            }
        });
        this.SAVE_PROJECT_ACTION = ResourceBundleHelper.localizeAction("WizardAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                if (MainWindow.this.isLicenseExpired()) {
                    MainWindow.this.loadProject(null, false);
                }
            }
        });
        this.SAVE_PROJECT_AS_ACTION = ResourceBundleHelper.localizeAction("OpenProjectAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                if (MainWindow.this.isLicenseExpired()) {
                    MainWindow.this.chooseProjectFile();
                }
            }
        });
        this.CLOSE_PROJECT_ACTION = new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                TaskProgressReporter.reportError(Messages.MRU_LIST_LOAD);
                String v2 = ((JMenuItem)param1.getSource()).getText();
                if (MainWindow.this.isLicenseExpired()) {
                    MainWindow.this.outputArea.clearDescriptions();
                    if (MainWindow.this.showInfoMessage(new File(UserPreferences.getRecentFile(Integer.parseInt(v2.substring(0, v2.indexOf(" : "))) - 1)))) {
                        MainWindow.this.appendMessage(Messages.LOAD_PROJECT_ADVANCED);
                    }
                }
            }
        };
        this.REOPEN_RECENT_ACTION = ResourceBundleHelper.localizeAction("SaveAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.confirmDiscardChanges(false);
            }
        });
        this.BUILD_ACTION = ResourceBundleHelper.localizeAction("SaveAsAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.confirmDiscardChanges(true);
            }
        });
        this.REBUILD_ACTION = ResourceBundleHelper.localizeAction("DownloadSamplesAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                UrlLauncher.openString("https://www.preemptive.com/dasho-sample-download");
            }
        });
        this.CANCEL_BUILD_ACTION = ResourceBundleHelper.localizeAction("RefreshAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.outputArea.clearDescriptions();
                MainWindow.this.handleWindowClosing();
            }
        });
        this.CLEAN_ACTION = ResourceBundleHelper.localizeAction("BuildAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                if (MainWindow.this.project.hasNoProjectFile()) {
                    if (!MainWindow.this.confirmDiscardChanges(true)) {
                        return;
                    }
                } else {
                    MainWindow.this.fireProjectChanged();
                }
                if (MainWindow.this.project.isSpringBoot()) {
                    if (JOptionPane.showOptionDialog(MainWindow.this, "The ant script should be used to obfuscate Android projects as this\nstep in the process changes the source AndroidManifest.xml.\nDo you wish to continue?", "DashO", 0, 2, null, new Object[]{"Yes", "No"}, "No") == 0) {
                        MainWindow.this.notifyBuildListeners();
                    }
                } else {
                    MainWindow.this.notifyBuildListeners();
                }
            }
        });
        this.OPTIONS_ACTION = ResourceBundleHelper.localizeAction("CancelAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.checkUnsavedChanges();
            }
        });
        this.PYTHON_SETTINGS_ACTION = ResourceBundleHelper.localizeAction("UpdateCheckAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                this.setEnabled(false);
                new Thread(threadGroup, () -> {
                    Thread.currentThread().setPriority(6);
                    Thread.currentThread().setName("UpdateChecker");
                    try {
                        String v2;
                        try {
                            v2 = new LicenseManager(MainWindow.this.productInfo, null, new HttpRequestBuilder(MainWindow.this.productInfo), PlatformUtils.getInstance(), new LicenseVerifier(), MainWindow.this.configuration).getUpdateMessage();
                        }
                        catch (StacklessException v3) {
                            v2 = v3.getMessage();
                        }
                        HtmlMessageRenderer.render(MainWindow.this.productInfo, "Update", v2);
                        return;
                    }
                    finally {
                        SwingUtilities.invokeLater(() -> {
                            this.setEnabled(true);
                            MainWindow.this.showHelp();
                            MainWindow.this.updateModifiedTitle();
                            MainWindow.this.checkLicenseOnStartup();
                        });
                    }
                }).start();
            }
        });
        this.TRANSLATOR_ACTION = ResourceBundleHelper.localizeAction("ResetLicenseAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                if (License.getInstance().getModified()) {
                    JOptionPane.showMessageDialog(MainWindow.this, String.format("%s cannot reset a license that is passed through the environment or command line.", MainWindow.this.productInfo.getShortName()), "Not Allowed", 0);
                    return;
                }
                if (MainWindow.this.isLicenseExpired()) {
                    new Thread(() -> {
                        if (MainWindow.this.showEditDialog(new LicenseManager(MainWindow.this.productInfo, MainWindow.this.LOG, new HttpRequestBuilder(MainWindow.this.productInfo), PlatformUtils.getInstance(), new LicenseVerifier(), MainWindow.this.configuration), null, false)) {
                            ListenerRegistry.notifyListeners(ArchiveEntryType.TEXT);
                        }
                    }).start();
                }
            }
        });
        this.SUPPORT_JARS_ACTION = ResourceBundleHelper.localizeAction("FeedbackAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow mainWindow = MainWindow.this;
                new OptInDialog(mainWindow, mainWindow.productInfo, "Customer Feedback Options").setVisible(true);
                MainWindow.this.ensureLicense();
            }
        });
        this.JAVA_SETTINGS_ACTION = ResourceBundleHelper.localizeAction("AboutAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.configureToolTips();
            }
        });
        this.EXIT_ACTION = ResourceBundleHelper.localizeAction("ExitAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.checkLicenseExpiry();
            }
        });
        this.ABOUT_ACTION = ResourceBundleHelper.localizeAction("ViewProjectAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                TaskProgressReporter.reportError(Messages.VIEW_PROJECT);
                if (MainWindow.this.isLicenseExpired()) {
                    MainWindow.this.writeOutputFile(MainWindow.this.project.getProjectDirectory());
                }
            }

            @Override
            public void setEnabled(boolean param1) {
                super.setEnabled(param1 && MainWindow.this.project != null && !MainWindow.this.project.hasNoProjectFile());
            }
        });
        this.HELP_ACTION = ResourceBundleHelper.localizeAction("ViewReportAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                TaskProgressReporter.reportError(Messages.VIEW_REPORT);
                File v2 = this.resolveFile(true);
                if (v2 != null) {
                    MainWindow.this.writeOutputFile(v2);
                }
            }

            @Override
            public void setEnabled(boolean param1) {
                if (param1) {
                    File v2 = this.resolveFile(false);
                    param1 = v2 != null && v2.exists();
                }
                super.setEnabled(param1);
            }

            private final File resolveFile(boolean param1) {
                try {
                    return MainWindow.this.project == null ? null : new ProjectConfig(MainWindow.this.project).getApkOutputFile();
                }
                catch (PropertyException v2) {
                    if (param1) {
                        MainWindow.this.LOG.println("Error in report name");
                        v2.printTo(MainWindow.this.LOG);
                    }
                    return null;
                }
            }
        });
        this.LICENSE_ACTION = ResourceBundleHelper.localizeAction("ViewRenameReportAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                TaskProgressReporter.reportError(Messages.VIEW_RENAME_REPORT);
                File v2 = this.resolveFile(true);
                if (v2 != null) {
                    MainWindow.this.writeOutputFile(v2);
                }
            }

            @Override
            public void setEnabled(boolean param1) {
                if (param1) {
                    File v2 = this.resolveFile(false);
                    param1 = v2 != null && v2.exists();
                }
                super.setEnabled(param1);
            }

            private final File resolveFile(boolean param1) {
                try {
                    return MainWindow.this.project == null ? null : new ProjectConfig(MainWindow.this.project).getBackupFile();
                }
                catch (PropertyException v2) {
                    if (param1) {
                        MainWindow.this.LOG.println("Error in map report name");
                        v2.printTo(MainWindow.this.LOG);
                    }
                    return null;
                }
            }
        });
        this.CHECK_UPDATES_ACTION = ResourceBundleHelper.localizeAction("DecodeAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.createMenu(null);
            }
        });
        this.PROTECTION_SETTINGS_ACTION = ResourceBundleHelper.localizeAction("PrefsAction", new MenuAction(true){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                MainWindow.this.showRegistrationDialog();
            }
        });
        this.MESSAGES_ACTION = ResourceBundleHelper.localizeAction("CreateTokenAction", new MenuAction(){

            @Override
            public void actionPerformed2(ActionEvent param1) {
                new GenerateTokenDialog(MainWindow.this).setVisible(true);
            }
        });
        this.descriptionTableModel = new DescriptionTableModel(new MessageCountModel());
        this.outputArea = new OutputArea(this.descriptionTableModel);
        this.optionsPanel = new OptionsPanel(this.outputArea);
        this.toolBar = new JToolBar();
        this.contentPanel = new JPanel();
        this.LOG = this.outputArea.getLogStream();
        this.classTreePanel = new ClassTreePanel();
        this.inputSupportPanel = new InputSupportPanel();
        this.classTreeModel = new OptionsToolBarMouseListener(this, this.optionsPanel, this.toolBar);
        this.projectListenerAdapter = new UserMessageListener(){

            @Override
            public void setAnalyzerInstance(String param1) {
                MainWindow.this.LOG.println(param1);
            }

            @Override
            public void handleException(Exception param1) {
                MainWindow.this.LOG.printException(param1);
            }
        };
        this.productInfo = param12;
        this.appState = new LibrarySetLoader(param12, this.LOG);
        this.configuration = new CurrentDateProvider();
        if (MainWindow.arguments.verbose) {
            this.clearMessage();
            if (!MainWindow.arguments.optimize) {
                System.out.println("User preferences cleared");
            }
        }
        this.LOG.setPrintStackTraces(MainWindow.arguments.optimize || UserPreferences.isQuiet());
        this.LOG.setVerboseEnabled(MainWindow.arguments.quiet || UserPreferences.isVerbose());
        this.LOG.setDebugEnabled(MainWindow.arguments.encrypt || UserPreferences.isPrintStackTraces());
        boolean v2 = MainWindow.arguments.debug || UserPreferences.isDebug();
        this.LOG.setQuiet(v2);
        List<Image> v3 = ApplicationIcons.loadIcons();
        if (!v3.isEmpty()) {
            this.setIconImages(v3);
        }
        this.setTitle(param12.getProductNameForDisplay() + " " + param12.getVersion());
        this.setResizable(true);
        this.setDefaultCloseOperation(0);
        this.addWindowListener(new WindowAdapter(){

            @Override
            public void windowClosing(WindowEvent param1) {
                MainWindow.this.checkLicenseExpiry();
            }
        });
        this.showMessage(ToolType.DOX, "open.project");
        this.showMessage(ToolType.JDK, "last.jdk");
        File v4 = UserPreferences.getRecentFileAsFile("open.project");
        if (v4 != null) {
            FileChooserHelper.showFileError(ToolType.DOX, v4);
        }
        ListenerRegistry.register(param1 -> this.scheduleStartup(), ArchiveEntryType.TEXT);
    }

    private final void showMessage(ToolType param1, String param2) {
        File v3 = UserPreferences.getRecentFileAsFile(param2);
        if (v3 != null) {
            FileChooserHelper.showFileError(param1, v3);
        }
    }

    private final void clearMessage() {
        this.updateTitle();
        UserPreferences.clearPreferences();
    }

    private final void showStatusMessage(boolean param1, String param2) {
        this.updateTitle();
        TaskProgressReporter.reportError(new SystemArchitectureMessage());
        new Thread(threadGroup, new ProjectLoadTask(this, param1, param2)).start();
    }

    private final void beginOperation() {
        if (!this.busy) {
            this.busy = true;
            this.getGlassPane().setVisible(true);
            this.getGlassPane().setCursor(Cursor.getPredefinedCursor(3));
            this.getGlassPane().addMouseListener(this.classTreeModel);
            this.getGlassPane().addMouseMotionListener(this.classTreeModel);
        }
        this.showHelp();
    }

    private final void endOperation() {
        if (this.busy) {
            this.getGlassPane().removeMouseListener(this.classTreeModel);
            this.getGlassPane().removeMouseMotionListener(this.classTreeModel);
            this.getGlassPane().setCursor(Cursor.getDefaultCursor());
            this.getGlassPane().setVisible(false);
            this.busy = false;
        }
        this.showHelp();
    }

    private final void showHelp() {
        HelpContentView.setWrapText(this.isLicensed());
        boolean v1 = MainWindow.isBuildThread(this.buildThread) || MainWindow.isBuildThread(this.eventThread);
        this.SAVE_PROJECT_ACTION.setEnabled(!v1);
        this.NEW_PROJECT_ACTION.setEnabled(!v1);
        this.OPEN_PROJECT_ACTION.setEnabled(!v1);
        this.SAVE_PROJECT_AS_ACTION.setEnabled(!v1);
        this.CLOSE_PROJECT_ACTION.setEnabled(!v1);
        this.REOPEN_RECENT_ACTION.setEnabled(!v1 && this.project != null);
        this.BUILD_ACTION.setEnabled(!v1 && this.project != null);
        this.CANCEL_BUILD_ACTION.setEnabled(!v1);
        this.CLEAN_ACTION.setEnabled(!v1 && this.project != null);
        this.OPTIONS_ACTION.setEnabled(v1);
        this.ABOUT_ACTION.setEnabled(!v1 && this.project != null && !this.project.hasNoProjectFile());
        this.HELP_ACTION.setEnabled(!v1 && this.project != null);
        this.LICENSE_ACTION.setEnabled(!v1 && this.project != null);
        this.SUPPORT_JARS_ACTION.setEnabled(!this.productInfo.isEvaluationLicense());
        this.CHECK_UPDATES_ACTION.setEnabled(true);
        this.MESSAGES_ACTION.setEnabled(true);
    }

    private final boolean isLicenseValid() {
        return this.productInfo.isEvaluationLicense() || UserPreferences.applyTelemetryOptOut(this.LOG);
    }

    private final void ensureLicense() {
        if (this.isLicenseValid()) {
            this.updateTitle();
        } else {
            this.showAboutDialog();
        }
    }

    private static void setProductInfo(ProductInfo param0) {
        AnalyticsEventSender.setCompanyId(param0.getProductKey());
        AnalyticsEventSender.setChannelId(param0.getApplicationIdForLicense());
        AnalyticsEventSender.setApplicationId(param0.getMainClassNameForLicense());
        AnalyticsEventSender.setEndpoint(param0.getVersionWithBuild());
    }

    private final void updateTitle() {
        License v1 = License.getInstance();
        if (v1 == null) {
            return;
        }
        MainWindow.setProductInfo(this.productInfo);
        AnalyticsEventSender.setOfflineEndpoint(License.getInstance().getLicenseId());
        AnalyticsEventSender.setEnabled(this.isLicenseValid());
        AnalyticsEventSender.shutdown();
    }

    private final void showAboutDialog() {
        AnalyticsEventSender.refreshOptIn();
    }

    public static int launch(ProductInfo param0, String[] param1) {
        boolean v62;
        DashoInstallation.copyFrom(new DashoInstallation(PlatformUtils.getInstance(), System.getProperties(), param0, new FileAccessFactory()));
        JavaCompatibilityChecker.reportUnsupported(true);
        MainWindow.setProductInfo(param0);
        arguments.parseArguments(param1);
        if (arguments.hasError()) {
            return 1;
        }
        if (arguments.isHelpRequested()) {
            arguments.printUsage();
            return 0;
        }
        if (MainWindow.arguments.noVerify) {
            System.out.println(Project.getCurrentJavaVersionText());
            return 0;
        }
        String v3 = null;
        try {
            v62 = ApplicationLauncher.runCheck(param0, null, new CurrentDateProvider(), arguments.isPrintStackTraces());
        }
        catch (StacklessException v4) {
            v3 = v4.getMessage();
            v62 = true;
        }
        boolean v5 = v62;
        ResourceBundleHelper.setProductName("DashOProUI");
        if (v3 == null && License.getInstance() != null) {
            v3 = License.getInstance().getCustomMessage();
        }
        if (arguments.isPrintStackTraces()) {
            if (MainWindow.arguments.optimize) {
                System.out.println(param0.getVersion());
            } else {
                new LicenseBannerPrinter(License.getInstance()).printBanner(System.out, param0.getProductNameForDisplay() + " v" + param0.getVersionWithBuild(), param0.getReleaseYear());
            }
            if (v3 != null) {
                System.out.println(v3);
                return 1;
            }
            return 0;
        }
        final boolean v5f = v5;
        final String v3f = v3;
        SwingUtilities.invokeLater(() -> {
            try {
                new MainWindow(param0).showStatusMessage(v5f, v3f);
            }
            catch (HeadlessException headlessException) {
                System.err.println("The DashO GUI cannot be run in a headless environment.");
                System.exit(11);
            }
        });
        return -1;
    }

    private final void notifyBuildListeners() {
        BuildThread v1;
        if (MainWindow.isBuildThread(this.buildThread)) {
            return;
        }
        this.outputArea.clearDescriptions();
        if (this.building) {
            this.LOG.println("Save the project config before building it.");
            if (!this.confirmDiscardChanges(false)) {
                return;
            }
        }
        if (!this.validateWarInput()) {
            return;
        }
        if (!this.validateSpringBootInput()) {
            return;
        }
        if (!this.confirmSpringBootFlattening()) {
            return;
        }
        if (!this.hasOutput()) {
            return;
        }
        TaskProgressReporter.reportError(new SystemArchitectureMessage());
        this.beginOperation();
        this.classTreePanel.clearTree();
        this.buildThread = v1 = new BuildThread(this);
        if (!this.isMaximumSizeSet()) {
            this.buildThread.start();
        }
        this.showHelp();
        new UiSyncThread(this.buildThread, new Runnable(){

            public void run() {
                MainWindow.this.runOnEventThread(new Runnable(){

                    public void run() {
                        if (MainWindow.this.outputArea.hasDescription()) {
                            MainWindow.this.outputArea.clearOutput();
                        }
                        if (!v1.running) {
                            MainWindow.this.classTreePanel.populateTree(v1.listeners, MainWindow.this.project);
                            MainWindow.this.optionsPanel.expandNode(MainWindow.this.classesNode);
                            if (MainWindow.this.productInfo.isEvaluationLicense()) {
                                JOptionPane.showMessageDialog(MainWindow.this, "The obfuscated output will not run\nafter " + DateFormat.getDateInstance(1).format(License.getInstance().getGracePeriodEnd()), "Evaluation Version", 2);
                            }
                        }
                        MainWindow.this.endOperation();
                    }
                });
            }
        }).start();
    }

    private final boolean validateWarInput() {
        String v1 = "A WAR cannot have additional inputs";
        String v2 = "Only WAR output is supported for WAR input.";
        int v5 = 0;
        try {
            v5 = (int)this.project.getLocation().stream().filter(param0 -> ArchiveType.create(new File((String)param0)).equals((Object)ArchiveType.WAR)).count();
        }
        catch (PropertyException v6) {
            this.showErrorDialog(v6);
            v1 = "Incorrect definition: " + v6.getMessage();
        }
        boolean v3 = !this.project.isAndroidMode() || v5 == 1;
        boolean v4 = v5 <= 0 || this.project.isAndroidMode();
        ProjectConfig v6 = new ProjectConfig(this.project);
        if (v5 == 1 && (v6.getProjectDirectory() == null || v6.getLibraryDirectory() != null)) {
            v4 = false;
        }
        if (!v3) {
            this.descriptionTableModel.addDescription(new SeverityMessage(0, v1){});
            this.LOG.println(v1);
            this.project.getLocation().stream().forEach(param1 -> this.LOG.println((String)param1));
        }
        if (!v4) {
            this.descriptionTableModel.addDescription(new SeverityMessage(0, v2){});
            this.LOG.println(v2);
            this.project.getLocation().stream().forEach(param1 -> this.LOG.println((String)param1));
        }
        return v3 && v4;
    }

    private final boolean validateSpringBootInput() {
        String v1 = "Only Jar and WAR files can be treated as Spring Boot input";
        String v2 = "Error: invalid Spring Boot input";
        AtomicBoolean v3 = new AtomicBoolean(false);
        AtomicBoolean v4 = new AtomicBoolean(false);
        try {
            v3.set(this.project.getClassPathEntries().stream().anyMatch(param0 -> param0.getHandler() != null && ResourceBundleHelper.getString("InputPathElementPropEditor.SpringBoot.text").equalsIgnoreCase(param0.getHandler()) && !ArchiveType.create(new File(param0.getLocation())).equals((Object)ArchiveType.JAR) && !ArchiveType.create(new File(param0.getLocation())).equals((Object)ArchiveType.WAR)));
            this.project.getClassPathEntries().stream().forEach(param3 -> {
                block6: {
                    if (param3.getHandler() != null && ResourceBundleHelper.getString("InputPathElementPropEditor.SpringBoot.text").equalsIgnoreCase(param3.getHandler())) {
                        if (ArchiveType.create(new File(param3.getLocation())).equals((Object)ArchiveType.JAR) || ArchiveType.create(new File(param3.getLocation())).equals((Object)ArchiveType.WAR)) {
                            ProjectConfig config = new ProjectConfig(this.project);
                            String v5 = config.getProperty(param3.getLocation());
                            File v6 = FileUtils.getFileOrNull(config.getProjectFile(), v5);
                            try {
                                WarArchive v7 = new WarArchive(v6.getAbsoluteFile(), new ClassMemberRegistry(), false);
                                v7.readEntries();
                                if (v7.isSpringBoot() && v7.getSpringBootClasses() != null && v7.getSpringBootClasses().trim().length() > 0) {
                                    v4.set(false);
                                    break block6;
                                }
                                v4.set(true);
                            }
                            catch (IOException v8) {
                                v8.printStackTrace();
                                v4.set(true);
                            }
                        } else {
                            v3.set(true);
                        }
                    }
                }
            });
        }
        catch (PropertyException v5) {
            this.showErrorDialog(v5);
            v1 = "Incorrect definition: " + v5.getMessage();
            v3.set(true);
        }
        if (v3.get()) {
            this.descriptionTableModel.addDescription(new SeverityMessage(0, v1){});
            this.LOG.println(v1);
            this.project.getClassPathEntries().stream().forEach(param1 -> {
                if (ResourceBundleHelper.getString("InputPathElementPropEditor.SpringBoot.text").equalsIgnoreCase(param1.getHandler())) {
                    this.LOG.println(param1.getLocation());
                }
            });
        }
        if (v4.get()) {
            this.descriptionTableModel.addDescription(new SeverityMessage(0, v2){});
            this.LOG.println(v2);
        }
        return !v3.get() && !v4.get();
    }

    private final boolean confirmSpringBootFlattening() {
        if (this.project.isHandlerForDefault2() && !this.project.isClassOptionsKeeppackages()) {
            UnsupportedFormatException v1 = new UnsupportedFormatException("Flattening the package hierarchy of Spring Boot applications should be avoided because that can cause runtime errors during component scanning.");
            this.descriptionTableModel.addDescription(v1);
            this.LOG.printMessage(v1);
        }
        return true;
    }

    private final void checkUnsavedChanges() {
        if (MainWindow.isBuildThread(this.eventThread)) {
            try {
                this.eventThread.stop();
            }
            catch (Throwable throwable) {}
            this.appState.clearCache();
            this.LOG.println();
            this.LOG.println("Refresh canceled");
            this.LOG.println();
            this.outputArea.showConsole();
        }
        if (MainWindow.isBuildThread(this.buildThread)) {
            try {
                this.buildThread.running = true;
                this.buildThread.stop();
            }
            catch (Throwable throwable) {}
            this.appState.clearCache();
            this.LOG.println();
            this.LOG.println("Build canceled");
            this.LOG.println();
            this.outputArea.showConsole();
        }
        this.endOperation();
    }

    private final void createMenu(File param1) {
        if (translatorDialog == null) {
            translatorDialog = new TranslatorDialog(this);
        }
        translatorDialog.translateFile(param1);
    }

    private final boolean isLicenseExpired() {
        License v1 = License.getInstance();
        if (this.building && !v1.hasExpiration() && v1.isExpired() && !this.isMaximumSizeSet()) {
            int v2 = JOptionPane.showConfirmDialog(this, "The project has changed. Do you wish to save the changes?", "Updated Project", 0);
            if (v2 == 0) {
                this.confirmDiscardChanges(false);
            } else {
                return v2 != -1;
            }
        }
        return true;
    }

    private final void addProgressListener(ProjectPlatform param1) {
        if (this.initialized) {
            new Thread(threadGroup, new Runnable(){

                public void run() {
                    block5: {
                        block4: {
                            MainWindow.access$confirmDiscardChanges(MainWindow.this, false);
                            try {
                                Certificate[] v2 = this.getClass().getProtectionDomain().getCodeSource().getCertificates();
                                int v4 = v2.length;
                                byte[] v1 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9".getBytes("ISO8859-1");
                                int v3 = 0;
                                while (v3 < v4) {
                                    if (!Arrays.equals(v2[v3].getEncoded(), v1)) {
                                        ++v3;
                                        continue;
                                    }
                                    break block4;
                                }
                            }
                            catch (Exception exception) {}
                            this.run(false);
                            break block5;
                        }
                        this.run(false);
                    }
                }

                public void run(final boolean param1) {
                    SwingUtilities.invokeLater(new Runnable(){

                        public void run() {
                            block4: {
                                block3: {
                                    block2: {
                                        MainWindow.this.setMaximumSize(param1 ? MainWindow.this.getSize() : null);
                                        MainWindow.this.showHelp();
                                        MainWindow.this.updateModifiedTitle();
                                        try {
                                            Class<?> v1 = Class.forName("java.lang.management.ManagementFactory");
                                            Method v2 = v1.getMethod("getRuntimeMXBean", new Class[0]);
                                            var v3 = v2.invoke(null, new Object[0]);
                                            Class<?> v4 = Class.forName("java.lang.management.RuntimeMXBean");
                                            Method v5 = v4.getMethod("getInputArguments", new Class[0]);
                                            var v6 = v5.invoke(v3, new Object[0]);
                                            Class<?> v7 = Class.forName("java.lang.Object");
                                            Method v8 = v7.getMethod("toString", new Class[0]);
                                            String v9 = (String)v8.invoke(v6, new Object[0]);
                                            if (v9.indexOf("-agentlib:jdwp") >= 0 || v9.indexOf("-Xrunjdwp") >= 0) break block2;
                                            break block3;
                                        }
                                        catch (Exception exception) {}
                                    }
                                    MainWindow.initializeLicensing(true);
                                    break block4;
                                }
                                MainWindow.initializeLicensing(false);
                            }
                        }
                    });
                    if (param1) {
                        AnalyticsEventSender.disable();
                    }
                }
            }).start();
        }
        Project v2 = new Project();
        if (param1 == ProjectPlatform.STANDARD) {
            v2.resetToDefaults();
        } else {
            v2.setSeInputSeOutput();
        }
        this.confirmProjectLoad(v2);
    }

    public static void initializeLicensing(boolean param0) {
        if (param0) {
            AnalyticsEventSender.trackError("com.preemptive.annotation.instrumentation.DebugEnabledCheck", "Debugging was enabled.", 1);
        }
    }

    private final void loadProjectFromFile(File param1) {
        TaskProgressReporter.reportError(Messages.COMMAND_LINE_CREATE);
        Project v2 = new Project();
        v2.setProjectFile(param1);
        try {
            v2.read();
        }
        catch (SchemaException | IOException exception) {}
        v2.resetToDefaults();
        try {
            v2.setProperty();
        }
        catch (IOException iOException) {}
        this.showInfoMessage(param1);
    }

    private final void addSubMenu(File param1) {
        TaskProgressReporter.reportError(Messages.COMMAND_LINE_CREATE_WIZARD);
        this.loadProject(param1, true);
    }

    private final void showStatusError(File param1) {
        TaskProgressReporter.reportError(Messages.COMMAND_LINE_LOAD_MAP);
        this.addProgressListener(ProjectPlatform.STANDARD);
        this.createMenu(param1);
    }

    private final void loadProject(File param1, boolean param2) {
        if (!param2) {
            this.outputArea.clearDescriptions();
        }
        this.performMenuAction();
        SupportJarWizard v3 = param1 == null ? new NewProjectWizardController(MainWindow.getProjectFile(), this.projectListenerAdapter, this.productInfo).getSupportJarWizard() : (param1.isDirectory() ? new NewProjectWizardController(param1, this.projectListenerAdapter, this.productInfo).getSupportJarWizard() : new NewProjectWizardController(param1.getParentFile(), param1, this.projectListenerAdapter, this.productInfo).getSupportJarWizard());
        this.showSupportJarWizard(v3, param2);
    }

    private final void showSupportJarWizard(SupportJarWizard param1, boolean param2) {
        if (param1 != null) {
            MainWindow.setProjectFile(param1.getSupportJarFile());
            File v3 = param1.getOutputFile();
            if (v3 != null) {
                this.showInfoMessage(v3);
            }
            if (!this.project.isMode()) {
                if (this.outputArea.hasDescription()) {
                    this.outputArea.clearOutput();
                } else {
                    this.outputArea.showConsole();
                }
            }
        } else if (param2) {
            this.addProgressListener(ProjectPlatform.STANDARD);
        } else {
            this.updateMenuActionState();
        }
    }

    private final boolean confirmProjectLoad(Project param1) {
        this.buildRunner = new PathMapCache.PathMapEntrySet();
        this.dirty = false;
        this.notifyOutput();
        this.icons.resetIcons();
        if (param1.hasNoProjectFile()) {
            this.LOG.println("Creating new project...");
        } else {
            this.LOG.println("Reading " + param1.getProjectDirectory().getPath() + "...");
            try {
                param1.read();
                this.addRecentFile(param1.getProjectDirectory());
                lastProjectFile = UserPreferences.storeAutoUpdatePath("open.project", param1.getDoxFile());
                FileChooserHelper.showFileError(ToolType.DOX, lastProjectFile);
                if (param1.isMode()) {
                    for (UnsupportedFormatException unsupportedFormatException : param1.getAndroidModeWarnings()) {
                        this.LOG.printMessage(unsupportedFormatException);
                    }
                }
            }
            catch (SchemaException | IOException v2) {
                this.LOG.printException(v2);
                this.showInfo("File Error", "Error reading " + param1.getProjectDirectory().getName() + ".  Please see the Console for details.");
                return false;
            }
        }
        var v2 = param1.getClasspath();
        if (!StringUtils.isNumeric((CharSequence)v2)) {
            try {
                v2 = param1.getSpringBootVersion();
            }
            catch (PropertyException propertyException) {
                this.showErrorDialog(propertyException);
            }
            File file = new File((String)v2);
            if (JdkHomeLayout.isValidHome(file)) {
                FileChooserHelper.showFileError(ToolType.JDK, file);
            }
        }
        this.project = param1;
        for (ProjectListener v4 : this.RECENT_PROJECTS) {
            v4.setProject2(this.project);
        }
        if (!this.dirty) {
            this.updateBusyState(false, false);
        }
        this.dirty = false;
        this.updateOptionsPanel();
        this.createFileManager();
        this.createWindowState();
        this.updateMenuActions();
        this.LOG.println("Complete.");
        return true;
    }

    private final void updateMenuActions() {
        boolean v1 = !this.project.isMode();
        var v2 = this.MENU_ACTIONS.iterator();
        while (v2.hasNext()) {
            JComponent v3 = v2.next();
            v3.setVisible(v1);
        }
        String v4 = v1 ? "" : "Android";
        if (this.buildButton != null) {
            this.buildButton.setToolTipText(ResourceBundleHelper.getString("Toolbar.RefreshProject.tooltip" + v4));
        }
        if (this.exitMenuItem != null) {
            this.exitMenuItem.setText(ResourceBundleHelper.getString("RefreshAction.text" + v4));
        }
    }

    private final void updateOptionsPanel() {
        this.optionsPanel.expandNode(this.project != null && this.project.isMode() ? this.projectNode : this.rootNode);
        this.optionsPanel.buildTree();
    }

    private final boolean showInfoMessage(File param1) {
        boolean v2 = false;
        if (param1.exists()) {
            if (this.confirmProjectLoad(new Project(param1))) {
                v2 = true;
                this.handleWindowClosing();
                this.setProject(this.project);
            }
        } else {
            this.showInfo("Project File Not Found", "The project file\n" + param1.getPath() + "\nwas not found.");
        }
        return v2;
    }

    private final void chooseProjectFile() {
        File v1 = FileChooserHelper.chooseFile("Select Project File", DocumentFileType.DOX_PROJECT, this);
        if (v1 != null) {
            this.outputArea.clearDescriptions();
            if (this.showInfoMessage(v1)) {
                this.appendMessage(Messages.LOAD_PROJECT_ADVANCED);
                lastProjectFile = UserPreferences.storeAutoUpdatePath("open.project", v1.getParentFile());
                FileChooserHelper.showFileError(ToolType.DOX, lastProjectFile);
            }
        }
    }

    private final void performMenuAction() {
        if (this.menuActionInvoker != null) {
            this.menuActionInvoker.invokeMenuActions();
        }
    }

    private final void updateMenuActionState() {
        if (this.menuActionInvoker != null) {
            this.menuActionInvoker.updateState();
        }
    }

    private final boolean confirmDiscardChanges(boolean param1) {
        boolean v2 = false;
        if (this.project.hasNoProjectFile() || param1) {
            v2 = true;
            File v3 = FileChooserHelper.chooseSaveFileWithFilter("Save Project File", DocumentFileType.DOX_PROJECT, this.project.hasNoProjectFile() ? null : this.project.getProjectDirectory(), "dox", this);
            if (v3 == null) {
                return false;
            }
            lastProjectFile = UserPreferences.storeAutoUpdatePath("open.project", v3.getParentFile());
            this.project.setProjectFile(Project.resolveDoxFile(v3));
        }
        try {
            this.fireProjectChanged();
            if (this.isMaximumSizeSet()) {
                this.updateBusyState(false, false);
                throw new IOException(this.project.getProjectDirectory().toString());
            }
            this.windowState.stop();
            this.project.setProperty();
            this.updateBusyState(false, false);
            this.addRecentFile(this.project.getProjectDirectory());
            this.windowState.setFile(this.project.getProjectDirectory());
            this.menuActionInvoker.run();
            this.createFileManager();
            this.showHelp();
            if (v2 && this.project.isMode()) {
                this.handleWindowClosing();
            }
            return true;
        }
        catch (IOException v3) {
            this.showErrorDialog(v3);
            this.showInfo("Error Saving Project", "There was an error saving the project:\n" + v3.getMessage());
            return false;
        }
    }

    public Project getProject() {
        return this.project;
    }

    public void updateBusyState(boolean param1, boolean param2) {
        this.dirty |= param2;
        if (!param1 || !this.building) {
            this.building = param1;
            this.updateModifiedTitle();
        }
        this.showHelp();
    }

    private final void updateModifiedTitle() {
        String v1;
        String string = v1 = this.building ? "*" : "";
        if (PlatformUtils.getInstance().isMacOs()) {
            this.getRootPane().putClientProperty("Window.documentModified", this.building);
        }
        if (this.project == null || this.project.hasNoProjectFile()) {
            this.setTitle(String.format("%s %s%s", this.productInfo.getProductNameForDisplay(), this.productInfo.getVersion(), v1));
        } else {
            this.setTitle(String.format("%s - %s%s", this.productInfo.getProductNameForDisplay(), v1, this.project.getProjectDirectory().getPath()));
        }
    }

    public void handleWindowClosing() {
        if (!MainWindow.isBuildThread(this.eventThread)) {
            this.beginOperation();
            this.fireProjectChanged();
            this.notifyOutput();
            this.classTreePanel.clearTree();
            this.eventThread = new ProjectEventThread(this);
            this.eventThread.start();
            this.showHelp();
            new UiSyncThread(this.eventThread, new Runnable(){

                public void run() {
                    MainWindow.this.endOperation();
                }
            }).start();
        }
    }

    private static String truncate(String param0, int param1) {
        if (param0.length() > param1) {
            int v5;
            int v3;
            int v2 = param0.length() - param1;
            int v4 = v3 = param0.indexOf(File.separator);
            while (v4 < v2 + 1 && (v5 = param0.indexOf(File.separator, v4 + 1)) >= 0) {
                v4 = v5;
            }
            if (v4 > v3 + 1) {
                param0 = param0.substring(0, v3 + 1) + "\u2026" + param0.substring(v4);
            }
        }
        return param0;
    }

    private final void rebuildRecentMenu() {
        this.recentMenu.removeAll();
        int v1 = 1;
        for (String v3 : UserPreferences.getRecentFiles()) {
            JMenuItem v4 = new JMenuItem(this.CLOSE_PROJECT_ACTION);
            v4.setText(1 + " : " + MainWindow.truncate(v3, 40));
            v4.setMnemonic(49);
            this.recentMenu.add(v4);
            ++v1;
        }
        this.recentMenu.setEnabled(false);
    }

    private final void addRecentFile(File param1) {
        String v3;
        List<String> v2 = UserPreferences.getRecentFiles();
        if (v2.contains(v3 = param1.getPath())) {
            v2.remove(v3);
        } else if (v2.size() >= 5) {
            v2.remove(4);
        }
        v2.add(0, v3);
        UserPreferences.setRecentFiles(v2);
        this.rebuildRecentMenu();
    }

    private final void writeOutputFile(File param1) {
        if (param1 == null) {
            return;
        }
        try {
            MainWindow.saveProject(this.project, param1);
        }
        catch (ViewerException v2) {
            this.showErrorDialog(v2);
            this.showInfo("View", v2.getLocalizedMessage());
        }
    }

    public static void saveProject(Project param0, File param1) throws ViewerException {
        if (!param1.canRead()) {
            throw new ViewerException(param1.getPath() + "\ndoes not exist or is not readable.");
        }
        ExternalEditorLauncher v2 = new ExternalEditorLauncher();
        String v3 = MainWindow.serializeProject(param0);
        v2.setEditorCommand(v3);
        v2.setExplicitEditorEnabled(UserPreferences.isDebug());
        try {
            v2.openWithDefaultEditor(lastProjectFile, param1);
            return;
        }
        catch (IOException v4) {
            throw new ViewerException("Error spawning viewer " + (v3 == null ? "" : v3), v4);
        }
    }

    private static String serializeProject(Project param0) throws ViewerException {
        try {
            String v1 = new ProjectConfig(param0).getProperty(UserPreferences.getViewerPath());
            return StringUtils.isNumeric(v1) ? null : v1;
        }
        catch (PropertyException v1) {
            throw new ViewerException("Viewer name in error", v1);
        }
    }

    public void showInfo(String param1, String param2) {
        this.logMessage(param1, param2, 0);
    }

    public void showError(String param1, String param2) {
        this.logMessage(param1, param2, 2);
    }

    private final void logMessage(String param1, String param2, int param3) {
        if (param2 != null) {
            this.LOG.println(param2);
            JOptionPane.showMessageDialog(this, param2, param1, param3);
        }
    }

    public File resolveOutputFile(String param1, File param2, DocumentFileType param3, String param4, boolean param5) {
        return FileChooserHelper.chooseOpenFileWithFilter(param1, param2, param3, param4, param5, this);
    }

    public File[] resolveOutputFiles(String param1, File param2, DocumentFileType param3, boolean param4, String param5) {
        return FileChooserHelper.chooseMultipleFiles(param1, param2, param3, param5, param4, this);
    }

    public void showOptionsPanel() {
        this.optionsPanel.expandNode(this.methodsNode);
    }

    public File resolveInputFile(String param1, File param2, DocumentFileType param3, boolean param4) {
        return FileChooserHelper.chooseExistingFile(param1, param2, param3, null, param4, this);
    }

    public PathMapCache.PathMapEntrySet getBuildRunner() {
        return this.buildRunner;
    }

    private static JButton createToolBarButton(String param0, MenuAction param1) {
        JButton v2 = new JButton(param1);
        v2.setName(param0);
        return v2;
    }

    private final void initComponents() {
        this.getContentPane().add((Component)this.contentPanel, "North");
        this.descriptionPane = new LinkTextPane("");
        try {
            Executors.newScheduledThreadPool(1).scheduleAtFixedRate(new Runnable(){

                public void run() {
                    SwingUtilities.invokeLater(new Runnable(){

                        public void run() {
                            MainWindow.this.checkLicenseOnStartup();
                        }
                    });
                }
            }, 0L, 4L, TimeUnit.HOURS);
        }
        catch (RejectedExecutionException v1) {
            this.showErrorDialog(v1);
            this.checkLicenseOnStartup();
        }
        this.toolBar.setFloatable(false);
        this.toolBar.add(MainWindow.createToolBarButton("NewProjectWizard", this.SAVE_PROJECT_ACTION));
        this.toolBar.add(MainWindow.createToolBarButton("OpenProject", this.SAVE_PROJECT_AS_ACTION));
        this.toolBar.add(MainWindow.createToolBarButton("SaveProject", this.REOPEN_RECENT_ACTION));
        this.toolBar.add(MainWindow.createToolBarButton("SaveProjectAs", this.BUILD_ACTION));
        JSeparator v1 = new JSeparator(1);
        this.toolBar.add(v1);
        this.MENU_ACTIONS.add(v1);
        this.buildButton = MainWindow.createToolBarButton("RefreshProject", this.CANCEL_BUILD_ACTION);
        this.toolBar.add(this.buildButton);
        JButton v2 = MainWindow.createToolBarButton("BuildProject", this.CLEAN_ACTION);
        this.toolBar.add(v2);
        this.MENU_ACTIONS.add(v2);
        JButton v3 = MainWindow.createToolBarButton("CancelBuild", this.OPTIONS_ACTION);
        this.toolBar.add(v3);
        this.MENU_ACTIONS.add(v3);
        v1 = new JSeparator(1);
        this.toolBar.add(v1);
        this.MENU_ACTIONS.add(v1);
        JButton v4 = new JButton(new HelpAction());
        v4.setName("Help");
        this.toolBar.add(v4);
        this.contentPanel.setLayout(new GridBagLayout());
        this.contentPanel.add((Component)this.toolBar, new GridBagConstraintsBuilder(0, 0).anchorSouthEast());
        this.contentPanel.add((Component)this.descriptionPane, new GridBagConstraintsBuilder(0, 1).expandX().insetsAll(5).fillBoth().anchorSouth());
        ResourceBundleHelper.localizeComponent("Toolbar", this.contentPanel);
        this.icons = new Icons(this.buildButton);
    }

    private final void scheduleStartup() {
        EventDispatchRunnable.runOnEventDispatchThread(() -> {
            this.checkLicenseOnStartup();
            this.updateModifiedTitle();
            this.showHelp();
            this.optionsPanel.refresh();
        });
        this.showAboutDialog();
        this.updateTitle();
    }

    private final void checkLicenseOnStartup() {
        License v1 = License.getInstance();
        if (!v1.isExpired()) {
            this.notifyProjectListeners(String.format("<html><font style=\"color:red\">%s</font></html>", v1.getCustomMessage()));
            return;
        }
        String v2 = StringUtils.reverse(v1.getLicensee());
        if (v1.isValid() && v2 != null) {
            this.notifyProjectListeners(String.format("<html><font style=\"color:red\">%s</font></html>", v2));
            return;
        }
        String v3 = v1.getExpirationMessage(this.configuration);
        if (v3 != null && (v1.hasExpiration() || v1.isSupportValid(this.configuration))) {
            this.notifyProjectListeners(String.format("<html><font style=\"color:red\">%s</font></html>", v3));
        } else {
            String v4 = String.format("?version=%d.%d.%d.%d&sku=%s&product=%s", this.productInfo.getMajorVersion(), this.productInfo.getMinorVersion(), this.productInfo.getPatchVersion(), this.productInfo.getBuildNumber(), this.productInfo.getEdition(), this.productInfo.getShortName());
            String v5 = "https://www.preemptive.com/products/dasho/downloads" + v4;
            String v6 = "https://www.preemptive.com/keep-your-protection-up-to-date" + v4;
            if (this.productInfo.isBuildExpired()) {
                this.notifyProjectListeners(String.format(ResourceBundleHelper.getString("Toolbar.OutOfDate.text"), v6, v5));
            } else if (UserPreferences.isUpdateAvailable(this.productInfo.getFullVersionNumber())) {
                String v7 = UserPreferences.getUpdateMessage(this.productInfo.getFullVersionNumber());
                this.notifyProjectListeners(v7 != null ? v7 : String.format(ResourceBundleHelper.getString("Toolbar.UpgradeAvailable.text"), v5));
            }
        }
    }

    private final void notifyProjectListeners(@NonNull String param1) {
        this.descriptionPane.setText(param1);
        StyledDocument v2 = this.descriptionPane.getStyledDocument();
        SimpleAttributeSet v3 = new SimpleAttributeSet();
        StyleConstants.setAlignment(v3, 2);
        v2.setParagraphAttributes(0, v2.getLength() - 1, v3, false);
    }

    private final void rebuildClassTree() {
        DefaultMutableTreeNode v17;
        PropertiesView v1 = new PropertiesView();
        GlobalExcludeEditorPanel v2 = new GlobalExcludeEditorPanel();
        ControlFlowPanel v3 = new ControlFlowPanel();
        ControlFlowInclusionPanel v4 = new ControlFlowInclusionPanel();
        ControlFlowExclusionPanel v5 = new ControlFlowExclusionPanel();
        StringEncryptionPanel v6 = new StringEncryptionPanel(this);
        StringEncryptIncludePanel v7 = new StringEncryptIncludePanel();
        StringEncryptExcludePanel v8 = new StringEncryptExcludePanel();
        CustomEncryptionHelpView v9 = new CustomEncryptionHelpView();
        DebugChecksMenu v10 = new DebugChecksMenu();
        EmulatorChecksPanel v11 = new EmulatorChecksPanel();
        HookChecksPanel v12 = new HookChecksPanel();
        RootChecksPanel v13 = new RootChecksPanel();
        ShelfLifePanel v14 = new ShelfLifePanel();
        TamperCheckPanel v15 = new TamperCheckPanel();
        this.getContentPane().add((Component)this.optionsPanel, "Center");
        DefaultMutableTreeNode v16 = this.optionsPanel.getRootNode();
        this.rootNode = v17 = this.optionsPanel.createNode(v16, "Input", new InputSupportPanel2());
        this.fieldsNode = this.optionsPanel.createNode(v17, "Support", this.inputSupportPanel);
        this.optionsPanel.createNode(v17, "Non-Class Files", new NonClassFilesView());
        this.optionsPanel.createNode(v17, "Options", new InputOptionsView());
        this.optionsPanel.createNode(v16, "Global Exclude", v2);
        DefaultMutableTreeNode v18 = this.optionsPanel.createNode(v16, "Entry Points", new MemberRuleEditorPanel());
        this.optionsPanel.createNode(v18, "Special Classes", new HelpTopicPanel());
        this.optionsPanel.createNode(v16, "Properties", v1);
        this.methodsNode = this.optionsPanel.createNode(v16, "Removal", new RemovalOptionsPanel());
        this.optionsPanel.createNode(this.methodsNode, "Exclude", new RemovalExcludesPanel());
        this.optionsPanel.createNode(this.methodsNode, "Classes", new RemovalClassesPanel());
        this.optionsPanel.createNode(this.methodsNode, "Method Calls", new RemovalEditorPanel());
        DefaultMutableTreeNode v19 = this.optionsPanel.createNode(v16, "Control Flow", v3);
        this.optionsPanel.createNode(v19, "Include", v4);
        this.optionsPanel.createNode(v19, "Exclude", v5);
        DefaultMutableTreeNode v20 = this.optionsPanel.createNode(v16, "Renaming", new ProjectOptionsPanel());
        this.optionsPanel.createNode(v20, "Exclude", new RenamingRuleEditor());
        this.optionsPanel.createNode(v20, "Map Files", new MapFileSettingsPanel());
        DefaultMutableTreeNode v21 = this.optionsPanel.createNode(v16, "String Encryption", v6);
        this.optionsPanel.createNode(v21, "Include", v7);
        this.optionsPanel.createNode(v21, "Exclude", v8);
        this.optionsPanel.createNode(v21, "Custom", v9);
        DefaultMutableTreeNode v22 = this.optionsPanel.createNode(v16, "Make Synthetic", new ProjectHelpContentView());
        this.optionsPanel.createNode(v22, "Exclude", new SyntheticExclusionPanel());
        DefaultMutableTreeNode v23 = this.optionsPanel.createNode(v16, "Optimization", new HelpSettingsView());
        this.optionsPanel.createNode(v23, "Include", new OptimizationRulePanel());
        this.optionsPanel.createNode(v23, "Exclude", new OptimizationPanel());
        this.optionsPanel.createNode(v16, "PreMark", new ProjectSettingsPanel());
        this.populateTreeNode(v16, v10, v11, v12, v13, v14, v15);
        DefaultMutableTreeNode v24 = this.optionsPanel.createNode(v16, "Output", new OutputOptionsPanel());
        this.optionsPanel.createNode(v24, "APK", new ApkOutputOptionsView());
        this.optionsPanel.createNode(v24, "Reports", new ReportsSettingsView());
        this.optionsPanel.createNode(v24, "Preverification", new PreverificationPanel());
        this.optionsPanel.createNode(v24, "Signing", new SigningSettingsView());
        this.classesNode = this.optionsPanel.createNode(v16, "Results", this.classTreePanel);
        DefaultMutableTreeNode v25 = this.optionsPanel.getOptionsRootNode();
        DefaultMutableTreeNode v26 = this.optionsPanel.createNode(v25, "Inputs", new InputFileListView());
        this.optionsPanel.createNode(v25, "Global Exclude", v2);
        this.optionsPanel.createNode(v25, "Properties", v1);
        DefaultMutableTreeNode v27 = this.optionsPanel.createNode(v25, "Control Flow", v3);
        this.projectNode = v26;
        this.optionsPanel.createNode(v27, "Include", v4);
        this.optionsPanel.createNode(v27, "Exclude", v5);
        DefaultMutableTreeNode v28 = this.optionsPanel.createNode(v25, "String Encryption", v6);
        this.optionsPanel.createNode(v28, "Include", v7);
        this.optionsPanel.createNode(v28, "Exclude", v8);
        this.optionsPanel.createNode(v28, "Custom", v9);
        DefaultMutableTreeNode v29 = this.optionsPanel.createNode(v25, "Resource Encryption", new ResourceEncryptionOption());
        DefaultMutableTreeNode v30 = this.optionsPanel.createNode(v29, "Asset", new AssetEncryptionOption());
        this.optionsPanel.createNode(v30, "Include", new AssetEncryptionIncludeSetting());
        this.optionsPanel.createNode(v30, "Exclude", new AssetEncryptionExcludeSetting());
        DefaultMutableTreeNode v31 = this.optionsPanel.createNode(v29, "Raw", new RawResourceEncryptionOption());
        this.optionsPanel.createNode(v31, "Include", new RawResourceEncryptionIncludeSetting());
        this.optionsPanel.createNode(v31, "Exclude", new RawResourceEncryptionExcludeSetting());
        this.populateTreeNode(v25, v10, v11, v12, v13, v14, v15);
        this.optionsPanel.expandNode(this.rootNode);
    }

    private final void populateTreeNode(DefaultMutableTreeNode param1, DebugChecksMenu param2, EmulatorChecksPanel param3, HookChecksPanel param4, RootChecksPanel param5, ShelfLifePanel param6, TamperCheckPanel param7) {
        DefaultMutableTreeNode v8 = this.optionsPanel.createNode(param1, "Checks", new InjectionHelpView());
        this.optionsPanel.createNode(v8, "Debug", param2);
        this.optionsPanel.createNode(v8, "Emulator", param3);
        this.optionsPanel.createNode(v8, "Hook", param4);
        this.optionsPanel.createNode(v8, "Root", param5);
        this.optionsPanel.createNode(v8, "Shelf Life", param6);
        this.optionsPanel.createNode(v8, "Tamper", param7);
    }

    private final void checkLicenseExpiry() {
        if (this.isLicenseExpired()) {
            try {
                System.setOut(this.stdout);
                System.setErr(this.stderr);
                this.setVisible(false);
                this.dispose();
            }
            finally {
                this.showAboutDialog();
                System.exit(0);
            }
        }
    }

    public void showErrorDialog(Throwable param1) {
        if (param1 != null && UserPreferences.isPrintStackTraces()) {
            param1.printStackTrace();
        }
    }

    private static JMenu createMenuBar(JMenuBar param0, String param1) {
        JMenu v2 = new JMenu();
        v2.setName(param1);
        param0.add(v2);
        return v2;
    }

    public static JMenu addSubMenuTo(JMenu param0, String param1) {
        JMenu v2 = new JMenu();
        v2.setName(param1);
        param0.add(v2);
        return v2;
    }

    public static JMenuItem addMenuItemTo(JMenu param0, String param1, MenuAction param2) {
        JMenuItem v3 = new JMenuItem(param2);
        v3.setName(param1);
        param0.add(v3);
        return v3;
    }

    private final void browseDocumentation() {
        boolean v1 = PlatformUtils.getInstance().isMacOs() && Desktop.isDesktopSupported();
        JMenuBar v2 = new JMenuBar();
        this.setJMenuBar(v2);
        JMenu v3 = MainWindow.createMenuBar(v2, "File");
        JMenu v4 = MainWindow.addSubMenuTo(v3, "NewProject");
        MainWindow.addMenuItemTo(v4, "NewStandard", this.NEW_PROJECT_ACTION);
        MainWindow.addMenuItemTo(v4, "NewAndroid", this.OPEN_PROJECT_ACTION);
        MainWindow.addMenuItemTo(v3, "Wizard", this.SAVE_PROJECT_ACTION);
        v3.addSeparator();
        MainWindow.addMenuItemTo(v3, "Open", this.SAVE_PROJECT_AS_ACTION);
        this.recentMenu = MainWindow.addSubMenuTo(v3, "MRU");
        v3.addSeparator();
        MainWindow.addMenuItemTo(v3, "Save", this.REOPEN_RECENT_ACTION);
        MainWindow.addMenuItemTo(v3, "SaveAs", this.BUILD_ACTION);
        v3.addSeparator();
        MainWindow.addMenuItemTo(v3, "DownloadSamples", this.REBUILD_ACTION);
        if (v1) {
            MacApplicationAdapter.initialize();
            MacApplicationAdapter.setAboutHandler(new Runnable(){

                public void run() {
                    MainWindow.this.checkLicenseExpiry();
                }
            });
        } else {
            v3.addSeparator();
            MainWindow.addMenuItemTo(v3, "Exit", this.EXIT_ACTION);
        }
        JMenu v5 = MainWindow.createMenuBar(v2, "Project");
        this.MENU_ACTIONS.add(MainWindow.addMenuItemTo(v5, "Build", this.CLEAN_ACTION));
        this.MENU_ACTIONS.add(MainWindow.addMenuItemTo(v5, "Cancel", this.OPTIONS_ACTION));
        this.exitMenuItem = MainWindow.addMenuItemTo(v5, "Refresh", this.CANCEL_BUILD_ACTION);
        v5.addSeparator();
        MainWindow.addMenuItemTo(v5, "ViewProject", this.ABOUT_ACTION);
        this.MENU_ACTIONS.add(MainWindow.addMenuItemTo(v5, "ViewReport", this.HELP_ACTION));
        this.MENU_ACTIONS.add(MainWindow.addMenuItemTo(v5, "ViewMap", this.LICENSE_ACTION));
        JMenu v6 = MainWindow.createMenuBar(v2, "Window");
        this.MENU_ACTIONS.add(MainWindow.addMenuItemTo(v6, "Decode", this.CHECK_UPDATES_ACTION));
        MainWindow.addMenuItemTo(v6, "GenToken", this.MESSAGES_ACTION);
        if (v1) {
            MacApplicationAdapter.setQuitHandler(new Runnable(){

                public void run() {
                    MainWindow.this.showRegistrationDialog();
                }
            });
        } else {
            v6.addSeparator();
            MainWindow.addMenuItemTo(v6, "Prefs", this.PROTECTION_SETTINGS_ACTION);
        }
        JMenu v7 = MainWindow.createMenuBar(v2, "Help");
        JMenuItem v8 = new JMenuItem(new HelpAction());
        v8.setName("Help");
        v8.setAccelerator(LookAndFeelHelper.getAcceleratorKeyStroke());
        v7.add(v8);
        v7.addSeparator();
        MainWindow.addMenuItemTo(v7, "Feedback", this.SUPPORT_JARS_ACTION);
        MainWindow.addMenuItemTo(v7, "UpdateCheck", this.PYTHON_SETTINGS_ACTION);
        MainWindow.addMenuItemTo(v7, "Reset License", this.TRANSLATOR_ACTION);
        if (v1) {
            MacApplicationAdapter.setPreferencesHandler(new Runnable(){

                public void run() {
                    MainWindow.this.configureToolTips();
                }
            });
        } else {
            v7.addSeparator();
            MainWindow.addMenuItemTo(v7, "About", this.JAVA_SETTINGS_ACTION);
        }
        ResourceBundleHelper.localizeComponent("Menu", v2);
    }

    private final void showRegistrationDialog() {
        new PreferencesDialog(this, this.productInfo.isEvaluationLicense()).setVisible(true);
        this.showHelp();
        this.optionsPanel.refresh();
    }

    private final void configureToolTips() {
        int v1 = ToolTipManager.sharedInstance().getInitialDelay();
        new AboutDialog(this, this.productInfo, License.getInstance()).setVisible(true);
        ToolTipManager.sharedInstance().setInitialDelay(v1);
    }

    private static boolean isBuildThread(Thread param0) {
        return param0 != null && param0.isAlive();
    }

    public void addProjectListener(ProjectListener param1) {
        if (param1 != null && !this.RECENT_PROJECTS.contains(param1)) {
            this.RECENT_PROJECTS.add(param1);
        }
    }

    private final void runOnEventThread(Runnable param1) {
        if (SwingUtilities.isEventDispatchThread()) {
            param1.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(param1);
            }
            catch (InterruptedException | InvocationTargetException v2) {
                this.showErrorDialog(v2);
            }
        }
    }

    private final void fireProjectChanged() {
        // NOTE(deobf): listeners only care about the project that is going away;
        // with no project open there is nothing to flush and every implementation
        // dereferences the argument.
        if (this.project == null) {
            return;
        }
        for (ProjectListener v2 : this.RECENT_PROJECTS) {
            v2.projectClosed(this.project);
        }
    }

    private final void notifyOutput() {
        this.fireProjectEvent(new LibraryScanner(this.LOG, null, null), null);
        this.classTreePanel.clearTree();
    }

    private final void fireProjectEvent(LibraryScanner param1, PathMapConfig param2) {
        for (ProjectListener v4 : this.RECENT_PROJECTS) {
            if (v4 instanceof UiEventCallback) {
                ((UiEventCallback)((Object)v4)).setModel(param1);
                continue;
            }
            if (v4 instanceof NameResolvingAdapter) {
                ((NameResolvingAdapter)v4).projectChanged(param1);
                continue;
            }
            if (!(v4 instanceof AbstractEditorAction)) continue;
            ((AbstractEditorAction)v4).setModel(param2);
        }
    }

    public static File getProjectFile() {
        return lastProjectFile;
    }

    public static void setProjectFile(File param0) {
        lastProjectFile = param0;
    }

    private final void appendMessage(Messages param1) {
        TaskProgressReporter.reportError(param1);
        if (this.project.isInjection()) {
            this.warnPreemptiveAnalyticsRemoved();
            this.updateBusyState(true, false);
        }
        this.resetOutputArea();
    }

    private final void resetOutputArea() {
        SwingUtilities.invokeLater(new Runnable(){

            public void run() {
                if (MainWindow.this.outputArea.hasDescription()) {
                    MainWindow.this.outputArea.clearOutput();
                }
            }
        });
    }

    private final boolean hasOutput() {
        if (!this.project.isUseJDKHome()) {
            return true;
        }
        String v1 = null;
        String v2 = null;
        try {
            v2 = this.project.getSpringBootVersion();
        }
        catch (PropertyException v3) {
            this.showErrorDialog(v3);
            v1 = "Incorrect definition: " + v3.getMessage();
        }
        if (v2 != null && !JdkHomeLayout.isJdkHome(v2)) {
            v1 = "You must enter a valid value for JDK Home.";
        }
        if (v1 != null) {
            JOptionPane.showMessageDialog(this, v1, "JDK Home Error", 0);
            this.optionsPanel.expandNode(this.fieldsNode);
            this.inputSupportPanel.moveUp();
            return false;
        }
        return true;
    }

    private final void warnPreemptiveAnalyticsRemoved() {
        JOptionPane.showMessageDialog(this, "<html>PreEmptive Analytics is no longer supported.  <br/><br/>One or more PreEmptive Analytics features were found in your configuration and removed.</html>", "PreEmptive Analytics Removed", 2);
    }

    private final void createFileManager() {
        if (this.projectFileManager == null) {
            if (this.project.isMode()) {
                this.projectFileManager = new FileScopeTask(this.project, this.LOG);
            }
        } else {
            this.projectFileManager.execute(this.project);
        }
    }

    private final void createWindowState() {
        if (this.windowState == null) {
            this.windowState = new FileSelector(this.project.getProjectDirectory());
        } else {
            this.windowState.setFile(this.project.getProjectDirectory());
        }
        if (this.menuActionInvoker == null) {
            this.menuActionInvoker = new MenuActionInvoker(this);
        }
        this.menuActionInvoker.run();
    }

    private final void setProject(Project param1) {
        if (LibraryDetector.isAndroidProject(param1) && JOptionPane.showConfirmDialog(this, "This configuration uses the legacy Android integration.\nDo you want to migrate it to use the new DashO Gradle Plugin for Android?", "Migrate to the new DashO Plugin for Android", 0, 3, null) == 0) {
            this.showWizard("Migration Wizard", new SupportJarWizardFactory(){

                @Override
                public SupportJarWizard createWizard(UserMessageListener param1, ProductInfo param2) {
                    return new GradleConfigMigrator(param1, param2);
                }
            }, new DgpMigrationPage(param1.getProjectDirectory()), new MigrationSummaryPage());
        }
    }

    public void showWizard(String param1, SupportJarWizardFactory param2, WizardPage ... param3) {
        if (this.isFeatureEnabled("The wizard cannot be run without a valid license.")) {
            return;
        }
        final Wizard v4 = WizardPage.createWizard((String)param1, (WizardPage[])param3, (WizardPage.WizardResultProducer)param2.createWizard(this.projectListenerAdapter, this.productInfo));
        SwingUtilities.invokeLater(new Runnable(){

            public void run() {
                MainWindow.this.performMenuAction();
                MainWindow.this.showSupportJarWizard(NewProjectWizardController.createSupportJarWizard(v4), false);
            }
        });
    }

    private final boolean isFeatureEnabled(String param1) {
        if (this.isLicensed()) {
            return false;
        }
        JOptionPane.showMessageDialog(this, param1, "License Issue", 0);
        return true;
    }

    private final boolean isLicensed() {
        // OpenDashO: the window is always considered licensed, so every action stays enabled.
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final boolean showEditDialog(LicenseManager param1, String param2, boolean param3) {
        Window v4 = param3 ? new WizardFrame(this.productInfo, param1, param2) : new WizardDialog(this, this.productInfo, param1, param2);
        v4.addWindowListener(new WindowAdapter(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void windowClosed(WindowEvent param1) {
                String v2 = "MuTeX";
                synchronized ("MuTeX") {
                    "MuTeX".notifyAll();
                    return;
                }
            }
        });
        v4.getClass();
        EventDispatchRunnable.runOnEventDispatchThread(((WizardPanel)((Object)v4))::activate);
        String v5 = "MuTeX";
        synchronized ("MuTeX") {
            try {
                "MuTeX".wait();
            }
            catch (InterruptedException interruptedException) {}
            return ((WizardPanel)((Object)v4)).isComplete();
        }
    }

    public LogPrintStream getLogStream() {
        return this.LOG;
    }

    public static /* synthetic */ void access$addSubMenu(MainWindow param0) {
        param0.updateTitle();
    }

    public static /* synthetic */ MenuAction createMenuAction(MainWindow param0) {
        return param0.EXIT_ACTION;
    }

    public static /* synthetic */ void access$resetOutput(MainWindow param0) {
        param0.initComponents();
    }

    public static /* synthetic */ void access$beginOperation(MainWindow param0) {
        param0.browseDocumentation();
    }

    public static /* synthetic */ void updateStatus(MainWindow param0) {
        param0.rebuildClassTree();
    }

    public static /* synthetic */ void access$showError(MainWindow param0) {
        param0.rebuildRecentMenu();
    }

    public static /* synthetic */ void access$clearMessage(MainWindow param0) {
        param0.updateOptionsPanel();
    }

    public static /* synthetic */ CommandLineArguments access$getArguments() {
        return arguments;
    }

    public static /* synthetic */ boolean access$isFeatureEnabled(MainWindow param0, String param1) {
        return param0.isFeatureEnabled(param1);
    }

    public static /* synthetic */ void access$setProjectFile(MainWindow param0, File param1) {
        param0.loadProjectFromFile(param1);
    }

    public static /* synthetic */ void access$writeOutputFile(MainWindow param0, File param1) {
        param0.addSubMenu(param1);
    }

    public static /* synthetic */ void access$setOutputFile(MainWindow param0, File param1) {
        param0.showStatusError(param1);
    }

    public static /* synthetic */ boolean access$confirmDiscardChanges(MainWindow param0, boolean param1) {
        param0.initialized = param1;
        return param1;
    }

    public static /* synthetic */ Icons access$getIcons(MainWindow param0) {
        return param0.icons;
    }

    public static /* synthetic */ PathMapCache.PathMapEntrySet access$getBuildRunner(MainWindow param0) {
        return param0.buildRunner;
    }

    public static /* synthetic */ void access$showAboutDialog(MainWindow param0) {
        param0.createFileManager();
    }

    public static /* synthetic */ DescriptionTableModel access$getDescriptionTableModel(MainWindow param0) {
        return param0.descriptionTableModel;
    }

    public static /* synthetic */ void access$fireProjectEvent(MainWindow param0, LibraryScanner param1, PathMapConfig param2) {
        param0.fireProjectEvent(param1, param2);
    }

    public static /* synthetic */ ProjectClassCollector access$getAppState(MainWindow param0) {
        return param0.appState;
    }

    public static /* synthetic */ FileSelector access$getWindowState(MainWindow param0) {
        return param0.windowState;
    }

    public static /* synthetic */ boolean access$hasOutput(MainWindow param0) {
        return param0.building;
    }

    static {
        lastProjectFile = new File(System.getProperty("user.dir"));
    }

    private abstract class MenuAction
    extends AbstractAction
    implements Runnable {
        private ActionEvent event;
        private final boolean editing;

        public MenuAction() {
            this(false);
        }

        public MenuAction(boolean param2) {
            this.editing = param2;
        }

        @Override
        public final void actionPerformed(ActionEvent param1) {
            this.event = param1;
            SwingUtilities.invokeLater(this);
        }

        public final void run() {
            try {
                MainWindow.this.setCursor(Cursor.getPredefinedCursor(3));
                this.actionPerformed2(this.event);
                return;
            }
            finally {
                MainWindow.this.setCursor(Cursor.getDefaultCursor());
                this.event = null;
            }
        }

        @Override
        public boolean isEnabled() {
            return super.isEnabled() && (this.editing || MainWindow.this.isLicensed() && !MainWindow.this.isMinimumSizeSet());
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && (this.editing || MainWindow.this.isLicensed()) && !MainWindow.this.isMinimumSizeSet());
        }

        public abstract void actionPerformed2(ActionEvent var1);
    }

    public static /* synthetic */ void access$updateModifiedTitle(MainWindow param0) {
        param0.updateModifiedTitle();
    }

    public static /* synthetic */ boolean access$showEditDialog(MainWindow param0, LicenseManager param1, String param2, boolean param3) {
        return param0.showEditDialog(param1, param2, param3);
    }

    public static /* synthetic */ CurrentDateProvider getConfiguration(MainWindow param0) {
        return param0.configuration;
    }

    public static /* synthetic */ void setBuildProgress(MainWindow param0, ProjectPlatform param1) {
        param0.addProgressListener(param1);
    }

    public static /* synthetic */ boolean saveProjectToPath(MainWindow param0, File param1) {
        return param0.showInfoMessage(param1);
    }

    public static /* synthetic */ void showMessages(MainWindow param0, Messages param1) {
        param0.appendMessage(param1);
    }

    public static /* synthetic */ void loadProjectFromPath(MainWindow param0, File param1, boolean param2) {
        param0.loadProject(param1, param2);
    }

    public static OutputArea access$getOutputArea(MainWindow inst) {
        return inst.outputArea;
    }

    public static Project access$getProject(MainWindow inst) {
        return inst.project;
    }

    public static ProductInfo access$getProductInfo(MainWindow inst) {
        return inst.productInfo;
    }

    public static ClassTreePanel access$getClassTreePanel(MainWindow inst) {
        return inst.classTreePanel;
    }

    public static DefaultMutableTreeNode access$getRootNode(MainWindow inst) {
        return inst.classesNode;
    }

    public static OptionsPanel access$getOptionsPanel(MainWindow inst) {
        return inst.optionsPanel;
    }
    public static /* synthetic */ void access$runOnEventThread(MainWindow inst, Runnable param1) {
        inst.runOnEventThread(param1);
    }
}
