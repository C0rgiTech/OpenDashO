package com.preemptive.dasho.gui.controls;
import com.preemptive.dasho.app.ApplicationScopeListener;
import com.preemptive.dasho.gui.panels.MainWindow;
import com.preemptive.dasho.support.collections.ListenerRegistry;
import com.preemptive.dasho.support.io.ArchiveEntryType;


import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MenuActionInvoker implements ApplicationScopeListener, Runnable {
    private final MainWindow this$0;
   private volatile boolean enabled;
   private volatile boolean dirty;

   public MenuActionInvoker(MainWindow param1) {
      this.this$0 = param1;
      this.enabled = false;
      this.dirty = false;
      ListenerRegistry.register(this, ArchiveEntryType.XML);
   }

   public void run() {
      this.enabled = false;
      this.dirty = false;
   }

   @Override
   public void scopeChanged(ArchiveEntryType param1) {
      if (!this.enabled && param1 == ArchiveEntryType.XML) {
         this.enabled = true;
         if (!this.dirty) {
            SwingUtilities.invokeLater(this);
         }

         MainWindow.access$getWindowState(this.this$0).stop();
      }
   }

   public void invokeMenuActions() {
      this.dirty = true;
   }

   public void updateState() {
      this.dirty = false;
      if (this.enabled) {
         SwingUtilities.invokeLater(this);
      }
   }

   public void promptReload() {
      var v1 = "The configuration file has changed on disk. Do you want to reload it?";
      if (MainWindow.access$hasOutput(this.this$0)) {
         v1 = "The configuration file has changed on disk. Do you want to reload it?" + "\n(You will lose any local changes.)";
      }

      var v2 = new Object[]{"Reload", "Cancel"};
      if (JOptionPane.showOptionDialog(this.this$0, v1, "File Changed", 0, 3, null, v2, "Reload") == 0) {
         MainWindow.saveProjectToPath(this.this$0, MainWindow.access$getProject(this.this$0).getProjectDirectory());
      } else {
         MainWindow.access$getWindowState(this.this$0).setFile(MainWindow.access$getProject(this.this$0).getProjectDirectory());
         this.enabled = false;
      }
   }
}
