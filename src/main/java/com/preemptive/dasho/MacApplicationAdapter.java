package com.preemptive.dasho;

import com.preemptive.dasho.DashoInstallation;
import com.preemptive.dasho.MacApplicationHandler;
import java.awt.Desktop;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import javax.imageio.ImageIO;

public final class MacApplicationAdapter {
    private static volatile Boolean taskbar;

    public static synchronized void initialize() {
        if (MacApplicationAdapter.isSupported()) return;
        File v0 = new File(DashoInstallation.getInstance().getHomeDirectory(), "dockicon.png");
        if (!v0.exists()) return;
        try {
            Class<?> v1 = Class.forName("java.awt.Taskbar");
            Method v2 = v1.getMethod("isTaskbarSupported", new Class[0]);
            Method v3 = v1.getMethod("getTaskbar", new Class[0]);
            Method v4 = v1.getMethod("setIconImage", Image.class);
            if ((Boolean)v2.invoke(v1, new Object[0]) == false) return;
            var v5 = v3.invoke(v1, new Object[0]);
            v4.invoke(v5, ImageIO.read(v0));
            return;
        }
        catch (IOException | ClassNotFoundException | IllegalAccessException | NoSuchMethodException | InvocationTargetException v1) {
            v1.printStackTrace();
        }
    }

    public static synchronized void setPreferencesHandler(Runnable param0) {
        MacApplicationAdapter.setHandler(HandlerType2.ABOUT, param0);
    }

    public static synchronized void setAboutHandler(Runnable param0) {
        MacApplicationAdapter.setHandler(HandlerType2.QUIT, param0);
    }

    public static synchronized void setQuitHandler(Runnable param0) {
        MacApplicationAdapter.setHandler(HandlerType2.PREFS, param0);
    }

    private static synchronized boolean isSupported() {
        if (taskbar != null) {
            return taskbar;
        }
        try {
            Class<?> v0 = Class.forName("com.apple.eawt.Application");
            Class<?> v1 = Class.forName("com.apple.eawt.ApplicationListener");
            v0.getMethod("addApplicationListener", v1);
            taskbar = true;
            return taskbar;
        }
        catch (ClassNotFoundException | NoSuchMethodException reflectiveOperationException) {
            taskbar = false;
        }
        return taskbar;
    }

    private static void setHandler(HandlerType2 param0, Runnable param1) {
        if (MacApplicationAdapter.isSupported()) {
            MacApplicationHandler.setHandler(param0, param1);
            return;
        }
        if (!Desktop.isDesktopSupported()) {
            return;
        }
        Desktop v2 = Desktop.getDesktop();
        String v3;
        String v4;
        String v5;
        switch (param0) {
            case ABOUT: {
                v3 = "java.awt.desktop.AboutHandler";
                v4 = "setAboutHandler";
                v5 = "handleAbout";
                break;
            }
            case PREFS: {
                v3 = "java.awt.desktop.PreferencesHandler";
                v4 = "setPreferencesHandler";
                v5 = "handlePreferences";
                break;
            }
            case QUIT: {
                v3 = "java.awt.desktop.QuitHandler";
                v4 = "setQuitHandler";
                v5 = "handleQuitRequestWith";
                break;
            }
            default: {
                return;
            }
        }
        try {
            Class<?> v6 = Class.forName(v3);
            Object v7 = null;
            if (param1 != null) {
                HandlerInvoker v8 = new HandlerInvoker(param1, v5);
                Class[] v0 = new Class[]{v6};
                v7 = Proxy.newProxyInstance(v6.getClassLoader(), v0, (InvocationHandler)v8);
            }
            v2.getClass().getMethod(v4, new Class[]{v6}).invoke(v2, new Object[]{v7});
        } catch (ClassNotFoundException | IllegalAccessException | NoSuchMethodException | InvocationTargetException v9) {
            v9.printStackTrace();
        }
    }

    private static class HandlerInvoker
    implements InvocationHandler {
        private final Runnable target;
        private final String handler;

        public HandlerInvoker(Runnable param1, String param2) {
            this.target = param1;
            this.handler = param2;
        }

        @Override
        public Object invoke(Object param1, Method param2, Object[] param3) throws Throwable {
            if (param2.getName().equals(this.handler)) {
                this.target.run();
                return null;
            }
            return param2.invoke(this.target, param3);
        }
    }

    public static enum HandlerType2 {
        ABOUT,
        PREFS,
        QUIT;

    }
}

