package com.preemptive.dasho;

import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.util.HashSet;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Set;
import javax.servlet.ServletContextAttributeEvent;
import javax.servlet.ServletContextAttributeListener;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class ManagedAttributeRegistrar
implements ServletContextListener,
ServletContextAttributeListener {
    private static final Logger LOG = ResourceLoader.getLogger(ManagedAttributeRegistrar.class);
    public final Set<String> managedAttributes = new HashSet<String>();
    public final ContextHandler attributeMap;

    public ManagedAttributeRegistrar(ContextHandler param1, String ... param2) {
        this.attributeMap = param1;
        int v3 = param2.length;
        int v4 = 0;
        while (true) {
            if (v4 >= v3) {
                if (!LOG.isDebugEnabled()) return;
                LOG.debug("managedAttributes {}", this.managedAttributes);
                return;
            }
            String v5 = param2[v4];
            this.managedAttributes.add(v5);
            ++v4;
        }
    }

    @Override
    public void attributeReplaced(ServletContextAttributeEvent param1) {
        if (this.managedAttributes.contains(param1.getName())) {
            this.attributeReplaced(param1.getName(), param1.getValue(), param1.getServletContext().getAttribute(param1.getName()));
        }
    }

    @Override
    public void attributeRemoved(ServletContextAttributeEvent param1) {
        if (this.managedAttributes.contains(param1.getName())) {
            this.attributeReplaced(param1.getName(), param1.getValue(), null);
        }
    }

    @Override
    public void attributeAdded(ServletContextAttributeEvent param1) {
        if (this.managedAttributes.contains(param1.getName())) {
            this.attributeReplaced(param1.getName(), null, param1.getValue());
        }
    }

    @Override
    public void contextInitialized(ServletContextEvent param1) {
        Enumeration v2 = this.attributeMap.getServletContext().getAttributeNames();
        while (v2.hasMoreElements()) {
            String v3 = (String)v2.nextElement();
            if (!this.managedAttributes.contains(v3)) continue;
            this.attributeReplaced(v3, null, param1.getServletContext().getAttribute(v3));
        }
        return;
    }

    @Override
    public void contextDestroyed(ServletContextEvent param1) {
        Enumeration v2 = this.attributeMap.getServletContext().getAttributeNames();
        while (v2.hasMoreElements()) {
            String v3 = (String)v2.nextElement();
            if (!this.managedAttributes.contains(v3)) continue;
            this.attributeReplaced(v3, param1.getServletContext().getAttribute(v3), null);
        }
        return;
    }

    public void attributeReplaced(String param1, Object param2, Object param3) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("update {} {}->{} on {}", param1, param2, param3, this.attributeMap);
        }
        this.attributeMap.updateBean(param2, param3, false);
    }
}

