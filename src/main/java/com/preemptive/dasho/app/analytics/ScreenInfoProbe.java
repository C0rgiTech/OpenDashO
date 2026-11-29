package com.preemptive.dasho.app.analytics;

import com.preemptive.dasho.support.collections.NamedDimensions;
import com.preemptive.dasho.project.xml.XmlEscapeUtils;

public final class ScreenInfoProbe
extends XmlEscapeUtils {
    private static final String KEY_SCREEN = "screen";
    private static final String KEY_NAME = "name";
    private static final String KEY_WIDTH = "width";
    private static final String KEY_HEIGHT = "height";
    private static final String KEY_REFRESH = "refresh";
    private final NamedDimensions screenInfo = stringEncoder.getProxySettings();

    public final boolean isAvailable() {
        if (this.screenInfo == null) return false;
        if (this.screenInfo.width > 0) return true;
        if (this.screenInfo.height > 0) return true;
        if (this.screenInfo.depth > 0) return true;
        if (this.screenInfo.name == null) return false;
        return true;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "screen");
    }

    public void writeSectionBody(StringBuffer param1) {
        ScreenInfoProbe.appendElement((StringBuffer)param1, (String)"name", (String)this.screenInfo.name);
        ScreenInfoProbe.appendIntAttribute((StringBuffer)param1, (String)"width", (int)this.screenInfo.width);
        ScreenInfoProbe.appendIntAttribute((StringBuffer)param1, (String)"height", (int)this.screenInfo.height);
        ScreenInfoProbe.appendIntAttribute((StringBuffer)param1, (String)"refresh", (int)this.screenInfo.depth);
    }
}
