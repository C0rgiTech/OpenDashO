package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.http.HostResolver;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.ProcessRunner;
import com.preemptive.dasho.support.text.StringUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;

public class WindowsMachineIdentifier
implements HostResolver {
    private static final Pattern UUID_PATTERN = Pattern.compile("UUID\\s*(\\S{36})\\s*");

    @Override
    @Nullable
    public String getMachineId() {
        String v1 = new ProcessRunner("wmic.exe").execWithTimeout(5, false, "csproduct", "get", "UUID");
        if (v1 == null) {
            return null;
        }
        Matcher v2 = UUID_PATTERN.matcher(v1);
        if (v2.matches()) {
            return v2.group(1);
        }
        return null;
    }

    @Override
    @NonNull
    public String getProcessorArchitecture() {
        String v1 = new ProcessRunner("echo").execWithTimeout(5, true, "%PROCESSOR_ARCHITECTURE%");
        return v1 == null ? "(unknown: timeout)" : v1.trim();
    }

    @Override
    @NonNull
    public List<File> getPlatformDetails() {
        ArrayList<File> v1 = new ArrayList<File>();
        Platform v2 = PlatformUtils.getInstance();
        String v3 = v2.getNativePath("ALLUSERSPROFILE");
        if (!StringUtils.isNumeric(v3)) {
            v1.add(new File(v3).getAbsoluteFile());
        }
        if (!StringUtils.isNumeric(v3 = v2.getNativePath("LOCALAPPDATA"))) {
            v1.add(new File(v3).getAbsoluteFile());
        }
        return v1;
    }
}
