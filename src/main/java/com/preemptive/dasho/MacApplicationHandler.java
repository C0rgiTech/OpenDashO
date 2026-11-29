package com.preemptive.dasho;

import com.apple.eawt.Application;
import com.apple.eawt.ApplicationEvent;
import com.apple.eawt.ApplicationListener;
import com.preemptive.dasho.MacApplicationAdapter;

public class MacApplicationHandler {
    private static Runnable aboutHandler;
    private static Runnable quitHandler;
    private static Runnable preferencesHandler;
    private static boolean installed;

    public static void setHandler(MacApplicationAdapter.HandlerType2 param0, Runnable param1) {
        boolean bl;
        Application v2 = Application.getApplication();
        if (!installed) {
            v2.addApplicationListener(new ApplicationListener(){

                /*
                 * WARNING - Removed try catching itself - possible behaviour change.
                 * Enabled force condition propagation
                 * Lifted jumps to return sites
                 */
                public void handleAbout(ApplicationEvent param1) {
                    Class<MacApplicationAdapter> v2 = MacApplicationAdapter.class;
                    synchronized (MacApplicationAdapter.class) {
                        Runnable v3 = aboutHandler;
                        if (v3 != null) {
                            v3.run();
                            param1.setHandled(true);
                        }
                        return;
                    }
                }

                /*
                 * WARNING - Removed try catching itself - possible behaviour change.
                 * Enabled force condition propagation
                 * Lifted jumps to return sites
                 */
                public void handleQuit(ApplicationEvent param1) {
                    Class<MacApplicationAdapter> v2 = MacApplicationAdapter.class;
                    synchronized (MacApplicationAdapter.class) {
                        Runnable v3 = quitHandler;
                        // ** MonitorExit[v2] (shouldn't be in output)
                        if (v3 == null) {
                            return;
                        }
                        v3.run();
                        param1.setHandled(true);
                        return;
                    }
                }

                public void handlePreferences(ApplicationEvent param1) {
                    Class<MacApplicationAdapter> v2 = MacApplicationAdapter.class;
                    synchronized (MacApplicationAdapter.class) {
                        Runnable v3 = preferencesHandler;
                        // ** MonitorExit[v2] (shouldn't be in output)
                        if (v3 == null) return;
                        v3.run();
                        param1.setHandled(true);
                        return;
                    }
                }

                public void handleOpenApplication(ApplicationEvent param1) {
                }

                public void handleOpenFile(ApplicationEvent param1) {
                }

                public void handlePrintFile(ApplicationEvent param1) {
                }

                public void handleReOpenApplication(ApplicationEvent param1) {
                }
            });
            installed = true;
        }
        if (param0 == MacApplicationAdapter.HandlerType2.ABOUT) {
            aboutHandler = param1;
            v2.setEnabledAboutMenu(param1 != null);
            return;
        }
        if (param0 == MacApplicationAdapter.HandlerType2.QUIT) {
            quitHandler = param1;
            return;
        }
        if (param0 != MacApplicationAdapter.HandlerType2.PREFS) {
            return;
        }
        preferencesHandler = param1;
        bl = param1 != null;
        v2.setEnabledPreferencesMenu(bl);
        v2.setEnabledPreferencesMenu(bl);
    }
}

