package com.preemptive.dasho.app;

import com.preemptive.dasho.support.validation.BooleanParser;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import java.io.File;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javax.annotation.Nullable;

public final class UserPreferences {
    private static boolean initialized = false;

    private static Preferences getPreferencesNode() {
        return Preferences.userRoot().node("DashOPro");
    }

    public static void clearPreferences() {
        TaskProgressReporter.reportError(Messages.CLEAR_PREFS);
        try {
            UserPreferences.getPreferencesNode().removeNode();
            return;
        }
        catch (BackingStoreException backingStoreException) {
            return;
        }
    }

    public static String getViewerPath() {
        return UserPreferences.getPreferencesNode().get("viewer.path", null);
    }

    public static void setViewerPath(String param0) {
        Preferences v1 = UserPreferences.getPreferencesNode();
        if (param0 == null || param0.length() == 0) {
            v1.remove("viewer.path");
            return;
        }
        v1.put("viewer.path", param0);
    }

    public static boolean isQuiet() {
        return UserPreferences.getPreferencesNode().getBoolean("quiet", false);
    }

    public static void setQuiet(boolean param0) {
        UserPreferences.getPreferencesNode().putBoolean("quiet", param0);
    }

    public static boolean isVerbose() {
        return UserPreferences.getPreferencesNode().getBoolean("verbose", false);
    }

    public static void setVerbose(boolean param0) {
        UserPreferences.getPreferencesNode().putBoolean("verbose", param0);
    }

    public static boolean isDebug() {
        return UserPreferences.getPreferencesNode().getBoolean("debug", false);
    }

    public static void setDebug(boolean param0) {
        UserPreferences.getPreferencesNode().putBoolean("debug", param0);
    }

    public static boolean isPrintStackTraces() {
        return UserPreferences.getPreferencesNode().getBoolean("printStackTraces", false);
    }

    public static void setPrintStackTraces(boolean param0) {
        UserPreferences.getPreferencesNode().putBoolean("printStackTraces", param0);
    }

    public static String getStartupSummary() {
        String v0 = null;
        List<String> v1 = UserPreferences.getRecentFiles();
        if (v1 != null && v1.size() > 0) {
            v0 = v1.get(0);
        }
        return v0;
    }

    public static List<String> getRecentFiles() {
        ArrayList<String> v0 = new ArrayList<String>();
        Preferences v1 = UserPreferences.getPreferencesNode().node("recent");
        int v2 = 0;
        String v3;
        while ((v3 = v1.get(Integer.toString(v2), null)) != null) {
            v0.add(v3);
            ++v2;
        }
        return v0;
    }

    public static String getRecentFile(int param0) {
        return UserPreferences.getPreferencesNode().node("recent").get(Integer.toString(param0), null);
    }

    public static void setRecentFiles(List<String> param0) {
        Preferences v1 = UserPreferences.getPreferencesNode();
        try {
            v1.node("recent").removeNode();
        }
        catch (BackingStoreException backingStoreException) {}
        if (param0 != null) {
            Preferences v2 = v1.node("recent");
            for (int v3 = 0; v3 < param0.size(); ++v3) {
                v2.put(Integer.toString(v3), param0.get(v3));
            }
        }
    }

    public static File getRecentFileAsFile(String param0) {
        String v1 = UserPreferences.getPreferencesNode().node("file").get(param0, null);
        if (StringUtils.isNumeric(v1)) {
            return null;
        }
        File file = new File(v1);
        return file;
    }

    public static File storeAutoUpdatePath(String param0, File param1) {
        Preferences v2 = UserPreferences.getPreferencesNode();
        if (param1 == null) {
            v2.node("file").remove(param0);
        } else {
            param1 = FileUtils.getCanonicalFile(param1);
            v2.node("file").put(param0, param1.getPath());
        }
        return param1;
    }

    public static boolean isTelemetryOptIn() {
        UserPreferences.initTelemetryPreference();
        Preferences v0 = UserPreferences.getPreferencesNode();
        if (v0.get("ri.optin", null) == null) {
            v0.putBoolean("ri.optin", true);
        }
        return v0.getBoolean("ri.optin", true);
    }

    private static void initTelemetryPreference() {
        Preferences v0 = Preferences.userRoot();
        try {
            if (!v0.nodeExists("PreEmptive")) return;
            Preferences v1 = v0.node("PreEmptive");
            if (v1.get("ri.optin", null) == null) return;
            UserPreferences.setTelemetryOptIn(v1.getBoolean("ri.optin", false));
            v1.remove("ri.optin");
            return;
        }
        catch (BackingStoreException backingStoreException) {
            return;
        }
    }

    public static boolean applyTelemetryOptOut(LogPrintStream param0) {
        String v1 = System.getenv("PREEMPTIVE_TELEMETRY_OPT_OUT");
        if (v1 == null) return UserPreferences.isTelemetryOptIn();
        try {
            if (BooleanParser.parse(v1, "PREEMPTIVE_TELEMETRY_OPT_OUT")) return false;
            return true;
        }
        catch (ParseException v2) {
            if (initialized) return UserPreferences.isTelemetryOptIn();
            initialized = true;
            param0.printMessage(new UnsupportedFormatException(v2.getMessage() + " Ignoring it for this session."));
            return UserPreferences.isTelemetryOptIn();
        }
    }

    public static void setTelemetryOptIn(boolean param0) {
        UserPreferences.getPreferencesNode().putBoolean("ri.optin", param0);
    }

    public static StartupMode getStartupMode() {
        String v0 = UserPreferences.getPreferencesNode().get("startup", StartupMode.LAST_PROJECT.toString());
        return StartupMode.valueOf(v0);
    }

    public static void setStartupMode(StartupMode param0) {
        UserPreferences.getPreferencesNode().put("startup", param0.toString());
    }

    public static void putLastFile(File param0) {
        UserPreferences.storeAutoUpdatePath("lucidator.last", param0);
    }

    public static boolean isAutoUpdate() {
        return UserPreferences.getPreferencesNode().getBoolean("autoupdate", true);
    }

    public static void setAutoUpdate(boolean param0) {
        UserPreferences.getPreferencesNode().putBoolean("autoupdate", param0);
    }

    public static void setUpdateAvailable(String param0, boolean param1) {
        String v2 = UserPreferences.formatUpdateMessage("updateAvailableV", param0);
        if (param1) {
            UserPreferences.getPreferencesNode().putBoolean(v2, true);
            return;
        }
        UserPreferences.getPreferencesNode().remove(v2);
    }

    public static boolean isUpdateAvailable(String param0) {
        return UserPreferences.getPreferencesNode().getBoolean(UserPreferences.formatUpdateMessage("updateAvailableV", param0), false);
    }

    public static void setUpdateMessage(String param0, @Nullable String param1) {
        param1 = StringUtils.reverse(param1);
        String v2 = UserPreferences.formatUpdateMessage("updateAvailableMessageV", param0);
        if (param1 == null) {
            UserPreferences.getPreferencesNode().remove(v2);
            return;
        }
        UserPreferences.getPreferencesNode().put(v2, param1);
    }

    @Nullable
    public static String getUpdateMessage(String param0) {
        return StringUtils.reverse(UserPreferences.getPreferencesNode().get(UserPreferences.formatUpdateMessage("updateAvailableMessageV", param0), null));
    }

    private static String formatUpdateMessage(String param0, String param1) {
        return param0 + StringUtils.removeStart(param1, "+");
    }

    public static enum StartupMode {
        LAST_PROJECT,
        WIZARD,
        NEW_STANDARD_PROJECT;

    }
}
