package com.preemptive.dasho;

import com.preemptive.dasho.CookieStore;
import com.preemptive.dasho.HostInfoComparator;
import com.preemptive.dasho.HttpCookie;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class CookieStoreImpl
implements CookieStore,
Serializable {
    private static final long serialVersionUID = -7581093305228232025L;
    private final TreeSet<HttpCookie> cookies = new TreeSet<HttpCookie>(new HostInfoComparator());
    private transient ReadWriteLock lock = new ReentrantReadWriteLock();

    private final void readObject(ObjectInputStream param1) throws IOException, ClassNotFoundException {
        param1.defaultReadObject();
        this.lock = new ReentrantReadWriteLock();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void addCookie(HttpCookie param1) {
        if (param1 != null) {
            this.lock.writeLock().lock();

            try {
                this.cookies.remove(param1);
                if (!param1.isAfterStart(new Date())) {
                    this.cookies.add(param1);
                }
            } finally {
                this.lock.writeLock().unlock();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public List<HttpCookie> getCookies() {
        this.lock.readLock().lock();
        ArrayList<HttpCookie> v1 = new ArrayList<HttpCookie>(this.cookies);
        this.lock.readLock().unlock();
        return v1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public boolean clearExpired(Date param1) {
        if (param1 == null) {
            return false;
        }

        this.lock.writeLock().lock();

        try {
            boolean v2 = false;
            Iterator<HttpCookie> v3 = this.cookies.iterator();
            while (v3.hasNext()) {
                if (!v3.next().isAfterStart(param1)) {
                    continue;
                }

                v3.remove();
                v2 = true;
            }

            return v2;
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public String toString() {
        this.lock.readLock().lock();
        String v1 = this.cookies.toString();
        this.lock.readLock().unlock();
        return v1;
    }
}

