package com.preemptive.dasho;

import com.preemptive.dasho.ApplicationScopeListener;
import com.preemptive.dasho.ArchiveEntryType;
import com.preemptive.dasho.CompositeIcon;
import com.preemptive.dasho.IconLoader;
import com.preemptive.dasho.InsetIcon;
import com.preemptive.dasho.ListenerRegistry;
import com.preemptive.dasho.SwingSupport;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

public class Icons
implements ApplicationScopeListener,
Runnable {
    private final JButton button;
    private final Icon defaultIcon;
    private final Icon defaultRolloverIcon;
    private final Icon busyIcon;
    private final Icon busyRolloverIcon;
    private volatile boolean busy = false;

    public Icons(JButton param1) {
        this.button = param1;
        this.defaultIcon = param1.getIcon();
        this.defaultRolloverIcon = param1.getRolloverIcon();
        ImageIcon v2 = IconLoader.loadIcon("reload_triggered.png");
        this.busyIcon = new InsetIcon((Icon)v2, 2);
        this.busyRolloverIcon = new CompositeIcon(v2);
        ListenerRegistry.register(this, ArchiveEntryType.YAML);
    }

    public void resetIcons() {
        this.button.setIcon(this.defaultIcon);
        this.button.setRolloverIcon(this.defaultRolloverIcon);
        this.busy = false;
    }

    public boolean isBusy() {
        return this.busy;
    }

    @Override
    public void scopeChanged(ArchiveEntryType param1) {
        if (this.busy || param1 != ArchiveEntryType.YAML) {
            return;
        }
        new Thread(this).start();
        this.busy = true;
    }

    @Override
   public void run() {
      SwingUtilities.invokeLater(new Runnable() {
         @Override
         public void run() {
            Icons.this.button.setIcon(Icons.this.busyIcon);
            Icons.this.button.setRolloverIcon(Icons.this.busyRolloverIcon);
         }
      });

      try {
         for (int v1 = 0; this.busy && v1 < 3; v1++) {
            SwingUtilities.invokeLater(new Runnable() {
               @Override
               public void run() {
                  Icons.this.button.getModel().setRollover(true);
               }
            });
            Thread.sleep(250L);
            SwingUtilities.invokeLater(new Runnable() {
               @Override
               public void run() {
                  Icons.this.button.getModel().setRollover(false);
               }
            });
            Thread.sleep(250L);
         }
      } catch (InterruptedException var5) {
      } finally {
         SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
               if (Icons.this.button.isShowing()) {
                  Icons.this.button.getModel().setRollover(SwingSupport.isMouseOver(Icons.this.button));
               } else {
                  Icons.this.button.getModel().setRollover(false);
               }
            }
         });
      }
   }
}

