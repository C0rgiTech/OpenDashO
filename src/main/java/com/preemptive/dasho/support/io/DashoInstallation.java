package com.preemptive.dasho.support.io;

import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.exception.DashOError;
import java.io.File;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.StringTokenizer;

public class DashoInstallation
implements InstallPathProvider {
    public static final String dashoProJar = "DASHOPRO.JAR";
    public static final String dashoProGuiJar = "DASHOPROGUI.JAR";
    public static final String encrypterJar = "ENCRYPTER.JAR";
    public static final String lucidatorJar = "LUCIDATOR.JAR";
    private static DashoInstallation instance;
    private File homeDirectory;
    private final Map<String, File> runtimeLibraries = new HashMap<>();
    private final Platform classpath;
    private final Properties buildProperties;
    private final ProductInfo productInfo;
    private final FileAccessFactory logHandler;

    public static void copyFrom(DashoInstallation param0) {
        if (instance != null) {
            throw new DashOError("Internal error");
        }
        instance = param0;
    }

    public static DashoInstallation getInstance() {
        return instance;
    }

    public DashoInstallation(Platform param1, Properties param2, ProductInfo param3, FileAccessFactory param4) {
        this.classpath = param1;
        this.buildProperties = param2;
        this.productInfo = param3;
        this.logHandler = param4;
    }

    @Override
    public File getHomeDirectory() {
        String v5;
        Object v4;
        if (this.homeDirectory != null) {
            return this.homeDirectory;
        }
        String v1 = this.buildProperties.getProperty("java.class.path", "") + File.pathSeparator + this.buildProperties.getProperty("sun.boot.class.path", "");
        StringTokenizer v2 = new StringTokenizer(v1, File.pathSeparator);
        File v3 = null;
        while (v2.hasMoreTokens()) {
            v4 = FileUtils.getCanonicalFile(this.logHandler.getFile(v2.nextToken()));
            v5 = ((File)v4).getName();
            if (!v5.equalsIgnoreCase("DASHOPRO.JAR") && !v5.equalsIgnoreCase("DASHOPROGUI.JAR") && !v5.equalsIgnoreCase("ENCRYPTER.JAR") && !v5.equalsIgnoreCase("LUCIDATOR.JAR")) continue;
            v3 = ((File)v4).getParentFile();
            break;
        }
        if (v3 == null) {
            v4 = this.buildProperties.getProperty("dasho.home");
            if (StringUtils.isBlank((CharSequence)v4)) {
                v5 = this.classpath.getNativePath("DASHO_HOME");
                if (!StringUtils.isBlank(v5)) {
                    v3 = this.logHandler.getFile(v5);
                }
            } else {
                v3 = this.logHandler.getFile((String)v4);
            }
        }
        this.homeDirectory = v3;
        return this.homeDirectory;
    }

    public boolean setHomeDirectory(File param1) {
        int v2 = this.productInfo.getMajorVersion();
        int v3 = this.productInfo.getMinorVersion();
        String v4 = param1.toString();
        if (!this.classpath.isWindows()) {
            if (this.classpath.isMacOs()) {
                File v5 = this.logHandler.getFile(String.format("/Applications/PreEmptive Protection DashO %d.%d.app/Contents/Java", v2, v3));
                return v4.equalsIgnoreCase(v5.toString());
            }
        } else {
            String[] v5 = new String[]{this.classpath.getAbsolutePath("ProgramW6432"), this.classpath.getAbsolutePath("ProgramFiles"), "C:\\Program Files"};
            int v6 = 0;
            while (true) {
                if (v6 >= 3) {
                    return false;
                }
                String v7 = v5[v6];
                if (v7 != null) {
                    File v8 = this.logHandler.getFile(v7);
                    File v9 = this.logHandler.resolveChildFile(v8, String.format("PreEmptive Protection DashO %d.%d\\app", v2, v3));
                    return v4.equalsIgnoreCase(v9.toString());
                }
                ++v6;
            }
        }
        File v5 = this.logHandler.getFile(String.format("/opt/PreEmptive_Protection_DashO_%d_%d/app", v2, v3));
        return v4.equals(v5.toString());
    }

    public synchronized File resolveRuntimeLibrary(String jarName, String classResource) {
        File home = this.getHomeDirectory();
        if (home != null) {
            for (String directory : new String[]{"lib", "libs"}) {
                File library = new File(new File(home, directory), jarName);
                if (library.isFile()) {
                    return library;
                }
            }
        }
        File cached = this.runtimeLibraries.get(jarName);
        if (cached != null && cached.isFile()) {
            return cached;
        }
        try (InputStream embedded = DashoInstallation.class.getClassLoader()
                .getResourceAsStream("META-INF/opendasho/runtime/" + jarName)) {
            if (embedded != null) {
                Path directory = Files.createTempDirectory("opendasho-runtime-");
                directory.toFile().deleteOnExit();
                Path extracted = directory.resolve(jarName);
                File library = extracted.toFile();
                library.deleteOnExit();
                Files.copy(embedded, extracted, StandardCopyOption.REPLACE_EXISTING);
                this.runtimeLibraries.put(jarName, library);
                return library;
            }
        } catch (java.io.IOException exception) {
            throw new DashOError("Unable to extract runtime library: " + jarName, exception);
        }
        if (classResource != null) {
            URL resource = DashoInstallation.class.getClassLoader().getResource(classResource);
            if (resource != null && "jar".equals(resource.getProtocol())) {
                try {
                    JarURLConnection connection = (JarURLConnection) resource.openConnection();
                    URL archive = connection.getJarFileURL();
                    if ("file".equals(archive.getProtocol())) {
                        File library = new File(archive.toURI());
                        if (jarName.equalsIgnoreCase(library.getName())) {
                            return library;
                        }
                    }
                } catch (java.io.IOException | java.net.URISyntaxException exception) {
                    throw new DashOError("Unable to locate runtime library: " + jarName, exception);
                }
            }
        }
        return new File(new File(home, "lib"), jarName);
    }
}
