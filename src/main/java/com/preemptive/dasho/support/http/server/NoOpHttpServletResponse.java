package com.preemptive.dasho.support.http.server;

import java.io.IOException;
import java.util.Collection;
import javax.servlet.ServletResponse;
import javax.servlet.ServletResponseWrapper;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;

public class NoOpHttpServletResponse
extends ServletResponseWrapper
implements HttpServletResponse {
    public NoOpHttpServletResponse(ServletResponse param1) {
        super(param1);
    }

    @Override
    public void addCookie(Cookie param1) {
    }

    @Override
    public boolean containsHeader(String param1) {
        return false;
    }

    @Override
    public String encodeURL(String param1) {
        return null;
    }

    @Override
    public String encodeRedirectURL(String param1) {
        return null;
    }

    @Override
    public String encodeUrl(String param1) {
        return null;
    }

    @Override
    public String encodeRedirectUrl(String param1) {
        return null;
    }

    @Override
    public void sendError(int param1, String param2) throws IOException {
    }

    @Override
    public void sendError(int param1) throws IOException {
    }

    @Override
    public void sendRedirect(String param1) throws IOException {
    }

    @Override
    public void setDateHeader(String param1, long param2) {
    }

    @Override
    public void addDateHeader(String param1, long param2) {
    }

    @Override
    public void setHeader(String param1, String param2) {
    }

    @Override
    public void addHeader(String param1, String param2) {
    }

    @Override
    public void setIntHeader(String param1, int param2) {
    }

    @Override
    public void addIntHeader(String param1, int param2) {
    }

    @Override
    public void setStatus(int param1) {
    }

    @Override
    public void setStatus(int param1, String param2) {
    }

    @Override
    public String getHeader(String param1) {
        return null;
    }

    @Override
    public Collection<String> getHeaderNames() {
        return null;
    }

    @Override
    public Collection<String> getHeaders(String param1) {
        return null;
    }

    @Override
    public int getStatus() {
        return 0;
    }
}
