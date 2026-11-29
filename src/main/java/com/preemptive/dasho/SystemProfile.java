package com.preemptive.dasho;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.AttributionReportSection;
import com.preemptive.dasho.CpuInfoReportSection;
import com.preemptive.dasho.DiskInfoEntry;
import com.preemptive.dasho.HardwareIdentity;
import com.preemptive.dasho.MemberMappingItem;
import com.preemptive.dasho.MemoryInfoElement;
import com.preemptive.dasho.NetworkInfoRow;
import com.preemptive.dasho.ScreenInfoProbe;
import com.preemptive.dasho.TimeZoneItem;
import com.preemptive.dasho.UniqueIdGenerator;
import com.preemptive.dasho.VideoInfoElement;
import com.preemptive.dasho.XmlEscapeUtils;
import java.util.Hashtable;
import java.util.Vector;

public final class SystemProfile
extends AbstractReportElement {
    private static final String SYSTEM_PROFILE_KEY = "system-profile";
    private static final String MANUFACTURER_KEY = "manufacturer";
    private static final String MODEL_KEY = "model";
    private final HardwareIdentity info;
    private final Vector entries = new Vector();

    public SystemProfile(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3) {
        super(param1, param2, param3);
        VideoInfoElement v6;
        this.info = stringEncoder.getCredentials();
        this.collectInto(CpuInfoReportSection.collectCpuInfo());
        MemoryInfoElement v4 = new MemoryInfoElement();
        if (v4.hasMemoryInfo()) {
            this.entries.addElement(v4);
        }
        this.collectInto(DiskInfoEntry.buildColumnValues());
        this.collectInto(NetworkInfoRow.getAllNetworks());
        if (!stringEncoder.isInitialized()) {
            this.entries.addElement(new MemberMappingItem());
        }
        this.entries.addElement(new TimeZoneItem());
        ScreenInfoProbe v5 = new ScreenInfoProbe();
        if (v5.isAvailable()) {
            this.entries.addElement(v5);
        }
        if (!(v6 = new VideoInfoElement()).hasVideoInfo()) {
            return;
        }
        this.entries.addElement(v6);
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "system-profile");
    }

    public boolean hasChildren() {
        return super.hasChildren() || this.entries.size() > 0;
    }

    public void writeChildren(StringBuffer param1) {
        super.writeChildren(param1);
        for (int v2 = 0; v2 < this.entries.size(); ++v2) {
            ((XmlEscapeUtils)this.entries.elementAt(v2)).writeSectionHeader(param1);
        }
    }

    public void writeSectionBody(StringBuffer param1) {
        super.writeSectionBody(param1);
        SystemProfile.appendElement((StringBuffer)param1, (String)"manufacturer", (String)this.info.manufacturer);
        SystemProfile.appendElement((StringBuffer)param1, (String)"model", (String)this.info.model);
    }

    private final void collectInto(Vector param1) {
        int v2 = 0;
        while (v2 < param1.size()) {
            this.entries.addElement(param1.elementAt(v2));
            ++v2;
        }
        return;
    }
}

