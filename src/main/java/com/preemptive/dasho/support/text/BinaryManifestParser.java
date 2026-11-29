package com.preemptive.dasho.support.text;

import com.preemptive.dasho.project.xml.BinaryXmlConverter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Logger;

public final class BinaryManifestParser {
    private static final Logger logger = Logger.getLogger(BinaryManifestParser.class.getName());

   private static List<BinaryManifestParser.ChunkHeader> parseXmlFields(byte[] param0) throws IOException {
      ProtoReader v1 = new ProtoReader(new ByteArrayInputStream(param0));
      List<ChunkHeader> v2 = new ArrayList<ChunkHeader>();

      while (true) {
         int v3;
         try {
            v3 = v1.readTag();
         } catch (IOException var12) {
            return v2;
         }

         int v4 = v3 >>> 3;
         int v5 = v3 & 7;

         try {
            switch (v5) {
               case 0:
                  long var16 = v1.readVarInt();
                  v2.add(new BinaryManifestParser.ChunkHeader(v4, v5, var16, null));
                  break;
               case 1:
                  long var15 = v1.readFixed64();
                  v2.add(new BinaryManifestParser.ChunkHeader(v4, v5, var15, null));
                  break;
               case 2:
                  int var17 = v1.readTag();
                  if (var17 >= 0 && var17 <= param0.length) {
                     byte[] v9 = v1.readBytes(var17);
                     v2.add(new BinaryManifestParser.ChunkHeader(v4, v5, 0L, v9));
                  }
                  break;
               case 3:
               case 4:
               default:
                  readField(v1, v5);
                  break;
               case 5:
                  try {
                     long v6 = v1.readFixed32();
                     v2.add(new BinaryManifestParser.ChunkHeader(v4, v5, v6, null));
                  } catch (IOException var13) {
                     long v10 = v1.readVarInt();
                     v2.add(new BinaryManifestParser.ChunkHeader(v4, 0, v10, null));
                  }
                  break;
               case 6:
                  int v8 = v1.readTag();
                  if (v8 > 0 && v8 < param0.length) {
                     v1.readBytes(v8);
                  }
            }
         } catch (IOException var14) {
            logger.warning("Malformed field encountered while decoding proto XML: " + var14.getMessage());
         }
      }
   }

    private static void readField(ProtoReader param0, int param1) throws IOException {
        switch (param1) {
            case 2: {
                int v2 = param0.readTag();
                if (v2 <= 0) return;
                param0.readBytes(v2);
                return;
            }
            case 0: {
                param0.readVarInt();
                return;
            }
            case 1: {
                param0.readBytes(8);
                return;
            }
            case 5: {
                param0.readBytes(4);
                return;
            }
        }
    }

    private static String decodeString(String param0) {
        if (param0 == null) {
            return "";
        }
        StringBuilder v1 = new StringBuilder(param0.length() + 16);
        char[] v2 = param0.toCharArray();
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            char v5 = v2[v4];
            switch (v5) {
                case '<': {
                    v1.append("&lt;");
                    break;
                }
                case '>': {
                    v1.append("&gt;");
                    break;
                }
                default: {
                    v1.append(v5);
                    break;
                }
                case '&': {
                    v1.append("&amp;");
                    break;
                }
                case '\"': {
                    v1.append("&quot;");
                    break;
                }
                case '\'': {
                    v1.append("&apos;");
                }
            }
            ++v4;
        }
        return v1.toString();
    }

    private static String indent(int param0) {
        StringBuilder v1 = new StringBuilder(param0 << 1);
        int v2 = 0;
        while (v2 < param0) {
            v1.append("  ");
            ++v2;
        }
        return v1.toString();
    }

    private static String escapeXml(String param0) {
        if (param0 == null) {
            return "";
        }
        if (param0.equals("http://schemas.android.com/apk/res/android")) {
            return "android";
        }
        if (!param0.equals("http://schemas.android.com/tools")) {
            return "";
        }
        return "tools";
    }

    public static XmlLeafElement parseLeafElement(byte[] param0) throws IOException {
        List<ChunkHeader> v1 = BinaryManifestParser.parseXmlFields(param0);
        XmlLeafElement v2 = new XmlLeafElement();
        Iterator<ChunkHeader> v3 = v1.iterator();
        block4: while (v3.hasNext()) {
            ChunkHeader v4 = v3.next();
            switch (v4.chunkType) {
                default: {
                    continue block4;
                }
                case 2: {
                    v2.required = true;
                    v2.value = new String(v4.chunkData, "UTF-8");
                    continue block4;
                }
                case 1:
            }
            v2.required = false;
            v2.element = BinaryManifestParser.parseElement(v4.chunkData);
        }
        return v2;
    }

    private static XmlElement parseElement(byte[] param0) throws IOException {
        XmlElement v1 = new XmlElement();
        List<ChunkHeader> v2 = BinaryManifestParser.parseXmlFields(param0);
        Iterator<ChunkHeader> v3 = v2.iterator();
        block7: while (v3.hasNext()) {
            ChunkHeader v4 = v3.next();
            switch (v4.chunkType) {
                case 2: {
                    if (v4.chunkData == null) continue block7;
                    v1.namespace = new String(v4.chunkData, "UTF-8");
                    continue block7;
                }
                case 1: {
                    if (v4.chunkData == null) continue block7;
                    v1.attributes.add(BinaryManifestParser.parseNamespace(v4.chunkData));
                    continue block7;
                }
                case 5: {
                    if (v4.chunkData == null) continue block7;
                    v1.children.add(BinaryManifestParser.parseLeafElement(v4.chunkData));
                    continue block7;
                }
                default: {
                    continue block7;
                }
                case 4: {
                    if (v4.chunkData == null) continue block7;
                    XmlAttribute v5 = BinaryManifestParser.parseAttribute(v4.chunkData);
                    v1.typedValues.add(v5);
                    continue block7;
                }
                case 3:
            }
            if (v4.chunkData == null) continue;
            v1.name = new String(v4.chunkData, "UTF-8");
        }
        return v1;
    }

    private static XmlNamespace parseNamespace(byte[] param0) throws IOException {
        XmlNamespace v1 = new XmlNamespace();
        List<ChunkHeader> v2 = BinaryManifestParser.parseXmlFields(param0);
        Iterator<ChunkHeader> v3 = v2.iterator();
        block4: while (v3.hasNext()) {
            ChunkHeader v4 = v3.next();
            switch (v4.chunkType) {
                case 1: {
                    if (v4.chunkData == null) continue block4;
                    v1.prefix = new String(v4.chunkData, "UTF-8");
                    continue block4;
                }
                case 2: {
                    if (v4.chunkData == null) continue block4;
                    v1.uri = new String(v4.chunkData, "UTF-8");
                    continue block4;
                }
            }
        }
        return v1;
    }

    private static XmlAttribute parseAttribute(byte[] param0) throws IOException {
        XmlAttribute v1 = new XmlAttribute();
        List<ChunkHeader> v2 = BinaryManifestParser.parseXmlFields(param0);
        Iterator<ChunkHeader> v3 = v2.iterator();
        block7: while (v3.hasNext()) {
            ChunkHeader v4 = v3.next();
            switch (v4.chunkType) {
                case 3: {
                    if (v4.chunkData == null) continue block7;
                    v1.rawValue = new String(v4.chunkData, "UTF-8");
                    if (v1.typedValue != null) continue block7;
                    v1.typedValue = v1.rawValue;
                    break;
                }
                case 6: {
                    if (v4.flags != 0) continue block7;
                    v1.resourceId = (int)v4.chunkLength;
                    break;
                }
                case 2: {
                    if (v4.chunkData == null) continue block7;
                    v1.name = new String(v4.chunkData, "UTF-8");
                    break;
                }
                case 5: {
                    if (v4.chunkData == null) continue block7;
                    BinaryManifestParser.renderAttribute(v1, v4.chunkData);
                    continue block7;
                }
                case 1: {
                    if (v4.chunkData == null) continue block7;
                    v1.namespace = new String(v4.chunkData, "UTF-8");
                    break;
                }
            }
        }
        return v1;
    }

   private static void renderAttribute(BinaryManifestParser.XmlAttribute param0, byte[] param1) throws IOException {
      label49:
      for (ChunkHeader v4 : parseXmlFields(param1)) {
         switch (v4.chunkType) {
            case 1:
               if (v4.chunkData == null) {
                  break;
               }

               List<ChunkHeader> var8 = parseXmlFields(v4.chunkData);
               Iterator<ChunkHeader> var9 = var8.iterator();

               BinaryManifestParser.ChunkHeader var10;
               do {
                  if (!var9.hasNext()) {
                     continue label49;
                  }

                  var10 = (BinaryManifestParser.ChunkHeader)var9.next();
               } while (var10.chunkType != 2);

               param0.typedValue = String.format("@0x%08X", (int)var10.chunkLength);
               break;
            case 2:
               if (v4.chunkData == null) {
                  break;
               }

               List<ChunkHeader> v5 = parseXmlFields(v4.chunkData);
               Iterator<ChunkHeader> v6 = v5.iterator();

               BinaryManifestParser.ChunkHeader v7;
               do {
                  if (!v6.hasNext()) {
                     continue label49;
                  }

                  v7 = (BinaryManifestParser.ChunkHeader)v6.next();
               } while (v7.chunkType != 1 || v7.chunkData == null);

               param0.typedValue = new String(v7.chunkData, "UTF-8");
               break;
            case 7:
               if (v4.chunkData != null) {
                  param0.typedValue = toPrettyXml(v4.chunkData, param0.rawValue);
               }
         }
      }
   }

    private static String toPrettyXml(byte[] param0, String param1) throws IOException {
        if (param0 == null || param0.length == 0) {
            return param1;
        }
        ValueType v2 = detectValueType(param0);
        if (v2 == ValueType.BINARY_XML) {
            return decompileXml(param0);
        }
        if (v2 == ValueType.PLAIN_XML) {
            String v3 = new String(param0, "UTF-8");
            if (v3.trim().isEmpty()) {
                return param1;
            }
            return v3;
        }
        if (v2 == ValueType.PROTOBUF) {
            try {
                return dumpAttributes(param0);
            } catch (IOException v4) {
                logger.fine("Unable to render nested protobuf value as XML: " + v4.getMessage());
                return param1;
            }
        }
        return param1;
    }

   public static String parseManifest(InputStream param0) throws IOException {
      var v1 = parseBinaryXml(param0);
      if (v1 != null && v1.length != 0) {
         if (v1.length < 4) {
            throw new IOException("Input manifest is too small to be a valid manifest file (length: " + v1.length + ").");
         } else {
            var v2 = detectValueType(v1);
            switch (v2) {
               case PLAIN_XML:
                  return new String(v1, "UTF-8");
               case BINARY_XML:
                  return decompileXml(v1);
               case PROTOBUF:
                  return dumpAttributes(v1);
               default:
                  throw new IOException("Unknown manifest format. Unable to detect if this is plain XML, binary XML (APK), or protobuf (AAB).");
            }
         }
      } else {
         throw new IOException("Input manifest is empty. Not a valid manifest file.");
      }
   }

    private static ValueType detectValueType(byte[] param0) {
        if (param0 == null) return ValueType.UNKNOWN;
        if (param0.length < 4) {
            return ValueType.UNKNOWN;
        }
        if (param0[0] == 60) {
            return ValueType.PLAIN_XML;
        }
        if (param0.length >= 4 && param0[0] == -17 && param0[1] == -69 && param0[2] == -65 && param0[3] == 60) {
            return ValueType.PLAIN_XML;
        }
        int v1 = param0[0] & 0xFF | (param0[1] & 0xFF) << 8;
        if (v1 == 768) return ValueType.BINARY_XML;
        if (v1 == 2048) return ValueType.BINARY_XML;
        if (v1 != 512) {
            if (param0.length < 4) return ValueType.PROTOBUF;
            int v2 = param0[0] & 0xFF | (param0[1] & 0xFF) << 8 | (param0[2] & 0xFF) << 16 | (param0[3] & 0xFF) << 24;
            if (v2 != 524291) return ValueType.PROTOBUF;
            return ValueType.BINARY_XML;
        }
        return ValueType.BINARY_XML;
    }

    private static String decompileXml(byte[] param0) throws IOException {
        try {
            int v4;
            BinaryXmlConverter v1 = new BinaryXmlConverter();
            v1.parse(new ByteArrayInputStream(param0));
            String v2 = v1.toXml();
            if (v2 != null && !v2.trim().isEmpty()) {
                return v2;
            }
            StringBuilder v3 = new StringBuilder();
            v3.append("AXMLPrinter produced empty output. File details:\n");
            v3.append("  Size: ").append(param0.length).append(" bytes\n");
            v3.append("  First 16 bytes (hex): ");
            for (v4 = 0; v4 < Math.min(16, param0.length); ++v4) {
                v3.append(String.format("%02X ", param0[v4]));
            }
            v3.append("\n  Magic (32-bit): 0x");
            if (param0.length >= 4) {
                v4 = param0[0] & 0xFF | (param0[1] & 0xFF) << 8 | (param0[2] & 0xFF) << 16 | (param0[3] & 0xFF) << 24;
                v3.append(String.format("%08X", v4));
            }
            v3.append("\nThe manifest may be corrupted or use an unsupported AXML variant.");
            throw new IOException(v3.toString());
        }
        catch (IOException v1) {
            throw v1;
        }
        catch (Exception v1) {
            IOException iOException;
            iOException = new IOException("Failed to decode binary AXML manifest (APK format): " + v1.getMessage(), v1);
            throw iOException;
        }
    }

    private static String dumpAttributes(byte[] param0) throws IOException {
        XmlLeafElement v1 = BinaryManifestParser.parseLeafElement(param0);
        if (v1 == null || v1.element == null) {
            throw new IOException("No root element found in protobuf manifest. The file may be corrupt or not a valid AAPT2 proto-encoded manifest.");
        }
        StringBuilder v2 = new StringBuilder();
        v2.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        BinaryManifestParser.renderNode(v1, v2, 0);
        return v2.toString();
    }

   private static void renderNode(BinaryManifestParser.XmlLeafElement param0, StringBuilder param1, int param2) {
      if (param0.required) {
         param1.append(indent(param2)).append(decodeString(param0.value)).append("\n");
      } else {
         var v3 = param0.element;
         if (v3 != null && v3.name != null) {
            param1.append(indent(param2)).append("<");
            if (v3.namespace != null && !v3.namespace.isEmpty()) {
               var v4 = escapeXml(v3.namespace);
               if (!v4.isEmpty()) {
                  param1.append(v4).append(":");
               }
            }

            param1.append(v3.name);

            for (XmlNamespace v5 : v3.attributes) {
               if (v5.prefix != null && !v5.prefix.isEmpty() && v5.uri != null) {
                  param1.append(" xmlns:").append(v5.prefix).append("=\"").append(decodeString(v5.uri)).append("\"");
               }
            }

            for (XmlAttribute var10 : v3.typedValues) {
               if (var10.name != null) {
                  param1.append(" ");
                  if (var10.namespace != null && !var10.namespace.isEmpty()) {
                     var v6 = escapeXml(var10.namespace);
                     if (!v6.isEmpty()) {
                        param1.append(v6).append(":");
                     }
                  }

                  param1.append(var10.name).append("=\"").append(decodeString(var10.typedValue != null ? var10.typedValue : var10.rawValue)).append("\"");
               }
            }

            if (v3.children.isEmpty()) {
               param1.append("/>\n");
            } else {
               param1.append(">\n");

               for (XmlLeafElement var11 : v3.children) {
                  renderNode(var11, param1, param2 + 1);
               }

               param1.append(indent(param2)).append("</").append(v3.name).append(">\n");
            }
         }
      }
   }

    private static byte[] parseBinaryXml(InputStream param0) throws IOException {
        ByteArrayOutputStream v1 = new ByteArrayOutputStream();
        byte[] v2 = new byte[4096];
        int v3;
        while ((v3 = param0.read(v2)) != -1) {
            v1.write(v2, 0, v3);
        }
        return v1.toByteArray();
    }

    private static enum ValueType {
        PLAIN_XML,
        BINARY_XML,
        PROTOBUF,
        UNKNOWN;

    }

    public static final class XmlLeafElement {
        public boolean required;
        public String value;
        public XmlElement element;
    }

    private static final class XmlElement {
        public String namespace;
        public String name;
        public List<XmlNamespace> attributes = new ArrayList<XmlNamespace>();
        public List<XmlAttribute> typedValues = new ArrayList<XmlAttribute>();
        public List<XmlLeafElement> children = new ArrayList<XmlLeafElement>();

        private XmlElement() {
        }

    }

    private static final class XmlNamespace {
        public String prefix;
        public String uri;

        private XmlNamespace() {
        }

    }

    private static final class XmlAttribute {
        public String namespace;
        public String name;
        public String rawValue;
        public String typedValue;
        public int resourceId = 0;

        private XmlAttribute() {
        }

        public String toString() {
            return "XmlAttribute{ns=" + this.namespace + ", name=" + this.name + ", raw='" + this.rawValue + '\'' + ", typed='" + this.typedValue + '\'' + ", resId=" + this.resourceId + '}';
        }

    }

    private static final class ChunkHeader {
        public final int chunkType;
        public final int flags;
        public final long chunkLength;
        public final byte[] chunkData;

        public ChunkHeader(int param1, int param2, long param3, byte[] param5) {
            this.chunkType = param1;
            this.flags = param2;
            this.chunkLength = param3;
            this.chunkData = param5;
        }
    }

    public static final class ProtoReader {
        private final InputStream input;
        private long bytesRead = 0L;
        public boolean endOfStream = false;

        public ProtoReader(InputStream param1) {
            this.input = param1;
        }

        public final int readByte() throws IOException {
            int v1 = this.input.read();
            if (v1 == -1) {
                this.endOfStream = true;
                return v1;
            }
            ++this.bytesRead;
            return v1;
        }

        public final long readVarInt() throws IOException {
            int v4;
            long v1 = 0L;
            int v3 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    v3 += 7;
                }
                if (v3 >= 64) {
                    throw new IOException("Malformed VarInt at offset " + this.bytesRead);
                }
                v4 = this.readByte();
                if (v4 == -1) {
                    throw new IOException("Unexpected EOF in VarInt at offset " + this.bytesRead + ". Partial result: " + v1 + ", shift: " + v3);
                }
                v1 |= (long)(v4 & 0x7F) << v3;
            } while ((v4 & 0x80) != 0);
            return v1;
        }

        public final int readTag() throws IOException {
            return (int)this.readVarInt();
        }

        public final long readFixed64() throws IOException {
            long v1 = 0L;
            int v3 = 0;
            while (true) {
                int v4;
                if (v3 < 8) {
                    v4 = this.readByte();
                    if (v4 == -1) {
                        throw new IOException("Unexpected EOF in fixed64");
                    }
                } else {
                    return v1;
                }
                v1 |= (long)v4 << (v3 << 3);
                ++v3;
            }
        }

        public final int readFixed32() throws IOException {
            int v1 = 0;
            for (int v2 = 0; v2 < 4; ++v2) {
                int v3 = this.readByte();
                if (v3 == -1) {
                    throw new IOException("Unexpected EOF in fixed32");
                }
                v1 |= v3 << (v2 << 3);
            }
            return v1;
        }

        public final byte[] readBytes(int param1) throws IOException {
            byte[] v2 = new byte[param1];
            int v3 = 0;
            while (v3 < param1) {
                int v4 = this.input.read(v2, v3, param1 - v3);
                if (v4 == -1) {
                    throw new IOException("Unexpected EOF reading bytes");
                }
                v3 += v4;
                this.bytesRead += (long)v4;
            }
            return v2;
        }
    }
}
