package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.text.CharsetWhitespaceUtil;
import java.nio.charset.Charset;

public class UrlEncodedFormEntity
extends ByteArrayEntity {
    public UrlEncodedFormEntity(Iterable<? extends NameValuePair2> param1, Charset param2) {
        super(URLEncodedUtils.format(param1, param2 != null ? param2 : CharsetWhitespaceUtil.UTF_8), MimeType.createWithCharset("application/x-www-form-urlencoded", param2));
    }
}
