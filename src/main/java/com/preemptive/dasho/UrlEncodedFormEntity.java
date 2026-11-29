package com.preemptive.dasho;

import com.preemptive.dasho.ByteArrayEntity;
import com.preemptive.dasho.CharsetWhitespaceUtil;
import com.preemptive.dasho.MimeType;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.URLEncodedUtils;
import java.nio.charset.Charset;

public class UrlEncodedFormEntity
extends ByteArrayEntity {
    public UrlEncodedFormEntity(Iterable<? extends NameValuePair2> param1, Charset param2) {
        super(URLEncodedUtils.format(param1, param2 != null ? param2 : CharsetWhitespaceUtil.UTF_8), MimeType.createWithCharset("application/x-www-form-urlencoded", param2));
    }
}

