package com.preemptive.dasho;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.DiskVolumeInfo;
import com.preemptive.dasho.XmlEscapeUtils;
import java.util.Vector;

public final class DiskInfoEntry
extends XmlEscapeUtils {
    private static final String DISK_KEY = "disk";
    private static final String NAME_KEY = "name";
    private static final String SIZE_KEY = "size";
    private static final String FREE_KEY = "free";
    private final DiskVolumeInfo diskInfo;

    private DiskInfoEntry(DiskVolumeInfo param1) {
        this.diskInfo = param1;
    }

    public static Vector buildColumnValues() {
        Vector<DiskInfoEntry> v0 = new Vector<DiskInfoEntry>();
        DiskVolumeInfo[] v1 = stringEncoder.getPropertyGroups();
        int v2 = 0;
        while (v2 < v1.length) {
            v0.addElement(new DiskInfoEntry(v1[v2]));
            ++v2;
        }
        return v0;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "disk");
    }

    public void writeSectionBody(StringBuffer param1) {
        XmlEscapeUtils.appendStringAttribute(param1, "name", this.diskInfo.volumePath);
        XmlEscapeUtils.appendWideAttribute(param1, "size", this.diskInfo.totalSpace);
        XmlEscapeUtils.appendWideAttribute(param1, "free", this.diskInfo.freeSpace);
    }

}

