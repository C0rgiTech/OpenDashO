package com.preemptive.dasho;

import com.preemptive.dasho.HttpCookie;
import java.util.Date;

public interface SetCookie
extends HttpCookie {
    public void setComment(String var1);

    public void setExpiryDate(Date var1);

    public void setDomain(String var1);

    public void setPath(String var1);

    public void setEnabled(boolean var1);

    public void setOptionCount(int var1);
}

