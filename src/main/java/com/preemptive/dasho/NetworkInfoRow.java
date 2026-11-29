package com.preemptive.dasho;

import com.preemptive.dasho.NetworkHostInfo;
import com.preemptive.dasho.XmlEscapeUtils;
import com.preemptive.dasho.SupportKitLoader;
import java.util.Vector;

public final class NetworkInfoRow
extends XmlEscapeUtils {
    private static final String NETWORK = "network";
    private static final String CONNECTION_ID = "conn-id";
    private static final String stringField = "ip";
    private static final String MAC = "mac";
    private final NetworkHostInfo networkAdapter;

    private NetworkInfoRow(NetworkHostInfo param1) {
        this.networkAdapter = param1;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "network");
    }

    public void writeSectionBody(StringBuffer param1) {
        NetworkInfoRow.appendElement((StringBuffer)param1, (String)"conn-id", (String)this.networkAdapter.hostName);
        NetworkInfoRow.appendStringAttribute((StringBuffer)param1, (String)"ip", (String)this.networkAdapter.hostAddress);
        NetworkInfoRow.appendElement((StringBuffer)param1, (String)"mac", (String)NetworkInfoRow.toMacString(this.networkAdapter.rawAddress));
    }

    public static Vector getAllNetworks() {
        Vector<NetworkInfoRow> v0 = new Vector<NetworkInfoRow>();
        NetworkHostInfo[] v1 = SupportKitLoader.getSupportKit().getSubscribers();
        int v2 = 0;
        while (v2 < v1.length) {
            NetworkHostInfo v3 = v1[v2];
            if (v3.hostAddress != null) {
                v0.addElement(new NetworkInfoRow(v3));
            }
            ++v2;
        }
        return v0;
    }

    private static String toMacString(byte[] param0) {
        if (param0 == null) {
            return null;
        }
        StringBuffer v1 = new StringBuffer();
        for (int v2 = 0; v2 < param0.length; ++v2) {
            if (v2 > 0) {
                v1.append(':');
            }
            int v3 = param0[v2] & 0xFF;
            if (v3 < 16) {
                v1.append('0');
            }
            v1.append(Integer.toHexString(v3));
        }
        return v1.toString();
    }
}

