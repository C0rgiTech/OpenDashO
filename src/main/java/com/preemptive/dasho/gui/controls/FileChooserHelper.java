package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.android.AndroidSdkLocator;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.support.io.FileAccessFactory;
import com.preemptive.dasho.support.io.FilePathCompactor;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.app.JavaInstallationFactory;
import com.preemptive.dasho.support.io.JdkFileLocator;
import com.preemptive.dasho.support.io.JdkLocator;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.ProcessRunner;
import com.preemptive.dasho.engine.protection.ShelfLifeConstants;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.app.ToolType;
import java.awt.Component;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class FileChooserHelper {
    private static Map<ToolType, File> lastDirectory = new HashMap<ToolType, File>();
    private static Map<ToolType, File> chooser = new HashMap<ToolType, File>();
    private static final File project = new File(System.getProperty("java.home"));
    private static final File filter = AndroidSdkLocator.findSdkHome();
    private static final boolean extension = new File(ShelfLifeConstants.WORKING_DIR, "DashOPro.jar").exists();
    private static final JdkLocator description = new JdkLocator(PlatformUtils.getInstance(), new FileAccessFactory(), new JavaInstallationFactory(), project);
    private static final FilePathCompactor dialogTitle = new JdkFileLocator(new JavaInstallationFactory(), PlatformUtils.getInstance(), new FileAccessFactory());

    public static void showError(ToolType param0, String param1) {
        FileChooserHelper.showFileError(param0, new File(param1));
    }

    public static void showFileError(ToolType param0, File param1) {
        if (param1 == null) {
            chooser.remove((Object)param0);
        } else {
            if (!param1.isDirectory()) {
                param1 = param1.getParentFile();
            }
            chooser.put(param0, param1);
        }
        FileChooserHelper.warnNoSelection(param0);
    }

    public static void warnNoSelection(ToolType param0) {
        lastDirectory.remove((Object)param0);
        lastDirectory.keySet().removeAll(ToolType.getDescendants(param0));
    }

    public static File chooseFile(String param0, DocumentFileType param1, Component param2) {
        return FileChooserHelper.chooseSaveFile(param0, null, param1, null, param2);
    }

    public static File chooseSaveFile(String param0, String param1, DocumentFileType param2, File param3, Component param4) {
        return FileChooserHelper.showFileChooser(new JFileChooser(), param0, param3, param2, param1, false, param4, true, false);
    }

    public static File chooseSaveFileWithFilter(String param0, DocumentFileType param1, File param2, String param3, Component param4) {
        OverwriteConfirmFileChooser v5 = new OverwriteConfirmFileChooser(param3);
        return FileChooserHelper.showFileChooser(v5, param0, param2, param1, null, true, param4, true, false);
    }

    public static File chooseOpenFile(String param0, DocumentFileType param1, File param2, Component param3) {
        JFileChooser v4 = param1.isRequired() ? new JFileChooser() : new OverwriteConfirmFileChooser("dox");
        return FileChooserHelper.showFileChooser(v4, param0, param2, param1, null, true, param3, true, false);
    }

    public static File chooseOpenFileWithFilter(String param0, File param1, DocumentFileType param2, String param3, boolean param4, Component param5) {
        return FileChooserHelper.chooseFileWithOverwriteCheck(param0, param1, param2, param3, false, param4, param5);
    }

    public static File chooseFileWithOverwriteCheck(String param0, File param1, DocumentFileType param2, String param3, boolean param4, boolean param5, Component param6) {
        return FileChooserHelper.showFileChooser(new JFileChooser(), param0, param1, param2, param3, param5, param6, true, param4);
    }

    public static File chooseExistingFile(String param0, File param1, DocumentFileType param2, String param3, boolean param4, Component param5) {
        return FileChooserHelper.showFileChooser(new JFileChooser(), param0, param1, param2, param3, param4, param5, false, true);
    }

    public static File[] chooseMultipleFiles(String param0, File param1, DocumentFileType param2, String param3, boolean param4, Component param5) {
        JFileChooser v6 = new JFileChooser();
        FileChooserHelper.configureFileChooser(v6, param0, param1, param2, param3, true, param4);
        v6.setMultiSelectionEnabled(true);
        int v7 = v6.showOpenDialog(param5);
        return FileChooserHelper.openMultiDialog(v6, param2, v7 != 0);
    }

    private static File showFileChooser(JFileChooser param0, String param1, File param2, DocumentFileType param3, String param4, boolean param5, Component param6, boolean param7, boolean param8) {
        int v9;
        int n;
        FileChooserHelper.configureFileChooser(param0, param1, param2, param3, param4, param7, param8);
        if (param5) {
            n = param0.showSaveDialog(param6);
        }
        n = param0.showOpenDialog(param6);
        return FileChooserHelper.openDialog(param0, param3, (v9 = n) != 0);
    }

    private static void configureFileChooser(JFileChooser param0, String param1, File param2, DocumentFileType param3, String param4, boolean param5, boolean param6) {
        param0.setDialogTitle(param1);
        if (param4 != null) {
            param0.setApproveButtonText(param4);
        }
        if (param3.getFileFilter() != null) {
            param0.setFileFilter(param3.getFileFilter());
        }
        int v7 = param6 ? (param5 ? 2 : 1) : 0;
        param0.setFileSelectionMode(v7);
        if (param2 == null || param2.getName().isEmpty()) {
            param0.setCurrentDirectory(FileChooserHelper.getHomeDirectory(param3));
            return;
        }
        if (!param2.isDirectory()) {
            param0.setSelectedFile(FileChooserHelper.resolveProjectFile(param2, param3.getDocumentType()));
            return;
        }
        param0.setCurrentDirectory(param2);
    }

    public static File getHomeDirectory(DocumentFileType param0) {
        return FileChooserHelper.getLibraryDirectory(param0, param0.getDocumentType());
    }

    private static File getLibraryDirectory(DocumentFileType param0, ToolType param1) {
        File v2 = lastDirectory.get((Object)param1);
        if (v2 != null) {
            return v2;
        }
        if (param1.getParent() != null) {
            return FileChooserHelper.getLibraryDirectory(param0, param1.getParent());
        }
        return FileChooserHelper.getProjectDirectory(param0, param1);
    }

    private static File openDialog(JFileChooser param0, DocumentFileType param1, boolean param2) {
        if (param2) {
            FileChooserHelper.rememberDirectory(param1, param0);
            return null;
        }
        File v3 = param0.getSelectedFile();
        FileChooserHelper.setLastDirectory(param1, v3);
        if (param1.getDocumentType() == ToolType.JDK) {
            v3 = dialogTitle.getJavaExecutable(v3);
        }
        return v3;
    }

    private static File[] openMultiDialog(JFileChooser param0, DocumentFileType param1, boolean param2) {
        File[] v3 = param0.getSelectedFiles();
        if (!param2 && v3.length != 0 && v3[0] != null) {
            FileChooserHelper.setLastDirectory(param1, v3[0]);
            return v3;
        }
        FileChooserHelper.rememberDirectory(param1, param0);
        return null;
    }

    private static void setLastDirectory(DocumentFileType param0, File param1) {
        lastDirectory.put(param0.getDocumentType(), param1.getParentFile());
    }

    private static void rememberDirectory(DocumentFileType param0, JFileChooser param1) {
        lastDirectory.put(param0.getDocumentType(), param1.getCurrentDirectory());
    }

   private static File getProjectDirectory(DocumentFileType param0, ToolType param1) {
      var v2 = chooser.get(param1);
      if (v2 != null && v2.exists()) {
         v2 = resolveProjectFile(v2, param1);
         return param0 == DocumentFileType.JDK_CONFIG && v2.getParentFile() != null ? v2.getParentFile() : v2;
      } else {
         v2 = null;
         switch (param1) {
            case ANDROID:
            case SIGNING_ANDROID:
            case WIZARD_SYSTEM_ANDROID:
               v2 = filter;
               break;
            case EDITOR:
               v2 = ProcessRunner.getWorkingDirectory();
               break;
            case JDK:
               v2 = description.findJdkHome();
               break;
            case LUCIDATOR:
               v2 = !extension ? ShelfLifeConstants.WORKING_DIR : chooser.get(ToolType.LUCIDATOR);
               break;
            case SIGNING_JAVA:
               var v3 = chooser.get(ToolType.JDK);
               if (v3 != null && v3.exists()) {
                  v2 = new File(v3, "bin");
               } else {
                  v2 = new File(project, "bin");
               }
               break;
            case WIZARD_SYSTEM_JAVA:
               var v4 = chooser.get(ToolType.JDK);
               if (v4 != null && v4.exists()) {
                  v2 = new File(v4, "lib");
               } else {
                  v2 = new File(project, "lib");
               }
         }

         if (v2 == null) {
            v2 = extension ? ShelfLifeConstants.USER_HOME_DIR : ShelfLifeConstants.WORKING_DIR;
         }

         return v2;
      }
   }

    private static File resolveProjectFile(File param0, ToolType param1) {
        if (param1 == ToolType.JDK) {
            return dialogTitle.getJavacExecutable(param0);
        }
        return param0;
    }

    private static class OverwriteConfirmFileChooser
    extends JFileChooser {
        private static final Pattern selectedFile = Pattern.compile("\\.*");
        private final String directory;
        private String outer;

        private OverwriteConfirmFileChooser(String param1) {
            this.directory = StringUtils.reverse(param1);
        }

        @Override
        public void approveSelection() {
            File v1 = this.getSelectedFile();
            this.outer = v1.getName();
            if (selectedFile.matcher(this.outer).matches()) {
                JOptionPane.showMessageDialog(this, "Please select a file or type a name.", "Error", 0);
                return;
            }
            if (!this.getSelectedFile().exists() && !this.approveSelection(v1)) {
                super.approveSelection();
            } else if (JOptionPane.showConfirmDialog(this, String.format("Do you want to overwrite %s?", this.outer), "Overwrite File?", 0) == 0) {
                super.approveSelection();
            }
        }

        private final boolean approveSelection(File param1) {
            if (this.directory == null || !FileUtils.hasFileNameExtension(param1, null)) {
                return false;
            }
            this.outer = param1.getName() + "." + this.directory;
            File v2 = new File(param1.getParentFile(), this.outer);
            return v2.exists();
        }

    }
}
