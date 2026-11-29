package com.preemptive.dasho;

import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.RuleKind;
import com.preemptive.dasho.XmlDocument;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class MidletManifestReader {
    private final XmlDocument modelBuilder;

    public MidletManifestReader(XmlDocument param1) {
        this.modelBuilder = param1;
    }

    public final void readManifest(InputStream param1) {
        Properties v2 = new Properties();
        try {
            v2.load(param1);
            int v3 = 1;
            String v4 = v2.getProperty("MIDlet-" + 1);
            while (v4 != null) {
                int v5 = v4.lastIndexOf(44);
                if (v5 >= 0) {
                    this.modelBuilder.parseFromUrl(v4.substring(v5 + 1).trim(), EntryPointType.MIDLET_CLASS, true, RuleKind.MIDLET_RULE);
                }
                v4 = v2.getProperty("MIDlet-" + ++v3);
            }
        }
        catch (IOException iOException) {}
    }
}

