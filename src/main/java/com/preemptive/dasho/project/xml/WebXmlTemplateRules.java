package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.logging.LogPrintStream;

public final class WebXmlTemplateRules
extends AbstractDomRewriter {
    private static final DomNodeTransformer SERVLET_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("servlet")).add(new ChildNodeCollector("servlet-class"));
    private static final DomNodeTransformer FILTER_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("filter")).add(new ChildNodeCollector("filter-class"));
    private static final DomNodeTransformer LISTENER_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("listener")).add(new ChildNodeCollector("listener-class"));
    private static final DomNodeTransformer ERROR_PAGE_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("error-page")).add(new ChildNodeCollector("exception-type"));
    private static final DomNodeTransformer EJB_REF_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("ejb-ref")).add(new CompositeNodeCollector(new ChildNodeCollector("home")).add(new ChildNodeCollector("remote")));
    private static final DomNodeTransformer EJB_LOCAL_REF_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("ejb-local-ref")).add(new ChildNodeCollector("local-home"));
    private static final DomNodeTransformer CONTEXT_PARAM_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("context-param")).add(new ChildNodeCollector("param-value"));
    private static final DomNodeTransformer RESOURCE_REF_RULE = new CompositeNodeTransformer(new RecursiveNodeSelector("resource-ref")).add(new ChildNodeCollector("res-type"));
    private static final DomNodeTransformer WEB_XML_TEMPLATE = new CompositeNodeCollector(SERVLET_RULE).add(FILTER_RULE).add(LISTENER_RULE).add(ERROR_PAGE_RULE).add(EJB_REF_RULE).add(EJB_LOCAL_REF_RULE).add(CONTEXT_PARAM_RULE).add(RESOURCE_REF_RULE);

    public WebXmlTemplateRules(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public void normalize() {
        this.rewriteElements(DomTreeHelper.findMatchingElements(this.document, WEB_XML_TEMPLATE));
    }
}
