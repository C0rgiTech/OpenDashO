package com.preemptive.dasho.support.io;

import com.preemptive.dasho.android.AndroidManifestHandler;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.bytecode.asm.ClassReferenceCollector2;
import com.preemptive.dasho.project.xml.HibernateMappingHandler;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.project.xml.MidletManifestReader;
import com.preemptive.dasho.project.rules.RuleKind;
import com.preemptive.dasho.project.xml.TaglibClassNormalizer;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarInputStream;
import java.util.jar.Manifest;
import java.util.logging.Level;
import org.objectweb.asm.ClassVisitor;

public abstract class JarManifestAnalyzer
extends XmlDocument {
    private static final Attributes.Name PREMAIN_CLASS = new Attributes.Name("Premain-Class");
    private static final Attributes.Name AGENT_CLASS = new Attributes.Name("Agent-Class");
    private static final Attributes.Name BOOT_CLASS_PATH = new Attributes.Name("Boot-Class-Path");
    private static final Attributes.Name RESOURCE_MAIN_CLASS = new Attributes.Name("Rsrc-Main-Class");
    private final File jarFile;
    private final String jarPath;
    private JarInputStream jarStream;
    private final boolean hasMainClass;
    private JarProcessor entryReader;
    private final boolean signedJar;

    public JarManifestAnalyzer(File param1, boolean param2, ClassMemberRegistry param3) throws IOException {
        this(param1, param1.getPath(), param2 ? null : new JarInputStream((InputStream)new FileInputStream(param1), false), param2, param3);
    }

    public JarManifestAnalyzer(String param1, ClassMemberRegistry param2) {
        this(null, param1, null, false, param2);
    }

    public JarManifestAnalyzer(String param1, InputStream param2, ClassMemberRegistry param3) throws IOException {
        this(null, param1, new JarInputStream(param2, false), false, param3);
    }

    private JarManifestAnalyzer(File param1, String param2, JarInputStream param3, boolean param4, ClassMemberRegistry param5) {
        super(param5);
        this.jarFile = param1;
        this.jarPath = param2;
        this.jarStream = param3;
        this.hasMainClass = param4;
        this.signedJar = param2.toLowerCase().endsWith("android.jar");
    }

    public boolean isSigned() {
        return this.signedJar;
    }

    @Override
    public File getJarFile() {
        return this.jarFile != null ? this.jarFile : new File(this.jarPath);
    }

    @Override
    public String getJarPath() {
        return this.jarPath;
    }

    public final void readEntries(JarProcessor param1) throws IOException {
        if (this.jarStream == null && !this.hasMainClass) {
            this.jarStream = new JarInputStream((InputStream)new FileInputStream(this.getJarFile()), false);
        }
        this.entryReader = param1;
        param1.beginEntries(this.jarPath);
        try {
            if (this.hasMainClass) {
                param1.processJarFile(new JarFile(this.getJarFile()));
            } else {
                param1.processStream(this.jarStream);
            }
            return;
        }
        finally {
            param1.setSourceLabel(this.jarPath);
            this.entryReader = null;
            this.jarStream = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void visitEntry(JarEntry param1, ClassVisitor param2) throws IOException {
        try (InputStream v3 = this.openEntry(param1);){
            this.entryReader.parse(v3, param2, this.getLineNumber(), param1.getName());
            return;
        }
    }

    public void collectPackage(JarEntry param1) throws IOException {
        this.setSystemId(param1.getName());
        this.parseWithHandler(this.openEntry(param1), new TaglibClassNormalizer(this));
    }

    public void collectClass(JarEntry param1) {
        this.setSystemId(param1.getName());
    }

    public void collectResource(JarEntry param1) throws IOException {
        this.setSystemId(param1.getName());
        new MidletManifestReader(this).readManifest(this.openEntry(param1));
    }

    public void collectEntry(JarEntry param1) {
        this.setSystemId(param1.getName());
    }

    private final boolean isClassFile(String param1) {
        return false;
    }

    public void visitXmlEntry(JarEntry param1) {
        String v2 = param1.getName();
        if (this.isClassFile(v2)) {
            logger.log(Level.INFO, "Ignoring XML in " + v2);
            return;
        }
        try {
            this.writeDocument(v2, this.parseDocument(this.openEntry(param1)));
        }
        catch (IOException v3) {
            logger.log(Level.WARNING, "Unable to parse XML in " + v2, v3);
        }
    }

    public void collectXml(JarEntry param1) throws IOException {
        this.setSystemId(param1.getName());
        this.parseWithHandler(this.openEntry(param1), new HibernateMappingHandler(this));
    }

    public void collectService(JarEntry param1) throws IOException {
        this.setSystemId(param1.getName());
        this.parseWithHandler(this.openEntry(param1), new AndroidManifestHandler(this));
    }

    public InputStream openEntry(JarEntry param1) throws IOException {
        return this.entryReader.openEntry(param1);
    }

    public boolean hasMainMethod(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        String v3 = v2.getValue(Attributes.Name.MAIN_CLASS);
        if (v3 != null && v3.length() != 0) {
            this.createEntryWithFlags(v3, "public static", "main", MethodParameters.OBJECT, true, false, RuleKind.ENTRY_POINT_RULE);
            return true;
        }
        return false;
    }

    public boolean hasPremainMethod(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        String v3 = v2.getValue(PREMAIN_CLASS);
        if (v3 != null && v3.length() != 0) {
            this.createEntryWithFlags(v3, "public static", "premain", ClassReferenceCollector2.INSTRUMENTATION_CLASSES, true, false, RuleKind.ENTRY_POINT_RULE);
            this.createEntryWithFlags(v3, "public static", "premain", ClassReferenceCollector2.STRING_CLASS_NAME, true, false, RuleKind.ENTRY_POINT_RULE);
            return true;
        }
        return false;
    }

    public boolean hasAgentMainMethod(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        String v3 = v2.getValue(AGENT_CLASS);
        if (v3 != null && v3.length() != 0) {
            this.createEntryWithFlags(v3, "public static", "agentmain", ClassReferenceCollector2.INSTRUMENTATION_CLASSES, true, false, RuleKind.ENTRY_POINT_RULE);
            this.createEntryWithFlags(v3, "public static", "agentmain", ClassReferenceCollector2.STRING_CLASS_NAME, true, false, RuleKind.ENTRY_POINT_RULE);
            return true;
        }
        return false;
    }

    public boolean hasServerMainMethod(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        String v3 = v2.getValue(RESOURCE_MAIN_CLASS);
        if (v3 != null && v3.length() != 0) {
            this.createEntryWithFlags(v3, "public static", "main", MethodParameters.OBJECT, true, false, RuleKind.ENTRY_POINT_RULE);
            return true;
        }
        return false;
    }

    public boolean hasClassPathAttribute(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        String v3 = v2.getValue(Attributes.Name.CLASS_PATH);
        if (v3 != null && v3.length() != 0) {
            this.setAttributeNames(v3.split(" "));
            return true;
        }
        return false;
    }

    public boolean hasBootClassPathAttribute(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        String v3 = v2.getValue(BOOT_CLASS_PATH);
        if (v3 != null && v3.length() != 0) {
            this.setAttributeNames(v3.split(" "));
            return true;
        }
        return false;
    }

    public boolean hasEndorsedDirectory(Manifest param1) {
        Attributes v2 = param1.getMainAttributes();
        String v3 = v2.getValue(Attributes.Name.EXTENSION_LIST);
        if (v3 != null && v3.length() != 0) {
            String v4 = System.getProperty("java.home");
            for (String v8 : v3.split(" ")) {
                this.setPublicId(v4 + File.separator + "lib" + File.separator + "ext" + File.separator + v8 + ".jar");
            }
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void analyze() throws IOException {
        File v1 = this.jarFile == null ? new File("") : this.jarFile.getParentFile();
        for (String v3 : this.getDeclaredNames()) {
            File v5;
            XmlDocument v4 = this.getElementById(v3);
            if (v4 != null || !(v5 = new File(v1, v3)).canRead()) continue;
            v4 = new JmodFileArchive(v5, new ClassMemberRegistry());
            try {
                this.copyConfiguration(v4);
                v4.readEntries();
                this.appendChild(v3, v4);
            }
            catch (IOException iOException) {
            }
            finally {
                this.importFrom(v4);
            }
        }
    }
}
