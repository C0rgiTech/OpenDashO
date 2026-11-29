package com.preemptive.dasho;

import com.preemptive.dasho.GraphicsDeviceInfo;
import com.preemptive.dasho.XmlEscapeUtils;

public final class VideoInfoElement
extends XmlEscapeUtils {
    private static final String TAG_VIDEO = "video";
    private static final String ATTR_NAME = "name";
    private static final String ATTR_COLORS = "colors";
    private static final String ATTR_MEMORY = "memory";
    private final GraphicsDeviceInfo videoInfo = stringEncoder.getHttpClient();

    public final boolean hasVideoInfo() {
        if (this.videoInfo == null) return false;
        if (this.videoInfo.colorCount > 0L) return true;
        if (this.videoInfo.availableAcceleratedMemory <= 0L) return false;
        return true;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "video");
    }

    public void writeSectionBody(StringBuffer param1) {
        VideoInfoElement.appendElement((StringBuffer)param1, (String)"name", (String)this.videoInfo.idString);
        VideoInfoElement.appendLongAttribute((StringBuffer)param1, (String)"colors", (long)this.videoInfo.colorCount);
        VideoInfoElement.appendLongAttribute((StringBuffer)param1, (String)"memory", (long)this.videoInfo.availableAcceleratedMemory);
    }
}

