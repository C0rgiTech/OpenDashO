package com.preemptive.dasho.support.http;

import com.preemptive.dasho.android.dex.HashHelper;
import com.preemptive.dasho.support.collections.Iterables;
import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.text.Splitter;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Locale;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class InetAddresses {
    private static final Splitter IPV4_SPLITTER = Splitter.onChar('.').limit(4);
    private static final Splitter IPV6_SPLITTER = Splitter.onChar(':').limit(10);
    private static final Inet4Address LOOPBACK = (Inet4Address)InetAddresses.forString("127.0.0.1");
    private static final Inet4Address ANY_ADDRESS = (Inet4Address)InetAddresses.forString("0.0.0.0");

    public static InetAddress forString(String param0) {
        byte[] v1 = InetAddresses.textToNumericFormat(param0);
        if (v1 == null) {
            throw InetAddresses.formatIllegalArgument("'%s' is not an IP string literal.", param0);
        }
        return InetAddresses.fromBytes(v1);
    }

    @NullableDecl
   private static byte[] textToNumericFormat(String param0) {
      boolean v1 = false;
      boolean v2 = false;

      for (int v3 = 0; v3 < param0.length(); v3++) {
         int v4 = param0.charAt(v3);
         if (v4 == '.') {
            v2 = true;
         } else if (v4 == ':') {
            if (v2) {
               return null;
            }

            v1 = true;
         } else if (Character.digit(v4, 16) == -1) {
            return null;
         }
      }

      if (v1) {
         if (v2) {
            param0 = coerceIpv4Mapped(param0);
            if (param0 == null) {
               return null;
            }
         }

         return parseIpv6(param0);
      } else {
         return v2 ? parseIpv4(param0) : null;
      }
   }

    @NullableDecl
    private static byte[] parseIpv4(String param0) {
        byte[] byArray;
        byte[] v1 = new byte[4];
        int v2 = 0;
        try {
            for (String v4 : IPV4_SPLITTER.split(param0)) {
                v1[v2++] = InetAddresses.parseOctet(v4);
            }
            if (v2 != 4) return null;
            byArray = v1;
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
        return byArray;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @NullableDecl
   private static byte[] parseIpv6(String param0) {
      var v1 = IPV6_SPLITTER.splitToList(param0);
      if (v1.size() >= 3 && v1.size() <= 9) {
         int v2 = -1;

         for (int v3 = 1; v3 < v1.size() - 1; v3++) {
            if (((String)v1.get(v3)).length() == 0) {
               if (v2 >= 0) {
                  return null;
               }

               v2 = v3;
            }
         }

         int v4;
         int var9;
         if (v2 >= 0) {
            var9 = v2;
            v4 = v1.size() - v2 - 1;
            if (((String)v1.get(0)).length() == 0) {
               var9 = v2 + -1;
               if (var9 != 0) {
                  return null;
               }
            }

            if (Iterables.getLast(v1).length() == 0) {
               v4 += -1;
               if (v4 != 0) {
                  return null;
               }
            }
         } else {
            var9 = v1.size();
            v4 = 0;
         }

         int v5 = 8 - (var9 + v4);
         if (v2 >= 0 ? v5 >= 1 : v5 == 0) {
            var v6 = ByteBuffer.allocate(16);

            try {
               for (int v7 = 0; v7 < var9; v7++) {
                  v6.putShort(parseHextet((String)v1.get(v7)));
               }

               for (int var10 = 0; var10 < v5; var10++) {
                  v6.putShort((short)0);
               }

               for (int var11 = v4; var11 > 0; var11 += -1) {
                  v6.putShort(parseHextet((String)v1.get(v1.size() - var11)));
               }
            } catch (NumberFormatException var8) {
               return null;
            }

            return v6.array();
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

    @NullableDecl
    private static String coerceIpv4Mapped(String param0) {
        int v1 = param0.lastIndexOf(58);
        String v2 = param0.substring(0, v1 + 1);
        String v3 = param0.substring(v1 + 1);
        byte[] v4 = InetAddresses.parseIpv4(v3);
        if (v4 == null) {
            return null;
        }
        String v5 = Integer.toHexString((v4[0] & 0xFF) << 8 | v4[1] & 0xFF);
        String v6 = Integer.toHexString((v4[2] & 0xFF) << 8 | v4[3] & 0xFF);
        return v2 + v5 + ":" + v6;
    }

    private static byte parseOctet(String param0) {
        int v1 = Integer.parseInt(param0);
        if (!(v1 > 255 || param0.startsWith("0") && param0.length() > 1)) {
            return (byte)v1;
        }
        throw new NumberFormatException();
    }

    private static short parseHextet(String param0) {
        int v1 = Integer.parseInt(param0, 16);
        if (v1 > 65535) {
            throw new NumberFormatException();
        }
        return (short)v1;
    }

    private static InetAddress fromBytes(byte[] param0) {
        InetAddress inetAddress;
        try {
            inetAddress = InetAddress.getByAddress(param0);
        }
        catch (UnknownHostException v1) {
            throw new AssertionError((Object)v1);
        }
        return inetAddress;
    }

    public static String toAddrString(InetAddress param0) {
        Preconditions.checkNotNull(param0);
        if (param0 instanceof Inet4Address) {
            return param0.getHostAddress();
        }
        Preconditions.checkArgument(param0 instanceof Inet6Address);
        byte[] v1 = param0.getAddress();
        int[] v2 = new int[8];
        int v3 = 0;
        while (true) {
            if (v3 >= 8) {
                InetAddresses.compressLongestZeroRun(v2);
                return InetAddresses.toAddrStringFromWords(v2);
            }
            v2[v3] = HashHelper.packBytes((byte)0, (byte)0, v1[2 * v3], v1[2 * v3 + 1]);
            ++v3;
        }
    }

    private static void compressLongestZeroRun(int[] param0) {
        int v1 = -1;
        int v2 = -1;
        int v3 = -1;
        int v4 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v4;
            }
            if (v4 < param0.length + 1) {
                if (v4 < param0.length && param0[v4] == 0) {
                    if (v3 >= 0) continue;
                    v3 = v4;
                    continue;
                }
            } else {
                if (v2 >= 2) {
                    Arrays.fill(param0, v1, v1 + v2, -1);
                }
                return;
            }
            if (v3 < 0) continue;
            int v5 = v4 - v3;
            if (v5 > v2) {
                v1 = v3;
                v2 = v5;
            }
            v3 = -1;
        }
    }

   private static String toAddrStringFromWords(int[] param0) {
      var v1 = new StringBuilder(39);
      boolean v2 = false;

      for (int v3 = 0; v3 < param0.length; v3++) {
         boolean v4 = param0[v3] >= 0;
         if (v4) {
            if (v2) {
               v1.append(':');
            }

            v1.append(Integer.toHexString(param0[v3]));
         } else if (v3 == 0 || v2) {
            v1.append("::");
         }

         v2 = v4;
      }

      return v1.toString();
   }

    private static IllegalArgumentException formatIllegalArgument(String param0, Object ... param1) {
        return new IllegalArgumentException(String.format(Locale.ROOT, param0, param1));
    }
}
