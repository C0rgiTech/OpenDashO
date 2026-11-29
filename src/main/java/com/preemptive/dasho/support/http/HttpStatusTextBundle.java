package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.LocalizedMessageResolver;
import java.util.Locale;

public class HttpStatusTextBundle
implements LocalizedMessageResolver {
    public static final HttpStatusTextBundle INSTANCE = new HttpStatusTextBundle();
    private static final String[][] CONTENTS = new String[][]{null, new String[3], new String[8], new String[8], new String[30], new String[8]};

    @Override
    public String getStatusText(int param1, Locale param2) {
        ArgumentAssertions.checkState(param1 >= 100 && param1 < 600, "Unknown category for status code " + param1);
        int v3 = param1 / 100;
        int v4 = param1 - 100 * v3;
        String v5 = null;
        if (CONTENTS[v3].length <= v4) return v5;
        return CONTENTS[v3][v4];
    }

    private static void setStatusText(int param0, String param1) {
        int v2 = param0 / 100;
        int v3 = param0 - 100 * v2;
        HttpStatusTextBundle.CONTENTS[v2][v3] = param1;
    }

    static {
        HttpStatusTextBundle.setStatusText(200, "OK");
        HttpStatusTextBundle.setStatusText(201, "Created");
        HttpStatusTextBundle.setStatusText(202, "Accepted");
        HttpStatusTextBundle.setStatusText(204, "No Content");
        HttpStatusTextBundle.setStatusText(301, "Moved Permanently");
        HttpStatusTextBundle.setStatusText(302, "Moved Temporarily");
        HttpStatusTextBundle.setStatusText(304, "Not Modified");
        HttpStatusTextBundle.setStatusText(400, "Bad Request");
        HttpStatusTextBundle.setStatusText(401, "Unauthorized");
        HttpStatusTextBundle.setStatusText(403, "Forbidden");
        HttpStatusTextBundle.setStatusText(404, "Not Found");
        HttpStatusTextBundle.setStatusText(429, "Too Many Requests");
        HttpStatusTextBundle.setStatusText(500, "Internal Server Error");
        HttpStatusTextBundle.setStatusText(501, "Not Implemented");
        HttpStatusTextBundle.setStatusText(502, "Bad Gateway");
        HttpStatusTextBundle.setStatusText(503, "Service Unavailable");
        HttpStatusTextBundle.setStatusText(100, "Continue");
        HttpStatusTextBundle.setStatusText(307, "Temporary Redirect");
        HttpStatusTextBundle.setStatusText(405, "Method Not Allowed");
        HttpStatusTextBundle.setStatusText(409, "Conflict");
        HttpStatusTextBundle.setStatusText(412, "Precondition Failed");
        HttpStatusTextBundle.setStatusText(413, "Request Too Long");
        HttpStatusTextBundle.setStatusText(414, "Request-URI Too Long");
        HttpStatusTextBundle.setStatusText(415, "Unsupported Media Type");
        HttpStatusTextBundle.setStatusText(300, "Multiple Choices");
        HttpStatusTextBundle.setStatusText(303, "See Other");
        HttpStatusTextBundle.setStatusText(305, "Use Proxy");
        HttpStatusTextBundle.setStatusText(402, "Payment Required");
        HttpStatusTextBundle.setStatusText(406, "Not Acceptable");
        HttpStatusTextBundle.setStatusText(407, "Proxy Authentication Required");
        HttpStatusTextBundle.setStatusText(408, "Request Timeout");
        HttpStatusTextBundle.setStatusText(101, "Switching Protocols");
        HttpStatusTextBundle.setStatusText(203, "Non Authoritative Information");
        HttpStatusTextBundle.setStatusText(205, "Reset Content");
        HttpStatusTextBundle.setStatusText(206, "Partial Content");
        HttpStatusTextBundle.setStatusText(504, "Gateway Timeout");
        HttpStatusTextBundle.setStatusText(505, "Http Version Not Supported");
        HttpStatusTextBundle.setStatusText(410, "Gone");
        HttpStatusTextBundle.setStatusText(411, "Length Required");
        HttpStatusTextBundle.setStatusText(416, "Requested Range Not Satisfiable");
        HttpStatusTextBundle.setStatusText(417, "Expectation Failed");
        HttpStatusTextBundle.setStatusText(102, "Processing");
        HttpStatusTextBundle.setStatusText(207, "Multi-Status");
        HttpStatusTextBundle.setStatusText(422, "Unprocessable Entity");
        HttpStatusTextBundle.setStatusText(419, "Insufficient Space On Resource");
        HttpStatusTextBundle.setStatusText(420, "Method Failure");
        HttpStatusTextBundle.setStatusText(423, "Locked");
        HttpStatusTextBundle.setStatusText(507, "Insufficient Storage");
        HttpStatusTextBundle.setStatusText(424, "Failed Dependency");
    }
}
