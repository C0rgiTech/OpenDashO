package com.preemptive.dasho;

import com.preemptive.dasho.ClassInjectionProcessor;
import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.ClassReferenceCollector2;
import com.preemptive.dasho.JarManifestAnalyzer;
import com.preemptive.dasho.JarProcessor;
import com.preemptive.dasho.JmodFileArchive;
import com.preemptive.dasho.JnlpDescriptorHandler;
import com.preemptive.dasho.XmlDocument;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.Manifest;

public class WarArchive
extends JarManifestAnalyzer {
    private static String webInfClassesPrefix = "web-inf/classes/";
    private JmodFileArchive innerArchive;
    private final List<XmlDocument> resources = new ArrayList<XmlDocument>();
    private final Map<String, XmlDocument> resourcesByName = new HashMap<String, XmlDocument>();
    private Manifest manifest;
    private JmodFileArchive archive;
    private boolean hasWebInfClasses = false;
    private boolean hasBootInfClasses = false;
    private final boolean springBootLayout;

    public WarArchive(File param1, ClassMemberRegistry param2, boolean param3) throws IOException {
        super(param1, false, param2);
        this.setValidating(true);
        this.springBootLayout = param3;
        if (this.archive == null) {
            this.setHasWebInfClasses(false);
            this.archive = new JmodFileArchive(param1.getAbsolutePath(), new ClassMemberRegistry());
            this.archive.setValidating(true);
            this.archive.setDirty(this.isDirty());
        }
    }

    @Override
    public XmlDocument getElementById(String param1) {
        XmlDocument v2 = super.getElementById(param1);
        if (v2 == null) {
            v2 = this.resourcesByName.get(param1);
        }
        return v2;
    }

    public XmlDocument getInnerArchive() {
        return this.innerArchive;
    }

    public List<XmlDocument> getResources() {
        return this.resources;
    }

    public XmlDocument getArchive() {
        return this.archive;
    }

    public List<XmlDocument> getAllResources() {
        return new ArrayList<XmlDocument>(this.resourcesByName.values());
    }

    @Override
    public void readEntries() throws IOException {
        this.normalize();
        this.readEntries(new JarProcessor(){

            @Override
            public void beginEntries(String param1) {
                WarArchive.this.setSystemId(param1);
            }

            @Override
            public void processEntry(JarEntry param1) throws IOException {
                String v2 = param1.getName().toLowerCase();
                if (v2.toLowerCase(Locale.ROOT).startsWith("web-inf/classes")) {
                    WarArchive.setWebInfClassesFlag(WarArchive.this, true);
                }
                if (v2.toLowerCase(Locale.ROOT).startsWith("boot-inf/classes")) {
                    WarArchive.setBootInfClassesFlag(WarArchive.this, true);
                }
                if (WarArchive.this.manifest == null) {
                    WarArchive.accessSetManifest(WarArchive.this, this.getManifest());
                    if (WarArchive.this.innerArchive == null) {
                        WarArchive.accessSetInnerArchive(WarArchive.this, new JmodFileArchive(WarArchive.this.getClassesPrefix(), new ClassMemberRegistry()));
                        WarArchive.this.innerArchive.setValidating(true);
                        WarArchive.this.innerArchive.setDirty(WarArchive.this.isDirty());
                    }
                }
                if (v2.equals("meta-inf/manifest.mf")) {
                    WarArchive.this.visitManifest(param1);
                    return;
                }
                if (WarArchive.this.springBootLayout) {
                    return;
                }
                if (v2.equals("meta-inf/context.xml")) {
                    return;
                }
                if (v2.equals("meta-inf/sun-jaxws.xml")) {
                    return;
                }
                if (v2.endsWith(".jad")) {
                    WarArchive.this.collectResource(param1);
                    return;
                }
                if (v2.equals("web-inf/web.xml")) {
                    WarArchive.this.visitWebXml(param1);
                    return;
                }
                if (v2.equals("web-inf/faces-config.xml") || v2.equals("meta-inf/faces-config.xml")) {
                    return;
                }
                if (v2.endsWith("jboss-web.xml")) {
                    return;
                }
                if (v2.startsWith("web-inf/tags/") && (v2.endsWith(".tag") || v2.endsWith(".tagx"))) {
                    WarArchive.this.collectClass(param1);
                    return;
                }
                if (v2.startsWith("web-inf/") && v2.endsWith(".tld")) {
                    WarArchive.this.collectPackage(param1);
                    return;
                }
                if (v2.endsWith(".jnlp")) {
                    WarArchive.this.visitJnlp(param1);
                    return;
                }
                if (v2.endsWith(".jsp")) {
                    WarArchive.this.visitJsp(param1);
                    return;
                }
                if (v2.endsWith(".hbm.xml")) {
                    WarArchive.this.collectXml(param1);
                    return;
                }
                if (v2.endsWith(".xml")) {
                    if (!WarArchive.this.isSigned()) {
                        WarArchive.this.visitXmlEntry(param1);
                    }
                    return;
                }
            }
        });
        this.readEntries(new JarProcessor(){

            @Override
            public void beginEntries(String param1) {
            }

            @Override
            public void processEntry(JarEntry param1) throws IOException {
                String v2 = param1.getName().toLowerCase();
                if (v2.startsWith("web-inf/classes/")) {
                    WarArchive.this.visitEntry(this, param1);
                    return;
                }
                if (v2.startsWith("web-inf/lib/")) {
                    WarArchive.this.visitWebInfLib(param1);
                    return;
                }
                if (v2.endsWith(".jar")) {
                    WarArchive.this.addResourceToIndex(param1);
                    return;
                }
            }
        });
        this.analyze();
        this.removeWhitespace();
    }

    public boolean hasManifest() {
        return this.manifest != null;
    }

    public boolean isSpringBoot() {
        if (!this.hasManifest()) {
            return false;
        }
        Attributes v1 = this.manifest.getMainAttributes();
        return v1.getValue("Spring-Boot-Version") != null;
    }

    public void setHasWebInfClasses(boolean param1) {
        this.hasWebInfClasses = param1;
    }

    public boolean hasWebInfClasses() {
        return this.hasWebInfClasses;
    }

    public Attributes getMainAttributes() {
        if (!this.hasManifest()) {
            return null;
        }
        return this.manifest.getMainAttributes();
    }

    public String getSpringBootClasses() {
        Attributes v1 = this.getMainAttributes();
        return v1.getValue("Spring-Boot-Classes");
    }

    public String getClassesPrefix() {
        String v1 = this.isSpringBoot() ? this.getSpringBootClasses() : "WEB-INF/classes/";
        return v1;
    }

    private final void addResourceToIndex(JarEntry param1) throws IOException {
        XmlDocument v2 = this.createResource(param1);
        this.resourcesByName.put(v2.getJarPath(), v2);
    }

    private final void visitJnlp(JarEntry param1) throws IOException {
        this.setSystemId(param1.getName());
        this.parseWithHandler(this.openEntry(param1), new JnlpDescriptorHandler(this));
    }

    private final void visitJsp(JarEntry param1) {
        this.setSystemId(param1.getName());
    }

    private final void visitWebInfLib(JarEntry param1) throws IOException {
        String v2 = param1.getName().toLowerCase();
        if (v2.toLowerCase().endsWith(".jar")) {
            this.resources.add(this.createResource(param1));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final XmlDocument createResource(JarEntry param1) throws IOException {
        JmodFileArchive v2 = new JmodFileArchive(param1.getName(), this.openEntry(param1), new ClassMemberRegistry());
        v2.setDirty(this.isDirty());
        try {
            this.copyConfiguration(v2);
            ((XmlDocument)v2).readEntries();
            return v2;
        }
        finally {
            this.importFrom(v2);
        }
    }

    private final void visitEntry(JarProcessor param1, JarEntry param2) throws IOException {
        String v3 = param2.getName().toLowerCase();
        if (v3.toLowerCase().endsWith(".class")) {
            if (this.innerArchive == null) {
                this.innerArchive = new JmodFileArchive("WEB-INF/classes", new ClassMemberRegistry());
                this.innerArchive.setValidating(true);
                this.innerArchive.setDirty(this.isDirty());
            }
            this.setEncoding(v3.substring(16));
            JmodFileArchive jmodFileArchive = this.innerArchive;
            param1.parse(this.openEntry(param2), new ClassReferenceCollector2(jmodFileArchive, jmodFileArchive.getClassRegistry()), this.getLineNumber(), v3);
        }
    }

    private final void visitManifest(JarEntry param1) throws IOException {
        this.setSystemId(param1.getName());
        InputStream v2 = this.openEntry(param1);
        Throwable v3 = null;
        try {
            this.manifest = new Manifest(v2);
            this.hasClassPathAttribute(this.manifest);
            this.hasEndorsedDirectory(this.manifest);
            if (v2 == null) return;
        }
        catch (Throwable v4) {
            try {
                v3 = v4;
                throw v4;
            }
            catch (Throwable v5) {
                if (v2 == null) throw v5;
                if (v3 != null) {
                    try {
                        v2.close();
                        throw v5;
                    }
                    catch (Throwable v6) {
                        v3.addSuppressed(v6);
                    }
                    throw v5;
                } else {
                    v2.close();
                }
                throw v5;
            }
        }
        v2.close();
        return;
    }

    private final void visitWebXml(JarEntry param1) throws IOException {
        this.setSystemId(param1.getName());
        this.parseWithHandler(this.openEntry(param1), new ClassInjectionProcessor(this));
    }

    public static /* synthetic */ boolean setWebInfClassesFlag(WarArchive param0, boolean param1) {
        param0.hasWebInfClasses = param1;
        return param1;
    }

    public static /* synthetic */ boolean setBootInfClassesFlag(WarArchive param0, boolean param1) {
        param0.hasBootInfClasses = param1;
        return param1;
    }

    public static /* synthetic */ Manifest accessSetManifest(WarArchive param0, Manifest param1) {
        param0.manifest = param1;
        return param1;
    }

    public static /* synthetic */ JmodFileArchive accessSetInnerArchive(WarArchive param0, JmodFileArchive param1) {
        param0.innerArchive = param1;
        return param1;
    }

    public static /* synthetic */ String getWebInfClassesPrefix() {
        return "web-inf/classes/";
    }

    public static JmodFileArchive accessInnerArchive(WarArchive inst) {
        return inst.innerArchive;
    }

    public static boolean accessSpringBootLayout(WarArchive inst) {
        return inst.springBootLayout;
    }
}
