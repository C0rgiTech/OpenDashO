package com.preemptive.dasho.android;

import com.preemptive.dasho.support.io.AbstractResourceRewriter;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

public final class ManifestRewriter
extends AbstractResourceRewriter {
    private static final Attributes.Name PREMAIN_CLASS = new Attributes.Name("Premain-Class");
    private static final Attributes.Name AGENT_CLASS = new Attributes.Name("Agent-Class");
    private static final Attributes.Name RESOURCE_MAIN_CLASS = new Attributes.Name("Rsrc-Main-Class");

    public ManifestRewriter(ClassRepository param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public final InputStream rewrite(String param1, InputStream param2) throws Exception {
        this.logRewriting(param1);
        ByteArrayOutputStream v3 = new ByteArrayOutputStream();
        this.readManifest(param2).write(v3);
        return new ByteArrayInputStream(v3.toByteArray());
    }

    public final Manifest readManifest(InputStream param1) throws IOException {
        Manifest v2;
        try {
            v2 = this.rewriteManifest(new Manifest(param1));
        }
        finally {
            FileUtils.closeQuietly(param1);
        }
        return v2;
    }

    public final Manifest readManifestWithMultiRelease(InputStream param1, boolean param2) throws IOException {
        Manifest v3;
        try {
            v3 = this.rewriteManifestWithMultiRelease(new Manifest(param1), param2);
        }
        finally {
            FileUtils.closeQuietly(param1);
        }
        return v3;
    }

    public final Manifest rewriteManifest(Manifest param1) {
        return this.rewriteManifestAttributes(ManifestRewriter.stripSignatures(param1));
    }

    public final Manifest rewriteManifestWithMultiRelease(Manifest param1, boolean param2) {
        Manifest v3 = this.rewriteManifest(param1);
        if (param2) {
            v3.getMainAttributes().putValue("Multi-Release", "true");
        }
        return v3;
    }

    private final void rewriteAttribute(Attributes param1, Attributes.Name param2) {
        String v5;
        ClassInfo v4;
        String v3 = param1.getValue(param2);
        if (v3 != null && (v4 = this.findClassDefinition(v3)) != null && (v5 = v4.getPackageName()) != null) {
            param1.put(param2, v5);
        }
    }

    public final Manifest rewriteManifestAttributes(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        this.rewriteAttribute(v2, Attributes.Name.MAIN_CLASS);
        this.rewriteAttribute(v2, PREMAIN_CLASS);
        this.rewriteAttribute(v2, AGENT_CLASS);
        this.rewriteAttribute(v2, RESOURCE_MAIN_CLASS);
        return param1;
    }

    public static Manifest stripSignatures(Manifest param0) {
        Attributes v1 = param0.getMainAttributes();
        v1.remove(Attributes.Name.SIGNATURE_VERSION);
        Map<String, Attributes> v2 = param0.getEntries();
        Iterator<String> v3 = new ArrayList<String>(v2.keySet()).iterator();
        while (true) {
            Attributes v5;
            String v4;
            if (v3.hasNext()) {
                v4 = v3.next();
                v5 = param0.getAttributes(v4);
                for (Object name0 : new ArrayList<Object>(v5.keySet())) {
                    Attributes.Name name = (Attributes.Name)name0;
                    String v8 = name.toString();
                    if (!v8.endsWith("-Digest") && v8.indexOf("-Digest-") <= 0 && !v8.equals("Magic")) continue;
                    v5.remove(name);
                }
            } else {
                return param0;
            }
            if (!v5.isEmpty()) continue;
            v2.remove(v4);
        }
    }
}
