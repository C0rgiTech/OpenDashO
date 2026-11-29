package com.preemptive.dasho;

import com.preemptive.dasho.FlaggedText;
import com.preemptive.dasho.ProjectConfig;

public class RandomSeedResolver {
    public static FlaggedText resolve(ProjectConfig param0) {
        FlaggedText flaggedText;
        if (param0.isFieldRenamingEnabled()) {
            return new FlaggedText(true, "");
        }
        if (param0.getMapFile() == null) {
            return new FlaggedText(false, "");
        }
        String v1 = param0.getMapFileName();
        if (v1 == null) {
            return new FlaggedText(false, "");
        }
        flaggedText = new FlaggedText(false, v1.equals("random") ? Long.toString(System.currentTimeMillis()) : v1);
        return flaggedText;
    }
}

