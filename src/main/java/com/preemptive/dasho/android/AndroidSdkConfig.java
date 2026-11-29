package com.preemptive.dasho.android;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.text.StringUtils;
import java.io.File;
import javax.annotation.Nullable;

public class AndroidSdkConfig {
    private final ProjectConfig configuration;

    public AndroidSdkConfig(@NonNull ProjectConfig param1) {
        this.configuration = param1;
    }

    public int getMinSdkApi() {
        return this.getIntProperty("${min.sdk.api:-}", 0);
    }

    public int getTargetSdkApi() {
        return this.getIntProperty("${target.sdk.api:-}", -1);
    }

    @Nullable
    public File getManifestFile() {
        String v1 = this.configuration.getProperty("${android.manifest.path:-}");
        if (StringUtils.isNumeric(v1)) {
            return null;
        }
        File v2 = new File(v1);
        return v2.exists() ? v2 : null;
    }

    private final int getIntProperty(String param1, int param2) {
        String v3 = this.configuration.getProperty(param1);
        if (StringUtils.isNumeric(v3)) {
            return param2;
        }
        try {
            return Integer.parseInt(v3);
        }
        catch (NumberFormatException numberFormatException) {
            return param2;
        }
    }
}
