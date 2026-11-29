package com.preemptive.dasho;

import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.ProjectXmlHandler;
import com.preemptive.dasho.RuleKind;
import com.preemptive.dasho.XmlDocument;
import java.util.Stack;

public final class ClassInjectionProcessor
extends ProjectXmlHandler {
    private static final String[] FILTER_CLASS = new String[]{"filter", "filter-class"};
    private static final String[] SERVLET_CLASS = new String[]{"servlet", "servlet-class"};
    private static final String[] ERROR_PAGE_EXCEPTION_TYPE = new String[]{"error-page", "exception-type"};
    private static final String[] EJB_REF_HOME = new String[]{"ejb-ref", "home"};
    private static final String[] EJB_REF_REMOTE = new String[]{"ejb-ref", "remote"};
    private static final String[] EJB_LOCAL_REF_LOCAL_HOME = new String[]{"ejb-local-ref", "local-home"};
    private static final String[] LISTENER_CLASS = new String[]{"listener", "listener-class"};

    public ClassInjectionProcessor(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void finish() {
        if (ClassInjectionProcessor.isAnyMissing((Stack)this.elementStack, (String[])SERVLET_CLASS)) {
            this.addDirective(this.getElementName(), EntryPointType.SERVLET_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (ClassInjectionProcessor.isAnyMissing((Stack)this.elementStack, (String[])ERROR_PAGE_EXCEPTION_TYPE)) {
            this.addDirective(this.getElementName(), EntryPointType.PUBLIC_MEMBER_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (ClassInjectionProcessor.isAnyMissing((Stack)this.elementStack, (String[])FILTER_CLASS)) {
            this.addDirective(this.getElementName(), EntryPointType.PUBLIC_MEMBER_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (ClassInjectionProcessor.isAnyMissing((Stack)this.elementStack, (String[])EJB_REF_HOME)) {
            this.addDirective(this.getElementName(), EntryPointType.ENTERPRISE_JAVA_BEAN, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (ClassInjectionProcessor.isAnyMissing((Stack)this.elementStack, (String[])EJB_REF_REMOTE)) {
            this.addDirective(this.getElementName(), EntryPointType.ENTERPRISE_JAVA_BEAN, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (ClassInjectionProcessor.isAnyMissing((Stack)this.elementStack, (String[])EJB_LOCAL_REF_LOCAL_HOME)) {
            this.addDirective(this.getElementName(), EntryPointType.ENTERPRISE_JAVA_BEAN, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (ClassInjectionProcessor.isAnyMissing((Stack)this.elementStack, (String[])LISTENER_CLASS)) {
            this.addDirective(this.getElementName(), EntryPointType.PUBLIC_MEMBER_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
    }
}

