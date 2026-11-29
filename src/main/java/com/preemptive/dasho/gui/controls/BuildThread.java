package com.preemptive.dasho.gui.controls;
import com.preemptive.dasho.app.analytics.ExceptionReporter;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.gui.panels.MainWindow;
import com.preemptive.dasho.project.model.ProjectConfig;


import java.awt.Frame;
import java.util.Set;

public class BuildThread extends Thread {
    private final MainWindow this$0;
   public boolean running;
   public Set<ClassInfo> listeners;

   public BuildThread(MainWindow param1) {
      this.this$0 = param1;
      this.setPriority(6);
      this.setName("DashO.BuildThread@" + this.hashCode());
   }

   public void run() {
      boolean v1 = false;
      if (!this.running) {
         try {
            TaskProgressReporter.reset();
            MainWindow.access$getProject(this.this$0).setAbsolutePathForDefault2();
            this.listeners = MainWindow.access$getAppState(this.this$0).collectClasses(new ProjectConfig(MainWindow.access$getProject(this.this$0)));
            TaskProgressReporter.finishObfuscation();
         } catch (ThreadDeath var3) {
            throw var3;
         } catch (Exception var4) {
            v1 = true;
            this.this$0.LOG.printException(var4);
            this.this$0.LOG.flush();
            this.listeners = null;
            MainWindow.access$getAppState(this.this$0).clearCache();
            TaskProgressReporter.cancel();
         } catch (Throwable var5) {
            v1 = true;
            this.this$0.LOG.printThrowable(var5);
            this.this$0.LOG.flush();
            this.listeners = null;
            MainWindow.access$getAppState(this.this$0).clearCache();
            TaskProgressReporter.cancel();
            ExceptionReporter.report(var5, 2, Frame.getFrames()[0]);
         }
      }

      if (!this.running && !v1) {
         this.this$0.LOG.println();
         this.this$0.LOG.println("Finished Building");
         this.this$0.LOG.println();
      }

      MainWindow.access$getProject(this.this$0).setAbsolutePath();
   }
}
