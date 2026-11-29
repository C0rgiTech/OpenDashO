package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.CharArrayTrieMap;
import com.preemptive.dasho.HeaderMap;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.HttpStatus;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResponseContent;
import com.preemptive.dasho.StringCache;
import com.preemptive.dasho.TokenTable;
import com.preemptive.dasho.ZipExtraField;
import java.io.IOException;
import java.lang.invoke.LambdaMetafactory;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eclipse.jetty.http.HttpHeader;

public class HttpMessageGenerator {
    private static final Logger LOG;
    public static final boolean DEBUG;
    private static final byte[] CRLF;
    public static final ResponseContent.FileContent HTTP_1_1;
    public static final ResponseContent.FileContent HTTP_1_0;
    public static final ResponseContent.FileContent HTTP_2;
    private GeneratorState state = GeneratorState.START;
    private TokenTable.ContentState endOfContent = TokenTable.ContentState.UNKNOWN_CONTENT;
    private long contentLength = 0L;
    private boolean bufferPrepared = false;
    private Boolean persistent = null;
    private Supplier<MutableHttpFields> infoSupplier = null;
    private final int contentPrepared;
    private static final HeaderMap<Boolean> reasonBuffer;
    private boolean needFirst = false;
    private static final byte[] CHUNKED_BYTE;
    private static final byte[] CONTENT_LENGTH_BYTE;
    private static final byte[] TRANSFER_ENCODING_BYTE;
    private static final byte[] CHUNKED_BYTES;
    private static final byte[] END_CHUNK_BYTES;
    private static final byte[] LAST_CHUNK_BYTES;
    private static final byte[][] CHUNK_SIZE_BYTES;
    private static final HttpFieldBytes[] fieldBuffers;

    public static void setMethodName(String param0) {
        CHUNK_SIZE_BYTES[1] = StringCache.decodeHex("Server: " + param0 + "\r\n");
        CHUNK_SIZE_BYTES[2] = StringCache.decodeHex("X-Powered-By: " + param0 + "\r\n");
        CHUNK_SIZE_BYTES[3] = StringCache.decodeHex("Server: " + param0 + "\r\nX-Powered-By: " + param0 + "\r\n");
    }

    public HttpMessageGenerator() {
        this(false, false);
    }

    public HttpMessageGenerator(boolean param1, boolean param2) {
        this.contentPrepared = (param1 ? 1 : 0) | (param2 ? 2 : 0);
    }

    public void reset() {
        this.state = GeneratorState.START;
        this.endOfContent = TokenTable.ContentState.UNKNOWN_CONTENT;
        this.bufferPrepared = false;
        this.persistent = null;
        this.contentLength = 0L;
        this.needFirst = false;
        this.infoSupplier = null;
    }

    public GeneratorState getState() {
        return this.state;
    }

    public boolean isIdle() {
        if (this.state != GeneratorState.END) return false;
        return true;
    }

    public boolean isCommitted() {
        if (this.endOfContent != TokenTable.ContentState.CHUNKED_CONTENT) return false;
        return true;
    }

    public boolean isComplete() {
        return this.bufferPrepared;
    }

    public void setComplete(boolean param1) {
        this.persistent = param1;
    }

    public boolean isStart() {
        return Boolean.TRUE.equals(this.persistent);
    }

    private final GenerateResult generateRequest(ByteBuffer param1, ByteBuffer param2, boolean param3) {
        GenerateResult generateResult;
        int v4 = ByteBufferUtil.toInt(param2);
        if (v4 > 0) {
            if (this.isCommitted()) {
                if (param1 == null) {
                    return GenerateResult.NEED_CHUNK;
                }
                ByteBufferUtil.clear(param1);
                this.writeStatus(param1, v4);
                ByteBufferUtil.position(param1, 0);
            }
            this.contentLength += (long)v4;
        }
        if (param3) {
            GenerateResult generateResult2;
            this.state = GeneratorState.COMPLETING;
            if (v4 <= 0) {
                generateResult2 = GenerateResult.CONTINUE;
                return generateResult2;
            }
            generateResult2 = GenerateResult.FLUSH;
            return generateResult2;
        }
        if (v4 <= 0) {
            generateResult = GenerateResult.DONE;
            return generateResult;
        }
        generateResult = GenerateResult.FLUSH;
        return generateResult;
    }

    private final GenerateResult generateResponse(ByteBuffer param1, ByteBuffer param2) {
        GenerateResult generateResult;
        if (ByteBufferUtil.isEmpty(param2)) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("discarding content in COMPLETING", new Object[0]);
            }
            ByteBufferUtil.rewind(param2);
        }
        if (this.isCommitted()) {
            if (this.infoSupplier != null) {
                if (param1 == null) return GenerateResult.NEED_CHUNK_TRAILER;
                if (param1.capacity() <= 12) {
                    return GenerateResult.NEED_CHUNK_TRAILER;
                }
                MutableHttpFields v3 = this.infoSupplier.get();
                if (v3 != null) {
                    ByteBufferUtil.clear(param1);
                    this.writeField(param1, v3);
                    ByteBufferUtil.position(param1, 0);
                    this.endOfContent = TokenTable.ContentState.UNKNOWN_CONTENT;
                    return GenerateResult.FLUSH;
                }
            }
            if (param1 == null) {
                return GenerateResult.NEED_CHUNK;
            }
            ByteBufferUtil.clear(param1);
            this.writeStatus(param1, 0);
            ByteBufferUtil.position(param1, 0);
            this.endOfContent = TokenTable.ContentState.UNKNOWN_CONTENT;
            return GenerateResult.FLUSH;
        }
        this.state = GeneratorState.END;
        if (!Boolean.TRUE.equals(this.persistent)) {
            generateResult = GenerateResult.SHUTDOWN_OUT;
            return generateResult;
        }
        generateResult = GenerateResult.DONE;
        return generateResult;
    }

    public GenerateResult generateWithField(ResponseContent.FileContent param1, boolean param2, ByteBuffer param3, ByteBuffer param4, ByteBuffer param5, boolean param6) throws IOException {
        switch (this.state) {
            case START: {
                if (param1 == null) {
                    return GenerateResult.NEED_INFO;
                }
                HttpVersion v7 = param1.getFrame();
                if (v7 == null) {
                    throw new HttpException(500, "No version");
                }
                if (v7 == HttpVersion.HTTP_0_9) {
                    this.persistent = false;
                    this.endOfContent = TokenTable.ContentState.EOF_CONTENT;
                    if (ByteBufferUtil.isEmpty(param5)) {
                        this.contentLength += (long)param5.remaining();
                    }
                    this.state = param6 ? GeneratorState.COMPLETING : GeneratorState.COMMITTED;
                    return GenerateResult.FLUSH;
                }
                if (param3 == null) {
                    return GenerateResult.NEED_HEADER;
                }
                int v8 = ByteBufferUtil.remaining(param3);
                try {
                    this.writeVersion(param1, param3);
                    int v9 = param1.getFileSize();
                    if (v9 >= 100 && v9 < 200) {
                        this.bufferPrepared = true;
                        if (v9 != 101) {
                            param3.put(TokenTable.CLASS_TABLE);
                            this.state = GeneratorState.COMPLETING_1XX;
                            return GenerateResult.FLUSH;
                        }
                    } else if (v9 == 204 || v9 == 304) {
                        this.bufferPrepared = true;
                    }
                    this.writeRequestLine(param1, param3, param5, param6);
                    int v10 = ByteBufferUtil.toInt(param5);
                    if (v10 > 0) {
                        this.contentLength += (long)v10;
                        if (this.isCommitted() && !param2) {
                            this.writeStatus(param3, v10);
                        }
                    }
                    this.state = param6 ? GeneratorState.COMPLETING : GeneratorState.COMMITTED;
                } catch (HttpException v11) {
                    throw v11;
                } catch (BufferOverflowException v12) {
                    LOG.fatal(v12);
                    return GenerateResult.HEADER_OVERFLOW;
                } catch (Exception v13) {
                    throw new HttpException(500, v13.getMessage(), v13);
                } finally {
                    ByteBufferUtil.position(param3, v8);
                }
                return GenerateResult.FLUSH;
            }
            case COMMITTED: {
                return this.generateRequest(param4, param5, param6);
            }
            case COMPLETING: {
                return this.generateResponse(param4, param5);
            }
            case END: {
                if (!ByteBufferUtil.isEmpty(param5)) {
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("discarding content in COMPLETING", new Object[0]);
                    }
                    ByteBufferUtil.rewind(param5);
                }
                return GenerateResult.DONE;
            }
            case COMPLETING_1XX: {
                this.reset();
                return GenerateResult.DONE;
            }
            default: {
                throw new IllegalStateException();
            }
        }
    }

   private final void writeStatus(ByteBuffer param1, int param2) {
      if (this.needFirst) {
         ByteBufferUtil.skipBytes(param1);
      }

      if (param2 > 0) {
         ByteBufferUtil.putInt(param1, param2);
         ByteBufferUtil.skipBytes(param1);
         this.needFirst = true;
      } else {
         param1.put(CONTENT_LENGTH_BYTE);
         this.needFirst = false;
      }
   }

    private final void writeField(ByteBuffer param1, MutableHttpFields param2) {
        if (this.needFirst) {
            ByteBufferUtil.skipBytes(param1);
        }
        param1.put(CHUNKED_BYTE);
        int v3 = param2.size();
        int v4 = 0;
        while (true) {
            if (v4 >= v3) {
                ByteBufferUtil.skipBytes(param1);
                return;
            }
            HttpFieldHeader v5 = param2.getFieldByIndex(v4);
            HttpMessageGenerator.writeReason(v5, param1);
            ++v4;
        }
    }

    private final void writeVersion(ResponseContent.FileContent param1, ByteBuffer param2) {
        int v3 = param1.getFileSize();
        HttpFieldBytes v4 = v3 < fieldBuffers.length ? fieldBuffers[v3] : null;
        String v5 = param1.getFileName();
        if (v4 == null) {
            param2.put(END_CHUNK_BYTES);
            param2.put((byte)(48 + v3 / 100));
            param2.put((byte)(48 + v3 % 100 / 10));
            param2.put((byte)(48 + v3 % 10));
            param2.put((byte)32);
            if (v5 == null) {
                param2.put((byte)(48 + v3 / 100));
                param2.put((byte)(48 + v3 % 100 / 10));
                param2.put((byte)(48 + v3 % 10));
            } else {
                param2.put(this.encodeUtf8(v5));
            }
        } else {
            if (v5 == null) {
                param2.put(v4.extraBytes);
                return;
            }
            param2.put(v4.valueBytes);
            param2.put(this.encodeUtf8(v5));
            param2.put(TokenTable.CLASS_TABLE);
            return;
        }
        param2.put(TokenTable.CLASS_TABLE);
    }

    private final byte[] encodeUtf8(String param1) {
        if (param1.length() > 1024) {
            param1 = param1.substring(0, 1024);
        }
        byte[] v2 = StringCache.decodeHex(param1);
        int v3 = v2.length;
        while (true) {
            int n = v3;
            v3 += -1;
            if (n <= 0) {
                return v2;
            }
            if (v2[v3] != 13 && v2[v3] != 10) continue;
            v2[v3] = 63;
        }
    }

   private final void writeRequestLine(ResponseContent param1, ByteBuffer param2, ByteBuffer param3, boolean param4) {
      var v5 = param1 instanceof ResponseContent.StreamContent ? (ResponseContent.StreamContent)param1 : null;
      var v6 = param1 instanceof ResponseContent.FileContent ? (ResponseContent.FileContent)param1 : null;
      if (LOG.isDebugEnabled()) {
         LOG.debug("generateHeaders {} last={} content={}", param1, param4, ByteBufferUtil.toAsciiString(param3));
         LOG.debug(param1.getByteBufferPool().toString());
      }

      int v7 = this.contentPrepared;
      HttpFieldHeader v8 = null;
      boolean v9 = param1.getFrame() == HttpVersion.HTTP_1_1;
      boolean v10 = false;
      this.infoSupplier = v9 ? param1.getByteBufferPoolSupplier() : null;
      boolean v11 = this.infoSupplier != null;
      boolean v12 = false;
      long v13 = param1.getContentLength();
      boolean v15 = false;
      var v16 = param1.getByteBufferPool();
      if (v16 != null) {
         int v17 = v16.size();

         for (int v18 = 0; v18 < v17; v18++) {
            HttpFieldHeader v19 = v16.getFieldByIndex(v18);
            var v20 = v19.getHeader();
            if (v20 == null) {
               writeReason(v19, param2);
            } else {
               switch (v20) {
                  case CONTENT_LENGTH:
                     if (v13 < 0L) {
                        v13 = v19.getLongValue();
                     } else if (v13 != v19.getLongValue()) {
                        throw new HttpException(500, String.format("Incorrect Content-Length %d!=%d", v13, v19.getLongValue()));
                     }

                     v15 = true;
                     break;
                  case CONTENT_TYPE:
                     v12 = true;
                     writeReason(v19, param2);
                     break;
                  case TRANSFER_ENCODING:
                     if (v9) {
                        v8 = v19;
                        v11 = v19.containsValue(HttpHeaderValue.CHUNKED.asString());
                     }
                     break;
                  case CONNECTION:
                     boolean v21 = v19.containsValue(HttpHeaderValue.KEEP_ALIVE.asString());
                     if (v21 && param1.getFrame() == HttpVersion.HTTP_1_0 && this.persistent == null) {
                        this.persistent = true;
                     }

                     if (v19.containsValue(HttpHeaderValue.CLOSE.asString())) {
                        v10 = true;
                        this.persistent = false;
                     }

                     if (v21 && Boolean.FALSE.equals(this.persistent)) {
                        v19 = new HttpFieldHeader(
                           HttpHeader.CONNECTION,
                           Stream.of(v19.getValues()).filter(param0 -> !HttpHeaderValue.KEEP_ALIVE.checkBoolean(param0)).collect(Collectors.joining(", "))
                        );
                     }

                     writeReason(v19, param2);
                     break;
                  case SERVER:
                     v7 &= -2;
                     writeReason(v19, param2);
                     break;
                  default:
                     writeReason(v19, param2);
               }
            }
         }
      }

      if (param4 && v13 < 0L && this.infoSupplier == null) {
         v13 = this.contentLength + ByteBufferUtil.toInt(param3);
      }

      boolean var22 = v5 != null && Boolean.TRUE.equals(reasonBuffer.getFirst(v5.getContentType()));
      boolean var23 = var22 || v12 || v11;
      boolean var24 = v5 != null && v13 <= 0L && !var23;
      if (this.persistent == null) {
         this.persistent = v9 || v5 != null && HttpMethodName.PATCH.matchesIgnoreCase(v5.getContentType());
      }

      if (!this.bufferPrepared && !var24) {
         if (!v9 || !v11 && (v13 >= 0L || !this.persistent && !var22)) {
            if (v13 < 0L || v5 == null && !this.persistent) {
               if (v6 == null) {
                  throw new HttpException(500, "Unknown content length for request");
               }

               this.endOfContent = TokenTable.ContentState.EOF_CONTENT;
               this.persistent = false;
               if (v13 >= 0L && (v13 > 0L || var23 || v15)) {
                  writeLong(param2, v13);
               }

               if (v9 && !v10) {
                  param2.put(CHUNKED_BYTES);
               }
            } else {
               this.endOfContent = TokenTable.ContentState.CONTENT_LENGTH;
               writeLong(param2, v13);
            }
         } else {
            this.endOfContent = TokenTable.ContentState.CHUNKED_CONTENT;
            if (v8 == null) {
               param2.put(LAST_CHUNK_BYTES);
            } else if (v8.toString().endsWith(HttpHeaderValue.CHUNKED.toString())) {
               writeReason(v8, param2);
               v8 = null;
            } else {
               if (v11) {
                  throw new HttpException(500, "Bad Transfer-Encoding");
               }

               writeReason(new HttpFieldHeader(HttpHeader.TRANSFER_ENCODING, v8.getName() + ",chunked"), param2);
               v8 = null;
            }
         }
      } else {
         this.endOfContent = TokenTable.ContentState.NO_CONTENT;
         if (this.contentLength > 0L) {
            throw new HttpException(500, "Content for no content response");
         }

         if (v15) {
            if (v6 != null && v6.getFileSize() == 304) {
               writeLong(param2, v13);
            } else if (v13 > 0L) {
               if (this.contentLength != 0L || !param4) {
                  throw new HttpException(500, "Content for no content response");
               }

               param3.clear();
            }
         }
      }

      if (LOG.isDebugEnabled()) {
         LOG.debug(this.endOfContent.toString());
      }

      if (v8 != null) {
         if (v11) {
            var var25 = v8.getName();
            int var27 = var25.lastIndexOf(44);
            if (var27 > 0 && var25.lastIndexOf(HttpHeaderValue.CHUNKED.toString(), var27) > var27) {
               writeReason(new HttpFieldHeader(HttpHeader.TRANSFER_ENCODING, var25.substring(0, var27).trim()), param2);
            }
         } else {
            writeReason(v8, param2);
         }
      }

      var var26 = v6 != null ? v6.getFileSize() : -1;
      if (var26 > 199) {
         param2.put(CHUNK_SIZE_BYTES[v7]);
      }

      param2.put(TokenTable.CLASS_TABLE);
   }

    private static void writeLong(ByteBuffer param0, long param1) {
        if (param1 == 0L) {
            param0.put(TRANSFER_ENCODING_BYTE);
        } else {
            param0.put(HttpHeader.CONTENT_LENGTH.getBytesWithColon());
            ByteBufferUtil.putLong(param0, param1);
            param0.put(TokenTable.CLASS_TABLE);
        }
    }

    public String toString() {
        return String.format("%s@%x{s=%s}", new Object[]{this.getClass().getSimpleName(), this.hashCode(), this.state});
    }

   private static void writeMethod(String param0, ByteBuffer param1) {
      int v2 = param0.length();

      for (int v3 = 0; v3 < v2; v3++) {
         int v4 = param0.charAt(v3);
         if (v4 >= 0 && v4 <= 255 && v4 != '\r' && v4 != '\n' && v4 != ':') {
            param1.put((byte)(255 & v4));
         } else {
            param1.put((byte)63);
         }
      }
   }

   private static void writeUri(String param0, ByteBuffer param1) {
      int v2 = param0.length();

      for (int v3 = 0; v3 < v2; v3++) {
         int v4 = param0.charAt(v3);
         if (v4 >= 0 && v4 <= 255 && v4 != '\r' && v4 != '\n') {
            param1.put((byte)(255 & v4));
         } else {
            param1.put((byte)32);
         }
      }
   }

   public static void writeReason(HttpFieldHeader param0, ByteBuffer param1) {
      if (param0 instanceof ZipExtraField) {
         ((ZipExtraField)param0).writeHeader(param1, HttpVersion.HTTP_1_0);
      } else {
         var v2 = param0.getHeader();
         if (v2 != null) {
            param1.put(v2.getBytesWithColon());
            writeUri(param0.getName(), param1);
         } else {
            writeMethod(param0.getValue(), param1);
            param1.put(CRLF);
            writeUri(param0.getName(), param1);
         }

         ByteBufferUtil.skipBytes(param1);
      }
   }

    private static /* synthetic */ boolean hasHeader(String param0) {
        if (HttpHeaderValue.KEEP_ALIVE.checkBoolean(param0)) return false;
        return true;
    }

    static {
        LOG = ResourceLoader.getLogger(HttpMessageGenerator.class);
        DEBUG = false;
        CRLF = new byte[]{58, 32};
        HTTP_1_1 = new ResponseContent.FileContent(HttpVersion.HTTP_1_1, 100, null, null, -1L);
        HTTP_1_0 = new ResponseContent.FileContent(HttpVersion.HTTP_1_1, 102, null, null, -1L);
        HTTP_2 = new ResponseContent.FileContent(HttpVersion.HTTP_1_1, 500, null, new MutableHttpFields(){
            {
                this.addValue(HttpHeader.CONNECTION, HttpHeaderValue.CLOSE.asString());
            }
        }, 0L);
        reasonBuffer = new CharArrayTrieMap<Boolean>(8);
        reasonBuffer.put(HttpMethodName.SUBSCRIBE.getHttpName(), Boolean.TRUE);
        reasonBuffer.put(HttpMethodName.SEARCH.getHttpName(), Boolean.TRUE);
        CHUNKED_BYTE = new byte[]{48, 13, 10};
        CONTENT_LENGTH_BYTE = new byte[]{48, 13, 10, 13, 10};
        TRANSFER_ENCODING_BYTE = StringCache.decodeHex("Content-Length: 0\r\n");
        CHUNKED_BYTES = StringCache.decodeHex("Connection: close\r\n");
        END_CHUNK_BYTES = StringCache.decodeHex((Object)HttpVersion.HTTP_1_1 + " ");
        LAST_CHUNK_BYTES = StringCache.decodeHex("Transfer-Encoding: chunked\r\n");
        CHUNK_SIZE_BYTES = new byte[][]{new byte[0], StringCache.decodeHex("Server: Jetty(9.x.x)\r\n"), StringCache.decodeHex("X-Powered-By: Jetty(9.x.x)\r\n"), StringCache.decodeHex("Server: Jetty(9.x.x)\r\nX-Powered-By: Jetty(9.x.x)\r\n")};
        fieldBuffers = new HttpFieldBytes[512];
        int v0 = HttpVersion.HTTP_1_1.toString().length();
        for (int v1 = 0; v1 < HttpMessageGenerator.fieldBuffers.length; ++v1) {
            HttpStatus.Status v2 = HttpStatus.getCode(v1);
            if (v2 != null) {
                String v3 = v2.getMessage();
                byte[] v4 = new byte[v0 + 5 + v3.length() + 2];
                HttpVersion.HTTP_1_1.toBuffer().get(v4, 0, v0);
                v4[v0] = 32;
                v4[v0 + 1] = (byte)(48 + v1 / 100);
                v4[v0 + 2] = (byte)(48 + v1 % 100 / 10);
                v4[v0 + 3] = (byte)(48 + v1 % 10);
                v4[v0 + 4] = 32;
                for (int v5 = 0; v5 < v3.length(); ++v5) {
                    v4[v0 + 5 + v5] = (byte)v3.charAt(v5);
                }
                v4[v0 + 5 + v3.length()] = 13;
                v4[v0 + 6 + v3.length()] = 10;
                HttpMessageGenerator.fieldBuffers[v1] = new HttpFieldBytes();
                HttpMessageGenerator.fieldBuffers[v1].valueBytes = Arrays.copyOfRange(v4, 0, v0 + 5);
                HttpMessageGenerator.fieldBuffers[v1].nameBytes = Arrays.copyOfRange(v4, v0 + 5, v4.length - 2);
                HttpMessageGenerator.fieldBuffers[v1].extraBytes = v4;
            }
        }
    }

    private static class HttpFieldBytes {
        public byte[] nameBytes;
        public byte[] valueBytes;
        public byte[] extraBytes;

        private HttpFieldBytes() {
        }

    }

    public static enum GenerateResult {
        NEED_CHUNK,
        NEED_INFO,
        NEED_HEADER,
        HEADER_OVERFLOW,
        NEED_CHUNK_TRAILER,
        FLUSH,
        CONTINUE,
        SHUTDOWN_OUT,
        DONE;

    }

    public static enum GeneratorState {
        START,
        COMMITTED,
        COMPLETING,
        COMPLETING_1XX,
        END;

    }
}

