package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.http.HostResolver;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.ProcessRunner;
import com.preemptive.dasho.engine.protection.ShelfLifeConstants;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;

public class MacMachineIdentifier
implements HostResolver {
    private static final Pattern UUID_PATTERN = Pattern.compile("\"IOPlatformUUID\"\\s*=\\s*\"(\\S*)\"");

    @Override
    @Nullable
    public String getMachineId() {
        String v1 = new ProcessRunner("ioreg -d2 -c IOPlatformExpertDevice").execWithTimeout(5, false, null);
        if (v1 == null) {
            return null;
        }
        Matcher v2 = UUID_PATTERN.matcher(v1);
        if (v2.find()) {
            return v2.group(1);
        }
        return null;
    }

    @Override
    @NonNull
    public String getProcessorArchitecture() {
        String v1 = new ProcessRunner("sysctl").execWithTimeout(5, true, "hw.optional.arm64");
        if (v1 != null && v1.contains("hw.optional.arm64: 1")) {
            return "arm64";
        }
        String v2 = new ProcessRunner("uname").execWithTimeout(5, true, "-m");
        if (v2 == null) return "(unknown: timeout)";
        String string = v2.trim();
        return string;
    }

    @Override
    @NonNull
    public List<File> getPlatformDetails() {
        return Arrays.asList(new File("/Library/Application Support"), new File(ShelfLifeConstants.USER_HOME_DIR, "Library/Application Support").getAbsoluteFile());
    }
}
