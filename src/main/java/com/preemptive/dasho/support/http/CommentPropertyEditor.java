package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.MalformedCookieException;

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
