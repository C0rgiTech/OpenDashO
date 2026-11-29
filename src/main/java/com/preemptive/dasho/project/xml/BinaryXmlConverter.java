package com.preemptive.dasho.project.xml;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class BinaryXmlConverter {
    private static final Logger LOGGER = Logger.getLogger(BinaryXmlConverter.class.getName());
    private StringBuilder xmlBuilder = new StringBuilder();
    private String[] stringPool;
    private int[] resourceIds;
    private Map<String, String> attributes = new HashMap<String, String>();
    private boolean validHeader = true;

    public String toXml() {
        String v1 = this.xmlBuilder.toString();
        if (v1.isEmpty()) {
            return v1;
        }
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" + v1;
    }

    public void parse(InputStream param1) throws IOException {
        ByteReader v2 = new ByteReader(param1);
        int v3 = v2.readByte();
        if (v3 != 524291) {
            throw new IOException("Not a binary AXML file. Got header: 0x" + Integer.toHexString(v3));
        }
        v2.readByte();
        int v4 = 0;
        block13: while (true) {
            int v5;
            try {
                v5 = v2.readByte();
            }
            catch (EOFException eOFException) {
                return;
            }
            int v6 = v2.readByte();
            ++v4;
            try {
                switch (v5) {
                    case 0x1C0001: {
                        this.stringPool = this.readStringArray(v2, v6);
                        continue block13;
                    }
                    case 524672: {
                        this.resourceIds = this.readIntArray(v2, v6);
                        continue block13;
                    }
                    case 0x100100: {
                        this.readStartTag(v2);
                        continue block13;
                    }
                    case 0x100101: {
                        this.readStartTag(v2);
                        continue block13;
                    }
                    case 0x100102: {
                        this.readElement(v2, v6);
                        continue block13;
                    }
                    case 0x100103: {
                        this.writeEndTag(v2, v6);
                        continue block13;
                    }
                }
                int v7 = v6 - 8;
                if (v7 <= 0) continue;
                v2.skip(v7);
            }
            catch (IOException v7) {
                throw new IOException("Failed to parse AXML chunk type 0x" + Integer.toHexString(v5) + " at position " + v2.getPosition() + " (chunk size: " + v6 + "): " + v7.getMessage(), v7);
            }
            catch (Exception v7) {
                throw new IOException("Unexpected error parsing AXML chunk type 0x" + Integer.toHexString(v5) + " at position " + v2.getPosition() + " (chunk size: " + v6 + "): " + v7.getMessage(), v7);
            }
        }
    }

    private final void readStartTag(ByteReader param1) throws IOException {
        param1.skip(4);
        param1.skip(4);
        int v2 = param1.readByte();
        int v3 = param1.readByte();
        if (v2 != -1 && v3 != -1) {
            String v4 = this.getString(v2);
            String v5 = this.getString(v3);
            if (!v4.isEmpty() && !v5.isEmpty()) {
                this.attributes.put(v5, v4);
            }
        }
    }

    private final void readElement(ByteReader param1, int param2) throws IOException {
        long v3 = param1.getPosition() - 8L;
        param1.skip(4);
        param1.skip(4);
        param1.readByte();
        int v5 = param1.readByte();
        param1.readShort();
        param1.readShort();
        int v6 = param1.readShort();
        param1.readShort();
        param1.readShort();
        param1.readShort();
        if (this.stringPool == null) {
            throw new IOException("String pool not initialized before reading start tag");
        }
        String v7 = this.getString(v5);
        if (v7.isEmpty()) {
            throw new IOException("Empty tag name at index " + v5);
        }
        this.xmlBuilder.append("<").append(v7);
        if (this.validHeader && !this.attributes.isEmpty()) {
            for (Map.Entry<String, String> v9 : this.attributes.entrySet()) {
                this.xmlBuilder.append(" xmlns:").append(v9.getValue()).append("=\"").append(this.escapeXml(v9.getKey())).append("\"");
            }
            this.validHeader = false;
        }
        for (int v8 = 0; v8 < v6; ++v8) {
            String v162;
            String v17;
            int v9 = param1.readByte();
            int v10 = param1.readByte();
            int v11 = param1.readByte();
            param1.readShort();
            param1.readInt();
            int v13 = param1.readInt();
            int v14 = param1.readByte();
            int v15 = v13 & 0xFF;
            if (this.resourceIds != null && v10 >= 0 && v10 < this.resourceIds.length) {
                v17 = this.formatAttributeName(v10);
            } else {
                v17 = this.getString(v10);
            }
            if (v17.isEmpty()) continue;
            this.xmlBuilder.append(" ");
            if (v9 != -1 && v9 < this.stringPool.length && "http://schemas.android.com/apk/res/android".equals(v162 = this.stringPool[v9])) {
                this.xmlBuilder.append("android:");
            }
            this.xmlBuilder.append(v17).append("=\"");
            switch (v15) {
                case 3: {
                    if (v11 != -1) {
                        this.xmlBuilder.append(this.escapeXml(this.getString(v11)));
                        break;
                    }
                    this.xmlBuilder.append(this.escapeXml(this.getString(v14)));
                    break;
                }
                case 16:
                case 17: {
                    this.xmlBuilder.append(v14);
                    break;
                }
                case 18: {
                    this.xmlBuilder.append(v14 != 0 ? "true" : "false");
                    break;
                }
                case 1: {
                    this.xmlBuilder.append("@").append(v14);
                    break;
                }
                default: {
                    this.xmlBuilder.append(v14);
                }
            }
            this.xmlBuilder.append("\"");
            LOGGER.fine("attr ns=" + v9 + " nameIdx=" + v10 + " name=" + this.getString(v10));
        }
        this.xmlBuilder.append(">\n");
        long v18 = v3 + (long)param2;
        long v20 = param1.getPosition();
        if (v20 < v18) {
            int v12 = (int)(v18 - v20);
            param1.skip(v12);
        }
    }

    private final String getString(int param1) {
        if (param1 == -1 || this.stringPool == null || param1 >= this.stringPool.length) {
            return "";
        }
        String v2 = this.stringPool[param1];
        return v2 != null ? v2 : "";
    }

    private final String formatAttributeName(int param1) {
        switch (param1) {
            case 0x1010000: {
                return "theme";
            }
            case 0x1010001: {
                return "label";
            }
            case 0x1010002: {
                return "icon";
            }
            case 0x1010003: {
                return "name";
            }
            case 0x101000B: {
                return "permission";
            }
            case 0x101000C: {
                return "resource";
            }
            case 0x101000D: {
                return "debuggable";
            }
            case 0x101000E: {
                return "value";
            }
            case 0x101000F: {
                return "hasCode";
            }
            case 0x1010010: {
                return "persistent";
            }
            case 0x1010011: {
                return "enabled";
            }
            case 0x1010012: {
                return "exported";
            }
            case 0x1010013: {
                return "process";
            }
            case 0x1010014: {
                return "taskAffinity";
            }
            case 0x1010015: {
                return "multiprocess";
            }
            case 0x1010016: {
                return "finishOnTaskLaunch";
            }
            case 0x1010017: {
                return "clearTaskOnLaunch";
            }
            case 0x1010018: {
                return "stateNotNeeded";
            }
            case 0x1010019: {
                return "excludeFromRecents";
            }
            case 0x101001A: {
                return "authorities";
            }
            case 0x101001B: {
                return "syncable";
            }
            case 0x101001C: {
                return "initOrder";
            }
            case 0x101001D: {
                return "grantUriPermissions";
            }
            case 0x101001E: {
                return "priority";
            }
            case 0x101001F: {
                return "launchMode";
            }
            case 0x1010020: {
                return "screenOrientation";
            }
            case 0x1010021: {
                return "configChanges";
            }
            case 0x1010022: {
                return "description";
            }
            case 16842788: {
                return "allowTaskReparenting";
            }
            case 16842789: {
                return "allowClearUserData";
            }
            case 16842790: {
                return "testOnly";
            }
            case 16842791: {
                return "manageSpaceActivity";
            }
            case 16842792: {
                return "supportsRtl";
            }
            case 16842793: {
                return "vmSafeMode";
            }
            case 16842794: {
                return "targetPackage";
            }
            case 16842795: {
                return "handleProfiling";
            }
            case 16842796: {
                return "functionalTest";
            }
            case 16843376: {
                return "protectionLevel";
            }
            case 16843377: {
                return "permissionGroup";
            }
            case 16843431: {
                return "uiOptions";
            }
            case 16843466: {
                return "parentActivityName";
            }
            case 16843372: {
                return "minSdkVersion";
            }
            case 16843373: {
                return "maxSdkVersion";
            }
            case 16843374: {
                return "targetSdkVersion";
            }
            case 16843406: {
                return "versionCode";
            }
            case 16843407: {
                return "versionName";
            }
            case 16843408: {
                return "installLocation";
            }
            case 16843524: {
                return "requiredAccountType";
            }
            case 16843525: {
                return "restrictedAccountType";
            }
            case 16843686: {
                return "largeHeap";
            }
            case 16844081: {
                return "resizeableActivity";
            }
            case 16844099: {
                return "compileSdkVersion";
            }
            case 16844100: {
                return "compileSdkVersionCodename";
            }
        }
        return "attr_0x" + Integer.toHexString(param1);
    }

    private final String escapeXml(String param1) {
        if (param1 == null || param1.isEmpty()) {
            return param1;
        }
        return param1.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }

    private final void writeEndTag(ByteReader param1, int param2) throws IOException {
        long v3 = param1.getPosition() - 8L;
        param1.skip(4);
        param1.skip(4);
        param1.readByte();
        int v5 = param1.readByte();
        this.xmlBuilder.append("</").append(this.getString(v5)).append(">\n");
        long v6 = v3 + (long)param2;
        long v8 = param1.getPosition();
        if (v8 < v6) {
            int v10 = (int)(v6 - v8);
            param1.skip(v10);
        }
    }

    private final int[] readIntArray(ByteReader param1, int param2) throws IOException {
        int v3 = (param2 - 8) / 4;
        int[] v4 = new int[v3];
        for (int v5 = 0; v5 < v3; ++v5) {
            v4[v5] = param1.readByte();
        }
        return v4;
    }

    private final String[] readStringArray(ByteReader param1, int param2) throws IOException {
        int v9;
        boolean v7;
        int v3 = param1.readByte();
        param1.readByte();
        int v4 = param1.readByte();
        int v5 = param1.readByte();
        int v6 = param1.readByte();
        boolean bl = v7 = (v4 & 0x100) != 0;
        if (v3 < 0 || v3 > 100000) {
            throw new IOException("Invalid string count in string pool: " + v3);
        }
        int[] v8 = new int[v3];
        for (v9 = 0; v9 < v3; ++v9) {
            v8[v9] = param1.readByte();
        }
        v9 = 28 + (v3 << 2);
        int v10 = v5 - v9;
        if (v10 > 0) {
            param1.skip(v10);
            v9 += v10;
        } else if (v10 < 0) {
            throw new IOException("stringsStart (" + v5 + ") is before current position (" + v9 + ")");
        }
        int v11 = v6 > 0 && v6 > v5 ? v6 - v5 : param2 - v9;
        if (v11 <= 0 || v11 > param2) {
            throw new IOException("Invalid string data size: " + v11 + " (stringsStart=" + v5 + ", stylesStart=" + v6 + ", currentPos=" + v9 + ", chunkSize=" + param2 + ")");
        }
        byte[] v12 = new byte[v11];
        param1.readFully(v12);
        int v13 = param2 - (v9 += v11);
        if (v13 > 0) {
            param1.skip(v13);
        }
        String[] v14 = new String[v3];
        for (int v15 = 0; v15 < v3; ++v15) {
            try {
                v14[v15] = this.readStringPoolEntry(v12, v8[v15], v7);
                if (v14[v15] != null) continue;
                v14[v15] = "";
                continue;
            }
            catch (Exception v16) {
                System.err.println("Warning: Failed to read string " + v15 + "/" + v3 + " at offset " + v8[v15] + ": " + v16.getMessage());
                v14[v15] = "";
            }
        }
        return v14;
    }

    private final String readStringPoolEntry(byte[] param1, int param2, boolean param3) throws IOException {
        if (param2 < 0 || param2 >= param1.length) {
            throw new IOException("String offset out of bounds: " + param2 + " (data length: " + param1.length + ")");
        }
        try {
            int v7;
            int v62 = 0;
            if (param3) {
                if (param2 + 2 > param1.length) {
                    return "";
                }
                int v4 = param1[param2] & 0xFF;
                int v5 = param1[param2 + 1] & 0xFF;
                if ((v4 & 0x80) != 0) {
                    if (param2 + 3 > param1.length) {
                        return "";
                    }
                    v4 = (v4 & 0x7F) << 8 | param1[param2 + 2] & 0xFF;
                    v5 = param1[param2 + 3] & 0xFF;
                    v62 = 3;
                }
                if ((v5 & 0x80) != 0) {
                    if (param2 + v62 + 1 > param1.length) {
                        return "";
                    }
                    v5 = (v5 & 0x7F) << 8 | param1[param2 + v62] & 0xFF;
                    ++v62;
                }
                if (param2 + v62 + v5 > param1.length && (v5 = Math.max(0, param1.length - param2 - v62)) == 0) {
                    return "";
                }
                return new String(param1, param2 + v62, v5, "UTF-8");
            }
            if (param2 + 2 > param1.length) {
                return "";
            }
            int v4 = param1[param2] & 0xFF;
            int v5 = param1[param2 + 1] & 0xFF;
            if ((v4 & 0x80) != 0) {
                if (param2 + 4 > param1.length) {
                    return "";
                }
                v62 = param1[param2 + 2] & 0xFF | (param1[param2 + 3] & 0xFF) << 8;
                v7 = 4;
            } else {
                v62 = v4 | v5 << 8;
                v7 = 2;
            }
            if (v62 < 0 || v62 > 32768) {
                return "";
            }
            int v8 = v62 << 1;
            if (param2 + 2 + (v62 << 1) > param1.length && (v62 = Math.max(0, (param1.length - param2 - 2) / 2)) == 0) {
                return "";
            }
            return new String(param1, param2 + v7, v8, "UTF-16LE");
        }
        catch (Exception exception) {
            return "";
        }
    }

    private static class ByteReader {
        private final DataInputStream input;
        private long position = 0L;

        public ByteReader(InputStream param1) {
            this.input = new DataInputStream(new BufferedInputStream(param1));
        }

        public final int readByte() throws IOException {
            this.position += 4L;
            int v1 = this.input.readUnsignedByte();
            int v2 = this.input.readUnsignedByte();
            int v3 = this.input.readUnsignedByte();
            int v4 = this.input.readUnsignedByte();
            return v1 | v2 << 8 | v3 << 16 | v4 << 24;
        }

        public final short readShort() throws IOException {
            this.position += 2L;
            int v1 = this.input.readUnsignedByte();
            int v2 = this.input.readUnsignedByte();
            return (short)(v1 | v2 << 8);
        }

        public final void skip(int param1) throws IOException {
            this.position += (long)param1;
            this.input.skipBytes(param1);
        }

        public final long getPosition() {
            return this.position;
        }

        public final void readFully(byte[] param1) throws IOException {
            this.input.readFully(param1);
            this.position += (long)param1.length;
        }

        public final int readInt() throws IOException {
            ++this.position;
            return this.input.readUnsignedByte();
        }
    }
}
