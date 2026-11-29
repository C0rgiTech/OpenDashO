package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import java.io.Serializable;

public class ProtocolVersion
implements Serializable,
Cloneable {
    private static final long serialVersionUID = 8950662842175091068L;
    public final String protocolName;
    public final int majorVersion;
    public final int minorVersion;

    public ProtocolVersion(String param1, int param2, int param3) {
        this.protocolName = ArgumentAssertions.checkNotNull(param1, "Protocol name");
        this.majorVersion = ArgumentAssertions.checkNonNegativeInt(param2, "Protocol major version");
        this.minorVersion = ArgumentAssertions.checkNonNegativeInt(param3, "Protocol minor version");
    }

    public final String getProtocolName() {
        return this.protocolName;
    }

    public final int getMajorVersion() {
        return this.majorVersion;
    }

    public final int getMinorVersion() {
        return this.minorVersion;
    }

    public ProtocolVersion createVersion(int param1, int param2) {
        if (param1 == this.majorVersion && param2 == this.minorVersion) {
            return this;
        }
        return new ProtocolVersion(this.protocolName, param1, param2);
    }

    public final int hashCode() {
        return this.protocolName.hashCode() ^ this.majorVersion * 100000 ^ this.minorVersion;
    }

    public final boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof ProtocolVersion)) {
            return false;
        }
        ProtocolVersion v2 = (ProtocolVersion)param1;
        if (!this.protocolName.equals(v2.protocolName)) return false;
        if (this.majorVersion != v2.majorVersion) return false;
        if (this.minorVersion != v2.minorVersion) return false;
        return true;
    }

    public boolean equals(ProtocolVersion param1) {
        return param1 != null && this.protocolName.equals(param1.protocolName);
    }

    public int compareTo(ProtocolVersion param1) {
        ArgumentAssertions.checkNotNull(param1, "Protocol version");
        ArgumentAssertions.checkStateFormat(this.protocolName.equals(param1.protocolName), "Versions for different protocols cannot be compared: %s %s", this, param1);
        int v2 = this.getMajorVersion() - param1.getMajorVersion();
        if (v2 == 0) {
            v2 = this.getMinorVersion() - param1.getMinorVersion();
        }
        return v2;
    }

    public final boolean isCompatibleWith(ProtocolVersion param1) {
        if (!this.equals(param1)) return false;
        if (this.compareTo(param1) > 0) return false;
        return true;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(this.protocolName);
        v1.append('/');
        v1.append(Integer.toString(this.majorVersion));
        v1.append('.');
        v1.append(Integer.toString(this.minorVersion));
        return v1.toString();
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
