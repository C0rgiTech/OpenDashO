package com.preemptive.dasho.app;

import com.preemptive.dasho.annotations.NonNull;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PluginVersion
implements Comparable<PluginVersion> {
    public static final PluginVersion INSTANCE = new PluginVersion(1, 1, 0, 0, "");
    private static final Pattern VERSION_PATTERN = Pattern.compile("^\\d{1,5}\\.\\d{1,5}\\.\\d{1,5}(-\\w+)?$");
    private static final Pattern NUMERIC_PATTERN = Pattern.compile("^(\\d{1,5})\\.(\\d{1,5})\\.(\\d{1,5})\\.(\\d{1,5})[-+](.*)$");
    private final int[] versionParts = new int[4];
    private final String versionText;

    public PluginVersion(int param1, int param2, int param3, int param4, String param5) {
        this.versionParts[0] = param1;
        this.versionParts[1] = param2;
        this.versionParts[2] = param3;
        this.versionParts[3] = param4;
        this.versionText = param5;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null) return false;
        if (this.getClass() != param1.getClass()) return false;
        PluginVersion v2 = (PluginVersion)param1;
        if (!Arrays.equals(this.versionParts, v2.versionParts)) return false;
        if (!Objects.equals(this.versionText, v2.versionText)) return false;
        return true;
    }

    public int hashCode() {
        int v1 = Objects.hash(this.versionText);
        v1 = 31 * v1 + Arrays.hashCode(this.versionParts);
        return v1;
    }

    public static PluginVersion latest() {
        return PluginVersion.parse(System.getProperty("agp_version"));
    }

    public static PluginVersion minimum() {
        return PluginVersion.parseOrThrow(System.getProperty("dgp_version"));
    }

    public static PluginVersion current() {
        return PluginVersion.parseOrThrow(System.getProperty("dagp_version"));
    }

    public static PluginVersion parse(String param0) {
        if (param0 == null) return null;
        if (!VERSION_PATTERN.matcher(param0).matches()) {
            return null;
        }
        String[] v1 = param0.split("-");
        String v2 = v1.length == 2 ? v1[1] : null;
        String[] v3 = v1[0].split("\\.");
        int v4 = Integer.parseInt(v3[0]);
        int v5 = Integer.parseInt(v3[1]);
        int v6 = Integer.parseInt(v3[2]);
        return new PluginVersion(v4, v5, v6, -1, v2);
    }

    public static PluginVersion parseOrThrow(String param0) {
        if (param0 == null) {
            return null;
        }
        Matcher v1 = NUMERIC_PATTERN.matcher(param0);
        if (!v1.matches()) {
            return null;
        }
        int v2 = Integer.parseInt(v1.group(1));
        int v3 = Integer.parseInt(v1.group(2));
        int v4 = Integer.parseInt(v1.group(3));
        int v5 = Integer.parseInt(v1.group(4));
        String v6 = v1.group(5);
        return new PluginVersion(v2, v3, v4, v5, v6);
    }

    public String toString() {
        String v1 = this.getMajor() + "." + this.getMinor() + "." + this.getPartCount();
        int v2 = this.getPatch();
        if (v2 >= 0) {
            v1 = v1 + "." + v2;
        }
        if (this.versionText == null) return v1;
        return v1 + "-" + this.versionText;
    }

    public int getMajor() {
        return this.versionParts[0];
    }

    public int getMinor() {
        return this.versionParts[1];
    }

    public int getPatch() {
        return this.versionParts[3];
    }

    public int getPartCount() {
        return this.versionParts[2];
    }

    @Override
   public int compareTo(@NonNull PluginVersion param1) {
      for (int v2 = 0; v2 < this.versionParts.length; v2++) {
         int v3 = Integer.compare(this.versionParts[v2], param1.versionParts[v2]);
         if (v3 != 0) {
            return v3;
         }
      }

      if (this.versionText == null && param1.versionText == null) {
         return 0;
      } else if (param1.versionText == null) {
         return -1;
      } else {
         return this.versionText == null ? 1 : this.versionText.compareTo(param1.versionText);
      }
   }
}
