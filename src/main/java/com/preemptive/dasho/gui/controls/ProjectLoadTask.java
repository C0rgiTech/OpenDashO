package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.app.ApplicationLauncher;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.UserPreferences;
import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.app.licensing.License;
import com.preemptive.dasho.gui.panels.MainWindow;
import com.preemptive.dasho.project.rules.ProjectPlatform;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.support.validation.LegacyFeatureChecker;


import java.io.File;
import java.security.cert.Certificate;
import java.util.Arrays;
import javax.swing.AbstractAction;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class ProjectLoadTask implements Runnable {
    private final MainWindow this$0;
   private boolean cancelled;
   private String message;

   public ProjectLoadTask(MainWindow param1, boolean param2, String param3) {
      this.this$0 = param1;
      this.cancelled = param2;
      this.message = param3;
   }

   public void run() {
      var v1 = Thread.currentThread();
      v1.setPriority(6);
      v1.setName("DashO.initialShow@" + this.hashCode());
      if (!this.cancelled) {
         this.cancelled = MainWindow.access$showEditDialog(
            this.this$0,
            ApplicationLauncher.createChecker(MainWindow.access$getProductInfo(this.this$0), null, MainWindow.getConfiguration(this.this$0)),
            this.message,
            true
         );
         this.message = null;
         if (this.cancelled) {
            MainWindow.access$addSubMenu(this.this$0);
         } else {
            ((AbstractAction)MainWindow.createMenuAction(this.this$0)).actionPerformed(null);
         }
      }

      if (this.message != null) {
         var v2 = License.getInstance();
         if (v2 == null) {
            v2 = new License();
            if (PlatformUtils.getInstance().getLibraryName("DASHO_LICENSE") != null) {
               v2.setModified();
            }

            License.setInstance(v2);
         }

         v2.markInvalid(this.message);
      }

      try {
         SwingUtilities.invokeLater(
            new Runnable() {
               public void run() {
                  MainWindow.access$resetOutput(ProjectLoadTask.this.this$0);
                  MainWindow.access$beginOperation(ProjectLoadTask.this.this$0);
                  MainWindow.updateStatus(ProjectLoadTask.this.this$0);
                  MainWindow.access$showError(ProjectLoadTask.this.this$0);
                  MainWindow.access$updateModifiedTitle(ProjectLoadTask.this.this$0);
                  MainWindow.access$clearMessage(ProjectLoadTask.this.this$0);

                  label35: {
                     try {
                        Certificate[] v2;
                        int v4 = (v2 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                        byte[] v1 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                           .getBytes("ISO8859-1");
                        int v3 = 0;

                        while (true) {
                           if (v3 >= v4) {
                              break label35;
                           }

                           if (Arrays.equals(v2[v3].getEncoded(), v1)) {
                              break;
                           }

                           v3++;
                        }
                     } catch (Exception var5) {
                        break label35;
                     }

                     this.run(false);
                     return;
                  }

                  this.run(false);
               }

               public void run(boolean param1) {
                  ProjectLoadTask.this.this$0.setMinimumSize(param1 ? ProjectLoadTask.this.this$0.getSize() : null);
                  ProjectLoadTask.this.this$0.handleWindowClosing();
                  MainWindow.access$updateModifiedTitle(ProjectLoadTask.this.this$0);
                  this.toString();
                  if (param1) {
                     AnalyticsEventSender.disable();
                  }
               }
            }
         );
      } catch (RuntimeException var3) {
         throw var3;
      } catch (Exception var4) {
         throw new RuntimeException(var4);
      }

      SwingUtilities.invokeLater(
         new Runnable() {
            public void done(boolean param1) {
               ProjectLoadTask.this.this$0.setMinimumSize(param1 ? ProjectLoadTask.this.this$0.getSize() : null);
               ProjectLoadTask.this.this$0.handleWindowClosing();
               MainWindow.access$updateModifiedTitle(ProjectLoadTask.this.this$0);
               this.hashCode();
               if (param1) {
                  AnalyticsEventSender.disable();
               }
            }

            public void run() {
               ProjectLoadTask.this.this$0.pack();
               ProjectLoadTask.this.this$0.setLocationRelativeTo(null);
               ProjectLoadTask.this.this$0.setVisible(true);
               System.setOut(ProjectLoadTask.this.this$0.LOG);
               System.setErr(ProjectLoadTask.this.this$0.LOG);
               JavaCompatibilityChecker.checkVersion(ProjectLoadTask.this.this$0.LOG);
               LegacyFeatureChecker.reportLicenseState(ProjectLoadTask.this.this$0.LOG);
               var v1 = MainWindow.access$getArguments().getOutputFile();
               if (v1 == null) {
                  var v2 = License.getInstance();
                  if (UserPreferences.getStartupMode().equals(UserPreferences.StartupMode.WIZARD) && !v2.hasExpiration() && v2.isExpired()) {
                     SwingUtilities.invokeLater(() -> MainWindow.loadProjectFromPath(ProjectLoadTask.this.this$0, null, true));
                  } else if (UserPreferences.getStartupMode().equals(UserPreferences.StartupMode.NEW_STANDARD_PROJECT)) {
                     MainWindow.setBuildProgress(ProjectLoadTask.this.this$0, ProjectPlatform.STANDARD);
                  } else if (UserPreferences.getStartupMode().equals(UserPreferences.StartupMode.LAST_PROJECT)) {
                     var v3 = UserPreferences.getStartupSummary();
                     if (v3 != null) {
                        var v4 = new File(v3);
                        if (v4.exists()) {
                           if (MainWindow.saveProjectToPath(ProjectLoadTask.this.this$0, v4)) {
                              MainWindow.showMessages(ProjectLoadTask.this.this$0, Messages.COMMAND_LINE_LOAD_PROJECT_ADVANCED);
                           } else {
                              MainWindow.setBuildProgress(ProjectLoadTask.this.this$0, ProjectPlatform.STANDARD);
                           }
                        } else {
                           JOptionPane.showMessageDialog(
                              ProjectLoadTask.this.this$0, "The last opened project no longer exists " + v3 + ".", "Reopening Recent Project", 2
                           );
                           MainWindow.setBuildProgress(ProjectLoadTask.this.this$0, ProjectPlatform.STANDARD);
                        }
                     } else if (UserPreferences.getStartupMode().equals(UserPreferences.StartupMode.WIZARD) && !v2.hasExpiration() && v2.isExpired()) {
                        SwingUtilities.invokeLater(() -> MainWindow.loadProjectFromPath(ProjectLoadTask.this.this$0, null, true));
                     }
                  }

                  label261: {
                     try {
                        Certificate[] var37;
                        var var39 = (var37 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                        byte[] var36 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                           .getBytes("ISO8859-1");
                        var var38 = 0;

                        while (true) {
                           if (var38 >= var39) {
                              break label261;
                           }

                           if (Arrays.equals(var37[var38].getEncoded(), var36)) {
                              break;
                           }

                           var38++;
                        }
                     } catch (Exception var29) {
                        break label261;
                     }

                     this.done(false);
                     return;
                  }

                  this.done(true);
               } else if (MainWindow.access$getArguments().help) {
                  if (MainWindow.access$isFeatureEnabled(ProjectLoadTask.this.this$0, "A new project cannot be created without a valid license.")) {
                     label263: {
                        try {
                           Certificate[] v6;
                           int v8 = (v6 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                           byte[] v5 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                              .getBytes("ISO8859-1");
                           int v7 = 0;

                           while (true) {
                              if (v7 >= v8) {
                                 break label263;
                              }

                              if (Arrays.equals(v6[v7].getEncoded(), v5)) {
                                 break;
                              }

                              v7++;
                           }
                        } catch (Exception var30) {
                           break label263;
                        }

                        this.done(false);
                        return;
                     }

                     this.done(true);
                  } else {
                     MainWindow.access$setProjectFile(ProjectLoadTask.this.this$0, v1);

                     label265: {
                        try {
                           Certificate[] v10;
                           int v12 = (v10 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                           byte[] v9 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                              .getBytes("ISO8859-1");
                           int v11 = 0;

                           while (true) {
                              if (v11 >= v12) {
                                 break label265;
                              }

                              if (Arrays.equals(v10[v11].getEncoded(), v9)) {
                                 break;
                              }

                              v11++;
                           }
                        } catch (Exception var31) {
                           break label265;
                        }

                        this.done(false);
                        return;
                     }

                     this.done(true);
                  }
               } else if (MainWindow.access$getArguments().version) {
                  if (MainWindow.access$isFeatureEnabled(ProjectLoadTask.this.this$0, "The wizard cannot be run without a valid license.")) {
                     label267: {
                        try {
                           Certificate[] v14;
                           int v16 = (v14 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                           byte[] v13 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                              .getBytes("ISO8859-1");
                           int v15 = 0;

                           while (true) {
                              if (v15 >= v16) {
                                 break label267;
                              }

                              if (Arrays.equals(v14[v15].getEncoded(), v13)) {
                                 break;
                              }

                              v15++;
                           }
                        } catch (Exception var32) {
                           break label267;
                        }

                        this.done(false);
                        return;
                     }

                     this.done(true);
                  } else {
                     MainWindow.access$writeOutputFile(ProjectLoadTask.this.this$0, v1);

                     label269: {
                        try {
                           Certificate[] v18;
                           int v20 = (v18 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                           byte[] v17 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                              .getBytes("ISO8859-1");
                           int v19 = 0;

                           while (true) {
                              if (v19 >= v20) {
                                 break label269;
                              }

                              if (Arrays.equals(v18[v19].getEncoded(), v17)) {
                                 break;
                              }

                              v19++;
                           }
                        } catch (Exception var33) {
                           break label269;
                        }

                        this.done(false);
                        return;
                     }

                     this.done(true);
                  }
               } else if (MainWindow.access$getArguments().hasOption()) {
                  MainWindow.access$setOutputFile(ProjectLoadTask.this.this$0, v1);

                  label271: {
                     try {
                        Certificate[] v22;
                        int v24 = (v22 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                        byte[] v21 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                           .getBytes("ISO8859-1");
                        int v23 = 0;

                        while (true) {
                           if (v23 >= v24) {
                              break label271;
                           }

                           if (Arrays.equals(v22[v23].getEncoded(), v21)) {
                              break;
                           }

                           v23++;
                        }
                     } catch (Exception var34) {
                        break label271;
                     }

                     this.done(false);
                     return;
                  }

                  this.done(true);
               } else {
                  if (MainWindow.saveProjectToPath(ProjectLoadTask.this.this$0, v1)) {
                     MainWindow.showMessages(ProjectLoadTask.this.this$0, Messages.COMMAND_LINE_LOAD_PROJECT_ADVANCED);
                  } else {
                     MainWindow.setBuildProgress(ProjectLoadTask.this.this$0, ProjectPlatform.STANDARD);
                  }

                  label273: {
                     try {
                        Certificate[] v26;
                        int v28 = (v26 = this.getClass().getProtectionDomain().getCodeSource().getCertificates()).length;
                        byte[] v25 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9"
                           .getBytes("ISO8859-1");
                        int v27 = 0;

                        while (true) {
                           if (v27 >= v28) {
                              break label273;
                           }

                           if (Arrays.equals(v26[v27].getEncoded(), v25)) {
                              break;
                           }

                           v27++;
                        }
                     } catch (Exception var35) {
                        break label273;
                     }

                     this.done(false);
                     return;
                  }

                  this.done(true);
               }
            }
         }
      );
   }
}
