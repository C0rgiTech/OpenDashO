package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDomRewriter;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompositeNodeCollector;
import com.preemptive.dasho.CompositeNodeTransformer;
import com.preemptive.dasho.DomNodeTransformer;
import com.preemptive.dasho.DomTreeHelper;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.NamedAttributeCollector;
import com.preemptive.dasho.RecursiveNodeSelector;
import java.util.List;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;

public final class CacheConfigParser
extends AbstractDomRewriter {
    private static final DomNodeTransformer cacheManagerPeerProviderFactory = new NamedAttributeCollector("class");
    private static final DomNodeTransformer cacheManagerPeerListenerFactory = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("cacheManagerEventListenerFactory")).add(new RecursiveNodeSelector("cacheManagerPeerProviderFactory")).add(new RecursiveNodeSelector("cacheManagerPeerListenerFactory"))).add(cacheManagerPeerProviderFactory);
    private static final DomNodeTransformer cacheManagerEventListenerFactory = new CompositeNodeTransformer(new CompositeNodeCollector(new RecursiveNodeSelector("defaultCache")).add(new RecursiveNodeSelector("cache"))).add(new CompositeNodeCollector(new RecursiveNodeSelector("cacheEventListenerFactory")).add(new RecursiveNodeSelector("cacheExtensionFactory")).add(new RecursiveNodeSelector("cacheLoaderFactory")).add(new RecursiveNodeSelector("bootstrapCacheLoaderFactory")).add(new RecursiveNodeSelector("cacheExceptionHandlerFactory"))).add(cacheManagerPeerProviderFactory);

    public CacheConfigParser(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        this.applyConfiguration(DomTreeHelper.findMatchingElements(this.document, cacheManagerPeerListenerFactory));
        this.applyConfiguration(DomTreeHelper.findMatchingElements(this.document, cacheManagerEventListenerFactory));
    }

    private final void applyConfiguration(List<Node> param1) {
        for (Node v3 : param1) {
            this.setAttributeValue((Attr)v3);
        }
    }

    private final void setAttributeValue(Attr param1) {
        ClassInfo v3;
        String v2;
        if (param1 != null && (v2 = param1.getValue().trim()).length() > 0 && (v3 = this.rewriteDocument(v2)) != null) {
            param1.setValue(CacheConfigParser.rewriteElement((ClassInfo)v3));
        }
    }
}

