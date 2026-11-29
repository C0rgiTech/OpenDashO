package com.preemptive.dasho.support.text;

import java.util.regex.Pattern;

public class IpAddressFormat {
    private static final Pattern IPV4_PATTERN = Pattern.compile("^(([1-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){1}(([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){2}([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])$");
    private static final Pattern IPV4_MAPPED_IPV6_PATTERN = Pattern.compile("^::[fF]{4}:(([1-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){1}(([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){2}([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])$");
    private static final Pattern FULL_IPV6_PATTERN = Pattern.compile("^[0-9a-fA-F]{1,4}(:[0-9a-fA-F]{1,4}){7}$");
    private static final Pattern COMPRESSED_IPV6_PATTERN = Pattern.compile("^(([0-9A-Fa-f]{1,4}(:[0-9A-Fa-f]{1,4}){0,5})?)::(([0-9A-Fa-f]{1,4}(:[0-9A-Fa-f]{1,4}){0,5})?)$");

    public static boolean isIPv4Address(String param0) {
        return IPV4_PATTERN.matcher(param0).matches();
    }

    public static boolean isFullIPv6Address(String param0) {
        return FULL_IPV6_PATTERN.matcher(param0).matches();
    }

   public static boolean isCompressedIPv6Address(String param0) {
      int v1 = 0;

      for (int v2 = 0; v2 < param0.length(); v2++) {
         if (param0.charAt(v2) == ':') {
            v1++;
         }
      }

      return v1 <= 7 && COMPRESSED_IPV6_PATTERN.matcher(param0).matches();
   }

    public static boolean isIPv6Address(String param0) {
        if (IpAddressFormat.isFullIPv6Address(param0)) return true;
        if (!IpAddressFormat.isCompressedIPv6Address(param0)) return false;
        return true;
    }
}
