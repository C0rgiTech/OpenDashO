package com.preemptive.dasho;

import com.preemptive.dasho.AcceptAllCookieSpec;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;

public class CommentPropertyEditor
extends AcceptAllCookieSpec
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        param1.setComment(param2);
    }

    @Override
    public String getAttributeName() {
        return "comment";
    }
}

