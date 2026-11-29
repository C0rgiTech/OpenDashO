package com.preemptive.dasho.support.http;

import java.util.Date;

public interface HttpCookie {
    public String getLabel();

    public String getValue();

    public Date getStartDate();

    public String getDescription();

    public String getPath();

    public int[] getIdentifierValues();

    public boolean isEnabled();

    public int getOptionCount();

    public boolean isAfterStart(Date var1);
}
