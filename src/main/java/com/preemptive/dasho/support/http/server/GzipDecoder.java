package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.io.ByteBufferPool;
import com.preemptive.dasho.support.io.ByteBufferUtil;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.Inflater;
import java.util.zip.ZipException;
import org.eclipse.jetty.util.component.Destroyable;
import java.util.zip.DataFormatException;

public class GzipDecoder
implements Destroyable {
    private final List<ByteBuffer> inputBuffers = new ArrayList<ByteBuffer>();
    private final Inflater inflater = new Inflater(true);
    private final ByteBufferPool bufferPool;
    private final int bufferSize;
    private GzipHeaderField headerState;
    private int crc;
    private long crcValue;
    private byte flags;
    private ByteBuffer pendingBuffer;

    public GzipDecoder() {
        this(null, 2048);
    }

    public GzipDecoder(ByteBufferPool param1, int param2) {
        this.bufferSize = param2;
        this.bufferPool = param1;
        this.reset();
    }

    public boolean addInput(ByteBuffer param1) {
        if (this.pendingBuffer == null) {
            this.pendingBuffer = param1;
            return false;
        }
        if (ByteBufferUtil.hashCode(this.pendingBuffer) >= param1.remaining()) {
            ByteBufferUtil.contentEqualsRelative(this.pendingBuffer, param1);
            this.queueBuffer(param1);
            return false;
        }
        this.inputBuffers.add(this.pendingBuffer);
        this.pendingBuffer = param1;
        return false;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void complete(ByteBuffer param1) {
      ByteBuffer v2 = null;

      try {
         label440:
         while (true) {
            switch (this.headerState) {
               case INITIAL:
                  this.headerState = GzipDecoder.GzipHeaderField.aField2;
                  break;
               case FLAGS:
                  if ((this.flags & 4) == 4) {
                     this.headerState = GzipDecoder.GzipHeaderField.EXTRA_LENGTH;
                     this.crc = 0;
                     this.crcValue = 0L;
                  } else if ((this.flags & 8) == 8) {
                     this.headerState = GzipDecoder.GzipHeaderField.NAME;
                  } else if ((this.flags & 16) == 16) {
                     this.headerState = GzipDecoder.GzipHeaderField.COMMENT;
                  } else {
                     if ((this.flags & 2) != 2) {
                        this.headerState = GzipDecoder.GzipHeaderField.DATA;
                        continue;
                     }

                     this.headerState = GzipDecoder.GzipHeaderField.HCRC;
                     this.crc = 0;
                     this.crcValue = 0L;
                  }
                  break;
               case DATA:
                  while (true) {
                     if (v2 == null) {
                        v2 = this.newBuffer(this.bufferSize);
                     }

                     try {
                        var v3 = this.inflater.inflate(v2.array(), v2.arrayOffset(), v2.capacity());
                        ((Buffer)v2).limit(v3);
                     } catch (DataFormatException var8) {
                        throw new ZipException(var8.getMessage());
                     }

                     if (v2.hasRemaining()) {
                        var var11 = v2;
                        v2 = null;
                        if (this.addInput(var11)) {
                           return;
                        }
                     } else if (this.inflater.needsInput()) {
                        if (!param1.hasRemaining()) {
                           return;
                        }

                        if (param1.hasArray()) {
                           this.inflater.setInput(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining());
                           ((Buffer)param1).position(param1.limit());
                        } else {
                           var var12 = new byte[param1.remaining()];
                           param1.get(var12);
                           this.inflater.setInput(var12);
                        }
                     } else if (this.inflater.finished()) {
                        var var13 = this.inflater.getRemaining();
                        ((Buffer)param1).position(param1.limit() - var13);
                        this.headerState = GzipDecoder.GzipHeaderField.CRC;
                        this.crc = 0;
                        this.crcValue = 0L;
                        continue label440;
                     }
                  }
            }

            if (!param1.hasRemaining()) {
               return;
            }

            var var14 = param1.get();
            switch (this.headerState) {
               case aField2:
                  this.crcValue = this.crcValue + ((var14 & 255) << 8 * this.crc);
                  this.crc++;
                  if (this.crc == 2) {
                     if (this.crcValue != 35615L) {
                        throw new ZipException("Invalid gzip bytes");
                     }

                     this.headerState = GzipDecoder.GzipHeaderField.aField;
                  }
                  break;
               case aField:
                  if ((var14 & 255) != 8) {
                     throw new ZipException("Invalid gzip compression method");
                  }

                  this.headerState = GzipDecoder.GzipHeaderField.FLG;
                  break;
               case FLG:
                  this.flags = var14;
                  this.headerState = GzipDecoder.GzipHeaderField.MTIME;
                  this.crc = 0;
                  this.crcValue = 0L;
                  break;
               case MTIME:
                  this.crc++;
                  if (this.crc == 4) {
                     this.headerState = GzipDecoder.GzipHeaderField.XFL;
                  }
                  break;
               case XFL:
                  this.headerState = GzipDecoder.GzipHeaderField.aField3;
                  break;
               case aField3:
                  this.headerState = GzipDecoder.GzipHeaderField.FLAGS;
                  break;
               case EXTRA_LENGTH:
                  this.crcValue = this.crcValue + ((var14 & 255) << 8 * this.crc);
                  this.crc++;
                  if (this.crc == 2) {
                     this.headerState = GzipDecoder.GzipHeaderField.EXTRA;
                  }
                  break;
               case EXTRA:
                  this.crcValue--;
                  if (this.crcValue == 0L) {
                     this.flags &= -5;
                     this.headerState = GzipDecoder.GzipHeaderField.FLAGS;
                  }
                  break;
               case NAME:
                  if (var14 == 0) {
                     this.flags &= -9;
                     this.headerState = GzipDecoder.GzipHeaderField.FLAGS;
                  }
                  break;
               case COMMENT:
                  if (var14 == 0) {
                     this.flags &= -17;
                     this.headerState = GzipDecoder.GzipHeaderField.FLAGS;
                  }
                  break;
               case HCRC:
                  this.crc++;
                  if (this.crc == 2) {
                     this.flags &= -3;
                     this.headerState = GzipDecoder.GzipHeaderField.FLAGS;
                  }
                  break;
               case CRC:
                  this.crcValue = this.crcValue + ((var14 & 255) << 8 * this.crc);
                  this.crc++;
                  if (this.crc == 4) {
                     this.headerState = GzipDecoder.GzipHeaderField.ISIZE;
                     this.crc = 0;
                     this.crcValue = 0L;
                  }
                  break;
               case ISIZE:
                  this.crcValue = this.crcValue | (var14 & 255L) << 8 * this.crc;
                  this.crc++;
                  if (this.crc != 4) {
                     break;
                  }

                  if (this.crcValue != (this.inflater.getBytesWritten() & 4294967295L)) {
                     throw new ZipException("Invalid input size");
                  }

                  this.reset();
                  return;
               default:
                  throw new ZipException();
            }
         }
      } catch (ZipException var9) {
         throw new RuntimeException(var9);
      } finally {
         if (v2 != null) {
            this.queueBuffer(v2);
         }
      }
   }

    private final void reset() {
        this.inflater.reset();
        this.headerState = GzipHeaderField.INITIAL;
        this.crc = 0;
        this.crcValue = 0L;
        this.flags = 0;
    }

    @Override
    public void destroy() {
        this.inflater.end();
    }

    public ByteBuffer newBuffer(int param1) {
        ByteBuffer byteBuffer;
        if (this.bufferPool == null) {
            byteBuffer = ByteBufferUtil.allocate(param1);
            return byteBuffer;
        }
        byteBuffer = this.bufferPool.acquire(param1, false);
        return byteBuffer;
    }

    public void queueBuffer(ByteBuffer param1) {
        if (this.bufferPool != null && !ByteBufferUtil.hasRemaining(param1)) {
            this.bufferPool.release(param1);
        }
    }

    private static enum GzipHeaderField {
        INITIAL,
        aField2,
        aField,
        FLG,
        MTIME,
        XFL,
        aField3,
        FLAGS,
        EXTRA_LENGTH,
        EXTRA,
        NAME,
        COMMENT,
        HCRC,
        DATA,
        CRC,
        ISIZE;

    }
}
