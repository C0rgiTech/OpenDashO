package org.eclipse.jetty.util;

import com.preemptive.dasho.support.io.ExposedByteArrayOutputStream;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.collections.MultiValueMap;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.io.StreamRedirector;
import com.preemptive.dasho.support.io.StringBufferWriter;
import com.preemptive.dasho.support.io.StringBuilderWriter;
import com.preemptive.dasho.support.reflect.TypeNameHelper;
import com.preemptive.dasho.bytecode.constantpool.Utf8Encoder;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class UrlEncoded
extends MultiValueMap<String>
implements Cloneable {
    public static final Logger LOG;
    public static final Charset DEFAULT_CHARSET;

    public UrlEncoded(UrlEncoded param1) {
        super(param1);
    }

    public UrlEncoded() {
    }

    public static void decode(String param0, MultiValueMap<String> param1, String param2) {
        UrlEncoded.decode(param0, param1, param2 == null ? null : Charset.forName(param2));
    }

    /*
     * Exception decompiling
     */
    public static void decode(String param0, MultiValueMap<String> param1, Charset param2) {
        if (param2 == null) {
            param2 = DEFAULT_CHARSET;
        }
        if (StandardCharsets.UTF_8.equals(param2)) {
            UrlEncoded.decode(param0, 0, param0.length(), param1);
            return;
        }
        synchronized (param1) {
            String key = null;
            String value = null;
            int mark = -1;
            boolean encoded = false;
            for (int i = 0; i < param0.length(); ++i) {
                char c = param0.charAt(i);
                switch (c) {
                    case '=': {
                        if (key == null) {
                            key = !encoded ? param0.substring(mark + 1, i) : UrlEncoded.encode(param0, mark + 1, i - mark - 1, param2);
                            mark = i;
                            encoded = false;
                        }
                        break;
                    }
                    case '+':
                    case '%': {
                        encoded = true;
                        break;
                    }
                    case '&': {
                        int len = i - mark - 1;
                        value = len == 0 ? "" : (!encoded ? param0.substring(mark + 1, i) : UrlEncoded.encode(param0, mark + 1, len, param2));
                        mark = i;
                        encoded = false;
                        if (key != null) {
                            param1.add(key, value);
                        } else if (value != null && value.length() > 0) {
                            param1.add(value, "");
                        }
                        key = null;
                        value = null;
                        break;
                    }
                    default: {
                        break;
                    }
                }
            }
            if (key != null) {
                int len = param0.length() - mark - 1;
                value = len == 0 ? "" : (!encoded ? param0.substring(mark + 1) : UrlEncoded.encode(param0, mark + 1, len, param2));
                param1.add(key, value);
            } else if (mark < param0.length()) {
                key = !encoded ? param0.substring(mark + 1) : UrlEncoded.encode(param0, mark + 1, param0.length() - mark - 1, param2);
                if (key != null && key.length() > 0) {
                    param1.add(key, "");
                }
            }
        }
    }

    public static void decode(String param0, MultiValueMap<String> param1) {
        UrlEncoded.decode(param0, 0, param0.length(), param1);
    }

    /*
     * Exception decompiling
     */
    public static void decode(String param0, int param1, int param2, MultiValueMap<String> param3) {
        StringBuilderWriter builder = new StringBuilderWriter();
        synchronized (param3) {
            String key = null;
            String value = null;
            int end = param1 + param2;
            for (int i = param1; i < end; ++i) {
                char c = param0.charAt(i);
                switch (c) {
                    case '=': {
                        if (key == null) {
                            key = builder.toString();
                            builder.reset();
                        } else {
                            builder.writeChar(c);
                        }
                        break;
                    }
                    case '+': {
                        builder.writeByte((byte)32);
                        break;
                    }
                    case '%': {
                        if (i + 2 >= end) {
                            throw new Utf8Encoder.InvalidUtf8Exception("Incomplete % encoding");
                        }
                        int high = param0.charAt(++i);
                        int low = param0.charAt(++i);
                        builder.writeByte(toByte((char)high, (char)low));
                        break;
                    }
                    case '&': {
                        value = builder.toString();
                        builder.reset();
                        if (key != null) {
                            param3.add(key, value);
                        } else if (value != null && value.length() > 0) {
                            param3.add(value, "");
                        }
                        key = null;
                        value = null;
                        break;
                    }
                    default: {
                        builder.writeChar(c);
                        break;
                    }
                }
            }
            if (key != null) {
                value = builder.toString();
                builder.reset();
                param3.add(key, value);
            } else if (builder.length() > 0) {
                param3.add(builder.toString(), "");
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
   public static void decodeIso88591(InputStream param0, MultiValueMap<String> param1, int param2, int param3) throws IOException {
      synchronized (param1) {
         var v5 = new StringBuilder();
         String v6 = null;
         String v7 = null;
         int v8 = 0;

         int v9;
         while ((v9 = param0.read()) >= 0) {
            switch ((char)v9) {
               case '%':
                  int v10 = param0.read();
                  int v11 = param0.read();
                  v5.append(toChar(v10, v11));
                  break;
               case '&':
                  v7 = v5.length() == 0 ? "" : v5.toString();
                  v5.setLength(0);
                  if (v6 != null) {
                     param1.add(v6, v7);
                  } else if (v7.length() > 0) {
                     param1.add((String)v7, "");
                  }

                  v6 = null;
                  v7 = null;
                  checkKeyLimit(param1, param3);
                  break;
               case '+':
                  v5.append(' ');
                  break;
               case '=':
                  if (v6 != null) {
                     v5.append((char)v9);
                  } else {
                     v6 = v5.toString();
                     v5.setLength(0);
                  }
                  break;
               default:
                  v5.append((char)v9);
            }

            checkLength(++v8, param2);
         }

         if (v6 != null) {
            v7 = v5.length() == 0 ? "" : v5.toString();
            v5.setLength(0);
            param1.add(v6, v7);
         } else if (v5.length() > 0) {
            param1.add(v5.toString(), "");
         }

         checkKeyLimit(param1, param3);
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
   public static void decodeUtf8(InputStream param0, MultiValueMap<String> param1, int param2, int param3) throws IOException {
      synchronized (param1) {
         var v4 = new StringBuilderWriter();
         String v5 = null;
         String v6 = null;
         int v7 = 0;

         int v8;
         while ((v8 = param0.read()) >= 0) {
            switch ((char)v8) {
               case '%':
                  int v9 = (char)param0.read();
                  int v10 = (char)param0.read();
                  v4.writeByte((byte)toByte((char)v9, (char)v10));
                  break;
               case '&':
                  v6 = v4.getEncodingName();
                  v4.reset();
                  if (v5 != null) {
                     param1.add(v5, v6);
                  } else if (v6 != null && v6.length() > 0) {
                     param1.add((String)v6, "");
                  }

                  v5 = null;
                  v6 = null;
                  checkKeyLimit(param1, param3);
                  break;
               case '+':
                  v4.writeByte((byte)32);
                  break;
               case '=':
                  if (v5 != null) {
                     v4.writeByte((byte)v8);
                  } else {
                     v5 = v4.getEncodingName();
                     v4.reset();
                  }
                  break;
               default:
                  v4.writeByte((byte)v8);
            }

            checkLength(++v7, param2);
         }

         if (v5 != null) {
            v6 = v4.getEncodingName();
            v4.reset();
            param1.add(v5, v6);
         } else if (v4.length() > 0) {
            param1.add(v4.getEncodingName(), "");
         }

         checkKeyLimit(param1, param3);
      }
   }

    public static void decodeUtf16(InputStream param0, MultiValueMap<String> param1, int param2, int param3) throws IOException {
        InputStreamReader v4 = new InputStreamReader(param0, StandardCharsets.UTF_16);
        StringWriter v5 = new StringWriter(8192);
        StreamRedirector.copyTextWithTimeout(v4, v5, param2);
        UrlEncoded.decode(v5.getBuffer().toString(), param1, StandardCharsets.UTF_16);
    }

    public static void decode(InputStream param0, MultiValueMap<String> param1, String param2, int param3, int param4) throws IOException {
        if (param2 == null) {
            if (DEFAULT_CHARSET.equals(StandardCharsets.UTF_8)) {
                UrlEncoded.decodeUtf8(param0, param1, param3, param4);
                return;
            }
            UrlEncoded.decode(param0, param1, DEFAULT_CHARSET, param3, param4);
            return;
        }
        if ("utf-8".equalsIgnoreCase(param2)) {
            UrlEncoded.decodeUtf8(param0, param1, param3, param4);
            return;
        }
        if ("iso-8859-1".equalsIgnoreCase(param2)) {
            UrlEncoded.decodeIso88591(param0, param1, param3, param4);
            return;
        }
        if ("utf-16".equalsIgnoreCase(param2)) {
            UrlEncoded.decodeUtf16(param0, param1, param3, param4);
            return;
        }
        UrlEncoded.decode(param0, param1, Charset.forName(param2), param3, param4);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public static void decode(InputStream param0, MultiValueMap<String> param1, Charset param2, int param3, int param4) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.NullPointerException: Cannot read field "id" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.flow.FlattenStatementsHelper.getDirectNode(org.jetbrains.java.decompiler.modules.decompiler.stats.Statement)" is null
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:179)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:112)
      //   at org.jetbrains.java.decompiler.modules.decompiler.FinallyProcessor.getFinallyInformation(FinallyProcessor.java:135)
      //   at org.jetbrains.java.decompiler.modules.decompiler.FinallyProcessor.iterateGraph(FinallyProcessor.java:84)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:178)
      //
      // Bytecode:
      // 000: aload 2
      // 001: ifnonnull 251
      // 004: getstatic org/eclipse/jetty/util/UrlEncoded.DEFAULT_CHARSET Ljava/nio/charset/Charset;
      // 007: astore 2
      // 008: goto 251
      // 00b: aconst_null
      // 00c: astore 6
      // 00e: goto 02c
      // 011: istore 8
      // 013: goto 016
      // 016: new com/preemptive/dasho/support/io/ExposedByteArrayOutputStream
      // 019: dup
      // 01a: invokespecial com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.<init> ()V
      // 01d: astore 9
      // 01f: goto 03a
      // 022: astore 10
      // 024: aload 9
      // 026: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.close ()V
      // 029: goto 20f
      // 02c: goto 02f
      // 02f: goto 205
      // 032: aload 9
      // 034: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.close ()V
      // 037: goto 1f0
      // 03a: bipush 0
      // 03b: istore 10
      // 03d: goto 0c6
      // 040: iload 11
      // 042: i2c
      // 043: lookupswitch 167 4 37 298 38 409 43 206 61 240
      // 06c: aload 9
      // 06e: goto 071
      // 071: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.size ()I
      // 074: istore 10
      // 076: iload 10
      // 078: ifne 161
      // 07b: goto 149
      // 07e: aload 9
      // 080: goto 083
      // 083: aload 2
      // 084: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.decodeAsString (Ljava/nio/charset/Charset;)Ljava/lang/String;
      // 087: goto 1b4
      // 08a: aconst_null
      // 08b: goto 08e
      // 08e: astore 6
      // 090: aconst_null
      // 091: astore 7
      // 093: aload 1
      // 094: iload 4
      // 096: invokestatic org/eclipse/jetty/util/UrlEncoded.checkKeyLimit (Lcom/preemptive/dasho/support/collections/MultiValueMap;I)V
      // 099: goto 174
      // 09c: ldc ""
      // 09e: goto 1b4
      // 0a1: aload 1
      // 0a2: goto 0a5
      // 0a5: iload 4
      // 0a7: invokestatic org/eclipse/jetty/util/UrlEncoded.checkKeyLimit (Lcom/preemptive/dasho/support/collections/MultiValueMap;I)V
      // 0aa: goto 032
      // 0ad: aload 9
      // 0af: aload 2
      // 0b0: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.decodeAsString (Ljava/nio/charset/Charset;)Ljava/lang/String;
      // 0b3: astore 7
      // 0b5: goto 0b8
      // 0b8: aload 9
      // 0ba: bipush 0
      // 0bb: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.setCount (I)V
      // 0be: aload 6
      // 0c0: ifnull 186
      // 0c3: goto 13b
      // 0c6: aload 0
      // 0c7: goto 0ca
      // 0ca: invokevirtual java/io/InputStream.read ()I
      // 0cd: dup
      // 0ce: istore 11
      // 0d0: ifle 18e
      // 0d3: goto 040
      // 0d6: istore 13
      // 0d8: goto 0db
      // 0db: aload 9
      // 0dd: iload 12
      // 0df: iload 13
      // 0e1: invokestatic org/eclipse/jetty/util/UrlEncoded.toChar (II)C
      // 0e4: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.write (I)V
      // 0e7: goto 174
      // 0ea: aload 9
      // 0ec: goto 0ef
      // 0ef: iload 11
      // 0f1: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.write (I)V
      // 0f4: goto 174
      // 0f7: astore 6
      // 0f9: goto 0fc
      // 0fc: aload 9
      // 0fe: bipush 0
      // 0ff: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.setCount (I)V
      // 102: goto 174
      // 105: istore 12
      // 107: goto 10a
      // 10a: aload 0
      // 10b: invokevirtual java/io/InputStream.read ()I
      // 10e: goto 0d6
      // 111: aload 9
      // 113: goto 116
      // 116: bipush 32
      // 118: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.write (I)V
      // 11b: goto 174
      // 11e: iload 10
      // 120: ifle 0a1
      // 123: goto 1ca
      // 126: aload 9
      // 128: goto 12b
      // 12b: iload 11
      // 12d: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.write (I)V
      // 130: goto 174
      // 133: aload 6
      // 135: ifnull 06c
      // 138: goto 126
      // 13b: aload 1
      // 13c: goto 13f
      // 13f: aload 6
      // 141: aload 7
      // 143: invokevirtual com/preemptive/dasho/support/collections/MultiValueMap.add (Ljava/lang/String;Ljava/lang/Object;)V
      // 146: goto 08a
      // 149: ldc ""
      // 14b: goto 0f7
      // 14e: iload 10
      // 150: ifne 07e
      // 153: goto 09c
      // 156: aload 7
      // 158: invokevirtual java/lang/String.length ()I
      // 15b: ifle 08a
      // 15e: goto 1a0
      // 161: aload 9
      // 163: goto 166
      // 166: aload 2
      // 167: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.decodeAsString (Ljava/nio/charset/Charset;)Ljava/lang/String;
      // 16a: goto 0f7
      // 16d: aload 0
      // 16e: invokevirtual java/io/InputStream.read ()I
      // 171: goto 1ae
      // 174: iload 8
      // 176: bipush 1
      // 177: iadd
      // 178: istore 8
      // 17a: goto 17d
      // 17d: iload 8
      // 17f: iload 3
      // 180: invokestatic org/eclipse/jetty/util/UrlEncoded.checkLength (II)V
      // 183: goto 0c6
      // 186: aload 7
      // 188: ifnull 08a
      // 18b: goto 156
      // 18e: aload 9
      // 190: goto 193
      // 193: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.size ()I
      // 196: istore 10
      // 198: aload 6
      // 19a: ifnull 11e
      // 19d: goto 14e
      // 1a0: aload 1
      // 1a1: goto 1a4
      // 1a4: aload 7
      // 1a6: ldc ""
      // 1a8: invokevirtual com/preemptive/dasho/support/collections/MultiValueMap.add (Ljava/lang/String;Ljava/lang/Object;)V
      // 1ab: goto 08a
      // 1ae: goto 1b1
      // 1b1: goto 105
      // 1b4: astore 7
      // 1b6: goto 1b9
      // 1b9: aload 9
      // 1bb: bipush 0
      // 1bc: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.setCount (I)V
      // 1bf: aload 1
      // 1c0: aload 6
      // 1c2: aload 7
      // 1c4: invokevirtual com/preemptive/dasho/support/collections/MultiValueMap.add (Ljava/lang/String;Ljava/lang/Object;)V
      // 1c7: goto 0a1
      // 1ca: aload 1
      // 1cb: goto 1ce
      // 1ce: aload 9
      // 1d0: aload 2
      // 1d1: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.decodeAsString (Ljava/nio/charset/Charset;)Ljava/lang/String;
      // 1d4: ldc ""
      // 1d6: invokevirtual com/preemptive/dasho/support/collections/MultiValueMap.add (Ljava/lang/String;Ljava/lang/Object;)V
      // 1d9: goto 0a1
      // 1dc: aload 9
      // 1de: goto 1e1
      // 1e1: invokevirtual com/preemptive/dasho/support/io/ExposedByteArrayOutputStream.size ()I
      // 1e4: istore 10
      // 1e6: iload 10
      // 1e8: ifne 0ad
      // 1eb: ldc ""
      // 1ed: goto 0b3
      // 1f0: aload 5
      // 1f2: monitorexit
      // 1f3: goto 264
      // 1f6: astore 12
      // 1f8: goto 1fb
      // 1fb: aload 10
      // 1fd: aload 12
      // 1ff: invokevirtual java/lang/Throwable.addSuppressed (Ljava/lang/Throwable;)V
      // 202: goto 20f
      // 205: aconst_null
      // 206: goto 209
      // 209: astore 7
      // 20b: bipush 0
      // 20c: goto 011
      // 20f: aload 10
      // 211: athrow
      // 212: getstatic java/nio/charset/StandardCharsets.ISO_8859_1 Ljava/nio/charset/Charset;
      // 215: aload 2
      // 216: invokevirtual java/nio/charset/Charset.equals (Ljava/lang/Object;)Z
      // 219: ifeq 23c
      // 21c: aload 0
      // 21d: aload 1
      // 21e: iload 3
      // 21f: iload 4
      // 221: invokestatic org/eclipse/jetty/util/UrlEncoded.decodeIso88591 (Ljava/io/InputStream;Lcom/preemptive/dasho/support/collections/MultiValueMap;II)V
      // 224: return
      // 225: aload 14
      // 227: athrow
      // 228: astore 14
      // 22a: goto 22d
      // 22d: aload 5
      // 22f: monitorexit
      // 230: goto 225
      // 233: aload 0
      // 234: aload 1
      // 235: iload 3
      // 236: iload 4
      // 238: invokestatic org/eclipse/jetty/util/UrlEncoded.decodeUtf16 (Ljava/io/InputStream;Lcom/preemptive/dasho/support/collections/MultiValueMap;II)V
      // 23b: return
      // 23c: getstatic java/nio/charset/StandardCharsets.UTF_16 Ljava/nio/charset/Charset;
      // 23f: aload 2
      // 240: invokevirtual java/nio/charset/Charset.equals (Ljava/lang/Object;)Z
      // 243: ifeq 249
      // 246: goto 233
      // 249: aload 1
      // 24a: dup
      // 24b: astore 5
      // 24d: monitorenter
      // 24e: goto 00b
      // 251: getstatic java/nio/charset/StandardCharsets.UTF_8 Ljava/nio/charset/Charset;
      // 254: aload 2
      // 255: invokevirtual java/nio/charset/Charset.equals (Ljava/lang/Object;)Z
      // 258: ifeq 212
      // 25b: aload 0
      // 25c: aload 1
      // 25d: iload 3
      // 25e: iload 4
      // 260: invokestatic org/eclipse/jetty/util/UrlEncoded.decodeUtf8 (Ljava/io/InputStream;Lcom/preemptive/dasho/support/collections/MultiValueMap;II)V
      // 263: return
      // 264: return
   }
    private static void checkKeyLimit(MultiValueMap<String> param0, int param1) {
        int v2 = param0.size();
        if (param1 >= 0 && v2 > param1) {
            throw new IllegalStateException(String.format("Form with too many keys [%d > %d]", v2, param1));
        }
    }

    private static void checkLength(int param0, int param1) {
        if (param1 >= 0 && param0 > param1) {
            throw new IllegalStateException("Form is larger than max length " + param1);
        }
    }

   public static String encode(String param0, int param1, int param2, Charset param3) {
      if (param3 != null && !StandardCharsets.UTF_8.equals(param3)) {
         StringBuffer var10 = null;

         for (int var11 = 0; var11 < param2; var11++) {
            int var12 = param0.charAt(param1 + var11);
            if (var12 >= 0 && var12 <= 255) {
               if (var12 == '+') {
                  if (var10 == null) {
                     var10 = new StringBuffer(param2);
                     var10.append(param0, param1, param1 + var11);
                  }

                  var10.append(' ');
               } else if (var12 != '%') {
                  if (var10 != null) {
                     var10.append((char)var12);
                  }
               } else {
                  if (var10 == null) {
                     var10 = new StringBuffer(param2);
                     var10.append(param0, param1, param1 + var11);
                  }

                  byte[] var13 = new byte[param2];

                  int var14;
                  for (var14 = 0; var12 >= 0 && var12 <= 255; var12 = param0.charAt(param1 + var11)) {
                     if (var12 == '%') {
                        if (var11 + 2 < param2) {
                           int v9 = param1 + var11 + 1;
                           var11 += 3;
                           var13[var14] = (byte)TypeNameHelper.hashName(param0, v9, 2, 16);
                           var14++;
                        } else {
                           var13[var14++] = 63;
                           var11 = param2;
                        }
                     } else if (var12 == '+') {
                        var13[var14++] = 32;
                        var11++;
                     } else {
                        var13[var14++] = (byte)var12;
                        var11++;
                     }

                     if (var11 >= param2) {
                        break;
                     }
                  }

                  var11 += -1;
                  var10.append(new String(var13, 0, var14, param3));
               }
            } else if (var10 == null) {
               var10 = new StringBuffer(param2);
               var10.append(param0, param1, param1 + var11 + 1);
            } else {
               var10.append((char)var12);
            }
         }

         if (var10 != null) {
            return var10.toString();
         } else {
            return param1 == 0 && param0.length() == param2 ? param0 : param0.substring(param1, param1 + param2);
         }
      } else {
         StringBufferWriter v4 = null;

         for (int v5 = 0; v5 < param2; v5++) {
            int v6 = param0.charAt(param1 + v5);
            if (v6 >= 0 && v6 <= 255) {
               if (v6 == '+') {
                  if (v4 == null) {
                     v4 = new StringBufferWriter(param2);
                     v4.getBuffer().append(param0, param1, param1 + v5);
                  }

                  v4.getBuffer().append(' ');
               } else if (v6 == '%') {
                  if (v4 == null) {
                     v4 = new StringBufferWriter(param2);
                     v4.getBuffer().append(param0, param1, param1 + v5);
                  }

                  if (v5 + 2 < param2) {
                     int v7 = param1 + v5 + 1;
                     v5 += 2;
                     int v8 = (byte)TypeNameHelper.hashName(param0, v7, 2, 16);
                     v4.writeByte((byte)v8);
                  } else {
                     v4.getBuffer().append('\ufffd');
                     v5 = param2;
                  }
               } else if (v4 != null) {
                  v4.getBuffer().append(v6);
               }
            } else if (v4 == null) {
               v4 = new StringBufferWriter(param2);
               v4.getBuffer().append(param0, param1, param1 + v5 + 1);
            } else {
               v4.getBuffer().append(v6);
            }
         }

         if (v4 != null) {
            return v4.toString();
         } else {
            return param1 == 0 && param0.length() == param2 ? param0 : param0.substring(param1, param1 + param2);
         }
      }
   }

    private static char toChar(int param0, int param1) {
        char c;
        try {
            c = (char)((TypeNameHelper.byteToChar(param0) << 4) + TypeNameHelper.byteToChar(param1));
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalArgumentException("Not valid encoding '%" + (char)param0 + (char)param1 + "'");
        }
        return c;
    }

    private static byte toByte(char param0, char param1) {
        byte by;
        try {
            by = (byte)((TypeNameHelper.charToByte(param0) << 4) + TypeNameHelper.charToByte(param1));
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalArgumentException("Not valid encoding '%" + param0 + param1 + "'");
        }
        return by;
    }

    @Override
    public Object clone() {
        return new UrlEncoded(this);
    }

    static {
        Charset v1;
        LOG = ResourceLoader.getLogger(UrlEncoded.class);
        try {
            String v0 = System.getProperty("org.eclipse.jetty.util.UrlEncoding.charset");
            v1 = v0 == null ? StandardCharsets.UTF_8 : Charset.forName(v0);
        }
        catch (Exception v0) {
            LOG.debug(v0);
            v1 = StandardCharsets.UTF_8;
        }
        DEFAULT_CHARSET = v1;
    }
}

