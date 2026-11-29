package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDomRewriter;
import com.preemptive.dasho.AbstractResourceRewriter;
import com.preemptive.dasho.AndroidManifestRenamer;
import com.preemptive.dasho.ArchiveEntryStreamFilter;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.FileTreeExtractor;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.JnlpDescriptorNormalizer;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ManifestRewriter;
import com.preemptive.dasho.MidletManifestReader2;
import com.preemptive.dasho.PackageNameQualifier;
import com.preemptive.dasho.StrutsFunctionHandler;
import com.preemptive.dasho.WebXmlTemplateRules;
import com.preemptive.exception.DashOError;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;

public final class ResourceLoader2
implements ArchiveEntryStreamFilter {
    private final LogPrintStream logStream;
    private final ClassRepository classPool;

    public ResourceLoader2(LogPrintStream param1, ClassRepository param2) {
        this.logStream = param1;
        this.classPool = param2;
    }

    @Override
    public InputStream filterEntryStream(String param1, InputStream param2) {
        if (this.logStream.isEnabled()) {
            this.logStream.println("Checking non-class file " + param1 + " for rewrite");
        }
        assert (param1 != null) : "null name";
        assert (param2 != null) : "null stream for " + param1;
        File v3 = new File(param1);
        String v4 = v3.getName().toLowerCase();
        if (v4.equals("androidmanifest.xml")) {
            return this.resolveWithLoader(param1, param2, new AndroidManifestRenamer(this.classPool, this.logStream));
        }
        if (v4.endsWith(".jad")) {
            return this.resolveWithLoader(param1, param2, new MidletManifestReader2(this.classPool, this.logStream));
        }
        if (v4.endsWith(".jnlp")) {
            return this.resolveWithLoader(param1, param2, new JnlpDescriptorNormalizer(this.classPool, this.logStream));
        }
        if (v4.equals("manifest.mf") && v3.getParentFile().getName().toLowerCase().equals("meta-inf")) {
            return this.resolveWithLoader(param1, param2, new ManifestRewriter(this.classPool, this.logStream));
        }
        if (v4.equals("web.xml") && v3.getParentFile().getName().toLowerCase().equals("web-inf")) {
            return this.resolveWithLoader(param1, param2, new WebXmlTemplateRules(this.classPool, this.logStream));
        }
        if (param1.endsWith(".hbm.xml")) {
            return this.resolveWithLoader(param1, param2, new PackageNameQualifier(this.classPool, this.logStream));
        }
        if (v4.endsWith(".tld")) {
            return this.resolveWithLoader(param1, param2, new StrutsFunctionHandler(this.classPool, this.logStream));
        }
        if (!v4.endsWith(".xml")) return param2;
        try {
            return AbstractDomRewriter.rewriteResource(param1, param2, this.classPool, this.logStream);
        }
        catch (RuntimeException v5) {
            throw v5;
        }
        catch (Exception exception) {
            return param2;
        }
    }

    private final InputStream resolveWithLoader(String param1, InputStream param2, AbstractResourceRewriter param3) {
        try {
            if (param1.equals("base/manifest/AndroidManifest.xml")) {
                return param2;
            }
            ByteArrayOutputStream v4 = new ByteArrayOutputStream();
            InputStream v5;
            try {
                FileTreeExtractor.copyStream(param2, v4);
                v5 = param3.rewrite(param1, new ByteArrayInputStream(v4.toByteArray()));
            }
            catch (RuntimeException runtimeException) {
                throw runtimeException;
            }
            catch (Exception exception) {
                throw new DashOError("Unable to rewrite " + param1 + " - " + exception.getLocalizedMessage(), exception);
            }
            return v5;
        }
        finally {
            FileUtils.closeQuietly(param2);
        }
    }
}

