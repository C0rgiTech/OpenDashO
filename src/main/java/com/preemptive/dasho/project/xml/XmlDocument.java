package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.bytecode.asm.AbstractClassVisitor;
import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.bytecode.model.ClassPathResourceEntry;
import com.preemptive.dasho.support.logging.DashoLogger;
import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.bytecode.model.FieldReferenceItem;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.json.GsonBuilder;
import com.preemptive.dasho.project.rules.LibraryFileLocation;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.support.http.NameValuePair;
import com.preemptive.dasho.app.OptionToggle;
import com.preemptive.dasho.bytecode.model.ParsedMethodDescriptor2;
import com.preemptive.dasho.project.rules.PrivilegedPackageFilter;
import com.preemptive.dasho.support.logging.ProgressListener;
import com.preemptive.dasho.project.rules.RuleKind;
import com.preemptive.dasho.bytecode.model.SignatureParser;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.EntityResolver;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public abstract class XmlDocument
implements Comparable<XmlDocument>,
OptionToggle {
    private static final Pattern ENTITY_PATTERN = Pattern.compile("\\.");
    private static final EntityResolver entityResolver = new EmptyEntityResolver();
    private final SAXParserFactory saxParserFactory;
    private final DocumentBuilderFactory documentBuilderFactory;
    private boolean namespaceAware = false;
    private boolean validating = false;
    private boolean xincludeAware;
    public String systemId = null;
    private final List<NameValuePair> errors = new ArrayList<NameValuePair>();
    private final Set<String> attributeNames = new TreeSet<String>();
    public final List<String> childNames = new ArrayList<String>();
    private final Set<String> declaredNames = new TreeSet<String>();
    private final Set<String> elementNames = new TreeSet<String>();
    private final Set<String> removedNames = new HashSet<String>();
    private final Set<String> doctypeNames = new TreeSet<String>();
    private final HashMap<String, XmlDocument> attributeValues = new HashMap();
    private final Set<MemberDescriptor> elementSet = new TreeSet<MemberDescriptor>();
    private final ArrayList<ProgressListener> roots = new ArrayList();
    private final AbstractClassVisitor registry = new GsonBuilder(){

        @Override
        public void visitAttributeName(String param1) {
            XmlDocument.this.addAttributeName(param1);
        }
    };
    public static Logger logger = DashoLogger.getInstance();
    public final ClassMemberRegistry classRegistry;
    private static final List<String> nodeList = Collections.unmodifiableList(Arrays.asList("dasho-annotations.jar"));
    private boolean modified = true;

    @Override
    public int compareTo(XmlDocument param1) {
        return this.getJarPath().compareTo(param1.getJarPath());
    }

    public boolean isNamespaceAware() {
        return true;
    }

    public boolean isIncludeJars() {
        return this.namespaceAware;
    }

    public void setValidating(boolean param1) {
        this.namespaceAware = param1;
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    @Override
    public boolean isExpandEntityReferences() {
        return this.xincludeAware;
    }

    @Override
    public void setXIncludeAware(boolean param1) {
        if (this.isDirectory()) {
            this.xincludeAware = param1;
        }
    }

    @Override
    public boolean isIgnoringComments() {
        return true;
    }

    public String getSystemId() {
        return this.systemId;
    }

    public void addEntity(String param1, String param2) {
        this.errors.add(new NameValuePair(param1, param2));
    }

    public List<NameValuePair> getErrors() {
        return Collections.unmodifiableList(this.errors);
    }

    public void reset() {
        this.errors.clear();
    }

    public abstract File getJarFile();

    public abstract String getJarPath();

    public boolean isExpandEntities() {
        return false;
    }

    public abstract void readEntries() throws IOException;

    public String toString() {
        return this.getJarPath();
    }

    public XmlDocument(ClassMemberRegistry param1) {
        this.saxParserFactory = XmlDocument.getSAXParserFactory();
        this.documentBuilderFactory = XmlDocument.getDocumentBuilderFactory();
        this.classRegistry = param1;
    }

    private static SAXParserFactory getSAXParserFactory() {
        try {
            return XmlUtils.newSaxParserFactory();
        }
        catch (ParserConfigurationException v0) {
            XmlDocument.reportError(v0);
            throw new IllegalStateException(v0);
        }
    }

    private static DocumentBuilderFactory getDocumentBuilderFactory() {
        try {
            return XmlUtils.newDocumentBuilderFactory(false);
        }
        catch (ParserConfigurationException v0) {
            XmlDocument.reportError(v0);
            throw new IllegalStateException(v0);
        }
    }

    public void setEntityResolver(ProgressListener param1) {
        if (param1 != null) {
            this.roots.add(param1);
        }
    }

    public void setErrorHandler(ProgressListener param1) {
        if (param1 != null) {
            this.roots.remove(param1);
        }
    }

    public void copyConfiguration(XmlDocument param1) {
        param1.roots.addAll(this.roots);
    }

    public void importFrom(XmlDocument param1) {
        param1.roots.addAll(this.roots);
    }

    public void appendChild(String param1, XmlDocument param2) {
        this.doctypeNames.add(param1);
        this.attributeValues.put(param1, param2);
    }

    public XmlDocument getElementById(String param1) {
        XmlDocument v2 = this.attributeValues.get(param1);
        if (v2 == null && (this.getJarFile().getName().equals(param1) || this.getJarPath().equals(param1))) {
            v2 = this;
        }
        return v2;
    }

    public void parseString(String param1) {
        this.doctypeNames.remove(param1);
        this.attributeValues.remove(param1);
    }

    public void setDocument(MemberDescriptor param1) {
        if (param1 != null) {
            this.elementSet.add(param1);
        }
    }

    public MemberDescriptor createEntryWithFlags(String param1, String param2, String param3, MethodParameters param4, boolean param5, boolean param6, RuleKind param7) {
        ParsedMethodDescriptor2 v8 = new ParsedMethodDescriptor2(XmlDocument.getAttributeValue(param1), param2, param3, param4, param5, param6, false, param7, null, null, false);
        this.elementSet.add(v8);
        return v8;
    }

    public MemberDescriptor parseFromSource(FieldReferenceItem param1) {
        this.elementSet.add(param1);
        return param1;
    }

    public MemberDescriptor parseFromUrl(String param1, EntryPointType param2, boolean param3, RuleKind param4) {
        ClassPathResourceEntry v5 = new ClassPathResourceEntry(XmlDocument.getAttributeValue(param1), param2, "", "", true, param3, param4);
        this.elementSet.add(v5);
        return v5;
    }

    public void setDoctype(String param1) {
        this.removedNames.add(param1);
    }

    public MemberDescriptor createEntry(String param1, EntryPointType param2, boolean param3, boolean param4, boolean param5, RuleKind param6) {
        ClassPathResourceEntry v7 = new ClassPathResourceEntry(XmlDocument.getAttributeValue(param1), param2, "", "", param4, param5, param6);
        this.elementSet.add(v7);
        return v7;
    }

    public MemberDescriptor openDirectory(File param1) {
        LibraryFileLocation v2 = new LibraryFileLocation(param1, RuleKind.ANNOTATION_RULE);
        this.elementSet.add(v2);
        return v2;
    }

    public void setPublicId(String param1) {
        if (param1 != null && param1.length() != 0) {
            this.doctypeNames.add(param1);
        }
    }

    public void setAttributeNames(String[] param1) {
        if (param1 != null) {
            for (String v4 : param1) {
                this.setPublicId(v4);
            }
        }
    }

    public void removeAttributeName(String param1) {
        String v2 = XmlDocument.getAttributeValue(param1);
        this.attributeNames.add(v2);
    }

    public void addAttributeName(String param1) {
        if (param1 != null) {
            this.elementNames.add(XmlDocument.getAttributeValue(param1));
        }
    }

    public void setChildNames(String[] param1) {
        if (param1 != null) {
            for (String v4 : param1) {
                this.addAttributeName(v4);
            }
        }
    }

    public void setText(String param1) {
        if (param1 != null && (param1.charAt(0) != '(' || param1.length() > 3)) {
            new SignatureParser(param1).parseSignature(this.registry);
        }
    }

    public void appendText(String param1) {
        if (param1 != null) {
            new SignatureParser(param1).parse(this.registry);
        }
    }

    public static void setChildren(String param0, Collection param1) {
        if (!param0.endsWith(".")) {
            param0 = param0 + ".";
        }
        Iterator v2 = param1.iterator();
        while (v2.hasNext()) {
            String v3 = (String)v2.next();
            if (!v3.startsWith(param0)) continue;
            v2.remove();
        }
    }

    public static void addChildren(String param0, Collection param1) {
        if (!param0.endsWith(".")) {
            param0 = param0 + ".";
        }
        Iterator v2 = param1.iterator();
        while (v2.hasNext()) {
            MemberDescriptor v3 = (MemberDescriptor)v2.next();
            String v4 = v3.getClassName();
            if (v4 == null || !v4.startsWith(param0)) continue;
            v2.remove();
        }
    }

    public boolean hasElement(String param1) {
        return this.attributeNames.contains(XmlDocument.getAttributeValue(param1));
    }

    public Set<String> getAttributeNames() {
        return Collections.unmodifiableSet(this.attributeNames);
    }

    public Set<String> getChildNames() {
        return Collections.unmodifiableSet(this.elementNames);
    }

    public Set<MemberDescriptor> getElementNames() {
        return Collections.unmodifiableSet(this.elementSet);
    }

    public Set<String> getDeclaredNames() {
        return Collections.unmodifiableSet(this.doctypeNames);
    }

    public final void normalize() {
        if (!this.roots.isEmpty()) {
            for (ProgressListener v2 : this.roots) {
                v2.addProject(this);
            }
        }
    }

    public final void removeWhitespace() {
        if (!this.roots.isEmpty()) {
            for (ProgressListener v2 : this.roots) {
                v2.removeProject(this);
            }
        }
    }

    public final void setSystemId(String param1) {
        if (!this.roots.isEmpty()) {
            for (ProgressListener v3 : this.roots) {
                v3.addProjectEntry(this, param1);
            }
        }
    }

    public final void setElementNames(String param1) {
        if (!this.roots.isEmpty()) {
            for (ProgressListener v3 : this.roots) {
                v3.removeProjectEntry(this, param1);
            }
        }
    }

    public final void setEncoding(String param1) {
        if (!this.roots.isEmpty()) {
            String v2 = XmlDocument.getAttributeValue(param1);
            for (ProgressListener v4 : this.roots) {
                v4.addProjectDirectory(this, v2);
            }
        }
    }

    public boolean isStandalone() {
        for (String v2 : this.attributeNames) {
            if (!PrivilegedPackageFilter.isPrivileged(v2)) continue;
            return true;
        }
        return false;
    }

    public static void setElements(Collection param0) {
        if (param0 != null && !param0.isEmpty()) {
            for (String v2 : PrivilegedPackageFilter.getPrivilegedPackages()) {
                XmlDocument.setChildren(v2, param0);
            }
        }
    }

    public static void removeElements(Collection param0) {
        if (param0 != null && !param0.isEmpty()) {
            for (String v2 : PrivilegedPackageFilter.getPrivilegedPackages()) {
                XmlDocument.addChildren(v2, param0);
            }
        }
    }

    public static String getAttributeValue(String param0) {
        char[] v1 = param0.toCharArray();
        int v2 = v1.length - (param0.endsWith(".class") ? 6 : 0);
        for (int v3 = 0; v3 < v2; ++v3) {
            char v4 = v1[v3];
            if (v4 != '/' && v4 != '\\') continue;
            v1[v3] = 46;
        }
        param0 = new String(v1, 0, v2);
        return param0.startsWith("WEB-INF.classes.") ? param0.substring(16) : param0;
    }

    public void parseWithHandler(InputStream param1, DefaultHandler param2) throws IOException {
        try {
            SAXParser v3 = this.saxParserFactory.newSAXParser();
            v3.getXMLReader().setEntityResolver(entityResolver);
            v3.parse(param1, param2);
            return;
        }
        catch (ParserConfigurationException | SAXException v3) {
            XmlDocument.reportError(v3);
            throw new IOException(v3.getLocalizedMessage(), v3);
        }
        finally {
            FileUtils.closeQuietly(param1);
        }
    }

    public Document parseDocument(InputStream param1) throws IOException {
        try {
            DocumentBuilder v2 = this.documentBuilderFactory.newDocumentBuilder();
            v2.setEntityResolver(entityResolver);
            Document v3 = v2.parse(param1);
            return v3;
        }
        catch (ParserConfigurationException | SAXException v2) {
            XmlDocument.reportError(v2);
            throw new IOException(v2.getLocalizedMessage(), v2);
        }
        finally {
            FileUtils.closeQuietly(param1);
        }
    }

    public void writeDocument(String param1, Document param2) throws IOException {
        Element v3 = param2.getDocumentElement();
        ProjectXmlHandler v4 = SaxHandlerFactory.createHandler(this, v3.getNodeName());
        if (v4 != null) {
            this.setSystemId(param1);
            try {
                v4.writeDocument(param2);
            }
            catch (SAXException v5) {
                XmlDocument.reportError(v5);
                throw new IOException(param1, v5);
            }
        }
    }

    public boolean isNewerThan(File param1) {
        return param1 == null || nodeList.contains(param1.getName().toLowerCase());
    }

    public List<String> getRoots() {
        return this.childNames;
    }

    public boolean isModified() {
        return this.validating;
    }

    public void setModified(boolean param1) {
        this.validating = param1;
    }

    public boolean isDirty() {
        return this.modified;
    }

    public void setDirty(boolean param1) {
        this.modified = param1;
    }

    public int getLineNumber() {
        return this.isDirty() ? 6 : 7;
    }

    public static void reportError(Throwable param0) {
        Logger.getAnonymousLogger().log(Level.INFO, param0.getClass().getCanonicalName(), param0);
        AnalyticsEventSender.recordFailure(param0, 1);
    }

    public void clear() {
        if (this.removedNames.size() == 0) {
            return;
        }
        for (MemberDescriptor v2 : this.elementSet) {
            if (!this.removedNames.contains(v2.getClassName())) continue;
            v2.setStatic(false);
        }
    }

    public ClassMemberRegistry getClassRegistry() {
        return this.classRegistry;
    }

    @Override
    @Nullable
    public String getMessage() {
        return null;
    }
}
