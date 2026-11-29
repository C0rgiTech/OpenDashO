package com.preemptive.dasho;

import com.preemptive.dasho.DateRangeEntry;
import com.preemptive.dasho.SettableCookie;
import java.util.Date;

public class CookieSessionRecord
extends DateRangeEntry
implements SettableCookie {
    private static final long serialVersionUID = -7744598295706617057L;
    private String identifierValues;
    private int[] attributeFlags;
    private boolean cookieName;

    public CookieSessionRecord(String param1, String param2) {
        super(param1, param2);
    }

    @Override
    public int[] getIdentifierValues() {
        return this.attributeFlags;
    }

    @Override
    public void setIdentifierValues(int[] param1) {
        this.attributeFlags = param1;
    }

    @Override
    public void setCookieName(String param1) {
        this.identifierValues = param1;
    }

    @Override
    public void setSecureFlag(boolean param1) {
        this.cookieName = param1;
    }

    @Override
    public boolean isAfterStart(Date param1) {
        if (this.cookieName) return true;
        if (!super.isAfterStart(param1)) return false;
        return true;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        CookieSessionRecord v1 = (CookieSessionRecord)super.clone();
        if (this.attributeFlags != null) {
            v1.attributeFlags = (int[])this.attributeFlags.clone();
        }
        return v1;
    }
}

