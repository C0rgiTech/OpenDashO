package com.preemptive.dasho.project.rules;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.support.io.ClassFileSource2;
import com.preemptive.dasho.engine.ClassResolver;
import com.preemptive.dasho.gui.panels.MainWindow;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.io.ArchiveRepository;
import com.preemptive.dasho.support.io.PathMapCache;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;


import com.preemptive.exception.JsonParserException;
import java.io.File;
import java.util.Collection;

public class ProjectEventThread extends Thread {
    private final MainWindow this$0;
   public ProjectEventThread(MainWindow param1) {
      this.this$0 = param1;
      this.setPriority(6);
      this.setName("DashO.ClassListRefreshThread@" + this.hashCode());
   }

   public void run() {
      this.this$0.LOG.println("Refreshing class lists...");

      try {
         if (MainWindow.access$getIcons(this.this$0).isBusy()) {
            MainWindow.access$getBuildRunner(this.this$0).removeEntry(null);
         }

         PathMapConfig v1 = null;
         MainWindow.access$getIcons(this.this$0).resetIcons();
         MainWindow.access$showAboutDialog(this.this$0);
         if (MainWindow.access$getProject(this.this$0).isMode()) {
            v1 = this.getProjectEvent();
            if (v1 == null) {
               this.this$0.showError("Missing Inputs", "Please run the Gradle build that uses this project file so that the inputs can be loaded.");
               if (MainWindow.access$getIcons(this.this$0).isBusy()) {
                  v1 = this.getProjectEvent();
                  if (v1 != null) {
                     MainWindow.access$getIcons(this.this$0).resetIcons();
                  }
               }
            }
         }

         ProjectConfig v2 = new ProjectConfig(MainWindow.access$getProject(this.this$0), v1);
         ArchiveRepository v3 = new ArchiveRepository(this.this$0.LOG);

         for (File v5 : v2.getModifiedEntries()) {
            try {
               v3.openArchive(v5, v2);
            } catch (com.preemptive.exception.DashOException var10) {
               new UnsupportedFormatException("Could not resolve classes in \"" + v5.toString() + "\": " + var10.getMessage());
            }
         }

         final LibraryScanner var13 = new LibraryScanner(this.this$0.LOG, v2, new ClassResolver(new ClassFileSource2(v3)));
         final PathMapConfig var14 = v2.getPathMapConfig();

         for (FileLibraryEntry v7 : (Collection<FileLibraryEntry>)v2.getPathMapValues()) {
            boolean v8 = var13.scan(v7.getLibraryFile());
            if (!v8 && !v2.isMappingDisabled() && v7.matchesName("${gradleInput}")) {
               UnsupportedFormatException v9 = new UnsupportedFormatException(
                  "A path in ${gradleInput} does not appear to contain any classes. See the Troubleshooting page of the User Guide. (\""
                     + v7.getLibraryFile().getPath()
                     + "\")"
               );
               MainWindow.access$getDescriptionTableModel(this.this$0).addDescription(v9);
               this.this$0.LOG.printMessage(v9);
            }
         }

         MainWindow.access$runOnEventThread(this.this$0, new Runnable() {
            public void run() {
               MainWindow.access$fireProjectEvent(ProjectEventThread.this.this$0, var13, var14);
            }
         });
         this.this$0.LOG.println("Complete.");
      } catch (ThreadDeath var11) {
         throw var11;
      } catch (Throwable var12) {
         this.this$0.LOG.printThrowable(var12);
         this.this$0.LOG.println("Refresh failed");
      }
   }

   private final PathMapConfig getProjectEvent() {
      PathMapConfig v1 = null;
      new PathMapCache(MainWindow.access$getProject(this.this$0)).readCache(this.this$0.LOG, MainWindow.access$getBuildRunner(this.this$0));
      if (MainWindow.access$getBuildRunner(this.this$0) != null && MainWindow.access$getBuildRunner(this.this$0).getLatestEntry() != null) {
         try {
            v1 = new PathMapConfig(MainWindow.access$getBuildRunner(this.this$0).getLatestEntry().getFile(), true);
            v1.load();
         } catch (JsonParserException var4) {
            v1 = null;
            UnsupportedFormatException v3 = new UnsupportedFormatException("Error loading cached path map: " + var4.toString());
            this.this$0.LOG.printMessage(v3);
         }
      }

      return v1;
   }
}
