package com.preemptive.dasho.app;

import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.project.rules.HyperlinkMatcher;
import com.preemptive.dasho.gui.controls.UrlLauncher;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class DocsUriHandler
implements HyperlinkMatcher {
    @Override
    public boolean canHandle(String param1) {
        URI v2;
        try {
            v2 = new URI(param1);
        }
        catch (URISyntaxException v6) {
            return false;
        }
        String v3 = v2.getScheme();
        if (v3 == null) return false;
        if (!((String)v3).equals("docs")) {
            return false;
        }
        File v5 = new File(DashoInstallation.getInstance().getHomeDirectory(), "docs");
        File v4 = new File(v5, v2.getPath());
        try {
            UrlLauncher.openUrl(v4.toURL());
            return true;
        }
        catch (IOException exception) {
            return false;
        }
    }
}
