package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ConnectionEndpoint;
import com.preemptive.dasho.RouteInfoComparator;

public class PlannedRouteComparator
implements RouteInfoComparator {
    @Override
    public int compare(ConnectionEndpoint param1, ConnectionEndpoint param2) {
        ArgumentAssertions.checkNotNull(param1, "Planned route");
        int v3 = -1;
        if (param2 == null) return this.compareWithPlanned(param1);
        if (param2.getPort() < 1) {
            return this.compareWithPlanned(param1);
        }
        if (param1.getPort() <= 1) return this.compareRoutes(param1, param2);
        return this.compareOrder(param1, param2);
    }

    public int compareWithPlanned(ConnectionEndpoint param1) {
        if (param1.getPort() <= 1) return 1;
        return 2;
    }

    public int compareRoutes(ConnectionEndpoint param1, ConnectionEndpoint param2) {
        if (param2.getPort() > 1) {
            return -1;
        }
        if (!param1.getHost().equals(param2.getHost())) {
            return -1;
        }
        if (param1.isUnixDomain() != param2.isUnixDomain()) {
            return -1;
        }
        if (param1.getLocalAddress() != null && !param1.getLocalAddress().equals(param2.getLocalAddress())) {
            return -1;
        }
        return 0;
    }

   public int compareOrder(ConnectionEndpoint param1, ConnectionEndpoint param2) {
      if (param2.getPort() <= 1) {
         return -1;
      } else if (!param1.getHost().equals(param2.getHost())) {
         return -1;
      } else {
         int v3 = param1.getPort();
         int v4 = param2.getPort();
         if (v3 < v4) {
            return -1;
         } else {
            for (int v5 = 0; v5 < v4 - 1; v5++) {
               if (!param1.getHostByPort(v5).equals(param2.getHostByPort(v5))) {
                  return -1;
               }
            }

            if (v3 > v4) {
               return 4;
            } else if ((!param2.isSecure() || param1.isSecure()) && (!param2.isTunnelled() || param1.isTunnelled())) {
               if (param1.isSecure() && !param2.isSecure()) {
                  return 3;
               } else if (param1.isTunnelled() && !param2.isTunnelled()) {
                  return 5;
               } else {
                  return param1.isUnixDomain() != param2.isUnixDomain() ? -1 : 0;
               }
            } else {
               return -1;
            }
         }
      }
   }
}

