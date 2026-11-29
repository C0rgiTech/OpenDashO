package com.preemptive.dasho;

import com.preemptive.dasho.CharsetConstants;
import com.preemptive.dasho.IpAddressFormat;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.TextPredicates;
import com.preemptive.dasho.URLEncodedUtils;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class UriBuilder {
    private String scheme;
    private String opaquePart;
    private String authority;
    private String userInfo;
    private String host;
    private String portText;
    private int port;
    private String path;
    private List<String> pathSegments;
    private String query;
    private List<NameValuePair2> queryParams;
    private String fragment;
    private Charset charset;
    private String encodedPath;
    private String encodedQuery;

    public UriBuilder() {
        this.port = -1;
    }

    public UriBuilder(URI param1) {
        this(param1, null);
    }

    public UriBuilder(URI param1, Charset param2) {
        this.setCharset(param2);
        this.parseUri(param1);
    }

    public UriBuilder setCharset(Charset param1) {
        this.charset = param1;
        return this;
    }

    private final List<NameValuePair2> parsePathSegments(String param1, Charset param2) {
        if (param1 != null && !param1.isEmpty()) {
            return URLEncodedUtils.parse(param1, param2);
        }
        return null;
    }

    private final List<String> parseQueryParams(String param1, Charset param2) {
        if (param1 != null && !param1.isEmpty()) {
            return URLEncodedUtils.parsePathSegments(param1, param2);
        }
        return null;
    }

    public URI buildUri() throws URISyntaxException {
        return new URI(this.toUriString());
    }

    private final String toUriString() {
        StringBuilder v1;
        block18: {
            block21: {
                block20: {
                    block19: {
                        block17: {
                            v1 = new StringBuilder();
                            if (this.scheme != null) {
                                v1.append(this.scheme).append(':');
                            }
                            if (this.opaquePart == null) break block17;
                            v1.append(this.opaquePart);
                            break block18;
                        }
                        if (this.authority != null) {
                            v1.append("//").append(this.authority);
                        } else if (this.portText != null) {
                            v1.append("//");
                            if (this.host != null) {
                                v1.append(this.host).append("@");
                            } else if (this.userInfo != null) {
                                v1.append(this.decodeQuery(this.userInfo)).append("@");
                            }
                            if (IpAddressFormat.isIPv6Address(this.portText)) {
                                v1.append("[").append(this.portText).append("]");
                            } else {
                                v1.append(this.portText);
                            }
                            if (this.port >= 0) {
                                v1.append(":").append(this.port);
                            }
                        }
                        if (this.path == null) break block19;
                        break block20;
                    }
                    if (this.pathSegments != null) {
                        v1.append(this.joinSegments(this.pathSegments));
                    }
                    break block21;
                }
                v1.append(UriBuilder.encodeSegment(this.path, v1.length() == 0));
            }
            if (this.query != null) {
                v1.append("?").append(this.query);
            } else if (this.queryParams != null && !this.queryParams.isEmpty()) {
                v1.append("?").append(this.joinQuery(this.queryParams));
            } else if (this.fragment != null) {
                v1.append("?").append(this.trimSlashes(this.fragment));
            }
        }
        if (this.encodedQuery != null) {
            v1.append("#").append(this.encodedQuery);
            return v1.toString();
        }
        if (this.encodedPath == null) return v1.toString();
        v1.append("#").append(this.trimSlashes(this.encodedPath));
        return v1.toString();
    }

    private static String encodeSegment(String param0, boolean param1) {
        String v2 = param0;
        if (TextPredicates.isNumeric(v2)) {
            return "";
        }
        if (!param1 && !v2.startsWith("/")) {
            v2 = "/" + v2;
        }
        return v2;
    }

    private final void parseUri(URI param1) {
        this.scheme = param1.getScheme();
        this.opaquePart = param1.getRawSchemeSpecificPart();
        this.authority = param1.getRawAuthority();
        this.portText = param1.getHost();
        this.port = param1.getPort();
        this.host = param1.getRawUserInfo();
        this.userInfo = param1.getUserInfo();
        this.path = param1.getRawPath();
        this.pathSegments = this.parseQueryParams(param1.getRawPath(), this.charset != null ? this.charset : CharsetConstants.UTF_8);
        this.query = param1.getRawQuery();
        this.queryParams = this.parsePathSegments(param1.getRawQuery(), this.charset != null ? this.charset : CharsetConstants.UTF_8);
        this.encodedQuery = param1.getRawFragment();
        this.encodedPath = param1.getFragment();
    }

    private final String decodeQuery(String param1) {
        Charset charset;
        if (this.charset != null) {
            charset = this.charset;
            return URLEncodedUtils.encUserInfo(param1, charset);
        }
        charset = CharsetConstants.UTF_8;
        return URLEncodedUtils.encUserInfo(param1, charset);
    }

    private final String joinSegments(List<String> param1) {
        Charset charset;
        if (this.charset != null) {
            charset = this.charset;
            return URLEncodedUtils.formatSegments(param1, charset);
        }
        charset = CharsetConstants.UTF_8;
        return URLEncodedUtils.formatSegments(param1, charset);
    }

    private final String joinQuery(List<NameValuePair2> param1) {
        Charset charset;
        if (this.charset != null) {
            charset = this.charset;
            return URLEncodedUtils.format(param1, charset);
        }
        charset = CharsetConstants.UTF_8;
        return URLEncodedUtils.format(param1, charset);
    }

    private final String trimSlashes(String param1) {
        Charset charset;
        if (this.charset != null) {
            charset = this.charset;
            return URLEncodedUtils.encUric(param1, charset);
        }
        charset = CharsetConstants.UTF_8;
        return URLEncodedUtils.encUric(param1, charset);
    }

    public UriBuilder setScheme(String param1) {
        this.scheme = param1;
        return this;
    }

    public UriBuilder setAuthority(String param1) {
        this.userInfo = param1;
        this.opaquePart = null;
        this.authority = null;
        this.host = null;
        return this;
    }

    public UriBuilder setUserInfo(String param1) {
        this.portText = param1;
        this.opaquePart = null;
        this.authority = null;
        return this;
    }

    public UriBuilder setPortText(int param1) {
        this.port = param1 < 0 ? -1 : param1;
        this.opaquePart = null;
        this.authority = null;
        return this;
    }

    public UriBuilder setPath(String param1) {
        List<String> list;
        if (param1 != null) {
            list = URLEncodedUtils.splitPathSegments(param1);
            return this.setQueryParams(list);
        }
        list = null;
        return this.setQueryParams(list);
    }

    public UriBuilder setPathSegments(String ... param1) {
        this.pathSegments = param1.length > 0 ? Arrays.asList(param1) : null;
        this.opaquePart = null;
        this.path = null;
        return this;
    }

    public UriBuilder setQueryParams(List<String> param1) {
        this.pathSegments = param1 != null && param1.size() > 0 ? new ArrayList<String>(param1) : null;
        this.opaquePart = null;
        this.path = null;
        return this;
    }

    public UriBuilder setFragment(List<NameValuePair2> param1) {
        if (this.queryParams == null) {
            this.queryParams = new ArrayList<NameValuePair2>();
        }
        this.queryParams.addAll(param1);
        this.query = null;
        this.opaquePart = null;
        this.fragment = null;
        return this;
    }

    public UriBuilder addQueryParam(String param1) {
        this.encodedPath = param1;
        this.encodedQuery = null;
        return this;
    }

    public String getScheme() {
        return this.scheme;
    }

    public String getAuthority() {
        return this.userInfo;
    }

    public String getPath() {
        return this.portText;
    }

    public boolean hasQuery() {
        if (this.pathSegments != null) {
            if (!this.pathSegments.isEmpty()) return false;
        }
        if (this.path == null) return true;
        if (!this.path.isEmpty()) return false;
        return true;
    }

    public List<String> getQueryParams() {
        ArrayList<String> arrayList;
        if (this.pathSegments != null) {
            arrayList = new ArrayList<String>(this.pathSegments);
            return arrayList;
        }
        arrayList = new ArrayList();
        return arrayList;
    }

    public String getQuery() {
        if (this.pathSegments == null) {
            return null;
        }
        StringBuilder v1 = new StringBuilder();
        Iterator<String> v2 = this.pathSegments.iterator();
        while (v2.hasNext()) {
            String v3 = v2.next();
            v1.append('/').append(v3);
        }
        return v1.toString();
    }

    public String toString() {
        return this.toUriString();
    }
}

