package org.eclipse.jetty.util.security;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import org.eclipse.jetty.util.security.Credential;

public class Password
extends Credential {
    private static final Logger LOG = ResourceLoader.getLogger(Password.class);
    private static final long serialVersionUID = 5062906681431569445L;
    private String _pw;

    public String toString() {
        return this._pw;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (null == param1) {
            return false;
        }
        if (param1 instanceof Password) {
            return Password.constantTimeEquals((String)this._pw, (String)((Password)param1)._pw);
        }
        if (!(param1 instanceof String)) {
            return false;
        }
        return Password.constantTimeEquals((String)this._pw, (String)((String)param1));
    }

    public int hashCode() {
        int n;
        if (null == this._pw) {
            n = super.hashCode();
            return n;
        }
        n = this._pw.hashCode();
        return n;
    }
}

