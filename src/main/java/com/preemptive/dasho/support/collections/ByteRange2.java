package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.util.Enumeration;
import java.util.List;
import java.util.ArrayList;
import java.util.StringTokenizer;

public class ByteRange2 {
    private static final Logger LOG = ResourceLoader.getLogger(ByteRange2.class);
    private long begin;
    private long end;

    public ByteRange2(long param1, long param3) {
        this.begin = param1;
        this.end = param3;
    }

    public long getBegin() {
        return this.begin;
    }

    private final void setRange(ByteRange2 param1) {
        this.begin = Math.min(this.begin, param1.begin);
        this.end = Math.max(this.end, param1.end);
    }

    private final boolean equals(ByteRange2 param1) {
        if (param1.begin >= this.begin) {
            if (param1.begin <= this.end) return true;
        }
        if (param1.end >= this.begin) {
            if (param1.end <= this.end) return true;
        }
        if (param1.begin >= this.begin) return false;
        if (param1.end <= this.end) return false;
        return true;
    }

    public long getLength() {
        return this.end - this.begin + 1L;
    }

    public String formatRange(long param1) {
        StringBuilder v3 = new StringBuilder(40);
        v3.append("bytes ");
        v3.append(this.begin);
        v3.append('-');
        v3.append(this.end);
        v3.append("/");
        v3.append(param1);
        return v3.toString();
    }

    public int hashCode() {
        return (int)(this.begin ^ this.end);
    }

    public boolean equals(Object param1) {
        if (param1 == null) {
            return false;
        }
        if (!(param1 instanceof ByteRange2)) {
            return false;
        }
        if (((ByteRange2)param1).begin != this.begin) return false;
        if (((ByteRange2)param1).end != this.end) return false;
        return true;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(60);
        v1.append(this.begin);
        v1.append(":");
        v1.append(this.end);
        return v1.toString();
    }

    /*
     * Exception decompiling
     */
   public static List<ByteRange2> parseRanges(Enumeration<String> param0, long param1) {
      List<ByteRange2> v3 = null;
      long v4 = param1 - 1L;

      while (param0.hasMoreElements()) {
         var v6 = (String)param0.nextElement();
         StringTokenizer v7 = new StringTokenizer(v6, "=,", false);
         String v8 = null;

         try {
            while (v7.hasMoreTokens()) {
               try {
                  v8 = v7.nextToken().trim();
                  if (!"bytes".equals(v8)) {
                     long v9 = -1L;
                     long v11 = -1L;
                     int v13 = v8.indexOf(45);
                     if (v13 < 0 || v8.indexOf("-", v13 + 1) >= 0) {
                        LOG.debug2("Bad range format: {}", v8);
                        break;
                     }

                     if (v13 > 0) {
                        v9 = Long.parseLong(v8.substring(0, v13).trim());
                     }

                     if (v13 < v8.length() - 1) {
                        v11 = Long.parseLong(v8.substring(v13 + 1).trim());
                     }

                     if (v9 == -1L) {
                        if (v11 == -1L) {
                           LOG.debug2("Bad range format: {}", v8);
                           break;
                        }

                        if (v11 == 0L) {
                           continue;
                        }

                        v9 = Math.max(0L, param1 - v11);
                        v11 = v4;
                     } else {
                        if (v9 >= param1) {
                           continue;
                        }

                        if (v11 == -1L) {
                           v11 = v4;
                        } else if (v11 >= v4) {
                           v11 = v4;
                        }
                     }

                     if (v11 < v9) {
                        LOG.debug2("Bad range format: {}", v8);
                        break;
                     }

                     ByteRange2 v14 = new ByteRange2(v9, v11);
                     if (v3 == null) {
                        v3 = new ArrayList<ByteRange2>();
                     }

                     boolean v15 = false;
                     var v16 = v3.listIterator();

                     while (v16.hasNext()) {
                        var v17 = (ByteRange2)v16.next();
                        if (v14.equals(v17)) {
                           v15 = true;
                           v17.setRange(v14);

                           while (v16.hasNext()) {
                              var v18 = (ByteRange2)v16.next();
                              if (v18.equals(v17)) {
                                 v17.setRange(v18);
                                 v16.remove();
                              }
                           }
                        }
                     }

                     if (!v15) {
                        v3.add(v14);
                     }
                  }
               } catch (NumberFormatException var20) {
                  LOG.debug2("Bad range format: {}", v8);
                  LOG.fatal(var20);
               }
            }
         } catch (Exception var21) {
            LOG.debug2("Bad range format: {}", v8);
            LOG.fatal(var21);
         }
      }

      return v3;
   }

    public static String formatHeaderValue(long param0) {
        StringBuilder v2 = new StringBuilder(40);
        v2.append("bytes */");
        v2.append(param0);
        return v2.toString();
    }
}
