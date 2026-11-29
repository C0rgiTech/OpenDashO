package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.crypto.HexEncoder;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.ScopedAddressFormatter;
import java.io.File;
import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import javax.annotation.Nullable;

public interface HostResolver {
    @Nullable
    public String getMachineId();

    @NonNull
    public String getProcessorArchitecture();

    @NonNull
    public List<File> getPlatformDetails();

    public static String formatAddress(InetAddress param0) {
        if (param0 == null) {
            return null;
        }
        try {
            NetworkInterface v1 = NetworkInterface.getByInetAddress(param0);
            if (v1 == null) return null;
            byte[] v2 = v1.getHardwareAddress();
            if (v2 == null) return null;
            return HexEncoder.encode(v2, false);
        }
        catch (SocketException socketException) {
            return null;
        }
    }

   @Nullable
   default String formatHostPort(String param1, int param2) {
      String v3 = null;

      try (Socket v4 = new Socket()) {
         v4.connect(new InetSocketAddress(param1, param2), 5000);
         v3 = formatAddress(v4.getLocalAddress());
      } catch (IOException | SecurityException var25) {
      }

      if (v3 != null) {
         return v3;
      } else {
         Enumeration<NetworkInterface> var26;
         try {
            var26 = NetworkInterface.getNetworkInterfaces();
         } catch (SocketException var23) {
            return null;
         }

         NetworkInterface var27 = null;

         for (NetworkInterface v7 : Collections.list(var26)) {
            try {
               if (v7.getHardwareAddress() != null) {
                  Enumeration<InetAddress> v8 = v7.getInetAddresses();

                  for (InetAddress v10 : Collections.list(v8)) {
                     if (!v10.isLoopbackAddress() && !v10.isLinkLocalAddress() && (var27 == null || v7.getName().compareTo(var27.getName()) < 0)) {
                        var27 = v7;
                     }
                  }
               }
            } catch (SocketException var22) {
               return null;
            }
         }

         try {
            return var27 == null ? null : HexEncoder.encode(var27.getHardwareAddress(), false);
         } catch (SocketException var21) {
            return null;
         }
      }
   }

   @NonNull
   default List<String> resolveAddresses(@Nullable String param1) {
      Enumeration<NetworkInterface> v2;
      try {
         v2 = NetworkInterface.getNetworkInterfaces();
      } catch (SocketException var9) {
         return Collections.emptyList();
      }

      List<String> v3 = new ArrayList<String>();

      for (NetworkInterface v5 : Collections.list(v2)) {
         try {
            if (v5.getHardwareAddress() != null) {
               String v6 = HexEncoder.encode(v5.getHardwareAddress(), false);
               if (param1 == null || v6.equals(param1)) {
                  for (InetAddress v8 : Collections.list(v5.getInetAddresses())) {
                     if (!v8.isLoopbackAddress() && !v8.isLinkLocalAddress()) {
                        if (v8 instanceof Inet6Address) {
                           v3.add(ScopedAddressFormatter.formatScopedAddress((Inet6Address)v8));
                        } else {
                           v3.add(v8.getHostAddress());
                        }
                     }
                  }
               }
            }
         } catch (SocketException var10) {
         }
      }

      return v3;
   }
}
