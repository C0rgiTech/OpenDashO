package com.preemptive.dasho;

import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.MethodParameters;
import com.preemptive.dasho.ParsedMemberReference;
import com.preemptive.dasho.ProjectXmlHandler;
import com.preemptive.dasho.RuleKind;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.XmlDocument;
import java.util.Stack;

public final class TaglibClassNormalizer
extends ProjectXmlHandler {
    private static final String[] FUNCTIONS = new String[]{"function", "function-class"};
    private static final String[] FUNCTION_SIGNATURES = new String[]{"function", "function-signature"};
    private static final String[] TAG_CLASSES = new String[]{"tag", "tag-class"};
    private static final String[] TAG_EXTRA_INFO_CLASSES = new String[]{"tag", "tei-class"};
    private static final String[] TAG_EXTRA_INFO_ALIASES = new String[]{"tag", "teiclass"};
    private static final String[] LISTENERS = new String[]{"listener", "listener-class"};
    private static final String[] VALIDATORS = new String[]{"validator", "validator-class"};
    private String pendingFunctionName;

    public TaglibClassNormalizer(XmlDocument param1) {
        super(param1);
    }

    @Override
    public void finish() {
        if (TaglibClassNormalizer.isAnyMissing((Stack)this.elementStack, (String[])FUNCTIONS)) {
            this.pendingFunctionName = this.getElementName();
            return;
        }
        if (TaglibClassNormalizer.isAnyMissing((Stack)this.elementStack, (String[])FUNCTION_SIGNATURES)) {
            if (this.pendingFunctionName != null) {
                ParsedMemberReference v1 = ParsedMemberReference.parse(this.getElementName());
                if (v1 != null) {
                    MethodParameters v2 = StringUtils.isNumeric(v1.getArguments()) ? MethodParameters.EMPTY : MethodParameters.parseParameters(v1.getArguments());
                    this.addMethodRule(this.pendingFunctionName, "public", v1.getName(), v2, true, false, RuleKind.SERVLET_RULE);
                }
                this.pendingFunctionName = null;
            }
            return;
        }
        if (TaglibClassNormalizer.isAnyMissing((Stack)this.elementStack, (String[])TAG_CLASSES)) {
            this.addDirective(this.getElementName(), EntryPointType.PUBLIC_MEMBER_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (TaglibClassNormalizer.isAnyMissing((Stack)this.elementStack, (String[])TAG_EXTRA_INFO_CLASSES) || TaglibClassNormalizer.isAnyMissing((Stack)this.elementStack, (String[])TAG_EXTRA_INFO_ALIASES)) {
            this.addDirective(this.getElementName(), EntryPointType.SERVLET_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (TaglibClassNormalizer.isAnyMissing((Stack)this.elementStack, (String[])LISTENERS)) {
            this.addDirective(this.getElementName(), EntryPointType.SERVLET_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
        if (TaglibClassNormalizer.isAnyMissing((Stack)this.elementStack, (String[])VALIDATORS)) {
            this.addDirective(this.getElementName(), EntryPointType.SERVLET_CLASS, true, RuleKind.SERVLET_RULE);
            return;
        }
    }
}

