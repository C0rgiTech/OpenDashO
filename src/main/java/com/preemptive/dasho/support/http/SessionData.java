package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.reflect.ClassLoadingAware;
import com.preemptive.dasho.support.io.ContextClassLoaderObjectInputStream;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SessionData
implements Serializable {
    private static final Logger LOG = ResourceLoader.getNamedLogger("org.eclipse.jetty.server.session");
    private static final long serialVersionUID = 1L;
    public String stringField;
    public String contextPath;
    public String vhost;
    public String lastNode;
    public long created;
    public long accessed;
    public long lastAccessed;
    public long maxInactiveInterval;
    public long expiry;
    public long lastSaved;
    public Map<String, Object> attributes;
    public boolean dirty;
    public long inactivityTimeout;
    public boolean reserved;

    public static void writeObject(SessionData param0, ObjectOutputStream param1) throws IOException {
        int v2 = param0.attributes.size();
        param1.writeObject(v2);
        Iterator<Map.Entry<String, Object>> v3 = param0.attributes.entrySet().iterator();
        while (v3.hasNext()) {
            ClassLoadingAware v9;
            boolean v8;
            boolean bl2;
            Map.Entry<String, Object> v4 = v3.next();
            param1.writeUTF(v4.getKey());
            Class<?> v5 = v4.getValue().getClass();
            ClassLoader v6 = v5.getClassLoader();
            ClassLoader v7 = Thread.currentThread().getContextClassLoader();
            if (v6 == v7) {
                v8 = true;
            } else if (v7 == null) {
                v8 = false;
            } else if (v7 instanceof ClassLoadingAware) {
                v9 = (ClassLoadingAware)((Object)v7);
                v8 = v9.canLoad(v5) && !v9.isLoadedByDelegation(v5);
            } else {
                try {
                    Class<?> v10 = v7.loadClass(v5.getName());
                    v8 = v10 == v5;
                }
                catch (Throwable throwable) {
                    v8 = false;
                }
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug("Attribute {} class={} isServerLoader={}", v4.getKey(), v5.getName(), !v8);
            }
            if (!v8) {
                bl2 = true;
            } else {
                bl2 = false;
            }
            param1.writeBoolean(bl2);
            param1.writeObject(v4.getValue());
        }
    }

    public static void readObject(SessionData param0, ObjectInputStream param1) throws IOException, ClassNotFoundException {
        var v2 = param1.readObject();
        if (!(v2 instanceof Integer)) {
            LOG.info("Legacy serialization detected for {}", param0.getId());
            param0.attributes = new ConcurrentHashMap<String, Object>();
            param0.setAttributes((Map)v2);
            return;
        }
        if (!ContextClassLoaderObjectInputStream.class.isAssignableFrom(param1.getClass())) {
            throw new IOException("Not ClassLoadingObjectInputStream");
        }
        param0.attributes = new ConcurrentHashMap<String, Object>();
        int v3 = (Integer)v2;
        ClassLoader v4 = Thread.currentThread().getContextClassLoader();
        ClassLoader v5 = SessionData.class.getClassLoader();
        int v6 = 0;
        while (v6 < v3) {
            String v7 = param1.readUTF();
            boolean v8 = param1.readBoolean();
            if (LOG.isDebugEnabled()) {
                LOG.debug("Deserialize {} isServerLoader={} serverLoader={} tccl={}", v7, v8, v5, v4);
            }
            ContextClassLoaderObjectInputStream contextClassLoaderObjectInputStream = (ContextClassLoaderObjectInputStream)param1;
            ClassLoader classLoader = v8 ? v5 : v4;
            Object v9 = contextClassLoaderObjectInputStream.readWithClassLoader(classLoader);
            param0.attributes.put(v7, v9);
            ++v6;
        }
    }

    public SessionData(String param1, String param2, String param3, long param4, long param6, long param8, long param10) {
        this.stringField = param1;
        this.setContextPath(param2);
        this.setVHost(param3);
        this.accessed = param4;
        this.maxInactiveInterval = param6;
        this.expiry = param8;
        this.lastSaved = param10;
        this.clear();
        this.attributes = new ConcurrentHashMap<String, Object>();
    }

    public long getCreated() {
        return this.inactivityTimeout;
    }

    public void setCreated(long param1) {
        this.inactivityTimeout = param1;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void setDirty(boolean param1) {
        this.dirty = param1;
    }

    public boolean isReserved() {
        return this.reserved;
    }

    public void setReserved(boolean param1) {
        this.reserved = param1;
    }

    public Object getAttribute(String param1) {
        return this.attributes.get(param1);
    }

    public Set<String> getKeys() {
        return this.attributes.keySet();
    }

    public Object setAttribute(String param1, Object param2) {
        Object v3;
        var object = v3 = param2 == null ? this.attributes.remove(param1) : this.attributes.put(param1, param2);
        if (param2 != null || v3 != null) {
            this.removeAttribute(param1);
            return v3;
        }
        return v3;
    }

    public void removeAttribute(String param1) {
        this.setDirty(true);
    }

    public void clearAttributes() {
        this.setDirty(false);
        this.setReserved(false);
    }

    public void setAttributes(Map<String, Object> param1) {
        this.attributes.putAll(param1);
    }

    public String getId() {
        return this.stringField;
    }

    public void setId(String param1) {
        this.stringField = param1;
    }

    public void setContextPath(String param1) {
        this.contextPath = param1;
    }

    public void setVHost(String param1) {
        this.vhost = param1;
    }

    public void setLastNode(String param1) {
        this.lastNode = param1;
    }

    public long getAccessed() {
        return this.created;
    }

    public void setAccessed(long param1) {
        this.created = param1;
    }

    public long getLastAccessed() {
        return this.setLastAccessed(System.currentTimeMillis());
    }

    public long setLastAccessed(long param1) {
        return this.getCookieSet() <= 0L ? 0L : param1 + this.getCookieSet();
    }

    public void setExpiry(long param1) {
        this.setAccessed(this.setLastAccessed(param1));
        this.setReserved(true);
    }

    public void clear() {
        this.setAccessed(this.getLastAccessed());
        this.setReserved(true);
    }

    public long getExpiry() {
        return this.accessed;
    }

    public long getMaxInactiveInterval() {
        return this.lastAccessed;
    }

    public void setMaxInactiveInterval(long param1) {
        this.lastAccessed = param1;
    }

    public long getLastSaved() {
        return this.maxInactiveInterval;
    }

    public void setLastSaved(long param1) {
        this.maxInactiveInterval = param1;
    }

    public long getInactivityTimeout() {
        return this.expiry;
    }

    public void setInactivityTimeout(long param1) {
        this.expiry = param1;
    }

    public long getCookieSet() {
        return this.lastSaved;
    }

    public void setCookieSet(long param1) {
        this.lastSaved = param1;
    }

    private final void writeObject(ObjectOutputStream param1) throws IOException {
        param1.writeUTF(this.stringField);
        param1.writeUTF(this.contextPath);
        param1.writeUTF(this.vhost);
        param1.writeLong(this.maxInactiveInterval);
        param1.writeLong(this.expiry);
        param1.writeLong(this.accessed);
        param1.writeLong(this.lastAccessed);
        param1.writeUTF(this.lastNode);
        param1.writeLong(this.created);
        param1.writeLong(this.lastSaved);
        SessionData.writeObject(this, param1);
    }

    private final void readObject(ObjectInputStream param1) throws IOException, ClassNotFoundException {
        this.stringField = param1.readUTF();
        this.contextPath = param1.readUTF();
        this.vhost = param1.readUTF();
        this.maxInactiveInterval = param1.readLong();
        this.expiry = param1.readLong();
        this.accessed = param1.readLong();
        this.lastAccessed = param1.readLong();
        this.lastNode = param1.readUTF();
        this.created = param1.readLong();
        this.lastSaved = param1.readLong();
        SessionData.readObject(this, param1);
    }

    public boolean isExpiredAt(long param1) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Testing expiry on session {}: expires at {} now {} maxIdle {}", this.stringField, this.getAccessed(), param1, this.getCookieSet());
        }
        if (this.getCookieSet() <= 0L) return false;
        if (this.getAccessed() > param1) return false;
        return true;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("id=" + this.stringField);
        v1.append(", contextpath=" + this.contextPath);
        v1.append(", vhost=" + this.vhost);
        v1.append(", accessed=" + this.maxInactiveInterval);
        v1.append(", lastaccessed=" + this.expiry);
        v1.append(", created=" + this.accessed);
        v1.append(", cookieset=" + this.lastAccessed);
        v1.append(", lastnode=" + this.lastNode);
        v1.append(", expiry=" + this.created);
        v1.append(", maxinactive=" + this.lastSaved);
        return v1.toString();
    }
}
