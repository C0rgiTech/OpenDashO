package com.preemptive.dasho.gui.controls;

import javax.swing.SwingUtilities;

public class EventDispatchRunnable {
    public static void runOnEventDispatchThread(Runnable param0) {
        block4: {
            block3: {
                if (param0 == null) break block3;
                if (!SwingUtilities.isEventDispatchThread()) break block4;
                param0.run();
            }
            return;
        }
        SwingUtilities.invokeLater(param0);
    }
}
