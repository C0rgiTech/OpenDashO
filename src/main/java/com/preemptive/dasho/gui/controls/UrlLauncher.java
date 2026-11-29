package com.preemptive.dasho.gui.controls;

import java.awt.Desktop;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

public class UrlLauncher {
    public static void openUrl(URL param0) {
        if (param0 == null) {
            return;
        }
        try {
            UrlLauncher.openUriDesktop(param0.toURI());
            return;
        }
        catch (IOException iOException) {
        }
        catch (URISyntaxException v1) {
            throw new RuntimeException("Invalid URL syntax: " + param0, v1);
        }
        try {
            URI uRI;
            String v2 = param0.toURI().toString();
            if (!v2.startsWith("file:////")) return;
            uRI = new URI("file://" + v2.substring(9));
            UrlLauncher.openUri(uRI);
            return;
        }
        catch (Exception v2) {
            v2.printStackTrace();
            return;
        }
    }

    public static void openString(String param0) {
        if (param0 == null) {
            return;
        }
        try {
            UrlLauncher.openUri(new URL(param0).toURI());
            return;
        }
        catch (MalformedURLException | URISyntaxException v1) {
            v1.printStackTrace();
            return;
        }
    }

    public static void tryOpenUrl(URL param0) {
        if (param0 == null) {
            return;
        }
        try {
            UrlLauncher.openUri(param0.toURI());
            return;
        }
        catch (URISyntaxException v1) {
            v1.printStackTrace();
            return;
        }
    }

    public static void openUri(URI param0) {
        try {
            UrlLauncher.openUriDesktop(param0);
        }
        catch (IOException v1) {
            v1.printStackTrace();
        }
    }

    private static void openUriDesktop(URI param0) throws IOException {
        if (param0 == null || !UrlLauncher.isDesktopSupported()) {
            return;
        }
        Desktop.getDesktop().browse(param0);
    }

    public static boolean isDesktopSupported() {
        if (!Desktop.isDesktopSupported()) return false;
        if (!Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) return false;
        return true;
    }
}
