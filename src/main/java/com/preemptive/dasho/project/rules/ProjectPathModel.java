package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.android.AndroidManifestHandler;
import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.android.AndroidUiRuleParser;
import com.preemptive.dasho.support.text.BinaryManifestParser;
import com.preemptive.dasho.project.xml.BinaryXmlConverter;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.support.logging.ConsoleLogger;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.bytecode.model.FieldReferenceItem;
import com.preemptive.dasho.support.io.FileTreeExtractor;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.io.JmodFileArchive;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.support.io.OutputFileCollector;
import com.preemptive.dasho.android.dex.instructions.PackageAnalysis;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.support.logging.ProgressListener;
import com.preemptive.dasho.support.io.VersionControlFileFilter;
import com.preemptive.dasho.project.xml.XmlDocument;
import com.preemptive.exception.DashOException;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipFile;
import org.xml.sax.SAXException;

public class ProjectPathModel
extends XmlDocument
implements ProgressListener {
    private static final VersionControlFileFilter DEFAULT_OUTPUT_NAME = VersionControlFileFilter.getInstance();
    private final File jarFile;
    private File classFiles;
    private final String resourceFiles;
    private File outputDirectory;
    private File sourceDirectory;
    private OutputFileCollector outputName;
    private String archiveName;
    private Set<String> verbose = new HashSet<String>();
    private final AndroidToolRunner project;
    private Set<String> includedPatterns = null;

    public ProjectPathModel(File param1, File param2, String param3, ClassMemberRegistry param4) {
        super(param4);
        this.jarFile = param1;
        this.classFiles = param2;
        this.resourceFiles = param3;
        Platform v5 = PlatformUtils.getInstance();
        this.project = new AndroidToolRunner(v5, new PropertyResolver(v5), new ConsoleLogger(), DashoInstallation.getInstance());
        this.setValidating(true);
    }

    @Override
    public boolean isNamespaceAware() {
        return true;
    }

    @Override
    public boolean isIncludeJars() {
        return false;
    }

    public File getOutputFile() {
        return this.classFiles;
    }

    public String getOutputName() {
        return this.resourceFiles;
    }

    public String getArchiveName() {
        if (this.sourceDirectory == null) {
            return null;
        }
        if (this.sourceDirectory.isDirectory()) {
            return this.relativePath(this.sourceDirectory);
        }
        return this.sourceDirectory.getName();
    }

    private final String relativePath(File param1) {
        Path v2 = this.jarFile.toPath();
        Path v3 = v2.relativize(param1.toPath());
        return v3.toString();
    }

    public XmlDocument getProject() {
        return this.outputName;
    }

    public String getDisplayName() {
        return this.archiveName;
    }

    @Override
    public void readEntries() throws IOException {
        this.setModified(false);
        try {
            this.setModified(true);
            this.finish();
            return;
        }
        catch (DashOException v1) {
            throw new IOException(v1);
        }
    }

    private final void finish() throws IOException, DashOException {
        Object v52;
        Object v62;
        File v2;
        File v42;
        this.systemId = null;
        this.childNames.add("android.jar");
        this.outputDirectory = null;
        File v1 = null;
        boolean v3 = this.jarFile.getName().toLowerCase(Locale.ROOT).endsWith(".aab");
        this.setElementNames("Extracting dex");
        if (v3) {
            v42 = FileUtils.createTempDirectory("aab_extract");
            this.project.execInDirectory(this.jarFile, v42);
            v2 = this.project.getParentDirectory(this.jarFile);
            v62 = this.project.createTempFile(this.jarFile, FileUtils.createTempDirectory("aab_manifest"));
            String v7 = null;
            try {
                v7 = new String(Files.readAllBytes(((File)v62).toPath()), StandardCharsets.UTF_8);
            }
            catch (Exception v8) {
                v8.printStackTrace();
            }
            this.archiveName = this.normalizePath(v7);
        } else {
            v2 = this.project.getParentDirectory(this.jarFile);
            v1 = this.project.getDexFile(this.jarFile);
            v42 = new File(v1, "AndroidManifest.xml");
            v52 = null;
            try {
                v52 = new String(Files.readAllBytes(v42.toPath()), StandardCharsets.UTF_8);
            }
            catch (Exception v62x) {
                v62x.printStackTrace();
            }
            this.archiveName = this.normalizePath((String)v52);
        }
        if (v2 != null && this.archiveName != null && !this.archiveName.isEmpty()) {
            try {
                this.includedPatterns = this.listFiles(v2, this.archiveName);
            }
            catch (Exception v42x) {
                v42x.printStackTrace();
            }
        }
        v42 = FileUtils.createTempDirectory("dasho_wizard");
        this.sourceDirectory = this.jarFile;
        FileTreeExtractor.extractZip(new ZipFile(v2), v42, null, null);
        this.writeEntry(v42, this.jarFile.getName());
        this.setElementNames("Extracting resources");
        this.copyEntry(ProjectPathModel.resolveFile(this.classFiles, this.resourceFiles), false, true);
        try {
            if (!v3) {
                this.deleteOutput(v1);
                this.setSystemId("AndroidManifest.xml");
                v52 = new File(v1, "AndroidManifest.xml");
                this.createOutputDirectory((File)v52);
                this.isSameFile(new File(v1, "res"), v1);
            } else {
                this.setSystemId("AndroidManifest.xml");
                v52 = this.project.createTempFile(this.jarFile, FileUtils.createTempDirectory("aab_manifest"));
                this.createOutputDirectory((File)v52);
                this.setElementNames("Extracting resources");
                v62 = this.project.execInDirectory(this.jarFile, FileUtils.createTempDirectory("aab_res"));
                File file = ((AndroidToolRunner.ToolResult)v62).errorOutput;
                this.isSameFile(file, file.getParentFile());
            }
            this.clean();
            return;
        }
        catch (DashOException | IOException v52x) {
            this.systemId = v52x.getMessage();
            throw v52x;
        }
        catch (RuntimeException v52x) {
            this.systemId = v52x.getMessage();
            throw new IOException("Unexpected error during Android analysis: " + v52x.getMessage(), v52x);
        }
        finally {
            this.setElementNames("Cleaning up");
            FileUtils.deleteQuietly(v1);
            FileUtils.deleteQuietly(v2);
        }
    }

    public void addFiles(List<String> param1) {
        if (this.classFiles != null) {
            File v2 = this.writeArchive(param1);
            if (v2 == null) {
                return;
            }
            if (v2.exists() && this.classFiles.exists() && FileUtils.isParentPrefix(this.classFiles, v2)) {
                String v3 = FileUtils.getRelativePathOrAbsolute(this.classFiles, v2);
                v3 = v3.replace(this.resourceFiles, "${sdk.target}");
                param1.remove("android.jar");
                param1.add(0, FileUtils.toDisplayPath("${sdk.dir}/" + v3));
            }
        }
    }

    private final File writeArchive(List param1) {
        for (Object v3 : param1) {
            if (v3 == null || !v3.toString().equals("android.jar")) continue;
            XmlDocument v4 = this.getElementById(v3.toString());
            if (v4 == null) break;
            return v4.getJarFile();
        }
        return null;
    }

    public boolean isUpToDate(String param1) {
        for (String v3 : this.verbose) {
            if (!param1.startsWith(v3 = v3.substring(0, v3.length() - 2))) continue;
            return true;
        }
        return false;
    }

    private final void deleteOutput(File param1) {
        String[] v2 = this.project.listNames(param1);
        if (v2.length > 0) {
            StringBuilder v3 = new StringBuilder();
            if (v2.length == 1) {
                v3.append("Found an embedded APK file: ").append(v2[0]);
            } else {
                v3.append("Found embedded APK files.");
            }
            v3.append("\nDashO will not process embedded APK files.\nPlease see the User Guide for more information.");
            this.addEntity("Embedded APK discovered", v3.toString());
        }
    }

    private final void createOutputDirectory(File param1) throws IOException {
        boolean v92;
        String v82;
        ByteArrayInputStream v5;
        String v4;
        this.setSystemId(param1.getPath());
        if (!param1.exists() || param1.length() == 0L) {
            throw new IOException("Manifest file does not exist or is empty: " + param1.getAbsolutePath());
        }
        byte[] v2 = Files.readAllBytes(param1.toPath());
        if (v2.length < 4) {
            throw new IOException("Manifest file is too small to be valid (length: " + v2.length + "): " + param1.getAbsolutePath());
        }
        AndroidManifestHandler v3 = new AndroidManifestHandler(this.outputName, true);
        try {
            v4 = BinaryManifestParser.parseManifest(new ByteArrayInputStream(v2));
            v5 = new ByteArrayInputStream(v4.getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException v6) {
            throw new IOException("Failed to decode manifest from " + param1.getAbsolutePath() + ": " + v6.getMessage(), v6);
        }
        this.parseWithHandler(v5, v3);
        this.archiveName = v3.getPackageName();
        if (this.archiveName == null || this.archiveName.isEmpty()) {
            this.archiveName = this.normalizePath(v4);
        }
        for (String string : v3.getActivities()) {
            v82 = this.joinPath(string, this.archiveName);
            if (v82 == null || v82.isEmpty() || !(v92 = this.outputName.hasElement(v82))) continue;
            this.outputName.createEntryWithFlags(v82, "public", "*", MethodParameters.PRIMITIVE, false, false, RuleKind.METHOD_RULE);
        }
        for (String string : v3.getReceivers()) {
            v82 = this.joinPath(string, this.archiveName);
            if (v82 == null || v82.isEmpty() || !(v92 = this.outputName.hasElement(v82))) continue;
            this.outputName.createEntryWithFlags(v82, "public", "*", MethodParameters.PRIMITIVE, false, false, RuleKind.METHOD_RULE);
        }
        for (String string : v3.getExportedComponents()) {
            v82 = this.joinPath(string, this.archiveName);
            if (v82 == null || v82.isEmpty() || !(v92 = this.outputName.hasElement(v82))) continue;
            this.outputName.createEntryWithFlags(v82, "public", "*", MethodParameters.PRIMITIVE, false, false, RuleKind.METHOD_RULE);
        }
        for (String string : v3.getIntentActions()) {
            v82 = this.joinPath(string, this.archiveName);
            if (v82 == null || v82.isEmpty() || !(v92 = this.outputName.hasElement(v82))) continue;
            this.outputName.createEntryWithFlags(v82, "public", "*", MethodParameters.PRIMITIVE, false, false, RuleKind.METHOD_RULE);
        }
        Object v6 = null;
        for (String v83 : this.verbose) {
            if (!this.archiveName.startsWith(v83)) continue;
            v6 = v83;
            break;
        }
        if (v6 != null) {
            this.verbose.remove(v6);
        }
    }

    private final String normalizePath(String param1) {
        if (param1 == null || param1.isEmpty()) {
            return "";
        }
        int v2 = param1.indexOf("package=");
        if (v2 == -1) {
            return "";
        }
        int v3 = param1.indexOf(34, v2);
        if (v3 == -1 || v3 + 1 >= param1.length()) {
            return "";
        }
        int v4 = param1.indexOf(34, v3 + 1);
        if (v4 == -1) {
            return "";
        }
        String v5 = param1.substring(v3 + 1, v4).trim();
        if (v5.endsWith(".")) {
            v5 = v5.substring(0, v5.length() - 1);
        }
        return v5;
    }

    private final String joinPath(String param1, String param2) {
        if (param1 == null || param1.isEmpty()) {
            return param1;
        }
        if (param1.startsWith(".")) {
            return param2 + param1;
        }
        if (!param1.contains(".")) {
            return param2 + "." + param1;
        }
        return param1;
    }

    private final void writeEntry(File param1, String param2) throws IOException {
        this.outputName = new PathEntry(param1, new ClassMemberRegistry());
        this.outputName.setValidating(true);
        try {
            this.setEntityResolver(this);
            this.copyConfiguration(this.outputName);
            this.outputName.readEntries();
            this.appendChild(param2, this.outputName);
            return;
        }
        finally {
            this.setErrorHandler(this);
            this.importFrom(this.outputName);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final void copyEntry(File param1, boolean param2, boolean param3) throws IOException {
        if (this.isNewerThan(param1)) {
            return;
        }
        JmodFileArchive v4 = new JmodFileArchive(param1, new ClassMemberRegistry());
        if (param3) {
            v4.markJmod();
        }
        v4.setValidating(param2);
        try {
            String v5 = param1.getName();
            this.copyConfiguration(v4);
            v4.readEntries();
            this.appendChild(v5, v4);
        }
        catch (IOException v5) {
            v5.printStackTrace();
        }
        finally {
            this.importFrom(v4);
        }
    }

    private final void clean() {
        if (this.archiveName == null || this.archiveName.isEmpty()) {
            return;
        }
        try {
            File v1 = this.project.getApkFile();
            if (v1 == null || !v1.exists()) {
                return;
            }
            ArrayList<File> v2 = new ArrayList<File>();
            File[] v3 = v1.listFiles();
            if (v3 != null) {
                for (File v7 : v3) {
                    if (!v7.getName().matches("classes\\d*\\.dex")) continue;
                    v2.add(v7);
                }
            }
            if (v2.isEmpty()) {
                return;
            }
            PackageAnalysis.PackageSummary2 v4 = PackageAnalysis.groupByPackage(v2, this.archiveName);
            List<String> v5 = PackageAnalysis.summarize(v4.appPackages);
            this.verbose.clear();
            this.verbose.addAll(v5);
        }
        catch (Exception v1) {
            System.err.println("[DashO] Warning: Auto-detecting library packages failed. Continuing without auto-detection.");
            v1.printStackTrace();
        }
    }

    @Override
    public File getJarFile() {
        return this.jarFile;
    }

    @Override
    public String getJarPath() {
        return "AndroidManifest.xml";
    }

    private final boolean isSameFile(File param1, File param2) throws IOException, DashOException {
        if (!param1.isDirectory()) {
            return false;
        }
        boolean v3 = false;
        File[] v4 = param1.listFiles();
        for (File v8 : FileUtils.nullSafe(v4)) {
            if (v8.isFile() && FileUtils.hasFileNameExtension(v8, ".xml")) {
                v3 |= this.isSameContent(v8, param2);
                continue;
            }
            if (v8.isDirectory() && DEFAULT_OUTPUT_NAME.accept(v8)) {
                v3 |= this.isSameFile(v8, param2);
                continue;
            }
            if (!FileUtils.matchesFileName(v8, FileUtils.RESOURCES_PATTERN)) continue;
            this.copyFile(v8, param2);
            v3 = true;
        }
        return v3;
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final boolean isSameContent(File param1, File param2) throws IOException {
      this.setSystemId(param1.getName());

      try {
         Object v9;
         if (this.isDirectory(param1)) {
            var var20 = new BinaryXmlConverter();
            boolean var14 = false /* VF: Semaphore variable */;

            try (FileInputStream v4 = new FileInputStream(param1)) {
               var20.parse(v4);
            }

            String var21 = var20.toXml();
            v9 = new ByteArrayInputStream(var21.getBytes(StandardCharsets.UTF_8));
         } else {
            v9 = new BufferedInputStream(new FileInputStream(param1), 512);
         }

         this.parseWithHandler((InputStream)v9, new AndroidUiRuleParser(this.outputName));
         return true;
      } catch (IOException var18) {
         if (var18.getCause() instanceof SAXException) {
            var v3 = param1.getAbsolutePath();
            if (param2 != null) {
               v3 = v3.substring(param2.getAbsolutePath().length() + 1);
            } else {
               v3 = param1.getParentFile().getName() + File.separator + param1.getName();
            }

            this.addEntity("Resource Parsing Error", "Issue encountered parsing resource: " + v3 + ".\n" + var18.getCause());
            return false;
         } else {
            throw var18;
         }
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final void copyFile(File param1, File param2) throws IOException, DashOException {
        File v3 = null;
        try {
            v3 = this.project.getDexFile(param1);
            this.isSameFile(new File(v3, "res"), param2);
        }
        catch (Throwable v4) {
            FileUtils.deleteQuietly(v3);
            throw v4;
        }
        FileUtils.deleteQuietly(v3);
    }

    public static File resolveFile(File param0, String param1) {
        return new File(param0, "platforms" + File.separator + param1 + File.separator + "android.jar");
    }

    @Override
    public void addProject(XmlDocument param1) {
    }

    @Override
    public void removeProject(XmlDocument param1) {
    }

    @Override
    public void addProjectEntry(XmlDocument param1, String param2) {
    }

    @Override
    public void removeProjectEntry(XmlDocument param1, String param2) {
    }

    @Override
    public void addProjectDirectory(XmlDocument param1, String param2) {
        if (this.includedPatterns != null && this.archiveName != null && !this.archiveName.isEmpty()) {
            if (param2.startsWith(this.archiveName + ".")) {
                return;
            }
            for (String v4 : this.includedPatterns) {
                String v5 = v4.endsWith(".") ? v4 : v4 + ".";
                if (!param2.startsWith(v5)) continue;
                String v6 = v5 + "**";
                if (!this.verbose.contains(v6)) {
                    this.verbose.add(v6);
                }
                return;
            }
        }
    }

    public Set<String> getEntryNames() {
        return this.verbose;
    }

    private final boolean isDirectory(File param1) throws IOException {
        boolean v52;
        block12: {
            Throwable v3;
            FileInputStream v2;
            block10: {
                block11: {
                    v2 = new FileInputStream(param1);
                    v3 = null;
                    byte[] v4 = new byte[4];
                    if (v2.read(v4) == 4) break block10;
                    v52 = false;
                    if (v2 == null) break block11;
                    v2.close();
                }
                return v52;
            }
            try {
                v52 = false;
                if (v2 == null) break block12;
            }
            catch (Throwable v4) {
                try {
                    v3 = v4;
                    throw v4;
                }
                catch (Throwable v6) {
                    if (v2 != null) {
                        if (v3 != null) {
                            try {
                                v2.close();
                            }
                            catch (Throwable v7) {
                                v3.addSuppressed(v7);
                            }
                        } else {
                            v2.close();
                        }
                    }
                    throw v6;
                }
            }
            v2.close();
        }
        return v52;
    }

    public Set<String> listFiles(File param1, String param2) throws Exception {
        HashSet<String> v3 = new HashSet<String>();
        HashSet<String> v4 = new HashSet<String>();
        JarFile v5 = new JarFile(param1);
        Throwable v6 = null;
        try {
            Enumeration<JarEntry> v7 = v5.entries();
            while (v7.hasMoreElements()) {
                String v11;
                String v9;
                int v10;
                JarEntry v8 = v7.nextElement();
                if (!v8.getName().endsWith(".class") || (v10 = (v9 = v8.getName().replace('/', '.').replace(".class", "")).lastIndexOf(46)) <= 0 || (v11 = v9.substring(0, v10)).startsWith(param2)) continue;
                v3.add(v11);
                String v12 = v11.startsWith("com.google.") ? "com.google" : v11.split("\\.")[0];
                v4.add(v12);
            }
            if (v5 == null) return v4;
        }
        catch (Throwable v7) {
            try {
                v6 = v7;
                throw v7;
            }
            catch (Throwable v13) {
                if (v5 == null) throw v13;
                if (v6 != null) {
                    try {
                        v5.close();
                        throw v13;
                    }
                    catch (Throwable v14) {
                        v6.addSuppressed(v14);
                    }
                    throw v13;
                } else {
                    v5.close();
                }
                throw v13;
            }
        }
        v5.close();
        return v4;
    }

    private class PathEntry
    extends OutputFileCollector {
        private PathEntry(File param2, ClassMemberRegistry param3) throws IOException {
            super(param2, param3);
        }

        private final void setEntry(MemberDescriptor param1) {
            if (!param1.getTypeKind().isSelectable()) {
                param1.setXIncludeAware(false);
                param1.setIncluded(false);
            }
        }

        @Override
        public String getJarPath() {
            return ProjectPathModel.DEFAULT_OUTPUT_NAME.getDescription();
        }

        @Override
        public MemberDescriptor parseFromUrl(String param1, EntryPointType param2, boolean param3, RuleKind param4) {
            MemberDescriptor v5 = super.parseFromUrl(param1, param2, param3, param4);
            this.setEntry(v5);
            return v5;
        }

        @Override
        public MemberDescriptor createEntry(String param1, EntryPointType param2, boolean param3, boolean param4, boolean param5, RuleKind param6) {
            MemberDescriptor v7 = super.createEntry(param1, param2, param3, param4, param5, param6);
            this.setEntry(v7);
            return v7;
        }

        @Override
        public MemberDescriptor createEntryWithFlags(String param1, String param2, String param3, MethodParameters param4, boolean param5, boolean param6, RuleKind param7) {
            if (!ProjectPathModel.this.isUpToDate(param1)) {
                MemberDescriptor v8 = super.createEntryWithFlags(param1, param2, param3, param4, param5, param6, param7);
                this.setEntry(v8);
                return v8;
            }
            return null;
        }

        @Override
        public MemberDescriptor parseFromSource(FieldReferenceItem param1) {
            MemberDescriptor v2 = super.parseFromSource(param1);
            this.setEntry(v2);
            return v2;
        }

        @Override
        public MemberDescriptor openDirectory(File param1) {
            MemberDescriptor v2 = super.openDirectory(param1);
            this.setEntry(v2);
            return v2;
        }

    }
}
