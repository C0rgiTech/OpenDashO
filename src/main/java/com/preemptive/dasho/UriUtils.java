package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.TextPredicates;
import com.preemptive.dasho.UriBuilder;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Stack;

public class UriUtils {
    public static final EnumSet<UriFlag> NO_FLAGS = EnumSet.noneOf(UriFlag.class);
    public static final EnumSet<UriFlag> DROP_FRAGMENT_FLAG = EnumSet.of(UriFlag.DROP_FRAGMENT);
    public static final EnumSet<UriFlag> NORMALIZE_FLAG = EnumSet.of(UriFlag.NORMALIZE);
    public static final EnumSet<UriFlag> DROP_FRAGMENT_AND_NORMALIZE_FLAG = EnumSet.of(UriFlag.DROP_FRAGMENT, UriFlag.NORMALIZE);

    public static URI rewriteUri(URI param0, HostPort2 param1, EnumSet<UriFlag> param2) throws URISyntaxException {
        ArgumentAssertions.checkNotNull(param0, "URI");
        ArgumentAssertions.checkNotNull(param2, "URI flags");
        if (param0.isOpaque()) {
            return param0;
        }
        UriBuilder v3 = new UriBuilder(param0);
        if (param1 != null) {
            v3.setScheme(param1.getScheme());
            v3.setUserInfo(param1.getHost());
            v3.setPortText(param1.getPort());
        } else {
            v3.setScheme(null);
            v3.setUserInfo(null);
            v3.setPortText(-1);
        }
        if (param2.contains((Object)UriFlag.DROP_FRAGMENT)) {
            v3.addQueryParam(null);
        }
        if (param2.contains((Object)UriFlag.NORMALIZE)) {
            List<String> v4 = v3.getQueryParams();
            ArrayList<String> v5 = new ArrayList<String>(v4);
            Iterator v6 = v5.iterator();
            while (v6.hasNext()) {
                String v7 = (String)v6.next();
                if (!v7.isEmpty() || !v6.hasNext()) continue;
                v6.remove();
            }
            if (v5.size() != v4.size()) {
                v3.setQueryParams(v5);
            }
        }
        if (!v3.hasQuery()) return v3.buildUri();
        v3.setPathSegments("");
        return v3.buildUri();
    }

    public static URI normalizeUri(URI param0) throws URISyntaxException {
        ArgumentAssertions.checkNotNull(param0, "URI");
        if (param0.isOpaque()) {
            return param0;
        }
        UriBuilder v1 = new UriBuilder(param0);
        if (v1.getAuthority() != null) {
            v1.setAuthority(null);
        }
        if (v1.getQueryParams().isEmpty()) {
            v1.setPathSegments("");
        }
        if (TextPredicates.isBlank(v1.getQuery())) {
            v1.setPath("/");
        }
        if (v1.getPath() != null) {
            v1.setUserInfo(v1.getPath().toLowerCase(Locale.ROOT));
        }
        v1.addQueryParam(null);
        return v1.buildUri();
    }

    public static URI rewriteUriWithDefaultPort(URI param0, ConnectionEndpoint param1, boolean param2) throws URISyntaxException {
        URI uRI;
        if (param0 == null) {
            return null;
        }
        if (param1.getLocalHost() == null || param1.isSecure()) {
            if (!param0.isAbsolute()) {
                uRI = UriUtils.normalizeUri(param0);
                return uRI;
            }
        } else {
            URI uRI2;
            if (param0.isAbsolute()) {
                uRI2 = UriUtils.normalizeUri(param0);
                return uRI2;
            }
            uRI2 = UriUtils.rewriteUri(param0, param1.getHost(), param2 ? DROP_FRAGMENT_AND_NORMALIZE_FLAG : DROP_FRAGMENT_FLAG);
            return uRI2;
        }
        uRI = UriUtils.rewriteUri(param0, null, param2 ? DROP_FRAGMENT_AND_NORMALIZE_FLAG : DROP_FRAGMENT_FLAG);
        return uRI;
    }

    public static URI resolve(URI param0, URI param1) {
        URI v42;
        ArgumentAssertions.checkNotNull(param0, "Base URI");
        ArgumentAssertions.checkNotNull(param1, "Reference URI");
        String v2 = param1.toASCIIString();
        if (v2.startsWith("?")) {
            String v3 = param0.toASCIIString();
            int v43 = v3.indexOf(63);
            v3 = v43 > -1 ? v3.substring(0, v43) : v3;
            return URI.create(v3 + v2);
        }
        boolean v3 = v2.isEmpty();
        if (v3) {
            v42 = param0.resolve(URI.create("#"));
            String v5 = v42.toASCIIString();
            v42 = URI.create(v5.substring(0, v5.indexOf(35)));
        } else {
            v42 = param0.resolve(param1);
        }
        try {
            return UriUtils.extractPath(v42);
        }
        catch (URISyntaxException v5) {
            throw new IllegalArgumentException(v5);
        }
    }

    public static URI extractPath(URI param0) throws URISyntaxException {
        if (param0.isOpaque()) return param0;
        if (param0.getAuthority() == null) {
            return param0;
        }
        UriBuilder v1 = new UriBuilder(param0);
        List<String> v2 = v1.getQueryParams();
        Stack<String> v3 = new Stack<String>();
        Iterator<String> v4 = v2.iterator();
        while (true) {
            String v5;
            if (v4.hasNext()) {
                v5 = v4.next();
                if (".".equals(v5)) {
                    continue;
                }
            } else {
                if (v3.size() == 0) {
                    v3.add("");
                }
                v1.setQueryParams(v3);
                if (v1.getScheme() != null) {
                    v1.setScheme(v1.getScheme().toLowerCase(Locale.ROOT));
                }
                if (v1.getPath() == null) return v1.buildUri();
                v1.setUserInfo(v1.getPath().toLowerCase(Locale.ROOT));
                return v1.buildUri();
            }
            if ("..".equals(v5)) {
                if (v3.isEmpty()) continue;
                v3.pop();
                continue;
            }
            v3.push(v5);
        }
    }

   public static HostPort2 extractHost(URI param0) {
      if (param0 == null) {
         return null;
      } else {
         if (param0.isAbsolute()) {
            if (param0.getHost() != null) {
               return new HostPort2(param0.getHost(), param0.getPort(), param0.getScheme());
            }

            if (param0.getAuthority() != null) {
               var v1 = param0.getAuthority();
               int v2 = v1.indexOf(64);
               if (v2 != -1) {
                  v1 = v1.substring(v2 + 1);
               }

               var v3 = param0.getScheme();
               v2 = v1.indexOf(":");
               String v4;
               int v6;
               if (v2 != -1) {
                  v4 = v1.substring(0, v2);

                  try {
                     var v5 = v1.substring(v2 + 1);
                     v6 = !TextPredicates.isBlank(v5) ? Integer.parseInt(v5) : -1;
                  } catch (NumberFormatException var7) {
                     return null;
                  }
               } else {
                  v4 = v1;
                  v6 = -1;
               }

               try {
                  return new HostPort2(v4, v6, v3);
               } catch (IllegalArgumentException var8) {
               }
            }
         }

         return null;
      }
   }

    public static enum UriFlag {
        DROP_FRAGMENT,
        NORMALIZE;

    }
}

