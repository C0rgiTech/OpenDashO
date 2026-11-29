package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.AbstractResourceHandle;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.channels.ReadableByteChannel;

public class UrlResource
extends AbstractResourceHandle {
    private static final Logger LOG = ResourceLoader.getLogger(UrlResource.class);
    public final URL url;
    public final String uri;
    public URLConnection connection;
    public InputStream inputStreamField = null;
    public transient boolean useCaches = AbstractResourceHandle.DEFAULT_ENCODING;

    public UrlResource(URL param1, URLConnection param2) {
        this.url = param1;
        this.uri = this.url.toExternalForm();
        this.connection = param2;
    }

    public UrlResource(URL param1, URLConnection param2, boolean param3) {
        this(param1, param2);
        this.useCaches = param3;
    }

    public synchronized boolean checkConnection() {
        if (this.connection == null) {
            try {
                this.connection = this.url.openConnection();
                this.connection.setUseCaches(this.useCaches);
            }
            catch (IOException v1) {
                LOG.fatal(v1);
            }
        }
        if (this.connection == null) return false;
        return true;
    }

    @Override
    public synchronized void close() {
        if (this.inputStreamField != null) {
            try {
                this.inputStreamField.close();
            }
            catch (IOException v1) {
                LOG.fatal(v1);
            }
            this.inputStreamField = null;
        }
        if (this.connection == null) return;
        this.connection = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public boolean exists() {
        try {
            UrlResource v1 = this;
            synchronized (v1) {
                if (this.checkConnection() && this.inputStreamField == null) {
                    this.inputStreamField = this.connection.getInputStream();
                }
            }
        }
        catch (IOException v1) {
            LOG.fatal(v1);
        }
        if (this.inputStreamField == null) return false;
        return true;
    }

    @Override
    public boolean isDirectory() {
        if (!this.exists()) return false;
        if (!this.uri.endsWith("/")) return false;
        return true;
    }

    @Override
    public long getSize() {
        if (this.checkConnection()) {
            return this.connection.getLastModified();
        }
        return -1L;
    }

    @Override
    public long getLastModified() {
        if (this.checkConnection()) {
            return this.connection.getContentLength();
        }
        return -1L;
    }

    @Override
    public URL getURL() {
        return this.url;
    }

    @Override
    public File getFile() throws IOException {
        return null;
    }

    @Override
    public String getName2() {
        return this.url.toExternalForm();
    }

    @Override
    public synchronized InputStream openStream() throws IOException {
        return this.getInputStreamWithCache(true);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public synchronized InputStream getInputStreamWithCache(boolean param1) throws IOException {
        try {
            if (!this.checkConnection()) {
                throw new IOException("Invalid resource");
            }
            if (this.inputStreamField != null) {
                InputStream v22 = this.inputStreamField;
                this.inputStreamField = null;
                return v22;
            }
            return this.connection.getInputStream();
        }
        finally {
            if (param1) {
                this.connection = null;
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Connection nulled", new Object[0]);
                }
            }
        }
    }

    @Override
    public ReadableByteChannel getReadableByteChannel() throws IOException {
        return null;
    }

    @Override
    public String[] getPathSegments() {
        return null;
    }

    @Override
    public AbstractResourceHandle resolveChild(String param1) throws IOException {
        if (URIUtil.canonicalizePath(param1) == null) {
            throw new MalformedURLException(param1);
        }
        return UrlResource.fromPathWithEncoding((String)URIUtil.addPath(this.url.toExternalForm(), URIUtil.encodePath(param1)), (boolean)this.useCaches);
    }

    public String toString() {
        return this.uri;
    }

    public int hashCode() {
        return this.uri.hashCode();
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof UrlResource)) return false;
        if (!this.uri.equals(((UrlResource)param1).uri)) return false;
        return true;
    }

    public boolean isContainedInJar() {
        return this.useCaches;
    }
}
