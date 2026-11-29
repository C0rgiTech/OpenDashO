package com.preemptive.dasho;

import com.preemptive.annotation.instrumentation.TamperCheck;
import com.preemptive.dasho.AccessScope;
import com.preemptive.dasho.AnnotationClassesRule;
import com.preemptive.dasho.AnnotationModel;
import com.preemptive.dasho.ArchiveType;
import com.preemptive.dasho.AttributeSelection2;
import com.preemptive.dasho.BooleanFlagParser;
import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.CheckLocationFactory;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.ChecksModelBuilder;
import com.preemptive.dasho.ClassPathResolver;
import com.preemptive.dasho.DashoLogger;
import com.preemptive.dasho.DebugInfoConfig;
import com.preemptive.dasho.DecrypterTypeModel;
import com.preemptive.dasho.DoxAdapterMapper;
import com.preemptive.dasho.DoxClassEntry;
import com.preemptive.dasho.EntryClassesAdapterFactory;
import com.preemptive.dasho.EntryMethodWrapper;
import com.preemptive.dasho.EntryPoint;
import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.ExcludeClass;
import com.preemptive.dasho.FileUtilities;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.GlobalExcludeClassesFactory;
import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.InjectionSettings;
import com.preemptive.dasho.InstrumentationAnnotationRegistry;
import com.preemptive.dasho.InstrumentationConfig;
import com.preemptive.dasho.JarExtractor;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.JavaVersion;
import com.preemptive.dasho.LibraryPathElement;
import com.preemptive.dasho.LogDispatcher;
import com.preemptive.dasho.MatchPlacement;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ObfuscationEntry;
import com.preemptive.dasho.ObfuscationStep;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.Platform;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.PredicateRegistry;
import com.preemptive.dasho.PrimitiveTypeReference;
import com.preemptive.dasho.ProgramExecutionTask;
import com.preemptive.dasho.ProjectClass;
import com.preemptive.dasho.ProjectEnvironmentProperty;
import com.preemptive.dasho.ProjectItemProvider;
import com.preemptive.dasho.ProjectSettings;
import com.preemptive.dasho.PropertyLookup;
import com.preemptive.dasho.PropertyResolver;
import com.preemptive.dasho.PropertyTextProvider;
import com.preemptive.dasho.RemovalExcludeClassesFactory;
import com.preemptive.dasho.RemovalExcludeClassesOption;
import com.preemptive.dasho.RenamingClassesFactory;
import com.preemptive.dasho.RenamingClassesOption;
import com.preemptive.dasho.RuleCollector;
import com.preemptive.dasho.RuleElement;
import com.preemptive.dasho.ScopeSymbolTable;
import com.preemptive.dasho.SemanticVersion;
import com.preemptive.dasho.ShelfLifeConfig;
import com.preemptive.dasho.ShelfLifeSettings;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.SupertypeClassesFactory;
import com.preemptive.dasho.SupertypeClassesRow;
import com.preemptive.dasho.TamperResponse;
import com.preemptive.dasho.TaskProgressReporter;
import com.preemptive.dasho.TextAndEscape;
import com.preemptive.dasho.TextCodec2;
import com.preemptive.dasho.UnsupportedAndroidFeature;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.UnusedMemberMode;
import com.preemptive.dasho.dox.model.AabType;
import com.preemptive.dasho.dox.model.AndroidType;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.AnnotationClassesType;
import com.preemptive.dasho.dox.model.AnnotationType;
import com.preemptive.dasho.dox.model.ApkType;
import com.preemptive.dasho.dox.model.AppletType;
import com.preemptive.dasho.dox.model.AssetEncryptionType;
import com.preemptive.dasho.dox.model.AttributeRemovalType;
import com.preemptive.dasho.dox.model.CheckLocationType;
import com.preemptive.dasho.dox.model.ClasspathType;
import com.preemptive.dasho.dox.model.ControlflowType;
import com.preemptive.dasho.dox.model.CopyType;
import com.preemptive.dasho.dox.model.CustomEncryptionType;
import com.preemptive.dasho.dox.model.Dasho;
import com.preemptive.dasho.dox.model.DebugRemovalType;
import com.preemptive.dasho.dox.model.DecrypterType;
import com.preemptive.dasho.dox.model.DirType;
import com.preemptive.dasho.dox.model.EjbType;
import com.preemptive.dasho.dox.model.EntryClassesType;
import com.preemptive.dasho.dox.model.EntryPointsType;
import com.preemptive.dasho.dox.model.ExcludeType;
import com.preemptive.dasho.dox.model.ExpiryType;
import com.preemptive.dasho.dox.model.FileType;
import com.preemptive.dasho.dox.model.GlobalExcludeClassListType;
import com.preemptive.dasho.dox.model.GlobalExcludeClassesType;
import com.preemptive.dasho.dox.model.GlobalType;
import com.preemptive.dasho.dox.model.IappliType;
import com.preemptive.dasho.dox.model.IncludeNonClassFilesType;
import com.preemptive.dasho.dox.model.InjectableType;
import com.preemptive.dasho.dox.model.InjectionType;
import com.preemptive.dasho.dox.model.InputPathType;
import com.preemptive.dasho.dox.model.InstrumentationType;
import com.preemptive.dasho.dox.model.ItemsMatchListType;
import com.preemptive.dasho.dox.model.ItemsMatchType;
import com.preemptive.dasho.dox.model.JarType;
import com.preemptive.dasho.dox.model.JavaType;
import com.preemptive.dasho.dox.model.LibraryType;
import com.preemptive.dasho.dox.model.MakeSyntheticType;
import com.preemptive.dasho.dox.model.MapInputType;
import com.preemptive.dasho.dox.model.MapOutputType;
import com.preemptive.dasho.dox.model.MapReportType;
import com.preemptive.dasho.dox.model.MappingType;
import com.preemptive.dasho.dox.model.MethodCallRemovalType;
import com.preemptive.dasho.dox.model.MidletType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import com.preemptive.dasho.dox.model.OptimizationType;
import com.preemptive.dasho.dox.model.OutputType;
import com.preemptive.dasho.dox.model.PathElementType;
import com.preemptive.dasho.dox.model.PremarkType;
import com.preemptive.dasho.dox.model.PreverifierType;
import com.preemptive.dasho.dox.model.PropertyListType;
import com.preemptive.dasho.dox.model.PropertyType;
import com.preemptive.dasho.dox.model.PublicsType;
import com.preemptive.dasho.dox.model.QuickJarType;
import com.preemptive.dasho.dox.model.RawResourceEncryptionType;
import com.preemptive.dasho.dox.model.RemovalExcludeClassListType;
import com.preemptive.dasho.dox.model.RemovalExcludeClassesType;
import com.preemptive.dasho.dox.model.RemovalType;
import com.preemptive.dasho.dox.model.RemoveMethodType;
import com.preemptive.dasho.dox.model.RenamingClassListType;
import com.preemptive.dasho.dox.model.RenamingClassOptionsType;
import com.preemptive.dasho.dox.model.RenamingClassesType;
import com.preemptive.dasho.dox.model.RenamingMemberOptionsType;
import com.preemptive.dasho.dox.model.RenamingType;
import com.preemptive.dasho.dox.model.ReportType;
import com.preemptive.dasho.dox.model.ResourceEncryptionType;
import com.preemptive.dasho.dox.model.SEInputType;
import com.preemptive.dasho.dox.model.SEOutputType;
import com.preemptive.dasho.dox.model.ServletType;
import com.preemptive.dasho.dox.model.ShelfLifeType;
import com.preemptive.dasho.dox.model.SimpleValueType;
import com.preemptive.dasho.dox.model.SpecialEntryType;
import com.preemptive.dasho.dox.model.SpecialEntryTypeWithMembers;
import com.preemptive.dasho.dox.model.SpringBeanType;
import com.preemptive.dasho.dox.model.StringEncryptType;
import com.preemptive.dasho.dox.model.SupertypeClassListType;
import com.preemptive.dasho.dox.model.SupertypeClassesType;
import com.preemptive.dasho.dox.model.UnconditionalType;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.SchemaException;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.jar.JarFile;
import java.util.logging.Level;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Source;
import javax.xml.transform.Templates;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class Project {
    private static final Platform field_q = PlatformUtils.getInstance();
    public static final String JDK_HOME_PROPERTY;
    public static final String SIGN_WITH_PLAINTEXT_PASSWORDS_PROPERTY;
    public static final String SUPPRESS_OUT_OF_DATE_WARNING_PROPERTY;
    public static final String PROVISIONAL_MODULE_SUPPORT_PROPERTY;
    public static final String MODULE_EXPORTS_DETECTION_PROPERTY;
    public static final String SE_MAPPING_FILE_SUFFIX;
    public static final String SIMPLIFIED_STACKMAP_PROPERTY;
    public static final String ANDROID_DALVIK_COMPATIBILITY_PROPERTY;
    public static final String ANDROID_DALVIK_COMPATIBILITY_DEFAULT;
    public static final String CREATE_DEFAULT_DOX_OPTION;
    private static final String IGNORE_BROKEN_CALLS;
    private static final String IGNORE_MISSING_MEMBERS_OPTION;
    private static final String IGNORE_NOT_FOUND_CLASSES_OPTION;
    private static final String defaultEncoding;
    private static final SemanticVersion JAVA_4_1;
    private static final SemanticVersion JAVA_5_0;
    private static final SemanticVersion JAVA_5_1;
    private static final SemanticVersion JAVA_5_2;
    private static final SemanticVersion JAVA_6;
    private static final SemanticVersion JAVA_6_4;
    private static final SemanticVersion JAVA_6_7;
    private static final SemanticVersion JAVA_6_10;
    private static final SemanticVersion JAVA_6_13;
    private static final SemanticVersion JAVA_7;
    private static final SemanticVersion JAVA_8;
    private static final SemanticVersion JAVA_8_1;
    private static final SemanticVersion JAVA_9;
    private static final SemanticVersion JAVA_10;
    private static final SemanticVersion JAVA_10_1;
    private static final SemanticVersion JAVA_11;
    private static final SemanticVersion JAVA_11_1;
    private static final SemanticVersion JAVA_11_2;
    private static final SemanticVersion JAVA_11_3;
    private static final SemanticVersion CURRENT_JAVA;
    private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
    private SemanticVersion projectVersion = CURRENT_JAVA;
    private final JAXBContext jaxbContext;
    private final ObjectFactory objectFactory;
    private Dasho dasho;
    private File projectFile;
    private File doxDirectory;
    private File doxFile;
    private List<TextAndEscape> globalExcludes = new ArrayList<TextAndEscape>();
    private final List<String> renamingNames = new ArrayList<String>();
    private final List<LibraryType> libraries = new ArrayList<LibraryType>();
    private final List<ObfuscationEntry> methodCallRemovals = new ArrayList<ObfuscationEntry>();
    private final List<EntryClassesType> entryClassEntries = new ArrayList<EntryClassesType>();
    private final List<PrimitiveTypeReference> specialEntries = new ArrayList<PrimitiveTypeReference>();
    private boolean makePublic;
    private boolean noMakePublic;
    private boolean ignoreNotFoundClasses;
    private boolean forNameDetection;
    private boolean injectDecryptersGlobally;
    private boolean renameForName;
    private boolean ignoreMissingMembers;
    private boolean ignoreMissingEntryPoints;
    private boolean excludeLargeMethods;
    private boolean ignoreModuleInfoInputs;
    private boolean forceGlobal;
    private boolean readOnly;
    private boolean advancedRenaming;
    private boolean initialized;
    private boolean androidMode = false;
    private boolean instrumented = false;
    private boolean atCurrentVersion = false;
    private boolean includeNonClassFiles;
    private boolean modified;
    private final InstrumentationConfig outputSettings;
    private InjectionSettings injectionSettings;
    private ChecksModelBuilder classRules;
    private final ShelfLifeSettings shelfLifeSettings;
    private final ProjectSettings androidSettings;
    private final PropertyResolver propertyResolver = new PropertyResolver(field_q){
        {
            LogDispatcher.getInstance();
            JavaVersion.current();
            this.setCustomProperty("configdir", new PropertyTextProvider(){

                @Override
                public String getText() {
                    File v1 = Project.this.getDoxFile();
                    return v1 == null ? null : v1.getPath();
                }
            });
            this.setCustomProperty("dasho.basedir", new PropertyTextProvider(){

                @Override
                public String getText() {
                    File v1 = Project.this.getDoxFile();
                    if (v1 == null) {
                        return null;
                    }
                    String string = v1.getPath();
                    return string;
                }
            });
            this.setCustomProperty("dasho.file", new PropertyTextProvider(){

                @Override
                public String getText() {
                    File v1 = Project.this.getProjectDirectory();
                    if (v1 == null) {
                        return null;
                    }
                    String string = v1.getPath();
                    return string;
                }
            });
            this.setCustomProperty("dasho.project", new PropertyTextProvider(){

                @Override
                public String getText() {
                    File v1 = Project.this.getProjectDirectory();
                    return v1 == null ? null : FileUtils.stripExtension(v1).getName();
                }
            });
            for (String v4 : PropertyResolver.JDK_HOME_KEYS) {
                this.setCustomProperty(v4, new ProjectEnvironmentProperty(v4, this, Project.this));
            }
        }
    };
    private ScopeSymbolTable field_bt = new InstrumentationAnnotationRegistry();
    private SupertypeClassesFactory supertypeClassesFactory;
    private RenamingClassesFactory renamingClassesFactory;
    private RemovalExcludeClassesFactory removalExcludesFactory;
    private GlobalExcludeClassesFactory globalExcludesFactory;
    private EntryClassesAdapterFactory entryClassesFactory;
    private CheckLocationFactory checkLocationFactory;
    private DoxAdapterMapper<SupertypeClassesType, SupertypeClassesRow> supertypeClassList;
    private DoxAdapterMapper<GlobalExcludeClassesType, ExcludeClass> globalExcludeClassList;
    private DoxAdapterMapper<EntryClassesType, DoxClassEntry> entryClassList;
    private DoxAdapterMapper<RenamingClassesType, RenamingClassesOption> renamingClassList;
    private DoxAdapterMapper<RemovalExcludeClassesType, RemovalExcludeClassesOption> removalExcludeClassList;
    private static final Templates sortTemplates;
    private List<LibraryPathElement> classPathEntries = new ArrayList<LibraryPathElement>();
    private static final Map<String, String> dateAttributeAliases;
    private final List<UnsupportedAndroidFeature> androidModeWarnings = Arrays.asList(new UnsupportedAndroidFeature(this, "the \"force\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.forceGlobal;
        }
    }, new UnsupportedAndroidFeature(this, "the \"fornamedetection\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.forNameDetection;
        }
    }, new UnsupportedAndroidFeature(this, "the \"" + "IGNORE_MISSING_MEMBERS".toLowerCase(Locale.ROOT) + "\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.ignoreMissingMembers;
        }
    }, new UnsupportedAndroidFeature(this, "the \"" + "IGNORENOTFOUNDCLASSES".toLowerCase(Locale.ROOT) + "\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.ignoreNotFoundClasses;
        }
    }, new UnsupportedAndroidFeature(this, "the \"" + "IGNORE_MISSING_ENTRY_POINTS".toLowerCase(Locale.ROOT) + "\" global option"){

        @Override
        public final boolean isEnabled() {
            return Project.this.ignoreMissingEntryPoints;
        }
    }, new UnsupportedAndroidFeature(this, "the \"" + "EXCLUDE_LARGE_METHODS".toLowerCase(Locale.ROOT) + "\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.excludeLargeMethods;
        }
    }, new UnsupportedAndroidFeature(this, "the \"" + "IGNORE_MODULEINFO_INPUTS".toLowerCase(Locale.ROOT) + "\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.ignoreModuleInfoInputs;
        }
    }, new UnsupportedAndroidFeature(this, "the \"makepublic\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.makePublic;
        }
    }, new UnsupportedAndroidFeature(this, "the \"nomakepublic\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.noMakePublic;
        }
    }, new UnsupportedAndroidFeature(this, "the \"renameforname\" global option"){

        @Override
        public boolean isEnabled() {
            return Project.this.renameForName;
        }
    }, new UnsupportedAndroidFeature(this, "the \"INJECT_DECRYPTERS_GLOBALLY\" user property"){

        @Override
        public boolean isEnabled() {
            PropertyType v3 = null;
            PropertyListType v1 = Project.this.dasho.getPropertylist();
            if (v1 == null) {
                return false;
            }
            Iterator v2 = v1.getProperty().iterator();
            do {
                if (v2.hasNext()) continue;
                return false;
            } while ((v3 = (PropertyType)v2.next()).getName() == null || !v3.getName().toUpperCase(Locale.ROOT).equals("INJECT_DECRYPTERS_GLOBALLY"));
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <classpath> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getClasspath() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "an <entrypoints> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getEntrypoints() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "an <exclude> element"){

        @Override
        public boolean isEnabled() {
            Object v3 = null;
            GlobalType v1 = Project.this.dasho.getGlobal();
            if (v1 == null) {
                return false;
            }
            Iterator v2 = v1.getOptionOrExclude().iterator();
            do {
                if (v2.hasNext()) continue;
                return false;
            } while (!((v3 = v2.next()) instanceof ExcludeType));
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "an <includenonclassfiles> element"){

        @Override
        public boolean isEnabled() {
            return Project.this.dasho.getIncludenonclassfiles() != null;
        }
    }, new UnsupportedAndroidFeature(this, "an <inputpath> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getInputpath() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "an <inputpath> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.classPathEntries == null) return false;
            if (Project.this.classPathEntries.size() <= 0) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <make-synthetic> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getMakeSynthetic() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <methodCallRemoval> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getMethodCallRemoval() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "an <optimization> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getOptimization() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "an <output> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getOutput() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <premark> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getPremark() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <preverifier> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getPreverifier() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <removal> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getRemoval() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <renaming> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getRenaming() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <report> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getReport() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "an <seInput> element"){

        @Override
        public boolean isEnabled() {
            StringEncryptType v1 = Project.this.dasho.getStringencrypt();
            return v1 != null && v1.getSeInput() != null;
        }
    }, new UnsupportedAndroidFeature(this, "an <seOutput> element"){

        @Override
        public boolean isEnabled() {
            StringEncryptType v1 = Project.this.dasho.getStringencrypt();
            if (v1 == null) return false;
            if (v1.getSeOutput() == null) return false;
            return true;
        }
    }, new UnsupportedAndroidFeature(this, "a <signjar> element"){

        @Override
        public boolean isEnabled() {
            if (Project.this.dasho.getSignjar() == null) return false;
            return true;
        }
    });
    public static String projectEncoding;

    public static String getCurrentJavaVersionText() {
        return CURRENT_JAVA.toString();
    }

    public Project() {
        this((File)null);
    }

    public Project(String param1) {
        this(new File(param1));
    }

    public Project(File param1) {
        this.setProjectFile(param1);
        try {
            this.jaxbContext = JAXBContext.newInstance("com.preemptive.dasho.dox.model");
            this.objectFactory = new ObjectFactory();
            this.supertypeClassesFactory = new SupertypeClassesFactory(this.objectFactory);
            this.globalExcludesFactory = new GlobalExcludeClassesFactory(this.objectFactory);
            this.renamingClassesFactory = new RenamingClassesFactory(this.objectFactory);
            this.removalExcludesFactory = new RemovalExcludeClassesFactory(this.objectFactory);
            this.entryClassesFactory = new EntryClassesAdapterFactory(this.objectFactory);
            this.checkLocationFactory = new CheckLocationFactory(this.objectFactory);
            this.supertypeClassList = new DoxAdapterMapper<SupertypeClassesType, SupertypeClassesRow>(this.supertypeClassesFactory);
            this.globalExcludeClassList = new DoxAdapterMapper<GlobalExcludeClassesType, ExcludeClass>(this.globalExcludesFactory);
            this.entryClassList = new DoxAdapterMapper<EntryClassesType, DoxClassEntry>(this.entryClassesFactory);
            this.renamingClassList = new DoxAdapterMapper<RenamingClassesType, RenamingClassesOption>(this.renamingClassesFactory);
            this.removalExcludeClassList = new DoxAdapterMapper<RemovalExcludeClassesType, RemovalExcludeClassesOption>(this.removalExcludesFactory);
            this.dasho = this.objectFactory.createDasho();
            this.outputSettings = new InstrumentationConfig(this, this.objectFactory);
            this.injectionSettings = new InjectionSettings(this);
            this.classRules = new ChecksModelBuilder(this, this.checkLocationFactory);
            this.shelfLifeSettings = new ShelfLifeSettings(this, this.objectFactory);
            this.androidSettings = new ProjectSettings(this, this.objectFactory);
            return;
        }
        catch (JAXBException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void addPropertyChangeListener(String param1, PropertyChangeListener param2) {
        this.propertyChangeSupport.addPropertyChangeListener(param1, param2);
    }

    public void removePropertyChangeListener(String param1, PropertyChangeListener param2) {
        this.propertyChangeSupport.removePropertyChangeListener(param1, param2);
    }

    public boolean isExcludeLargeMethods() {
        return this.excludeLargeMethods;
    }

    public void setExcludeLargeMethods(boolean param1) {
        this.excludeLargeMethods = param1;
    }

    public boolean isIgnoreModuleInfoInputs() {
        return this.ignoreModuleInfoInputs;
    }

    public void setIgnoreModuleInfoInputs(boolean param1) {
        this.ignoreModuleInfoInputs = param1;
    }

    public final void fireBooleanChange(String param1, boolean param2, boolean param3) {
        if (param2 != param3) {
            this.propertyChangeSupport.firePropertyChange(param1, param2, param3);
        }
    }

    public final void firePropertyChange(String param1, Object param2, Object param3) {
        this.propertyChangeSupport.firePropertyChange(param1, param2, param3);
    }

    public final Dasho getDashoModel() {
        return this.dasho;
    }

    public ObjectFactory getObjectFactory() {
        return this.objectFactory;
    }

    public PropertyResolver getPropertyResolver() {
        return this.propertyResolver;
    }

    public final boolean hasNoProjectFile() {
        return this.projectFile == null;
    }

    public final File getProjectDirectory() {
        return this.projectFile;
    }

    public final File getDoxFile() {
        return this.doxFile;
    }

    public static File resolveDoxFile(@NonNull File param0) {
        return FileUtils.appendSuffix(param0, "dox");
    }

    public final void setProjectFile(File param1) {
        block6: {
            File v2 = null;
            block5: {
                block4: {
                    v2 = this.projectFile;
                    if (param1 != null) break block4;
                    this.projectFile = null;
                    this.doxDirectory = null;
                    this.doxFile = null;
                    break block5;
                }
                File v3 = param1.getAbsoluteFile();
                this.doxDirectory = v3.getParentFile();
                try {
                    param1 = param1.getCanonicalFile();
                }
                catch (IOException iOException) {
                    param1 = param1.getAbsoluteFile();
                }
                if (param1.isDirectory()) break block6;
                this.projectFile = param1;
                this.doxFile = this.getProjectDirectory().getParentFile();
            }
            this.firePropertyChange("file", v2, this.projectFile);
            return;
        }
        throw new IllegalArgumentException(param1.getPath() + " is a directory");
    }

   public void read() throws IOException, SchemaException {
      if (this.hasNoProjectFile()) {
         throw new FileNotFoundException("Un-named project file cannot be read");
      } else if (!this.projectFile.exists()) {
         throw new FileNotFoundException("Project file " + this.projectFile.getPath() + " does not exist");
      } else {
         try {
            boolean var18 = false /* VF: Semaphore variable */;

            try (FileInputStream v1 = new FileInputStream(this.projectFile)) {
               var18 = true;
               boolean var26 = false /* VF: Semaphore variable */;

               try (BufferedInputStream v3 = new BufferedInputStream(v1)) {
                  var26 = true;
                  this.dasho = (Dasho)this.jaxbContext.createUnmarshaller().unmarshal(v3);
                  this.setVersion();
                  var v5 = this.projectVersion;
                  this.setGlobalForDefault();
                  this.setMethodCallRemovalMethodClassNameMethodNameSignature();
                  this.propertyResolver.setProperties(this.getPropertyNameValue());
                  this.atCurrentVersion = this.projectVersion.isNewerThan(CURRENT_JAVA);
                  if (this.projectVersion.isNewerThan(JAVA_8)) {
                     this.setInjection();
                     this.setSimpleName();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_6_13)) {
                     this.clearRenamingAnnotations();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_6_10)) {
                     this.alignMappingFileName();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_6_7)) {
                     this.setRenaming();
                  }

                  this.setName();
                  if (this.projectVersion.isNewerThan(JAVA_5_1)) {
                     this.setFilePath();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_6_4)) {
                     this.clearModuleInfoInput();
                     this.setOptionOrExclude();
                     this.clearUnusedRemoval();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_6_7)) {
                     this.setConstantpooltag();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_7)) {
                     this.refreshConstantPoolTag();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_8_1)) {
                     this.setNumberOfImplementationsSetImplementations();
                     this.refreshOutput();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_9)) {
                     this.setJDKHome("${JDK_HOME:-}");
                     this.setInjectionForDefault();
                     this.setShelflife();
                     this.refreshStringEncrypt();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_10)) {
                     this.setClasspathForDefault();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_10_1)) {
                     this.refreshControlFlow();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_11)) {
                     this.setGlobal();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_11_1)) {
                     this.setUseIntern();
                  }

                  if (this.projectVersion.isNewerThan(JAVA_11_2)) {
                     this.setGlobalProcessingExcludeClassesUpdateReferences();
                  }

                  if (this.isAndroidModeIgnored()) {
                     this.setClasspath();
                     this.setActionMembersAction();
                  } else {
                     this.setPathelementOrDirOrJarClassSimpleName();
                     this.setAction();
                  }

                  this.setEmptyForDefault();
                  this.refreshInjection();
                  this.setGlobalProcessingExcludeClassesModifiers();
                  this.setPathelementLocationHandler();
                  if (this.projectVersion.isNewerThan(JAVA_11_3)) {
                     this.confirmDiscardChanges();
                  }

                  var v6 = this.getSupportedJavaVersion();
                  if (v5.isNewerThan(v6) && !this.instrumented) {
                     DashoLogger var10000 = DashoLogger.getInstance();
                     Level var10001 = Level.WARNING;
                     StringBuilder var10002 = new StringBuilder();
                     byte var10004 = 1;
                     byte var10003 = 2;
                     var10002 = var10002.append("File format changed. ").append(this.projectFile.getName());
                     var10004 = 4;
                     var10003 = 4;
                     byte var48 = 1;
                     var10003 = 2;
                     var10002 = var10002.append(" (v").append(v5);
                     var48 = 4;
                     var10003 = 4;
                     boolean var50 = true;
                     var10003 = 3;
                     var10002 = var10002.append(") has been updated to v").append(v6);
                     var50 = true;
                     var10003 = 3;
                     var10000.log(var10001, var10002.append(". Please save the updated version.").toString());
                  }

                  this.setHandlerForBoolean(false);
                  var26 = false;
               }
            }
         } catch (RuntimeException | JAXBException var33) {
            throw new IOException("Error reading " + this.projectFile.getPath() + " - " + var33.getMessage(), var33);
         }
      }
   }

    private final void setGlobalProcessingExcludeClassesModifiers() throws SchemaException {
        List v2 = null;
        ArrayList<String> v1 = new ArrayList<String>();
        String v0 = "\u201cInvalid modifier \u2018$1\u2019 on $2 rule.\u201d";

        if (this.dasho.getGlobalProcessingExclude() != null && this.dasho.getGlobalProcessingExclude().getClasses() != null && (v2 = this.dasho.getGlobalProcessingExclude().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((GlobalExcludeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Global Processing Exclude"));
            }
        }

        if (this.dasho.getRemoval() != null && this.dasho.getRemoval().getExcludelist() != null && this.dasho.getRemoval().getExcludelist().getClasses() != null && (v2 = this.dasho.getRemoval().getExcludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Removal Exclude"));
            }
        }

        if (this.dasho.getRenaming() != null && this.dasho.getRenaming().getExcludelist() != null && this.dasho.getRenaming().getExcludelist().getClasses() != null && (v2 = this.dasho.getRenaming().getExcludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Renaming Exclude"));
            }
        }

        if (this.dasho.getOptimization() != null && this.dasho.getOptimization().getIncludelist() != null && this.dasho.getOptimization().getIncludelist().getClasses() != null && (v2 = this.dasho.getOptimization().getIncludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Optimization Include"));
            }
        }

        if (this.dasho.getOptimization() != null && this.dasho.getOptimization().getExcludelist() != null && this.dasho.getOptimization().getExcludelist().getClasses() != null && (v2 = this.dasho.getOptimization().getExcludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Optimization Exclude"));
            }
        }

        if (this.dasho.getControlflow() != null && this.dasho.getControlflow().getIncludelist() != null && this.dasho.getControlflow().getIncludelist().getClasses() != null && (v2 = this.dasho.getControlflow().getIncludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Controlflow Include"));
            }
        }

        if (this.dasho.getControlflow() != null && this.dasho.getControlflow().getExcludelist() != null && this.dasho.getControlflow().getExcludelist().getClasses() != null && (v2 = this.dasho.getControlflow().getExcludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Controlflow Exclude"));
            }
        }

        if (this.dasho.getStringencrypt() != null && this.dasho.getStringencrypt().getIncludelist() != null && this.dasho.getStringencrypt().getIncludelist().getClasses() != null && (v2 = this.dasho.getStringencrypt().getIncludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "String Encrypt Include"));
            }
        }

        if (this.dasho.getStringencrypt() != null && this.dasho.getStringencrypt().getExcludelist() != null && this.dasho.getStringencrypt().getExcludelist().getClasses() != null && (v2 = this.dasho.getStringencrypt().getExcludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "String Encrypt Exclude"));
            }
        }

        if (this.dasho.getMakeSynthetic() != null && this.dasho.getMakeSynthetic().getExcludelist() != null && this.dasho.getMakeSynthetic().getExcludelist().getClasses() != null && (v2 = this.dasho.getMakeSynthetic().getExcludelist().getClasses()) != null && v2.size() > 0) {
            for (Object item : v2) {
                String v5 = ((SupertypeClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "Synthentic Exclude"));
            }
        }

        if (this.entryClassEntries != null && this.entryClassEntries.size() > 0) {
            for (Object item : this.entryClassEntries) {
                String v5 = ((EntryClassesType)item).getModifiers();
                v1.addAll(PredicateRegistry.find(v5, v0, "EntryPoints"));
            }
        }

        if (this.dasho.getInjection() != null && this.dasho.getInjection().getChecks() != null && this.dasho.getInjection().getChecks().getTamperCheckOrTamperResponseOrDebuggingCheck() != null) {
            for (Object item : this.dasho.getInjection().getChecks().getTamperCheckOrTamperResponseOrDebuggingCheck()) {
                InjectableType v4 = (InjectableType)item;
                String v7 = v4.getClass().getSimpleName();
                if (v4.getLocations().getClasses() == null) continue;
                for (Object loc : v4.getLocations().getClasses()) {
                    CheckLocationType v6 = (CheckLocationType)loc;
                    String v8 = v6.getModifiers();
                    v1.addAll(PredicateRegistry.find(v8, v0, "injection checks for class " + v7 + " > " + v6.getName()));
                    if (v6.getMethodOrField() == null) continue;
                    for (Object member : v6.getMethodOrField()) {
                        JavaType v10 = (JavaType)member;
                        String v11 = v10.getModifiers();
                        v1.addAll(PredicateRegistry.find(v11, v0, "injection checks for method " + v7 + " > " + v6.getName() + " > " + v10.getName()));
                    }
                }
            }
        }

        if (v1.size() <= 0) {
            return;
        }
        throw new SchemaException("Modifier errors: " + String.join((CharSequence)", ", v1));
    }

    public void setPathelementLocationHandler() {
        if (this.dasho.getInputpath() != null) {
            for (PathElementType v2 : (java.util.List<PathElementType>)this.dasho.getInputpath().getPathelement()) {
                LibraryPathElement v3 = new LibraryPathElement(v2.getLocation(), v2.getHandler());
                this.classPathEntries.add(v3);
            }
        }
    }

    public void confirmDiscardChanges() {
        if (this.libraries.size() <= 0) return;
        if (this.isModified()) {
            this.setIncludeNonClassFiles(false);
        } else {
            int v52 = JOptionPane.showConfirmDialog(null, "The current project has old Entry Points Libraries configuration." + "\n" + "Do you wish to automatically upgrade to the new configuration?", "Upgrade Configuration File", 0);
            if (v52 == 0) {
                this.setIncludeNonClassFiles(true);
            } else {
                this.setIncludeNonClassFiles(false);
            }
        }
        Iterator<LibraryType> v52 = this.libraries.iterator();
        boolean bl = true;
        while (true) {
            String v3 = null;
            LibraryType v2 = null;
            if (!bl || (bl = false) || !true) {
                LibraryPathElement v4 = new LibraryPathElement();
                v4.setLocation(Project.getJarPathForLibraryType(v2));
                v4.setHandler(v3);
                v4.setLibraryType(v2);
                this.classPathEntries.add(v4);
            }
            if (!v52.hasNext()) break;
            v2 = v52.next();
            v3 = "Library";
            if (!"off".equalsIgnoreCase(v2.getPublic())) continue;
            v3 = "Extensible Library";
        }
        if (!this.isIncludeNonClassFiles()) return;
        try {
            this.setProperty();
            return;
        }
        catch (IOException v53) {
            v53.printStackTrace();
            return;
        }
    }

   private final void setInputpath() {
      var v1 = this.dasho.getInputpath();
      if (this.classPathEntries.size() > 0) {
         if (v1 == null) {
            v1 = this.objectFactory.createInputPathType();
            this.dasho.setInputpath(v1);
         }

         var v2 = v1.getPathelement();
         v2.clear();

         for (LibraryPathElement v4 : this.classPathEntries) {
            if (this.isIncludeNonClassFiles() || v4.getLibraryType() == null) {
               var v5 = this.objectFactory.createPathElementType();
               v5.setLocation(v4.getLocation());
               v5.setHandler(v4.getHandler());
               v2.add(v5);
            }
         }
      } else if (v1 != null) {
         v1.getPathelement().clear();
         this.setPathelementEmptyInputpath(v1);
      }

      if (this.isIncludeNonClassFiles()) {
         this.libraries.clear();
      } else if (this.libraries != null && this.libraries.size() > 0) {
         this.libraries.clear();

         for (LibraryPathElement var7 : this.classPathEntries) {
            if (var7.getLibraryType() != null) {
               this.libraries.add(var7.getLibraryType());
            }
         }
      }
   }

    public void setHandlerForBoolean(boolean param1) {
        this.classPathEntries.stream().forEach(param2 -> param2.setHandler(this.getInputHandlerName((LibraryPathElement)((Object)param2), param1)));
    }

    private final String getInputHandlerName(LibraryPathElement param1, boolean param2) {
        HashMap<String, String> v3 = new HashMap<String, String>();
        if (param2) {
            v3.put("None", "none");
            v3.put("Library", "library");
            v3.put("Extensible Library", "extensiblelibrary");
            v3.put("Spring Boot", "springboot");
        } else {
            v3.put("none", "None");
            v3.put("library", "Library");
            v3.put("extensiblelibrary", "Extensible Library");
            v3.put("springboot", "Spring Boot");
        }
        String v4 = null;
        if (param1 == null) return v4;
        if (param1.getHandler() == null) return v4;
        v4 = (String)v3.get(param1.getHandler());
        if (param2) return v4;
        if (v4 != null) {
            if (!v4.isEmpty()) return v4;
        }
        System.out.println("Warning: 'handler={" + param1.getHandler() + "}' is invalid for {" + param1.getLocation() + "} input, treating it as a default input");
        return param1.getHandler();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void setProperty() throws IOException {
      var v1 = new StringWriter();

      try {
         this.setHandlerForBoolean(true);
         this.setInputpath();
         this.setVersionPremarkRenamingMapping();
         var v2 = this.jaxbContext.createMarshaller();
         v2.setProperty("jaxb.formatted.output", Boolean.FALSE);
         v2.setProperty("jaxb.encoding", "UTF-8");
         v2.marshal(this.dasho, new PrintWriter(v1));
      } catch (Exception var19) {
         throw new IOException("Unable to write configuration", var19);
      }

      var var21 = new StreamSource(new StringReader(v1.toString()));
      var v3 = new StringWriter();
      var v4 = new StreamResult(v3);

      try {
         sortTemplates.newTransformer().transform(var21, v4);
      } catch (javax.xml.transform.TransformerException var18) {
         throw new DashOError("Encountered an error trying to sort XML attributes", var18);
      }

      if (!this.doxFile.isDirectory() && !this.doxFile.mkdirs()) {
         throw new IOException("Unable to create " + this.doxFile.getPath());
      } else {
         boolean var15 = false /* VF: Semaphore variable */;

         try (FileOutputStream v5 = new FileOutputStream(this.projectFile)) {
            var15 = true;
            v5.write(v3.getBuffer().toString().getBytes(StandardCharsets.UTF_8));
            this.projectVersion = this.getSupportedJavaVersion();
            var15 = false;
         }

         this.setHandlerForBoolean(false);
      }
   }

    public final void setVersionPremarkRenamingMapping() {
        SemanticVersion v1 = this.getSupportedJavaVersion();
        this.dasho.setVersion(v1.toString());
        this.setOptionOrExcludeClassnameAnnotations();
        this.setAnalysisInnerAnalysisOrWrapFailAnalysis();
        this.setMethodCallRemoval();
        if (this.projectVersion.isNewerThan(v1)) {
            MappingType v3 = null;
            this.setPassphraseWatermarkEncodingPremark(this.dasho.getPremark());
            RenamingType v2 = this.dasho.getRenaming();
            if (v2 != null && (v3 = v2.getMapping()) != null) {
                this.setPathForRenamingType(v2, v3);
                this.setPathForRenamingType2(v2, v3);
                this.setPath(v2, v3);
            }
        } else {
            return;
        }
        this.setPathelementOrDirOrJarEmptyUseJDKHomeSetJDKHomePropertiesJDKHomeClasspath(this.dasho.getClasspath());
    }

    public void resetToDefaults() {
        this.setForceGlobal(true);
        this.setIgnoreNotFoundClasses(true);
        this.setIgnoreMissingEntryPoints(false);
        this.setRemovalForBj(DebugInfoConfig.toDebugConfig());
        this.setRemoval(new AttributeSelection2(null).resetToDefault());
        this.setForNameDetection(true);
        this.setOptionForBoolean4(true);
        this.setRemovalForMe3(UnusedMemberMode.UNUSED);
        this.setRemovalForMe(UnusedMemberMode.UNUSED_NON_PUBLIC);
        this.setOption(true);
        this.setOptionForBoolean2(true);
        this.setControlflowForBoolean(true);
        this.setStringencryptForBoolean(true);
        this.setLevel(2);
        this.setImplementations(2);
        this.setTruncate(true);
        this.setDirPath("obfuscated");
        this.setOutputForBoolean(false);
        this.setMemberOptionsAlphabet(true);
        this.setMappingMapreport("${dasho.project}-mapreport.txt");
        this.setReport("${dasho.project}-report.txt");
        this.setMappingMapoutputPath("${dasho.project}.map");
        this.setMappingMapoutputOverwrite(true);
        this.setStringencrypt("${dasho.project}-se.map");
        this.setUseJDKHome(true);
        this.setJDKHome("${JDK_HOME:-}");
    }

    public void setSeInputSeOutput() {
        this.refreshRemoval();
        this.setOptionForBoolean2(true);
        this.setStringencryptForBoolean(true);
        this.setStringencrypt(null);
        this.getInjectionSettings().setEnabled(true);
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 != null) {
            v1.setSeInput(null);
            v1.setSeOutput(null);
        }
        this.dasho.setClasspath(null);
        this.dasho.setMethodCallRemoval(null);
        this.dasho.setOutput(null);
        this.dasho.setRemoval(null);
        this.dasho.setRenaming(null);
        this.dasho.setClasspath(null);
        this.dasho.setGlobal(null);
        this.dasho.setEntrypoints(null);
    }

    public boolean isAndroidModeIgnored() {
        return this.projectVersion.isNewerThan(JAVA_6);
    }

    private final void setVersion() {
        String v1 = this.dasho.getVersion();
        if (v1 == null) {
            throw new RuntimeException("Could not read version number in configuration file");
        }
        this.projectVersion = SemanticVersion.parse(v1);
        if (this.projectVersion.isSameMajorMinor(CURRENT_JAVA)) {
            throw new RuntimeException("Illegal version number: " + v1);
        }
    }

    private final void setAction() {
        String v2 = null;
        RemovalType v1 = this.dasho.getRemoval();
        if (v1 != null && (v2 = v1.getAction()) != null) {
            throw new RuntimeException("action attribute no longer allowed in removal; replaced by members");
        }
    }

    private final void setActionMembersAction() {
        String v2 = null;
        RemovalType v1 = this.dasho.getRemoval();
        if (v1 != null && (v2 = v1.getAction()) != null) {
            v1.setMembers(UnusedMemberMode.parse(v2).toString());
            v1.setAction(null);
        }
    }

    private final void setPathelementOrDirOrJarClassSimpleName() {
        Object v3 = null;
        ClasspathType v1 = this.dasho.getClasspath();
        if (v1 == null) return;
        Iterator v2 = v1.getPathelementOrDirOrJar().iterator();
        do {
            if (v2.hasNext()) continue;
            return;
        } while (!((v3 = v2.next()) instanceof JarType) && !(v3 instanceof DirType));
        throw new RuntimeException(v3.getClass().getSimpleName() + " no longer allowed in classpath");
    }

    private final void setClasspath() {
        ClasspathType v1 = this.dasho.getClasspath();
        if (v1 == null) {
            return;
        }
        ArrayList<PathElementType> v2 = new ArrayList<PathElementType>();
        Iterator v3 = v1.getPathelementOrDirOrJar().iterator();
        boolean bl = true;
        while (true) {
            String v5 = null;
            if (!bl || (bl = false) || !true) {
                PathElementType v6 = this.objectFactory.createPathElementType();
                v6.setLocation(v5);
                v2.add(v6);
            }
            if (!v3.hasNext()) {
                v1.getPathelementOrDirOrJar().clear();
                v1.getPathelementOrDirOrJar().addAll(v2);
                if (!this.renamingNames.isEmpty()) return;
                new ClassPathResolver(this).initialize();
                return;
            }
            var v4 = v3.next();
            if (v4 instanceof JarType) {
                v5 = ((JarType)v4).getPath();
                continue;
            }
            if (!(v4 instanceof DirType)) throw new RuntimeException(v4.getClass().getSimpleName() + " not expected");
            v5 = ((DirType)v4).getPath();
        }
    }

    private final void clearModuleInfoInput() {
        this.setMemberOptionsAlphabet(false);
    }

    private final void setOptionOrExclude() {
        Iterator v2 = null;
        Object v3 = null;
        boolean bl = true;
        do {
            block3: {
                block2: {
                    if (!bl || (bl = false)) break block2;
                    GlobalType v1 = this.dasho.getGlobal();
                    if (v1 == null) break block3;
                    v2 = v1.getOptionOrExclude().iterator();
                }
                if (v2.hasNext()) continue;
            }
            this.setRemovalForBj(DebugInfoConfig.toDebugConfig());
            return;
        } while (!((v3 = v2.next()) instanceof String) || !((String)v3).toUpperCase(Locale.ROOT).trim().equals("LEAVEDEBUGGINGINFO"));
    }

    private final void clearUnusedRemoval() {
        this.setRemovalForMe3(UnusedMemberMode.UNUSED);
    }

    private final void setConstantpooltag() {
        String v1 = StringUtils.reverse(this.dasho.getConstantpooltag());
        if (v1 != null) {
            if (this.getConstpooltag() == null) {
                this.setOutputForString(v1);
            }
            System.out.println("<constantpooltag> deprecated; replaced by <output><constpooltag>.");
        }
        this.dasho.setConstantpooltag(null);
    }

    private final void setFilePath() {
        ReportType v1 = this.dasho.getReport();
        if (v1 != null) {
            FileType v2 = v1.getFile();
            if (v2 != null) {
                if (StringUtils.isNumeric(v1.getPath())) {
                    v1.setPath(v2.getPath());
                }
                if (!this.projectVersion.isNewerThan(JAVA_5_1)) {
                    System.out.println("Use of <file> in <report> deprecated; replaced with path attribute.");
                }
                v1.setFile(null);
            }
        }
        RenamingType v3 = this.dasho.getRenaming();
        if (v3 == null) {
            return;
        }
        MappingType v4 = v3.getMapping();
        if (v4 == null) {
            return;
        }
        MapInputType v5 = v4.getMapinput();
        if (v5 != null) {
            FileType v6 = v5.getFile();
            if (v6 != null) {
                if (StringUtils.isNumeric(v5.getPath())) {
                    v5.setPath(v6.getPath());
                }
                if (!this.projectVersion.isNewerThan(JAVA_5_1)) {
                    System.out.println("Use of <file> in <mapinput> deprecated; replaced with path attribute.");
                }
                v5.setFile(null);
            }
        }
        MapOutputType v7 = v4.getMapoutput();
        if (v7 != null) {
            FileType v8 = v7.getFile();
            if (v8 != null) {
                if (StringUtils.isNumeric(v7.getPath())) {
                    v7.setPath(v8.getPath());
                }
                if (this.projectVersion.isNewerThan(JAVA_5_1)) {
                    System.out.println("Use of <file> in <mapoutput> deprecated; replaced with path attribute.");
                }
                v7.setFile(null);
            }
        }
        MapReportType v9 = v4.getMapreport();
        if (v9 == null) {
            return;
        }
        FileType v10 = v9.getFile();
        if (v10 == null) {
            return;
        }
        if (StringUtils.isNumeric(v9.getPath())) {
            v9.setPath(v10.getPath());
        }
        if (this.projectVersion.isNewerThan(JAVA_5_1)) {
            System.out.println("Use of <file> in <mapreport> deprecated; replaced with path attribute.");
        }
        v9.setFile(null);
    }

   private final void setName() {
      this.renamingNames.clear();
      this.entryClassEntries.clear();
      this.libraries.clear();
      this.methodCallRemovals.clear();
      var v1 = this.dasho.getEntrypoints();
      if (v1 != null) {
         var v2 = v1.getClassesOrUnconditionalOrQuickjar();
         if (v2 != null) {
            for (Object v4 : v2) {
               if (this.projectVersion.isNewerThan(JAVA_4_1) && v4 instanceof SpecialEntryType) {
                  var v5 = (SpecialEntryType)v4;
                  var v6 = v5.getName();
                  if (v6.endsWith("*")) {
                     v5.setName(v6 + "*");
                  }
               }

               if (v4 instanceof QuickJarType) {
                  this.renamingNames.add(((QuickJarType)v4).getPath());
               } else if (v4 instanceof UnconditionalType) {
                  this.methodCallRemovals.add(ObfuscationEntry.fromSpecialEntryWithMembers(EntryPointType.ALL_MEMBER_CLASS, (UnconditionalType)v4));
               } else if (v4 instanceof LibraryType) {
                  this.libraries.add((LibraryType)v4);
               } else if (v4 instanceof MidletType) {
                  this.methodCallRemovals.add(ObfuscationEntry.fromSpecialEntry(EntryPointType.MIDLET_CLASS, (MidletType)v4));
               } else if (v4 instanceof AndroidType) {
                  var var10 = (AndroidType)v4;
                  this.methodCallRemovals
                     .add(
                        new ObfuscationEntry(
                           var10.getName(),
                           EntryPointType.ANDROID_CLASS,
                           var10.getAnnotations(),
                           var10.getSupertype(),
                           var10.isRegex(),
                           var10.isRenameClass(),
                           var10.isRenameMembers()
                        )
                     );
               } else if (v4 instanceof AppletType) {
                  this.methodCallRemovals.add(ObfuscationEntry.fromSpecialEntry(EntryPointType.APPLET_CLASS, (AppletType)v4));
               } else if (v4 instanceof IappliType) {
                  this.methodCallRemovals.add(ObfuscationEntry.fromSpecialEntry(EntryPointType.IAPPLI_CLASS, (IappliType)v4));
               } else if (v4 instanceof ServletType) {
                  this.methodCallRemovals.add(ObfuscationEntry.fromSpecialEntry(EntryPointType.SERVLET_CLASS, (ServletType)v4));
               } else if (v4 instanceof EjbType) {
                  this.methodCallRemovals.add(ObfuscationEntry.fromSpecialEntryWithMembers(EntryPointType.ENTERPRISE_JAVA_BEAN, (EjbType)v4));
               } else if (v4 instanceof PublicsType) {
                  this.methodCallRemovals.add(ObfuscationEntry.fromSpecialEntryWithMembers(EntryPointType.PUBLIC_MEMBER_CLASS, (PublicsType)v4));
               } else if (v4 instanceof SpringBeanType) {
                  var var9 = (SpringBeanType)v4;
                  this.methodCallRemovals
                     .add(
                        new EntryPoint(
                           var9.getName(),
                           var9.getAnnotations(),
                           var9.getSupertype(),
                           var9.isRegex(),
                           var9.isRenameClass(),
                           var9.isRenameMembers(),
                           var9.isRenamePropertyMethods(),
                           var9.getEntrypoints(),
                           var9.isRenameEntryPoints()
                        )
                     );
               } else {
                  if (!(v4 instanceof EntryClassesType)) {
                     throw new IllegalStateException("Unknown tag : " + v4.getClass().getName());
                  }

                  var var8 = (EntryClassesType)v4;
                  var var11 = var8.getName();
                  if (this.projectVersion.isNewerThan(JAVA_4_1) && var11.endsWith("*")) {
                     var8.setName(var11 + "*");
                  }

                  if (this.projectVersion.isNewerThan(JAVA_5_0)
                     && (var11.indexOf(47) >= 0 || var11.indexOf(92) >= 0 || var11.toLowerCase(Locale.ROOT).endsWith(".class"))) {
                     var v7 = normalizeClassName(var11);
                     System.out.println("Archaic use of file name like entry point corrected: " + var11 + " -> " + v7);
                     var8.setName(v7);
                  }

                  if (this.projectVersion.isNewerThan(JAVA_5_2) && var8.isRegex()) {
                     throw new RuntimeException("Regular Expressions are not supported in entry points : " + var11);
                  }

                  this.entryClassEntries.add(var8);
               }
            }
         }
      }
   }

    private static String normalizeClassName(String param0) {
        String v1 = param0.replace('/', '.').replace('\\', '.');
        if (v1.charAt(0) == '.') {
            v1 = v1.substring(1);
        }
        if (v1.toLowerCase(Locale.ROOT).endsWith(".class")) {
            v1 = v1.substring(0, v1.length() - 6);
        }
        return v1;
    }

    /*
     * Exception decompiling
     */
    private final void setAnalysisInnerAnalysisOrWrapFailAnalysis() {
        EntryPointsType v1 = this.objectFactory.createEntryPointsType();
        List<Object> v2 = v1.getClassesOrUnconditionalOrQuickjar();
        for (String v4 : this.renamingNames) {
            QuickJarType v5 = this.objectFactory.createQuickJarType();
            v2.add(v5);
            v5.setPath(v4);
        }
        v2.addAll(this.libraries);
        for (ObfuscationEntry v13 : this.methodCallRemovals) {
            switch (v13.getType().getTypeId()) {
                case 0:
                    v2.add(this.getNameAnnotationsSupertypeRenameClass(this.objectFactory.createAppletType(), v13));
                    break;
                case 1:
                    v2.add(this.getNameAnnotationsSupertypeRenameClass(this.objectFactory.createServletType(), v13));
                    break;
                case 2:
                    v2.add(this.getNameAnnotationsSupertypeRenameClass(this.objectFactory.createMidletType(), v13));
                    break;
                case 3:
                    v2.add(this.getRenameMembers(this.objectFactory.createPublicsType(), v13));
                    break;
                case 4:
                    v2.add(this.getRenameMembers(this.objectFactory.createEjbType(), v13));
                    break;
                case 5:
                    v2.add(this.getNameAnnotationsSupertypeRenameClass(this.objectFactory.createIappliType(), v13));
                    break;
                case 6:
                    v2.add(this.getRenameMembers(this.objectFactory.createUnconditionalType(), v13));
                    break;
                case 7: {
                    AndroidType v14 = this.objectFactory.createAndroidType();
                    v14.setName(v13.getName());
                    v14.setAnnotations(StringUtils.reverse(v13.getAnnotations()));
                    v14.setSupertype(StringUtils.reverse(v13.getSupertype()));
                    if (v14.isRenameClass() != v13.isRenameClass()) {
                        v14.setRenameClass(Boolean.valueOf(v13.isRenameClass()));
                    }
                    if (v14.isRenameMembers() != v13.isRenameMembers()) {
                        v14.setRenameMembers(Boolean.valueOf(v13.isRenameMembers()));
                    }
                    if (v14.isRegex() != v13.isRegex()) {
                        v14.setRegex(Boolean.valueOf(v13.isRegex()));
                    }
                    v2.add(v14);
                    break;
                }
                case 8: {
                    SpringBeanType v6 = this.objectFactory.createSpringBeanType();
                    v6.setName(v13.getName());
                    v6.setAnnotations(StringUtils.reverse(v13.getAnnotations()));
                    v6.setSupertype(StringUtils.reverse(v13.getSupertype()));
                    if (v6.isRenameClass() != v13.isRenameClass()) {
                        v6.setRenameClass(Boolean.valueOf(v13.isRenameClass()));
                    }
                    if (v6.isRenameMembers() != v13.isRenameMembers()) {
                        v6.setRenameMembers(Boolean.valueOf(v13.isRenameMembers()));
                    }
                    if (v6.isRegex() != v13.isRegex()) {
                        v6.setRegex(Boolean.valueOf(v13.isRegex()));
                    }
                    String v7 = v13.getAttribute("entrypoints", "");
                    if (!v6.getEntrypoints().equals(v7)) {
                        v6.setEntrypoints(v7);
                    }
                    boolean v8 = v13.getFlagAttribute("renamePropertyMethods", false);
                    if (v6.isRenamePropertyMethods() != v8) {
                        v6.setRenamePropertyMethods(Boolean.valueOf(v8));
                    }
                    boolean v9 = v13.getFlagAttribute("renameEntryPoints", false);
                    if (v6.isRenameEntryPoints() != v9) {
                        v6.setRenameEntryPoints(Boolean.valueOf(v9));
                    }
                    v2.add(v6);
                    break;
                }
                default:
                    throw new IllegalStateException(v13.getType().getDescription());
            }
        }
        v2.addAll(this.entryClassEntries);
        this.dasho.setEntrypoints(v2.isEmpty() ? null : v1);
    }

    private final SpecialEntryTypeWithMembers getRenameMembers(SpecialEntryTypeWithMembers param1, ObfuscationEntry param2) {
        this.getNameAnnotationsSupertypeRenameClass((SpecialEntryType)param1, param2);
        if (param1.isRenameMembers() != param2.isRenamePackage()) {
            param1.setRenameMembers(Boolean.valueOf(param2.isRenamePackage()));
        }
        return param1;
    }

    private final SpecialEntryType getNameAnnotationsSupertypeRenameClass(SpecialEntryType param1, ObfuscationEntry param2) {
        param1.setName(param2.getName());
        param1.setAnnotations(StringUtils.reverse(param2.getAnnotations()));
        param1.setSupertype(StringUtils.reverse(param2.getSupertype()));
        if (param1.isRenameClass() != param2.isDefaultPackage()) {
            param1.setRenameClass(Boolean.valueOf(param2.isDefaultPackage()));
        }
        if (param1.isRegex() == param2.isRegex()) {
            return param1;
        }
        param1.setRegex(Boolean.valueOf(param2.isRegex()));
        return param1;
    }

    private final void setMethodCallRemoval() {
        if (this.specialEntries.size() == 0) {
            this.dasho.setMethodCallRemoval(null);
            return;
        }
        MethodCallRemovalType v1 = this.dasho.getMethodCallRemoval();
        if (v1 == null) {
            v1 = this.objectFactory.createMethodCallRemovalType();
            this.dasho.setMethodCallRemoval(v1);
        }
        List v2 = v1.getMethod();
        v2.clear();
        Iterator<PrimitiveTypeReference> v3 = this.specialEntries.iterator();
        while (v3.hasNext()) {
            PrimitiveTypeReference v4 = v3.next();
            RemoveMethodType v5 = this.objectFactory.createRemoveMethodType();
            v5.setClassName(v4.getDescriptor());
            v5.setMethodName(v4.getName());
            v5.setSignature(v4.getSignature());
            v2.add(v5);
        }
        return;
    }

    public List<ObfuscationEntry> getMethodCallRemovals() {
        ArrayList<ObfuscationEntry> v1 = new ArrayList<ObfuscationEntry>();
        for (ObfuscationEntry v3 : this.methodCallRemovals) {
            v1.add(v3.copy());
        }
        return v1;
    }

    public void setEmpty(List<ObfuscationEntry> param1) {
        this.methodCallRemovals.clear();
        if (param1 != null && !param1.isEmpty()) {
            for (ObfuscationEntry v3 : param1) {
                this.methodCallRemovals.add(v3.copy());
            }
        }
    }

    public boolean isOptionForDefault5() {
        RenamingType v1 = this.dasho.getRenaming();
        if (v1 == null) return false;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    private final RenamingType getOptionForDefault3() {
        RenamingType v1 = this.objectFactory.createRenamingType();
        this.dasho.setRenaming(v1);
        v1.setOption("off");
        return v1;
    }

    public void setOptionForBoolean4(boolean param1) {
        RenamingType v2 = this.dasho.getRenaming();
        if (!param1) {
            if (v2 != null) {
                v2.setOption("off");
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault3();
            }
            v2.setOption("on");
        }
        this.fireBooleanChange("renameMode", !param1, param1);
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public boolean isRenameAnnotations() {
        RenamingType v1 = this.dasho.getRenaming();
        if (v1 == null) return true;
        if (!BooleanFlagParser.isEnabled(v1.getRenameAnnotations())) return false;
        return true;
    }

    public void setRenameAnnotations(boolean param1) {
        RenamingType v2 = this.dasho.getRenaming();
        if (param1) {
            if (v2 != null) {
                v2.setRenameAnnotations("on");
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault3();
            }
            v2.setRenameAnnotations("off");
        }
        this.fireBooleanChange("renameMode", !param1, param1);
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public List<LibraryType> getLibraries() {
        return new ArrayList<LibraryType>(this.libraries);
    }

    public void setLibraries(List<LibraryType> param1) {
        this.libraries.clear();
        if (param1 != null) {
            this.libraries.addAll(param1);
        }
    }

    public LibraryType getPathDirPathJar(String param1, boolean param2) {
        LibraryType v3 = this.objectFactory.createLibraryType();
        String v4 = param1.toLowerCase(Locale.ROOT);
        if (!v4.endsWith(".jar") && !v4.endsWith(".zip")) {
            DirType v5 = this.objectFactory.createDirType();
            v5.setPath(param1);
            v3.setDir(v5);
        } else {
            JarType v5 = this.objectFactory.createJarType();
            v5.setPath(param1);
            v3.setJar(v5);
        }
        if (param2) return v3;
        v3.setPublic("off");
        return v3 = null;
    }

    public LibraryType getPathJarPathDir(String param1, boolean param2, boolean param3) {
        LibraryType v4 = this.objectFactory.createLibraryType();
        if (param2) {
            JarType v5 = this.objectFactory.createJarType();
            v5.setPath(param1);
            v4.setJar(v5);
        } else {
            DirType v5 = this.objectFactory.createDirType();
            v5.setPath(param1);
            v4.setDir(v5);
        }
        if (!param3) {
            v4.setPublic("off");
        }
        return v4 = null;
    }

    public static String getJarPathForLibraryType(LibraryType param0) {
        JarType v1 = param0.getJar();
        if (v1 != null) {
            return v1.getPath();
        }
        return param0.getDir().getPath();
    }

    public static String getLocationForHkr(LibraryPathElement param0) {
        return param0.getLocation();
    }

    public boolean isLocation() {
        boolean v1 = false;
        for (LibraryPathElement v3 : this.classPathEntries) {
            if (!ArchiveType.create(FileUtils.getFileOrNull(this.getDoxFile(), this.propertyResolver.getProperty(v3.getLocation()))).equals((Object)ArchiveType.WAR)) continue;
            v1 = true;
            break;
        }
        return v1;
    }

    public boolean isHandlerForDefault() {
        return this.classPathEntries.stream().anyMatch(param0 -> "Library".equalsIgnoreCase(param0.getHandler()));
    }

    public boolean isHandler() {
        return this.classPathEntries.stream().anyMatch(param0 -> "Extensible Library".equalsIgnoreCase(param0.getHandler()));
    }

    public boolean isHandlerForDefault2() {
        return this.classPathEntries.stream().anyMatch(param0 -> "Spring Boot".equalsIgnoreCase(param0.getHandler()));
    }

    public List<LibraryPathElement> getClassPathEntries() {
        return this.classPathEntries;
    }

    public static boolean isPublic(LibraryType param0) {
        String v1 = param0.getPublic();
        if (v1 == null) return true;
        if (!BooleanFlagParser.isEnabled(v1)) return false;
        return true;
    }

    public void setEntryClassEntries(List<DoxClassEntry> param1) {
        this.entryClassEntries.clear();
        if (param1 != null) {
            this.entryClassEntries.addAll(this.entryClassList.toDoxTypes(param1));
        }
    }

    public void setEntryClassEntriesForList(List<EntryClassesType> param1) {
        this.entryClassEntries.clear();
        if (param1 != null) {
            this.entryClassEntries.addAll(param1);
        }
    }

    public List<DoxClassEntry> getEntryClassEntries() {
        return this.entryClassList.toAdapters(this.entryClassEntries, ObfuscationStep.EntryPoint);
    }

    private final CopyType getSourceRelativedestForCopyType(CopyType param1) {
        CopyType v2 = this.objectFactory.createCopyType();
        v2.setSource(param1.getSource());
        String v3 = param1.getRelativedest();
        if (v3 != null && v3.length() > 0) {
            v2.setRelativedest(v3);
        }
        return v2 = null;
    }

    public List<CopyType> getCopy() {
        ArrayList<CopyType> v1 = new ArrayList<CopyType>();
        IncludeNonClassFilesType v2 = this.dasho.getIncludenonclassfiles();
        if (v2 != null) {
            for (CopyType v4 : (java.util.List<CopyType>)v2.getCopy()) {
                v1.add(this.getSourceRelativedestForCopyType(v4));
            }
        }
        return v1;
    }

    public void setEmptyIncludenonclassfiles(List<CopyType> param1) {
        IncludeNonClassFilesType v2 = this.dasho.getIncludenonclassfiles();
        if (param1 == null || param1.isEmpty()) {
            if (v2 == null) return;
            this.dasho.setIncludenonclassfiles(null);
            return;
        } else {
            if (v2 == null) {
                v2 = this.objectFactory.createIncludeNonClassFilesType();
                this.dasho.setIncludenonclassfiles(v2);
            }
            List v3 = v2.getCopy();
            v3.clear();
            for (CopyType v5 : param1) {
                v3.add(this.getSourceRelativedestForCopyType(v5));
            }
        }
    }

    public CopyType getSourceRelativedest(String param1, String param2) {
        CopyType v3 = this.objectFactory.createCopyType();
        v3.setSource(param1);
        v3.setRelativedest(param2);
        return v3 = null;
    }

    public List<TextAndEscape> getGlobalExcludes() {
        return new ArrayList<TextAndEscape>(this.globalExcludes);
    }

    public void setEmptyForList4(List<TextAndEscape> param1) {
        this.globalExcludes.clear();
        if (param1 != null && !param1.isEmpty()) {
            this.globalExcludes.addAll(param1);
        }
        this.firePropertyChange("classRemovalPatterns", null, null);
    }

    public boolean isRun() {
        boolean v1 = false;
        PreverifierType v2 = this.dasho.getPreverifier();
        if (v2 != null) {
            v1 = v2.isRun();
        }
        return v1;
    }

    private final void setEmptyForPreverifierType(PreverifierType param1) {
        if (param1 == null) return;
        String v2 = this.getValue();
        if (!v2.isEmpty()) {
            if (!v2.equals("preverify")) return;
        }
        if (param1.isRun()) return;
        if (param1.isNofinalize()) return;
        if (param1.isNofp()) return;
        if (param1.isNonative()) return;
        this.dasho.setPreverifier(null);
    }

    private final PreverifierType getValueForPreverifierType(PreverifierType param1) {
        if (param1 == null) {
            param1 = this.objectFactory.createPreverifierType();
            this.dasho.setPreverifier(param1);
            String v2 = param1.getValue();
            if (v2 == null) {
                param1.setValue("");
            }
        }
        return param1;
    }

    public void setPreverifierForBoolean(boolean param1) {
        PreverifierType v2 = this.dasho.getPreverifier();
        if (param1) {
            v2 = this.getValueForPreverifierType(v2);
        }
        if (v2 != null) {
            v2.setRun(Boolean.valueOf(param1));
        }
        this.setEmptyForPreverifierType(v2);
    }

    public String getValue() {
        String v1 = "";
        PreverifierType v2 = this.dasho.getPreverifier();
        if (v2 == null) return v1;
        v1 = v2.getValue();
        if (v1 == null) {
            return "";
        }
        String string = v1.trim();
        return string;
    }

    public void setValue(String param1) {
        PreverifierType v2 = this.dasho.getPreverifier();
        if (StringUtils.isNumeric(param1 = StringUtils.reverse(param1))) {
            if (v2 != null) {
                v2.setValue("");
            }
        } else {
            v2 = this.getValueForPreverifierType(v2);
            v2.setValue(param1);
        }
        this.setEmptyForPreverifierType(v2);
    }

    public void setPreverifierForBoolean2(boolean param1) {
        PreverifierType v2 = this.dasho.getPreverifier();
        if (param1) {
            v2 = this.getValueForPreverifierType(v2);
        }
        if (v2 != null) {
            v2.setNofinalize(Boolean.valueOf(param1));
        }
        this.setEmptyForPreverifierType(v2);
    }

    public boolean isNofinalize() {
        PreverifierType v1 = this.dasho.getPreverifier();
        return v1 != null && v1.isNofinalize();
    }

    public void setPreverifier(boolean param1) {
        PreverifierType v2 = this.dasho.getPreverifier();
        if (param1) {
            v2 = this.getValueForPreverifierType(v2);
        }
        if (v2 != null) {
            v2.setNofp(Boolean.valueOf(param1));
        }
        this.setEmptyForPreverifierType(v2);
    }

    public boolean isNofp() {
        PreverifierType v1 = this.dasho.getPreverifier();
        if (v1 == null) return false;
        if (!v1.isNofp()) return false;
        return true;
    }

    public void setPreverifierForBoolean3(boolean param1) {
        PreverifierType v2 = this.dasho.getPreverifier();
        if (param1) {
            v2 = this.getValueForPreverifierType(v2);
        }
        if (v2 != null) {
            v2.setNonative(Boolean.valueOf(param1));
        }
        this.setEmptyForPreverifierType(v2);
    }

    public boolean isNonative() {
        PreverifierType v1 = this.dasho.getPreverifier();
        return v1 != null && v1.isNonative();
    }

    public List<String> getLocation() {
        List<String> v1 = this.classPathEntries.stream().map(param0 -> param0.getLocation()).collect(Collectors.toList());
        return v1;
    }

    public List<String> getPathelementOrDirOrJarLocation() {
        ArrayList<String> v1 = new ArrayList<String>();
        ClasspathType v2 = this.dasho.getClasspath();
        if (v2 != null) {
            for (Object v4 : v2.getPathelementOrDirOrJar()) {
                v1.add(((PathElementType)v4).getLocation());
            }
        }
        return v1;
    }

    public void setClassPathEntriesForList(List<String> param1) {
        this.classPathEntries.clear();
        if (param1 != null && param1.size() > 0) {
            for (String v3 : param1) {
                LibraryPathElement v4 = new LibraryPathElement(v3, null);
                this.classPathEntries.add(v4);
            }
        }
    }

    public void setClassPathEntries(List<LibraryPathElement> param1) {
        this.classPathEntries = param1;
    }

    public void setEmptyClasspath(List<String> param1) {
        ClasspathType v2 = this.dasho.getClasspath();
        if (param1 != null && !param1.isEmpty()) {
            if (v2 == null) {
                v2 = this.objectFactory.createClasspathType();
                this.dasho.setClasspath(v2);
            }
            List v3 = v2.getPathelementOrDirOrJar();
            v3.clear();
            Iterator<String> v4 = param1.iterator();
            while (v4.hasNext()) {
                String v5 = v4.next();
                PathElementType v6 = this.objectFactory.createPathElementType();
                v6.setLocation(v5);
                v3.add(v6);
            }
            return;
        }
        if (v2 == null) return;
        v2.getPathelementOrDirOrJar().clear();
        this.setPathelementOrDirOrJarEmptyUseJDKHomeSetJDKHomePropertiesJDKHomeClasspath(v2);
    }

    public UnusedMemberMode getClasses() {
        String v3 = null;
        UnusedMemberMode v1 = UnusedMemberMode.NONE;
        RemovalType v2 = this.dasho.getRemoval();
        if (v2 != null && (v3 = v2.getClasses()) != null && v3.length() > 0) {
            v1 = UnusedMemberMode.parse(v3);
        }
        return v1;
    }

    public void setRemovalForMe3(UnusedMemberMode param1) {
        RemovalType v2 = this.dasho.getRemoval();
        if (v2 == null) {
            v2 = this.objectFactory.createRemovalType();
            this.dasho.setRemoval(v2);
        }
        v2.setClasses(param1 != UnusedMemberMode.NONE ? param1.toString() : null);
        this.setDebugTypesDebug(v2);
    }

    public void setRemovalForMe(UnusedMemberMode param1) {
        RemovalType v2 = this.dasho.getRemoval();
        if (v2 == null) {
            v2 = this.objectFactory.createRemovalType();
            this.dasho.setRemoval(v2);
        }
        v2.setMembers(param1 == UnusedMemberMode.NONE ? null : param1.toString());
        this.setDebugTypesDebug(v2);
    }

    public UnusedMemberMode getMembers() {
        String v3 = null;
        UnusedMemberMode v1 = UnusedMemberMode.NONE;
        RemovalType v2 = this.dasho.getRemoval();
        if (v2 != null && (v3 = v2.getMembers()) != null && v3.length() > 0) {
            v1 = UnusedMemberMode.parse(v3);
        }
        return v1;
    }

    public boolean isRuleSupported() {
        if (this.getMembers() != UnusedMemberMode.NONE) return true;
        if (this.getClasses() == UnusedMemberMode.NONE) return false;
        return true;
    }

    public AttributeSelection2 getRemoval() {
        RemovalType v1 = this.dasho.getRemoval();
        if (v1 == null) {
            return new AttributeSelection2(null);
        }
        AttributeRemovalType v3 = v1.getAttributes();
        if (v3 != null) return new AttributeSelection2(v3.getTypes());
        return new AttributeSelection2(null);
    }

    public void setRemoval(AttributeSelection2 param1) {
        RemovalType v2 = this.dasho.getRemoval();
        if (v2 == null) {
            v2 = this.objectFactory.createRemovalType();
            this.dasho.setRemoval(v2);
        }
        if (param1 == null || param1.isNoneSelected()) {
            v2.setAttributes(null);
        } else {
            AttributeRemovalType v3 = v2.getAttributes();
            if (v3 == null) {
                v3 = this.objectFactory.createAttributeRemovalType();
                v2.setAttributes(v3);
            }
            v3.setTypes(param1.isDefault() ? null : param1.toString());
        }
        this.setDebugTypesDebug(v2);
    }

    public DebugInfoConfig getRemovalForDefault2() {
        DebugInfoConfig v1 = null;
        RemovalType v2 = this.dasho.getRemoval();
        if (v2 == null) {
            return new DebugInfoConfig(null);
        }
        DebugRemovalType v3 = v2.getDebug();
        if (v3 != null) return new DebugInfoConfig(v3.getTypes());
        return new DebugInfoConfig(null);
    }

    public void setRemovalForBj(DebugInfoConfig param1) {
        RemovalType v2 = this.dasho.getRemoval();
        if (v2 == null) {
            v2 = this.objectFactory.createRemovalType();
            this.dasho.setRemoval(v2);
        }
        if (param1 == null || param1.isNoneSelected()) {
            v2.setDebug(null);
        } else {
            DebugRemovalType v3 = v2.getDebug();
            if (v3 == null) {
                v3 = this.objectFactory.createDebugRemovalType();
                v2.setDebug(v3);
            }
            v3.setTypes(param1.isAllSelected() ? null : param1.toString());
        }
        this.setDebugTypesDebug(v2);
    }

    public List<RemovalExcludeClassesOption> getExcludelistClassesForDefault() {
        RemovalExcludeClassListType v2 = null;
        RemovalType v1 = this.dasho.getRemoval();
        if (v1 != null && (v2 = v1.getExcludelist()) != null) {
            return this.removalExcludeClassList.toAdapters(v2.getClasses(), ObfuscationStep.Removal);
        }
        return new ArrayList<RemovalExcludeClassesOption>();
    }

    public void setExcludelistForList2(List<RemovalExcludeClassesOption> param1) {
        RemovalType v2 = this.dasho.getRemoval();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                v2.setExcludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getRemovalForDefault();
            }
            RemovalExcludeClassListType v3 = this.objectFactory.createRemovalExcludeClassListType();
            v3.getClasses().addAll(this.removalExcludeClassList.toDoxTypes(param1));
            v2.setExcludelist(v3);
        }
        this.setDebugTypesDebug(v2);
    }

    public void setClassesExcludelist(List<RemovalExcludeClassesType> param1) {
        RemovalType v2 = this.dasho.getRemoval();
        RemovalExcludeClassListType v3 = this.objectFactory.createRemovalExcludeClassListType();
        v3.getClasses().addAll(param1);
        v2.setExcludelist(v3);
    }

    public void setEncoding(String param1) {
        PremarkType.Encoding v3 = null;
        PremarkType v2 = this.dasho.getPremark();
        if (StringUtils.isNumeric(param1 = StringUtils.reverse(param1)) || param1.equals(defaultEncoding)) {
            if (v2 == null) return;
            v2.setEncoding(null);
            this.setPassphraseWatermarkEncodingPremark(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createPremarkType();
            v2.setOption("off");
            this.dasho.setPremark(v2);
        }
        if ((v3 = v2.getEncoding()) == null) {
            v3 = this.objectFactory.createPremarkTypeEncoding();
            v2.setEncoding(v3);
        }
        v3.setName(param1);
    }

    public String getEncodingName() {
        PremarkType.Encoding v3 = null;
        PremarkType v1 = this.dasho.getPremark();
        String v2 = defaultEncoding;
        if (v1 != null && (v3 = v1.getEncoding()) != null) {
            v2 = v3.getName();
        }
        return v2 = null;
    }

    public void setPassphrase(String param1) {
        PremarkType v2 = this.dasho.getPremark();
        if (StringUtils.isNumeric(param1 = StringUtils.reverse(param1))) {
            if (v2 != null) {
                v2.setPassphrase(null);
                this.setPassphraseWatermarkEncodingPremark(v2);
            }
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createPremarkType();
            v2.setOption("off");
            this.dasho.setPremark(v2);
        }
        v2.setPassphrase(param1);
    }

    public String getPassphrase() {
        PremarkType v1 = this.dasho.getPremark();
        String v2 = "";
        if (v1 != null && (v2 = v1.getPassphrase()) == null) {
            v2 = "";
        }
        return v2 = null;
    }

    public void setWatermark(String param1) {
        PremarkType v2 = this.dasho.getPremark();
        if (StringUtils.isNumeric(param1 = StringUtils.reverse(param1))) {
            if (v2 == null) return;
            v2.setWatermark(null);
            this.setPassphraseWatermarkEncodingPremark(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createPremarkType();
            v2.setOption("off");
            this.dasho.setPremark(v2);
        }
        v2.setWatermark(param1);
    }

    public String getWatermark() {
        PremarkType v1 = this.dasho.getPremark();
        String v2 = "";
        if (v1 != null && (v2 = v1.getWatermark()) == null) {
            v2 = "";
        }
        return v2 = null;
    }

    public void setTruncate(boolean param1) {
        PremarkType v2 = this.dasho.getPremark();
        if (param1) {
            if (v2 != null) {
                v2.setTruncate(null);
                this.setPassphraseWatermarkEncodingPremark(v2);
            }
        } else {
            if (v2 == null) {
                v2 = this.objectFactory.createPremarkType();
                v2.setOption("off");
                this.dasho.setPremark(v2);
            }
            v2.setTruncate("off");
        }
    }

    public boolean isPremark() {
        PremarkType v1 = this.dasho.getPremark();
        if (v1 == null) {
            return true;
        }
        String string = v1.getTruncate();
        String v2 = string;
        if (v2 == null) return true;
        if (BooleanFlagParser.isEnabled(v2)) return true;
        return false;
    }

    public void setOptionForBoolean(boolean param1) {
        PremarkType v2 = this.dasho.getPremark();
        if (!param1) {
            if (v2 == null) return;
            v2.setOption("off");
            this.setPassphraseWatermarkEncodingPremark(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createPremarkType();
            this.dasho.setPremark(v2);
        }
        v2.setOption("on");
    }

    public boolean isOption() {
        PremarkType v1 = this.dasho.getPremark();
        return v1 != null && BooleanFlagParser.isEnabled(v1.getOption());
    }

    private final void setPassphraseWatermarkEncodingPremark(PremarkType param1) {
        if (param1 != null && !this.isOption() && this.isPremark() && param1.getPassphrase() == null && param1.getWatermark() == null && param1.getEncoding() == null) {
            this.dasho.setPremark(null);
        }
    }

    private final void setPathelementEmptyInputpath(InputPathType param1) {
        if (param1 != null && param1.getPathelement().isEmpty()) {
            this.dasho.setInputpath(null);
        }
    }

    private final void setPathelementOrDirOrJarEmptyUseJDKHomeSetJDKHomePropertiesJDKHomeClasspath(ClasspathType param1) {
        if (param1 != null && param1.getPathelementOrDirOrJar().isEmpty() && !param1.isUseJDKHome() && param1.isSetJDKHomeProperties() && param1.getJDKHome() == null) {
            this.dasho.setClasspath(null);
        }
    }

    private final RenamingClassOptionsType getPrefixAlphabetMinlengthRenameKeeppackagesRandomize(RenamingClassOptionsType param1) {
        if (param1 == null) return param1;
        String v2 = StringUtils.reverse(param1.getPrefix());
        String v3 = StringUtils.reverse(param1.getAlphabet());
        int v4 = param1.getMinlength();
        if (param1.isRename() && !param1.isKeeppackages() && !param1.isRandomize() && v4 == 1 && v3 == null && v2 == null) {
            return null;
        }
        RenamingClassOptionsType v5 = this.objectFactory.createRenamingClassOptionsType();
        if (!param1.isRename()) {
            v5.setRename(Boolean.valueOf(false));
        }
        if (param1.isKeeppackages()) {
            v5.setKeeppackages(Boolean.valueOf(true));
        }
        if (param1.isRandomize()) {
            v5.setRandomize(Boolean.valueOf(true));
        }
        if (v2 != null) {
            v5.setPrefix(v2);
        }
        if (v3 != null) {
            v5.setAlphabet(v3);
        }
        if (v4 == 1) return v5;
        v5.setMinlength(Integer.valueOf(v4));
        return v5 = null;
    }

    private final RenamingMemberOptionsType getAlphabetMinlengthKeeppublicsRandomize(RenamingMemberOptionsType param1) {
        if (param1 == null) return param1;
        String v2 = StringUtils.reverse(param1.getAlphabet());
        int v3 = param1.getMinlength();
        if (!param1.isKeeppublics() && !param1.isRandomize() && v3 == 1 && v2 == null) {
            return null;
        }
        RenamingMemberOptionsType v4 = this.objectFactory.createRenamingMemberOptionsType();
        if (param1.isKeeppublics()) {
            v4.setKeeppublics(Boolean.valueOf(true));
        }
        if (param1.isRandomize()) {
            v4.setRandomize(Boolean.valueOf(true));
        }
        if (v2 != null) {
            v4.setAlphabet(v2);
        }
        if (v3 == 1) return v4;
        v4.setMinlength(Integer.valueOf(v3));
        return v4 = null;
    }

    private final void setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(RenamingType param1) {
        block6: {
            block5: {
                if (param1 == null) break block5;
                RenamingClassOptionsType v2 = param1.getClassOptions();
                v2 = this.getPrefixAlphabetMinlengthRenameKeeppackagesRandomize(v2);
                param1.setClassOptions(v2);
                RenamingMemberOptionsType v3 = param1.getMemberOptions();
                param1.setMemberOptions(this.getAlphabetMinlengthKeeppublicsRandomize(v3));
                RenamingClassListType v4 = param1.getExcludelist();
                if (v4 == null || v4.getClasses().isEmpty()) {
                    v4 = null;
                    param1.setExcludelist(null);
                }
                if (v2 == null && v4 == null && param1.getMapping() == null && !this.isOptionForDefault5() && this.isRenameAnnotations()) break block6;
            }
            return;
        }
        this.dasho.setRenaming(null);
    }

    private final void setMapoutputMapreportMapping(RenamingType param1, MappingType param2) {
        if (param1 != null && param2 != null && param2.getMapinput() == null && param2.getMapoutput() == null && param2.getMapreport() == null) {
            param1.setMapping(null);
            this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(param1);
        }
    }

    private final void setPathForRenamingType(RenamingType param1, MappingType param2) {
        if (param1 != null && param2 != null) {
            MapInputType v3 = param2.getMapinput();
            if (v3 != null) {
                String v4 = v3.getPath();
                if (v4 != null && v4.length() != 0) {
                    return;
                }
                v4 = v3.getSuffix();
                if (v4 != null && v4.length() != 0) {
                    return;
                }
                param2.setMapinput(null);
            }
            this.setMapoutputMapreportMapping(param1, param2);
        }
    }

    private final void setPathForRenamingType2(RenamingType param1, MappingType param2) {
        if (param1 != null && param2 != null) {
            MapOutputType v3 = param2.getMapoutput();
            if (v3 != null) {
                String v4 = v3.getPath();
                if (v4 != null && v4.length() != 0) {
                    return;
                }
                if (v3.isOverwrite()) {
                    return;
                }
                param2.setMapoutput(null);
            }
            this.setMapoutputMapreportMapping(param1, param2);
        }
    }

    private final void setPath(RenamingType param1, MappingType param2) {
        if (param1 != null && param2 != null) {
            MapReportType v3 = param2.getMapreport();
            if (v3 != null) {
                String v4 = v3.getPath();
                if (v4 != null && v4.length() != 0) {
                    return;
                }
                param2.setMapreport(null);
            }
            this.setMapoutputMapreportMapping(param1, param2);
        }
    }

    private final void setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(StringEncryptType param1) {
        if (!(param1 == null || this.isOptionForDefault3() || param1.getDecrypter() != null || param1.getLevel() != 2 || param1.getImplementations() != 2 || param1.isUseIntern() || !Project.isClassesEmpty(param1.getIncludelist()) || !Project.isClassesEmpty(param1.getExcludelist()) || param1.getSeInput() != null && param1.getSeInput().getPath().trim().length() != 0 || param1.getSeOutput() != null && param1.getSeOutput().getPath().trim().length() != 0 || !this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(param1, param1.getCustomEncryption()))) {
            this.dasho.setStringencrypt(null);
        }
    }

    private final void setResourceencryption() {
        ResourceEncryptionType v1 = this.dasho.getResourceencryption();
        if (v1 != null && !this.isOptionForDefault() && this.isOptionForDefault7() && this.isOptionForDefault2() && !this.isResourceencryption()) {
            this.dasho.setResourceencryption(null);
        }
    }

    private final void setIncludelistExcludelistOptimization(OptimizationType param1) {
        if (param1 != null && !this.isOptionForDefault6() && Project.isClassesEmpty(param1.getIncludelist()) && Project.isClassesEmpty(param1.getExcludelist())) {
            this.dasho.setOptimization(null);
        }
    }

    private final void setIncludelistExcludelistControlflow(ControlflowType param1) {
        if (param1 != null && !this.isOptionForDefault4() && this.isJumbling() && this.isTryCatch() && this.getControlflow() == 1 && this.isBlockSplitting() && this.getBlockSplittingBlockSize() == 3 && Project.isClassesEmpty(param1.getIncludelist()) && Project.isClassesEmpty(param1.getExcludelist())) {
            this.dasho.setControlflow(null);
        }
    }

    private final boolean isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(StringEncryptType param1, CustomEncryptionType param2) {
        if (param1 != null && param2 != null && !param2.isUseCustomEncryption() && Project.isRuleName(param2.getDecryptionClass()) && Project.isRuleName(param2.getDecryptionMethod()) && Project.isRuleName(param2.getEncryptionClass()) && Project.isRuleName(param2.getEncryptionMethod()) && Project.isRuleName(param2.getEncryptionJar()) && Project.isClassesEmpty(param2.getIncludelist())) {
            param1.setCustomEncryption(null);
            this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(param1);
            return true;
        }
        if (param2 != null) return false;
        return true;
    }

    public String getConstpooltag() {
        OutputType v1 = this.dasho.getOutput();
        return v1 == null ? null : Project.getSimpleValue(v1.getConstpooltag());
    }

    public void setOutputForString(String param1) {
        param1 = StringUtils.reverse(param1);
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setConstpooltag(this.createSimpleValue(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public String getOutput() {
        OutputType v1 = this.dasho.getOutput();
        if (v1 == null) {
            return null;
        }
        String string = Project.getSimpleValue(v1.getSourcefile());
        return string;
    }

    public void setOutputForString5(String param1) {
        param1 = StringUtils.reverse(param1);
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setSourcefile(this.createSimpleValue(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public void setMappingMapoutputPath(String param1) {
        MapOutputType v42 = null;
        MappingType v32 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (StringUtils.isNumeric(param1) && v2 != null) {
            if (v32 == null) return;
            if (v42 == null) return;
            v42.setPath(null);
            this.setPathForRenamingType2(v2, v32);
            return;
        }
        if (v2 == null) {
            v2 = this.getOptionForDefault3();
        }
        if ((v32 = v2.getMapping()) == null) {
            v32 = this.objectFactory.createMappingType();
            v2.setMapping(v32);
        }
        if ((v42 = v32.getMapoutput()) == null) {
            v42 = this.objectFactory.createMapOutputType();
            v32.setMapoutput(v42);
        }
        v42.setPath(param1);
    }

    public String getMappingMapoutputPath() {
        MapOutputType v4 = null;
        MappingType v3 = null;
        String v1 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMapping()) != null && (v4 = v3.getMapoutput()) != null) {
            v1 = v4.getPath();
        }
        return v1;
    }

    public void setMappingMapoutputProguardMap(String param1) {
        MapOutputType v42 = null;
        MappingType v32 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (StringUtils.isNumeric(param1) && v2 != null) {
            if (v32 == null) return;
            if (v42 == null) return;
            v42.setProguardMap(null);
            this.setPathForRenamingType2(v2, v32);
            return;
        }
        if (v2 == null) {
            v2 = this.getOptionForDefault3();
        }
        if ((v32 = v2.getMapping()) == null) {
            v32 = this.objectFactory.createMappingType();
            v2.setMapping(v32);
        }
        if ((v42 = v32.getMapoutput()) == null) {
            v42 = this.objectFactory.createMapOutputType();
            v32.setMapoutput(v42);
        }
        v42.setProguardMap(param1);
    }

    public String getRenaming() {
        RenamingType v1 = this.dasho.getRenaming();
        if (v1 == null) {
            return null;
        }
        MappingType v2 = v1.getMapping();
        if (v2 == null) {
            return null;
        }
        MapOutputType v3 = v2.getMapoutput();
        if (v3 != null) {
            return v3.getProguardMap();
        }
        return null;
    }

    public String getSeOutputPath() {
        SEOutputType v3 = null;
        String v1 = null;
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (v2 != null && (v3 = v2.getSeOutput()) != null) {
            v1 = v3.getPath();
        }
        return v1;
    }

    public void setStringencrypt(String param1) {
        SEOutputType v3 = null;
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (v2 == null) {
            v2 = this.getOption();
        }
        if ((v3 = v2.getSeOutput()) == null) {
            v3 = this.objectFactory.createSEOutputType();
            v2.setSeOutput(v3);
        }
        v3.setPath(param1);
    }

    public void clearSpecialEntries() {
        this.specialEntries.clear();
    }

    public void addSpecialEntry(PrimitiveTypeReference param1) {
        this.specialEntries.add(param1);
    }

    public List<ProjectClass> getSpecialEntries() {
        HashMap<String, ProjectClass> v1 = new HashMap<String, ProjectClass>();
        ArrayList<ProjectClass> v2 = new ArrayList<ProjectClass>();
        Iterator<PrimitiveTypeReference> v3 = this.specialEntries.iterator();
        boolean bl = true;
        while (true) {
            PrimitiveTypeReference v4 = null;
            ProjectClass v6 = null;
            if (!bl || (bl = false) || !true) {
                v6.addMethod(v4);
            }
            if (!v3.hasNext()) {
                return v2 = null;
            }
            v4 = v3.next();
            String v5 = v4.getDescriptor();
            v6 = (ProjectClass)v1.get(v5);
            if (v6 != null) continue;
            v6 = new ProjectClass(v5);
            v1.put(v5, v6);
            v2.add(v6);
        }
    }

    private final void clearRenamingAnnotations() {
        this.setRenameAnnotations(false);
    }

    private final void alignMappingFileName() {
        String v1 = this.getMappingMapoutputPath();
        if (v1 != null && v1.endsWith(".map")) {
            String v2 = v1.substring(0, v1.length() - 4);
            v2 = v2 + "-se.map";
            this.setStringencrypt(v2);
            return;
        }
        this.setStringencrypt("${dasho.project}-se.map");
    }

    private final void setInjection() {
        InstrumentationType v1 = this.getDashoModel().getInstrumentation();
        if (v1 != null) {
            InjectionType v2 = this.getDashoModel().getInjection();
            if (v2 == null) {
                v2 = this.objectFactory.createInjectionType();
                this.getDashoModel().setInjection(v2);
            }
            v2.setInstrumentation(v1);
            this.getDashoModel().setInstrumentation(null);
        }
    }

    public void setModified(boolean param1) {
        this.modified = param1;
    }

    public boolean isModified() {
        return this.modified;
    }

    private final void setSimpleName() {
        HashMap<String, RuleCollector> v1 = new HashMap<String, RuleCollector>();
        v1.put(TamperCheck.class.getSimpleName(), new RuleCollector(){

            @Override
            public void visit(ChecksModelBuilder param1, AnnotationModel param2, AnnotationClassesRule param3, JavaTypeProperty param4, Collection<AnnotationModel> param5, List<AnnotationModel> param6) {
                AnnotationModel v7 = null;
                for (AnnotationModel v9 : param5) {
                    if (!"SignerInfo".equals(v9.getName())) continue;
                    v7 = v9;
                    break;
                }
                param1.addCheck(Project.this.createSpecialRule(param2, param3, param4, v7));
                if (v7 == null) return;
                param6.add(v7);
            }
        });
        v1.put(com.preemptive.annotation.instrumentation.TamperResponse.class.getSimpleName(), new RuleCollector(){

            @Override
            public void visit(ChecksModelBuilder param1, AnnotationModel param2, AnnotationClassesRule param3, JavaTypeProperty param4, Collection<AnnotationModel> param5, List<AnnotationModel> param6) {
                param1.addResponse(Project.this.createEntryPointRule(param2, param3, param4));
            }
        });
        v1.put("ExpiryCheck", new RuleCollector(){

            @Override
            public void visit(ChecksModelBuilder param1, AnnotationModel param2, AnnotationClassesRule param3, JavaTypeProperty param4, Collection<AnnotationModel> param5, List<AnnotationModel> param6) {
                param1.addCheck(Project.this.createGlobalRule(param2, param3, param4, param5, param6));
            }
        });
        this.setOutputForMap(v1);
    }

   private final void setOutputForMap(Map<String, RuleCollector> param1) {
      Object v2 = this.getDashoModel().getInjection();
      if (v2 != null) {
         ChecksModelBuilder v3 = this.getClassRules();
         List<AnnotationClassesRule> v4 = this.getOutputSettings().getInstrumentations();
         List v5 = new ArrayList();

         for (AnnotationClassesRule v7 : v4) {
            List v8 = new ArrayList();

            for (Object v10 : v7.getEntries()) {
               if (v10 instanceof JavaTypeProperty) {
                  JavaTypeProperty<?> v11 = (JavaTypeProperty<?>)v10;
                  if (v11 instanceof ProjectItemProvider) {
                     List<AnnotationModel> v12 = new ArrayList<AnnotationModel>();
                     List<AnnotationModel> v13 = (List<AnnotationModel>)((ProjectItemProvider)v11).getAnnotations();
                     Collection<AnnotationModel> v14 = Collections.unmodifiableCollection(v13);

                     for (AnnotationModel v16 : v13) {
                        String v17 = v16.getName();
                        RuleCollector v18 = param1.get(v17);
                        if (v18 != null) {
                           v18.visit(v3, v16, v7, v11, v14, v12);
                           v12.add(v16);
                        }
                     }

                     v13.removeAll(v12);
                     if (v13.isEmpty()) {
                        v8.add(v11);
                     }
                  }
               }
            }

            v7.getEntries().removeAll(v8);
            if (v7.getEntries().isEmpty() && v7.getAnnotations().isEmpty()) {
               v5.add(v7);
            }
         }

         v4.removeAll(v5);
         this.getOutputSettings().setInstrumentations(v4);
         v3.refresh();
      }
   }

    private final void refreshInjection() throws SchemaException {
        this.setInjectionForDefault2();
    }

    private final void setInjectionForDefault2() throws SchemaException {
        var v1 = this.getDashoModel().getInjection();
        if (v1 != null) {
            ChecksModelBuilder v2 = this.getClassRules();

            for (BuildContext v4 : v2.getCheckList()) {
                List<CheckLocationTypeAdapter> v5 = v4.getSourceFiles();
                if (v5 == null) {
                    return;
                }
                int v6 = v5.size();
                int v7 = 0;
                boolean v8 = false;

                for (CheckLocationTypeAdapter v10 : v5) {
                    if (v10.isEnabled()) {
                        v8 = true;
                    }
                    List<JavaTypeProperty<?>> v11 = v10.getAnnotations();
                    v7 += v11.size();

                    for (JavaTypeProperty<?> v13 : v11) {
                        if (v13.getTargetJavaType() != null && v13.getTargetJavaType().getName() != null) {
                            v8 = true;
                        }
                    }
                }

                if (v8) {
                    if (v7 == 0) {
                        throw new SchemaException(v4.getDisplayName() + " must have a method match defined.");
                    }
                    if (v7 > 1 || v6 > 1) {
                        throw new SchemaException(v4.getDisplayName() + " can only have a single entry when using regular expression or glob matching.");
                    }
                }
            }
        }
    }

    private final ProgramExecutionTask createSpecialRule(AnnotationModel param1, AnnotationClassesRule param2, JavaTypeProperty<?> param3, AnnotationModel param4) {
        Object v7;
        ProgramExecutionTask v5 = new ProgramExecutionTask();
        PropertyLookup v6 = new PropertyLookup(param1.getProperties());
        v5.setAction(v6.getProperty("action", ""));
        v5.setResponse(TamperResponse.fromOptionName(v6.getProperty("response", TamperResponse.NONE.getOptionName())));
        v5.setScope(MatchPlacement.fromString(v6.getProperty("where", MatchPlacement.BEGINNING.name())));
        if (param4 != null) {
            v7 = new PropertyLookup(param4.getProperties());
            v5.setArguments(((PropertyLookup)v7).getProperty("storepass", null));
            v5.setCommand(((PropertyLookup)v7).getProperty("alias", null));
            v5.setOutput(((PropertyLookup)v7).getProperty("storetype", null));
            v5.setWorkingDirectory(((PropertyLookup)v7).getProperty("keystore", null));
        }
        v7 = this.createCheckRules(param2, param3, v5);
        v5.setSourceFiles((List)v7);
        return v5 = null;
    }

    private final RuleElement createEntryPointRule(AnnotationModel param1, AnnotationClassesRule param2, JavaTypeProperty<?> param3) {
        RuleElement v4 = new RuleElement();
        PropertyLookup v5 = new PropertyLookup(param1.getProperties());
        v4.setSource(v5.getProperty("source", ""));
        v4.setResponse(TamperResponse.fromOptionName(v5.getProperty("response", TamperResponse.NONE.getOptionName())));
        v4.setScope(MatchPlacement.fromString(v5.getProperty("where", MatchPlacement.BEGINNING.name())));
        v4.setProbability(v5.getProperty("probability", "1.0"));
        List<CheckLocationTypeAdapter> v6 = this.createCheckRules(param2, param3, v4);
        v4.setSourceFiles(v6);
        return v4 = null;
    }

    private final ShelfLifeConfig createGlobalRule(AnnotationModel param1, AnnotationClassesRule param2, JavaTypeProperty<?> param3, Collection<AnnotationModel> param4, List<AnnotationModel> param5) {
        ShelfLifeConfig v6 = new ShelfLifeConfig();
        PropertyLookup v7 = new PropertyLookup(param1.getProperties());
        v6.setAction(param1.getValue());
        v6.setScope(MatchPlacement.fromString(v7.getProperty("where", MatchPlacement.BEGINNING.name())));
        for (AnnotationModel v9 : param4) {
            String v10 = dateAttributeAliases.get(v9.getName());
            if (v10 == null) continue;
            v6.setProperty(v10, v9.getValue());
            param5.add(v9);
        }
        List<CheckLocationTypeAdapter> v8 = this.createCheckRules(param2, param3, v6);
        v6.setSourceFiles(v8);
        return v6 = null;
    }

    private final List<CheckLocationTypeAdapter> createCheckRules(AnnotationClassesRule param1, JavaTypeProperty<?> param2, BuildContext param3) {
        ArrayList<CheckLocationTypeAdapter> v4 = new ArrayList<CheckLocationTypeAdapter>();
        CheckLocationTypeAdapter v5 = this.checkLocationFactory.create(ObfuscationStep.Check);
        v5.setCheckList(param3);
        v5.setCheckList(param3);
        v5.setModifierText(param1.getModifierText());
        v5.setName(param1.getName());
        v5.setStripChecks(param1.isInterface());
        v5.createMethod("", StringUtils.reverse(param1.getModifierText()), param2.getTargetJavaType().getName(), param2.getSignature());
        v4.add(v5);
        return v4 = null;
    }

    public String getMappingMapinputSuffix() {
        MapInputType v4 = null;
        MappingType v3 = null;
        String v1 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMapping()) != null && (v4 = v3.getMapinput()) != null) {
            v1 = v4.getSuffix();
        }
        return HtmlTextUtils.emptyToNull(v1);
    }

    public void setMappingMapinputPath(String param1) {
        MapInputType v42 = null;
        MappingType v32 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (StringUtils.isNumeric(param1) && v2 != null) {
            if (v32 == null) return;
            if (v42 == null) return;
            v42.setPath(null);
            this.setPathForRenamingType(v2, v32);
            return;
        }
        if (v2 == null) {
            v2 = this.getOptionForDefault3();
        }
        if ((v32 = v2.getMapping()) == null) {
            v32 = this.objectFactory.createMappingType();
            v2.setMapping(v32);
        }
        if ((v42 = v32.getMapinput()) == null) {
            v42 = this.objectFactory.createMapInputType();
            v32.setMapinput(v42);
        }
        v42.setPath(param1);
    }

    public String getMappingMapinputPath() {
        MapInputType v4 = null;
        MappingType v3 = null;
        String v1 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMapping()) != null && (v4 = v3.getMapinput()) != null) {
            v1 = v4.getPath();
        }
        return v1;
    }

    public String getSeInputPath() {
        SEInputType v3 = null;
        String v1 = null;
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (v2 != null && (v3 = v2.getSeInput()) != null) {
            v1 = v3.getPath();
        }
        return v1;
    }

    public void setStringencryptForString(String param1) {
        SEInputType v3 = null;
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (v2 == null) {
            v2 = this.getOption();
        }
        if ((v3 = v2.getSeInput()) == null) {
            v3 = this.objectFactory.createSEInputType();
            v2.setSeInput(v3);
        }
        v3.setPath(param1);
    }

    public void setMappingMapoutputOverwrite(boolean param1) {
        MapOutputType v42 = null;
        MappingType v32 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (!param1) {
            if (v2 == null) return;
            if (v32 == null) return;
            if (v42 == null) return;
            v42.setOverwrite(Boolean.valueOf(false));
            this.setPathForRenamingType2(v2, v32);
            return;
        }
        if (v2 == null) {
            v2 = this.getOptionForDefault3();
        }
        if ((v32 = v2.getMapping()) == null) {
            v32 = this.objectFactory.createMappingType();
            v2.setMapping(v32);
        }
        if ((v42 = v32.getMapoutput()) == null) {
            v42 = this.objectFactory.createMapOutputType();
            v32.setMapoutput(v42);
        }
        v42.setOverwrite(Boolean.valueOf(true));
    }

    public boolean isMappingMapoutputOverwrite() {
        MapOutputType v4 = null;
        MappingType v3 = null;
        boolean v1 = false;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMapping()) != null && (v4 = v3.getMapoutput()) != null) {
            v1 = v4.isOverwrite();
        }
        return v1;
    }

    public void setReport(String param1) {
        if (StringUtils.isNumeric(param1)) {
            this.dasho.setReport(null);
        } else {
            ReportType v2 = this.dasho.getReport();
            if (v2 == null) {
                v2 = this.objectFactory.createReportType();
                this.dasho.setReport(v2);
            }
            v2.setPath(param1);
        }
    }

    public String getPath() {
        String v1 = null;
        ReportType v2 = this.dasho.getReport();
        if (v2 != null) {
            v1 = StringUtils.reverse(v2.getPath());
        }
        return v1;
    }

    public void setMappingMapreport(String param1) {
        MapReportType v4 = null;
        MappingType v32 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (StringUtils.isNumeric(param1)) {
            if (v2 == null) return;
            if (v32 == null) return;
            v32.setMapreport(null);
            this.setPath(v2, v32);
            return;
        }
        if (v2 == null) {
            v2 = this.getOptionForDefault3();
        }
        if ((v32 = v2.getMapping()) == null) {
            v32 = this.objectFactory.createMappingType();
            v2.setMapping(v32);
        }
        if ((v4 = v32.getMapreport()) == null) {
            v4 = this.objectFactory.createMapReportType();
            v32.setMapreport(v4);
        }
        v4.setPath(param1);
    }

    public String getMappingMapreportPath() {
        MapReportType v4 = null;
        MappingType v3 = null;
        String v1 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMapping()) != null && (v4 = v3.getMapreport()) != null) {
            v1 = StringUtils.reverse(v4.getPath());
        }
        return v1;
    }

    public boolean isMerge() {
        boolean v1 = true;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null) {
            v1 = v2.isMerge();
        }
        return v1;
    }

    public void setOutputForBoolean(boolean param1) {
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setMerge(Boolean.valueOf(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public boolean isAutocopy() {
        boolean v1 = true;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null) {
            v1 = v2.isAutocopy();
        }
        return v1;
    }

    public void setMemberOptionsAlphabet(boolean param1) {
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setAutocopy(Boolean.valueOf(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public String getDirPath() {
        DirType v3 = null;
        String v1 = null;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null && (v3 = v2.getDir()) != null) {
            v1 = StringUtils.reverse(v3.getPath());
        }
        return v1;
    }

    public String getApkPath() {
        ApkType v3 = null;
        String v1 = null;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null && (v3 = v2.getApk()) != null) {
            v1 = StringUtils.reverse(v3.getPath());
        }
        return v1;
    }

    public String getAabPath() {
        AabType v3 = null;
        String v1 = null;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null && (v3 = v2.getAab()) != null) {
            v1 = StringUtils.reverse(v3.getPath());
        }
        return v1;
    }

    public void setDirPath(String param1) {
        param1 = StringUtils.reverse(param1);
        OutputType v2 = this.dasho.getOutput();
        if (StringUtils.isNumeric(param1)) {
            if (v2 == null) return;
            DirType v3 = v2.getDir();
            if (v3 != null) {
                v3.setPath("");
            }
            this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setJar(null);
        v2.setApk(null);
        DirType v3 = this.objectFactory.createDirType();
        v2.setDir(v3);
        v3.setPath(param1);
    }

    public void setApkPath(String param1) {
        OutputType v2 = null;
        block3: {
            param1 = StringUtils.reverse(param1);
            v2 = this.dasho.getOutput();
            if (!StringUtils.isNumeric(param1)) break block3;
            if (v2 == null) return;
            ApkType v3 = v2.getApk();
            if (v3 != null) {
                v3.setPath("");
            }
            this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setJar(null);
        v2.setDir(null);
        ApkType v3 = this.objectFactory.createApkType();
        v2.setApk(v3);
        v3.setPath(param1);
    }

    public void setAabPath(String param1) {
        param1 = StringUtils.reverse(param1);
        OutputType v2 = this.dasho.getOutput();
        if (StringUtils.isNumeric(param1)) {
            if (v2 == null) return;
            AabType v3 = v2.getAab();
            if (v3 != null) {
                v3.setPath("");
            }
            this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setJar(null);
        v2.setDir(null);
        AabType v3 = this.objectFactory.createAabType();
        v2.setAab(v3);
        v3.setPath(param1);
    }

    public boolean isAndroidMode() {
        return this.androidMode;
    }

    public void setAndroidMode(boolean param1) {
        this.androidMode = param1;
    }

    public String getWarPath() {
        OutputType.War v3 = null;
        String v1 = null;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null && (v3 = v2.getWar()) != null) {
            v1 = StringUtils.reverse(v3.getPath());
        }
        return v1;
    }

    public void setWarPath(String param1) {
        param1 = StringUtils.reverse(param1);
        OutputType v2 = this.dasho.getOutput();
        if (StringUtils.isNumeric(param1)) {
            OutputType.War v3 = null;
            if (v2 != null && (v3 = v2.getWar()) != null) {
                v3.setPath("");
            }
        } else {
            if (v2 == null) {
                v2 = this.objectFactory.createOutputType();
                this.dasho.setOutput(v2);
            }
            v2.setDir(null);
            v2.setApk(null);
            v2.setJar(null);
            OutputType.War v3 = v2.getWar();
            if (v3 == null) {
                v3 = this.objectFactory.createOutputTypeWar();
                v2.setWar(v3);
            }
            v3.setPath(param1);
            return;
        }
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    private final void setDebugTypesDebug(RemovalType param1) {
        if (param1 != null) {
            String v4 = null;
            DebugRemovalType v2 = param1.getDebug();
            if (v2 != null && (v4 = v2.getTypes()) != null && v4.length() == 0) {
                v2 = null;
                param1.setDebug(null);
            }
            AttributeRemovalType v3 = param1.getAttributes();
            if (v3 != null && (v4 = v3.getTypes()) != null && v4.length() == 0) {
                v3 = null;
                param1.setAttributes(null);
            }
            RemovalExcludeClassListType v6 = param1.getExcludelist();
            boolean v5 = false;
            if (v6 == null || v6.getClasses().size() == 0) {
                v5 = true;
            }
            if (this.getMembers() == UnusedMemberMode.NONE && this.getClasses() == UnusedMemberMode.NONE && v2 == null && v3 == null && v5) {
                this.dasho.setRemoval(null);
            }
        }
    }

    private final void setMakeSynthetic(MakeSyntheticType param1) {
        if (param1 != null && this.getValueForDefault() == AccessScope.NONE && this.getExcludelistClassesForDefault4().size() == 0) {
            this.dasho.setMakeSynthetic(null);
        }
    }

    private final void setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(OutputType param1) {
        if (param1 == null) return;
        if (Project.isPathForDirType(param1.getDir()) && Project.isManifestPath(param1.getJar()) && Project.isPathForOutputType$War(param1.getWar()) && Project.isPath(param1.getApk()) && Project.isValue(param1.getConstpooltag()) && Project.isValue(param1.getSourcefile())) {
            if (!param1.isMerge()) return;
            if (!param1.isAutocopy()) return;
            if (!param1.isFilesonly()) return;
            if (!param1.isCompress()) return;
            if (param1.getLevel() != 6) return;
            if (param1.isIncludeNonClassJars()) return;
            if (param1.isZipAlign()) return;
            if (param1.getAaptVersion().equals("AAPT")) return;
            this.dasho.setOutput(null);
            return;
        }
        OutputType v2 = this.objectFactory.createOutputType();
        this.dasho.setOutput(v2);
        v2.setDir(param1.getDir());
        v2.setJar(param1.getJar());
        v2.setWar(param1.getWar());
        v2.setApk(param1.getApk());
        SimpleValueType v3 = param1.getConstpooltag();
        if (!Project.isValue(v3)) {
            v2.setConstpooltag(v3);
        }
        if (!Project.isValue(v3 = param1.getSourcefile())) {
            v2.setSourcefile(v3);
        }
        if (!param1.isMerge()) {
            v2.setMerge(Boolean.valueOf(false));
        }
        if (!param1.isAutocopy()) {
            v2.setAutocopy(Boolean.valueOf(false));
        }
        if (!param1.isFilesonly()) {
            v2.setFilesonly(Boolean.valueOf(false));
        }
        if (param1.isIncludeNonClassJars()) {
            v2.setIncludeNonClassJars(Boolean.valueOf(true));
        }
        if (!param1.isCompress()) {
            v2.setCompress(Boolean.valueOf(false));
        }
        if (param1.isZipAlign()) {
            v2.setZipAlign(Boolean.valueOf(true));
        }
        if (!param1.getAaptVersion().equals("AAPT")) {
            v2.setAaptVersion(param1.getAaptVersion());
        }
        if (param1.getLevel() == 6) return;
        v2.setLevel(Integer.valueOf(param1.getLevel()));
    }

    private static boolean isManifestPath(OutputType.Jar param0) {
        if (param0 == null) return true;
        if (!StringUtils.isNumeric(param0.getManifest())) return false;
        if (!StringUtils.isNumeric(param0.getPath())) return false;
        return true;
    }

    private static boolean isPathForOutputType$War(OutputType.War param0) {
        if (param0 == null) return true;
        if (!StringUtils.isNumeric(param0.getPath())) return false;
        return true;
    }

    private static boolean isPathForDirType(DirType param0) {
        return param0 == null || StringUtils.isNumeric(param0.getPath());
    }

    private static boolean isPath(ApkType param0) {
        return param0 == null || StringUtils.isNumeric(param0.getPath());
    }

    public int getOutputForDefault() {
        OutputType v1 = this.dasho.getOutput();
        if (v1 == null) {
            return 6;
        }
        int n = Math.min(Math.max(0, v1.getLevel()), 9);
        return n;
    }

    public void setOutputForInt(int param1) {
        param1 = Math.min(Math.max(0, param1), 9);
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setLevel(Integer.valueOf(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public boolean isCompress() {
        OutputType v1 = this.dasho.getOutput();
        return v1 == null || v1.isCompress();
    }

    public void setOutput(boolean param1) {
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setCompress(Boolean.valueOf(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public boolean isFilesonly() {
        OutputType v1 = this.dasho.getOutput();
        return v1 == null || v1.isFilesonly();
    }

    public boolean isZipAlign() {
        OutputType v1 = this.dasho.getOutput();
        if (v1 == null) return false;
        if (!v1.isZipAlign()) return false;
        return true;
    }

    public boolean isAaptVersion() {
        OutputType v1 = this.dasho.getOutput();
        return v1 != null && v1.getAaptVersion().equals("AAPT2");
    }

    public void setOutputForBoolean3(boolean param1) {
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setFilesonly(Boolean.valueOf(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public boolean isIncludeNonClassJars() {
        OutputType v1 = this.dasho.getOutput();
        return v1 != null && v1.isIncludeNonClassJars();
    }

    public void setOutputForBoolean6(boolean param1) {
        OutputType v2 = this.dasho.getOutput();
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setIncludeNonClassJars(Boolean.valueOf(param1));
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public String getJarPath() {
        OutputType.Jar v3 = null;
        String v1 = null;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null && (v3 = v2.getJar()) != null) {
            v1 = StringUtils.reverse(v3.getPath());
        }
        return v1;
    }

    public void setJarPath(String param1) {
        param1 = StringUtils.reverse(param1);
        OutputType v2 = this.dasho.getOutput();
        if (StringUtils.isNumeric(param1)) {
            OutputType.Jar v3 = null;
            if (v2 != null && (v3 = v2.getJar()) != null) {
                v3.setPath("");
            }
            this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setDir(null);
        v2.setApk(null);
        v2.setWar(null);
        OutputType.Jar v3 = v2.getJar();
        if (v3 == null) {
            v3 = this.objectFactory.createOutputTypeJar();
            v2.setJar(v3);
        }
        v3.setPath(param1);
    }

    public String getJarManifest() {
        OutputType.Jar v3 = null;
        String v1 = null;
        OutputType v2 = this.dasho.getOutput();
        if (v2 != null && (v3 = v2.getJar()) != null) {
            v1 = StringUtils.reverse(v3.getManifest());
        }
        return v1;
    }

    public void setJarManifest(String param1) {
        param1 = StringUtils.reverse(param1);
        OutputType v2 = this.dasho.getOutput();
        if (StringUtils.isNumeric(param1)) {
            OutputType.Jar v3 = null;
            if (v2 != null && (v3 = v2.getJar()) != null) {
                v3.setManifest(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.objectFactory.createOutputType();
                this.dasho.setOutput(v2);
            }
            v2.setDir(null);
            v2.setApk(null);
            v2.setWar(null);
            OutputType.Jar v3 = v2.getJar();
            if (v3 == null) {
                v3 = this.objectFactory.createOutputTypeJar();
                v2.setJar(v3);
                v3.setPath("");
            }
            v3.setManifest(param1);
            return;
        }
        this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
    }

    public void setZipAlign(boolean param1) {
        OutputType v2 = this.dasho.getOutput();
        if (!param1) {
            if (v2 == null) return;
            v2.setZipAlign(Boolean.valueOf(false));
            this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setZipAlign(Boolean.valueOf(true));
    }

    public void setAaptVersion(boolean param1) {
        OutputType v2 = this.dasho.getOutput();
        if (!param1) {
            if (v2 == null) return;
            v2.setAaptVersion("AAPT");
            this.setDirJarWarApkConstpooltagSourcefileMergeAutocopyFilesonlyCompressLevelIncludeNonClassJarsZipAlignAaptVersionOutput(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createOutputType();
            this.dasho.setOutput(v2);
        }
        v2.setAaptVersion("AAPT2");
    }

    private final void setGlobalForDefault() {
        GlobalType v1 = this.dasho.getGlobal();
        if (v1 == null) {
            return;
        }
        for (Object v3 : v1.getOptionOrExclude()) {
            if (v3 instanceof String) {
                this.setConstantPoolTagOption((String)v3, true);
                continue;
            }
            if (!(v3 instanceof ExcludeType)) continue;
            ExcludeType v4 = (ExcludeType)v3;
            TextAndEscape v5 = new TextAndEscape(v4.getAnnotations(), v4.getClassname().trim());
            this.globalExcludes.add(v5);
            this.firePropertyChange("classRemovalPatterns", null, null);
        }
    }

    private final void setMethodCallRemovalMethodClassNameMethodNameSignature() {
        MethodCallRemovalType v1 = this.dasho.getMethodCallRemoval();
        if (v1 == null) return;
        List v2 = v1.getMethod();
        Iterator v3 = v2.iterator();
        while (v3.hasNext()) {
            RemoveMethodType v4 = (RemoveMethodType)v3.next();
            PrimitiveTypeReference v5 = new PrimitiveTypeReference(v4.getClassName(), v4.getMethodName(), v4.getSignature());
            this.specialEntries.add(v5);
        }
        return;
    }

    public void setConstantPoolTagOption(String param1, boolean param2) {
        if (param1 == null) {
            return;
        }
        if (StringUtils.isNumeric(param1 = param1.toUpperCase(Locale.ROOT).trim())) {
            return;
        }
        if (param1.equals("MAKEPUBLIC")) {
            this.makePublic = param2;
            return;
        }
        if (param1.equals("NOMAKEPUBLIC")) {
            this.noMakePublic = param2;
            return;
        }
        if (param1.equals("IGNORENOTFOUNDCLASSES")) {
            this.ignoreNotFoundClasses = param2;
            return;
        }
        if (param1.equals("LEAVEDEBUGGINGINFO") && this.projectVersion.isNewerThan(JAVA_6_4)) {
            this.setRemovalForBj(null);
            return;
        }
        if (param1.equals("FORNAMEDETECTION")) {
            this.forNameDetection = param2;
            return;
        }
        if (param1.equals("NOAUTOSERIALIZE")) {
            this.injectDecryptersGlobally = param2;
            return;
        }
        if (param1.equals("IGNOREBROKENCALLS") && this.projectVersion.isNewerThan(JAVA_11)) {
            return;
        }
        if (param1.equals("IGNORE_MISSING_MEMBERS")) {
            this.ignoreMissingMembers = param2;
            return;
        }
        if (param1.equals("EXCLUDE_LARGE_METHODS")) {
            this.excludeLargeMethods = param2;
            return;
        }
        if (param1.equals("IGNORE_MODULEINFO_INPUTS")) {
            this.ignoreModuleInfoInputs = param2;
            return;
        }
        if (param1.equals("IGNORE_MISSING_ENTRY_POINTS")) {
            this.ignoreMissingEntryPoints = param2;
            return;
        }
        if (param1.equals("RENAMEFORNAME")) {
            this.renameForName = param2;
            return;
        }
        if (param1.equals("FORCE")) {
            this.forceGlobal = param2;
            return;
        }
        if (param1.equals("NOOVERLOADINDUCTION")) {
            this.advancedRenaming = param2;
            return;
        }
        if (param1.equals("BYPASSDASHO")) {
            this.initialized = true;
            return;
        }
        if (this.isAndroidModeIgnored()) {
            if (param1.equals("DONOTAPPENDRTJAR")) {
                return;
            }
            if (param1.equals("NODEFAULTEXCLUDES")) {
                this.readOnly = param2;
                return;
            }
        }
        if (param1.equals("HALTONFIRSTERROR")) {
            return;
        }
        if (!param1.equals("PRE_7_0_EXIT_BEHAVIOR")) {
            throw new IllegalArgumentException("Global option " + param1 + " is unknown");
        }
        DashoLogger.getInstance().log(Level.WARNING, "The PRE_7_0_EXIT_BEHAVIOR option " + (param2 ? "was enabled, but " : "") + "is no longer supported and will be ignored." + (param2 ? "  The build will terminate the first time an error occurs." : ""));
    }

    private final void setOptionOrExcludeClassnameAnnotations() {
        GlobalType v1 = this.objectFactory.createGlobalType();
        List v2 = v1.getOptionOrExclude();
        this.setCREATE_DEFAULT_DOX_OPTION(v2);
        for (TextAndEscape v4 : this.globalExcludes) {
            ExcludeType v5 = this.objectFactory.createExcludeType();
            v5.setClassname(v4.getEscapedText());
            v5.setAnnotations(StringUtils.reverse(v4.escapeSource()));
            v2.add(v5);
        }
        this.dasho.setGlobal(v2.size() == 0 ? null : v1);
    }

    public boolean isMemberOptionsKeeppublics() {
        RenamingMemberOptionsType v3 = null;
        boolean v1 = false;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
            v1 = v3.isKeeppublics();
        }
        return v1;
    }

    public void setMemberOptionsKeeppublics(boolean param1) {
        RenamingType v2 = this.dasho.getRenaming();
        if (!param1) {
            RenamingMemberOptionsType v3 = null;
            if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
                v3.setKeeppublics(Boolean.valueOf(param1));
            }
        } else {
            RenamingMemberOptionsType v3 = null;
            if (v2 == null) {
                v2 = this.getOptionForDefault3();
            }
            if ((v3 = v2.getMemberOptions()) == null) {
                v3 = this.objectFactory.createRenamingMemberOptionsType();
                v2.setMemberOptions(v3);
            }
            v3.setKeeppublics(Boolean.valueOf(param1));
        }
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public String getMemberOptionsAlphabet() {
        RenamingMemberOptionsType v3 = null;
        String v1 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
            v1 = StringUtils.reverse(v3.getAlphabet());
        }
        return v1;
    }

    public void setDefaultEncoding(String param1) {
        param1 = StringUtils.reverse(param1);
        RenamingType v2 = this.dasho.getRenaming();
        if (param1 == null) {
            RenamingMemberOptionsType v3 = null;
            if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
                v3.setAlphabet(null);
            }
        } else {
            RenamingMemberOptionsType v3 = null;
            if (v2 == null) {
                v2 = this.getOptionForDefault3();
            }
            if ((v3 = v2.getMemberOptions()) == null) {
                v3 = this.objectFactory.createRenamingMemberOptionsType();
                v2.setMemberOptions(v3);
            }
            v3.setAlphabet(param1);
        }
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public int getMemberOptionsMinlength() {
        RenamingMemberOptionsType v3 = null;
        int v1 = 1;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
            v1 = Math.min(Math.max(1, v3.getMinlength()), 8);
        }
        return v1;
    }

    public void setMemberOptionsMinlength(int param1) {
        param1 = Math.min(Math.max(1, param1), 8);
        RenamingType v2 = this.dasho.getRenaming();
        if (param1 == 1) {
            RenamingMemberOptionsType v3 = null;
            if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
                v3.setMinlength(Integer.valueOf(param1));
            }
        } else {
            RenamingMemberOptionsType v3 = null;
            if (v2 == null) {
                v2 = this.getOptionForDefault3();
            }
            if ((v3 = v2.getMemberOptions()) == null) {
                v3 = this.objectFactory.createRenamingMemberOptionsType();
                v2.setMemberOptions(v3);
            }
            v3.setMinlength(Integer.valueOf(param1));
        }
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public boolean isMemberOptionsRandomize() {
        RenamingMemberOptionsType v3 = null;
        boolean v1 = false;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
            v1 = v3.isRandomize();
        }
        return v1;
    }

    public void setMemberOptionsRandomize(boolean param1) {
        RenamingType v2 = this.dasho.getRenaming();
        if (!param1) {
            RenamingMemberOptionsType v3 = null;
            if (v2 != null && (v3 = v2.getMemberOptions()) != null) {
                v3.setRandomize(Boolean.valueOf(param1));
            }
        } else {
            RenamingMemberOptionsType v3 = null;
            if (v2 == null) {
                v2 = this.getOptionForDefault3();
            }
            if ((v3 = v2.getMemberOptions()) == null) {
                v3 = this.objectFactory.createRenamingMemberOptionsType();
                v2.setMemberOptions(v3);
            }
            v3.setRandomize(Boolean.valueOf(param1));
        }
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public int getClassOptionsMinlength() {
        RenamingClassOptionsType v3 = null;
        int v1 = 1;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getClassOptions()) != null) {
            v1 = Math.min(Math.max(1, v3.getMinlength()), 8);
        }
        return v1;
    }

    public void setMinlength(int param1) {
        RenamingType v2 = this.getRenamingForDefault();
        this.getClassOptions(v2).setMinlength(Integer.valueOf(Math.min(Math.max(1, param1), 8)));
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public String getClassOptionsAlphabet() {
        RenamingClassOptionsType v3 = null;
        String v1 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getClassOptions()) != null) {
            v1 = StringUtils.reverse(v3.getAlphabet());
        }
        return v1;
    }

    public void setAlphabet(String param1) {
        param1 = StringUtils.reverse(param1);
        RenamingType v2 = this.getRenamingForDefault();
        this.getClassOptions(v2).setAlphabet(param1);
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public boolean isClassOptionsRandomize() {
        RenamingClassOptionsType v3 = null;
        boolean v1 = false;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getClassOptions()) != null) {
            v1 = v3.isRandomize();
        }
        return v1;
    }

    public void setRandomize(boolean param1) {
        RenamingType v2 = this.getRenamingForDefault();
        this.getClassOptions(v2).setRandomize(Boolean.valueOf(param1));
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public boolean isClassOptionsRename() {
        RenamingClassOptionsType v3 = null;
        boolean v1 = true;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getClassOptions()) != null) {
            v1 = v3.isRename();
        }
        return v1;
    }

    private final RenamingType getRenamingForDefault() {
        RenamingType v1 = this.dasho.getRenaming();
        if (v1 == null) {
            v1 = this.getOptionForDefault3();
        }
        return v1;
    }

    private final RenamingClassOptionsType getClassOptions(RenamingType renamingType) {
        RenamingClassOptionsType renamingClassOptionsType = renamingType.getClassOptions();
        if (renamingClassOptionsType != null) {
            return renamingClassOptionsType;
        }
        renamingClassOptionsType = this.objectFactory.createRenamingClassOptionsType();
        renamingType.setClassOptions(renamingClassOptionsType);
        return renamingClassOptionsType;
    }

    public void setRename(boolean param1) {
        RenamingType v2 = this.getRenamingForDefault();
        this.getClassOptions(v2).setRename(Boolean.valueOf(param1));
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public boolean isClassOptionsKeeppackages() {
        RenamingClassOptionsType v3 = null;
        boolean v1 = false;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getClassOptions()) != null) {
            v1 = v3.isKeeppackages();
        }
        return v1;
    }

    public boolean isOptionOrExclude() {
        Object v3 = null;
        GlobalType v1 = this.dasho.getGlobal();
        if (v1 == null) return true;
        Iterator v2 = v1.getOptionOrExclude().iterator();
        do {
            if (v2.hasNext()) continue;
            return true;
        } while (!(v3 = v2.next()).equals("IGNORE_MODULEINFO_INPUTS"));
        return false;
    }

    public void setKeeppackages(boolean param1) {
        RenamingType v2 = this.getRenamingForDefault();
        this.getClassOptions(v2).setKeeppackages(Boolean.valueOf(param1));
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    public String getClassOptionsPrefix() {
        RenamingClassOptionsType v3 = null;
        String v1 = null;
        RenamingType v2 = this.dasho.getRenaming();
        if (v2 != null && (v3 = v2.getClassOptions()) != null) {
            v1 = StringUtils.reverse(v3.getPrefix());
        }
        return HtmlTextUtils.nullToEmpty(v1);
    }

    public void setPrefix(String param1) {
        param1 = StringUtils.reverse(param1);
        RenamingType v2 = this.getRenamingForDefault();
        this.getClassOptions(v2).setPrefix(StringUtils.isNumeric(param1) ? null : param1);
        this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
    }

    private final void setRenaming() {
        RenamingType v1 = this.dasho.getRenaming();
        if (v1 == null) {
            return;
        }
        String v2 = v1.getOption();
        if (v2 == null) {
            this.setOptionForBoolean4(false);
        } else if (v2.equalsIgnoreCase("onlynonpublics")) {
            this.setOptionForBoolean4(true);
            this.setMemberOptionsKeeppublics(true);
        } else {
            this.setMemberOptionsKeeppublics(false);
        }
        this.setConstantPoolTagValue(v1.getPrefix());
        v1.setPrefix(null);
    }

    public void setConstantPoolTagValue(String param1) {
        if (!StringUtils.isNumeric(param1)) {
            boolean v2 = false;
            boolean v3 = false;
            String v4 = "";
            String[] v5 = param1.split(":");
            if (v5.length > 2) {
                System.err.println("Illegal rename prefix - " + param1 + " : ignored");
                return;
            }
            if (v5[0].equalsIgnoreCase("(verbatim)")) {
                v2 = true;
                if (v5.length == 2 && !StringUtils.isNumeric(v5[1])) {
                    System.err.println("Illegal rename prefix - " + param1 + " : extraneous value after (verbatim) ignored");
                }
            } else if (v5[0].equalsIgnoreCase("(keeppackages)")) {
                v3 = true;
                if (v5.length == 2) {
                    v4 = Project.normalizeClassName(v5[1].trim());
                }
            } else {
                v4 = Project.normalizeClassName(v5[0].trim());
            }
            this.setRename(!v2);
            this.setKeeppackages(v3);
            this.setPrefix(v4);
        }
    }

    public List<RenamingClassesOption> getExcludelistClassesForDefault3() {
        RenamingClassListType v2 = null;
        RenamingType v1 = this.dasho.getRenaming();
        if (v1 != null && (v2 = v1.getExcludelist()) != null) {
            return this.renamingClassList.toAdapters(v2.getClasses(), ObfuscationStep.Renaming);
        }
        return new ArrayList<RenamingClassesOption>();
    }

    public void setEmptyExcludelist(List<RenamingClassesOption> param1) {
        RenamingType v2 = this.dasho.getRenaming();
        if (param1 == null || param1.isEmpty()) {
            if (v2 == null) return;
            v2.setExcludelist(null);
            this.setClassOptionsMemberOptionsExcludelistClassesEmptyExcludelist(v2);
            return;
        }
        if (v2 == null) {
            v2 = this.getOptionForDefault3();
        }
        RenamingClassListType v3 = this.objectFactory.createRenamingClassListType();
        v3.getClasses().addAll(this.renamingClassList.toDoxTypes(param1));
        v2.setExcludelist(v3);
    }

    public void setOptionClassesExcludelistKeeppackagesClassOptions(List<RenamingClassesType> param1) {
        RenamingType v2 = this.dasho.getRenaming();
        v2.setOption("on");
        RenamingClassListType v3 = this.objectFactory.createRenamingClassListType();
        v3.getClasses().addAll(param1);
        v2.setExcludelist(v3);
        RenamingClassOptionsType v4 = new RenamingClassOptionsType();
        v4.setKeeppackages(Boolean.valueOf(true));
        v2.setClassOptions(v4);
    }

    public void setRenamingNames(Collection<String> param1) {
        this.renamingNames.clear();
        if (param1 != null) {
            this.renamingNames.addAll(param1);
        }
    }

    public List<String> getRenamingNames() {
        ArrayList<String> v1 = new ArrayList<String>();
        v1.addAll(this.renamingNames);
        return v1;
    }

    public Properties getPropertyNameValue() {
        Properties v1 = new Properties();
        PropertyListType v2 = this.dasho.getPropertylist();
        if (v2 == null) return v1;
        Iterator v3 = v2.getProperty().iterator();
        while (v3.hasNext()) {
            PropertyType v4 = (PropertyType)v3.next();
            v1.setProperty(v4.getName(), v4.getValue());
        }
        return v1;
    }

    public void setEmptyNameValueProperty(Properties param1) {
        PropertyListType v2 = this.objectFactory.createPropertyListType();
        this.dasho.setPropertylist(v2);
        ArrayList<PropertyType> v3 = new ArrayList<PropertyType>();
        if (param1 != null && !param1.isEmpty()) {
            for (Object v5 : param1.keySet()) {
                PropertyType v6 = this.objectFactory.createPropertyType();
                String v7 = (String)v5;
                v6.setName(v7);
                v6.setValue(param1.getProperty(v7));
                v3.add(v6);
            }
        }
        Collections.sort(v3, new Comparator<PropertyType>(){

            @Override
            public int compare(PropertyType param1, PropertyType param2) {
                return StringUtils.lastIndexOf(param1.getName(), param2.getName());
            }
        });
        v2.getProperty().addAll(v3);
        this.propertyResolver.setProperties(param1);
    }

    private final void addAllTo(List param1, String param2) {
        param1.add(param2);
    }

    private final void setCREATE_DEFAULT_DOX_OPTION(List param1) {
        if (this.isMakePublic()) {
            this.addAllTo(param1, "MAKEPUBLIC");
        }
        if (this.isNoMakePublic()) {
            this.addAllTo(param1, "NOMAKEPUBLIC");
        }
        if (this.isIgnoreNotFoundClasses()) {
            this.addAllTo(param1, "IGNORENOTFOUNDCLASSES");
        }
        if (this.isForNameDetection()) {
            this.addAllTo(param1, "FORNAMEDETECTION");
        }
        if (this.isForceGlobal()) {
            this.addAllTo(param1, "FORCE");
        }
        if (this.isInjectDecryptersGlobally()) {
            this.addAllTo(param1, "NOAUTOSERIALIZE");
        }
        if (this.isIgnoreMissingMembers()) {
            this.addAllTo(param1, "IGNORE_MISSING_MEMBERS");
        }
        if (this.isIgnoreMissingEntryPoints()) {
            this.addAllTo(param1, "IGNORE_MISSING_ENTRY_POINTS");
        }
        if (this.isExcludeLargeMethods()) {
            this.addAllTo(param1, "EXCLUDE_LARGE_METHODS");
        }
        if (this.isIgnoreModuleInfoInputs()) {
            this.addAllTo(param1, "IGNORE_MODULEINFO_INPUTS");
        }
        if (this.isRenameForName()) {
            this.addAllTo(param1, "RENAMEFORNAME");
        }
        if (this.isAdvancedRenaming()) {
            this.addAllTo(param1, "NOOVERLOADINDUCTION");
        }
        if (!this.isInitialized()) return;
        this.addAllTo(param1, "BYPASSDASHO");
    }

    public AccessScope getValueForDefault() {
        MakeSyntheticType v1 = this.dasho.getMakeSynthetic();
        return v1 == null ? AccessScope.NONE : AccessScope.parse(v1.getValue());
    }

    public void acceptRemovalExclude(AccessScope param1) {
        MakeSyntheticType v3 = null;
        AccessScope v2 = this.getValueForDefault();
        if (param1 == null) {
            param1 = AccessScope.NONE;
        }
        if ((v3 = this.dasho.getMakeSynthetic()) == null) {
            v3 = this.objectFactory.createMakeSyntheticType();
            this.dasho.setMakeSynthetic(v3);
        }
        v3.setValue(param1.toString());
        this.firePropertyChange("makeSynthetic", (Object)v2, (Object)param1);
    }

    public void setValueClassesExcludelist(List<SupertypeClassesType> param1) {
        AccessScope v2 = this.getValueForDefault();
        MakeSyntheticType v3 = new MakeSyntheticType();
        this.dasho.setMakeSynthetic(v3);
        v3.setValue("non-public");
        SupertypeClassListType v4 = this.objectFactory.createSupertypeClassListType();
        v4.getClasses().addAll(param1);
        v3.setExcludelist(v4);
        this.firePropertyChange("makeSynthetic", (Object)v2, v3);
    }

    public List<SupertypeClassesRow> getExcludelistClassesForDefault4() {
        SupertypeClassListType v2 = null;
        MakeSyntheticType v1 = this.dasho.getMakeSynthetic();
        if (v1 != null && (v2 = v1.getExcludelist()) != null) {
            return this.supertypeClassList.toAdapters(v2.getClasses(), ObfuscationStep.MakeSynthetic);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public void setExcludelistForList4(List<SupertypeClassesRow> param1) {
        MakeSyntheticType v2 = this.dasho.getMakeSynthetic();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                v2.setExcludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getMakeSynthetic();
            }
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            this.supertypeClassList.toDoxTypes(param1);
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setExcludelist(v3);
        }
        this.setMakeSynthetic(v2);
    }

    public boolean isOptionForDefault4() {
        ControlflowType v1 = this.dasho.getControlflow();
        if (v1 == null) return false;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    public boolean isTryCatch() {
        ControlflowType v1 = this.dasho.getControlflow();
        if (v1 == null) return true;
        if (!BooleanFlagParser.isEnabled(v1.getTryCatch())) return false;
        return true;
    }

    public boolean isJumbling() {
        ControlflowType v1 = this.dasho.getControlflow();
        if (v1 == null) return true;
        if (!BooleanFlagParser.isEnabled(v1.getJumbling())) return false;
        return true;
    }

    public boolean isBlockSplitting() {
        ControlflowType v1 = this.dasho.getControlflow();
        return v1 == null || BooleanFlagParser.isEnabled(v1.getBlockSplitting());
    }

    private final ControlflowType getOptionForDefault2() {
        ControlflowType v1 = this.objectFactory.createControlflowType();
        this.dasho.setControlflow(v1);
        v1.setOption("off");
        return v1;
    }

    public void setOptionForBoolean2(boolean param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (!param1) {
            if (v2 != null) {
                v2.setOption("off");
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault2();
            }
            v2.setOption("on");
        }
        this.fireBooleanChange("controlFlow", !param1, param1);
        this.setIncludelistExcludelistControlflow(v2);
    }

    public void setControlflowForBoolean4(boolean param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (v2 == null) {
            v2 = this.getOptionForDefault2();
        }
        v2.setJumbling(!param1 ? "off" : "on");
        this.setIncludelistExcludelistControlflow(v2);
    }

    public void setControlflowForBoolean(boolean param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (v2 == null) {
            v2 = this.getOptionForDefault2();
        }
        v2.setTryCatch(param1 ? "on" : "off");
        this.setIncludelistExcludelistControlflow(v2);
    }

    public void setControlflowForInt3(int param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (v2 == null) {
            v2 = this.getOptionForDefault2();
        }
        v2.setCatchHandlers(Integer.valueOf(param1));
        this.setIncludelistExcludelistControlflow(v2);
    }

    public int getControlflow() {
        ControlflowType v1 = this.dasho.getControlflow();
        if (v1 == null) {
            return 1;
        }
        int n = v1.getCatchHandlers();
        return n;
    }

    public void setControlflow(boolean param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (v2 == null) {
            v2 = this.getOptionForDefault2();
        }
        v2.setBlockSplitting(param1 ? "on" : "off");
        this.setIncludelistExcludelistControlflow(v2);
    }

    public void setControlflowForInt(int param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (v2 == null) {
            v2 = this.getOptionForDefault2();
        }
        v2.setBlockSplittingBlockSize(Integer.valueOf(param1));
        this.setIncludelistExcludelistControlflow(v2);
    }

    public int getBlockSplittingBlockSize() {
        ControlflowType v1 = this.dasho.getControlflow();
        return v1 == null ? 3 : v1.getBlockSplittingBlockSize();
    }

    public List<SupertypeClassesRow> getExcludelistClassesForDefault5() {
        SupertypeClassListType v2 = null;
        ControlflowType v1 = this.dasho.getControlflow();
        if (v1 != null && (v2 = v1.getExcludelist()) != null) {
            return this.supertypeClassList.toAdapters(v2.getClasses(), ObfuscationStep.ControlFlow);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public List<SupertypeClassesRow> getIncludelistClasses() {
        SupertypeClassListType v2 = null;
        ControlflowType v1 = this.dasho.getControlflow();
        if (v1 != null && (v2 = v1.getIncludelist()) != null) {
            return this.supertypeClassList.toAdapters(v2.getClasses(), ObfuscationStep.ControlFlow);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public void setIncludelist(List<SupertypeClassesRow> param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                this.dasho.getControlflow().setIncludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault2();
            }
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setIncludelist(v3);
        }
        this.setIncludelistExcludelistControlflow(v2);
    }

    public void setExcludelist(List<SupertypeClassesRow> param1) {
        ControlflowType v2 = this.dasho.getControlflow();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                this.dasho.getControlflow().setExcludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault2();
            }
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setExcludelist(v3);
        }
        this.setIncludelistExcludelistControlflow(v2);
    }

    private final StringEncryptType getOption() {
        StringEncryptType v1 = this.objectFactory.createStringEncryptType();
        this.dasho.setStringencrypt(v1);
        v1.setOption("off");
        return v1;
    }

    private final RemovalType getRemovalForDefault() {
        RemovalType v1 = this.objectFactory.createRemovalType();
        this.dasho.setRemoval(v1);
        return v1;
    }

    private final MakeSyntheticType getMakeSynthetic() {
        MakeSyntheticType v1 = this.objectFactory.createMakeSyntheticType();
        this.dasho.setMakeSynthetic(v1);
        return v1;
    }

    public void setStringencryptForBoolean(boolean param1) {
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (param1) {
            if (v2 == null) {
                v2 = this.getOption();
            }
            v2.setOption("on");
        } else if (v2 != null) {
            v2.setOption("off");
        }
        this.fireBooleanChange("stringEncryption", !param1, param1);
        this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(v2);
    }

    public boolean isOptionForDefault3() {
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 == null) return false;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    public DecrypterTypeModel getDecrypter() {
        DecrypterType v1 = null;
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (v2 != null) {
            v1 = v2.getDecrypter();
        }
        return new DecrypterTypeModel(v1 != null ? v1 : this.objectFactory.createDecrypterType());
    }

    public void setDecrypter(DecrypterTypeModel param1) {
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (param1 == null || StringUtils.isNumeric(param1.getModifierText()) && StringUtils.isNumeric(param1.getName()) && StringUtils.isNumeric(param1.getExcludedPackages())) {
            if (v2 != null) {
                v2.setDecrypter(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getOption();
            }
            DecrypterType v3 = this.objectFactory.createDecrypterType();
            v3.setModifiers(param1.getModifierText());
            v3.setName(param1.getName());
            if (param1.isInterface()) {
                v3.setRegex(Boolean.valueOf(true));
            }
            v3.setExcludedPackages(param1.getExcludedPackages());
            v2.setDecrypter(v3);
        }
        this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(v2);
    }

    public int getStringencrypt() {
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 == null) {
            return 2;
        }
        int n = v1.getLevel();
        return n;
    }

    public void setLevel(int param1) {
        param1 = Math.min(Math.max(1, param1), 10);
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (param1 == 2) {
            if (v2 != null) {
                v2.setLevel(Integer.valueOf(param1));
            }
        } else {
            if (v2 == null) {
                v2 = this.getOption();
            }
            v2.setLevel(Integer.valueOf(param1));
        }
        this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(v2);
    }

    public int getStringencryptForDefault() {
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 == null) {
            return 2;
        }
        int n = v1.getImplementations();
        return n;
    }

    public void setImplementations(int param1) {
        param1 = Math.min(Math.max(1, param1), 10);
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (param1 == 2) {
            if (v2 != null) {
                v2.setImplementations(Integer.valueOf(param1));
            }
        } else {
            if (v2 == null) {
                v2 = this.getOption();
            }
            v2.setImplementations(Integer.valueOf(param1));
        }
        this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(v2);
    }

    public boolean isStringencrypt() {
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 == null) {
            return false;
        }
        boolean bl = v1.isUseIntern();
        return bl;
    }

    public void setUseInternForBoolean(boolean param1) {
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (v2 == null) {
            if (param1) {
                v2 = this.getOption();
                v2.setUseIntern(Boolean.valueOf(true));
            }
        } else {
            v2.setUseIntern(Boolean.valueOf(param1));
        }
        this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(v2);
    }

    public List<SupertypeClassesRow> getIncludelistClassesForDefault() {
        SupertypeClassListType v2 = null;
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 != null && (v2 = v1.getIncludelist()) != null) {
            return this.supertypeClassList.toAdapters(v2.getClasses(), ObfuscationStep.StringEncryption);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public List<SupertypeClassesRow> getExcludelistClassesForDefault2() {
        SupertypeClassListType v2 = null;
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 != null && (v2 = v1.getExcludelist()) != null) {
            return this.supertypeClassList.toAdapters(v2.getClasses(), ObfuscationStep.StringEncryption);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public void setIncludelistForList(List<SupertypeClassesRow> param1) {
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                v2.setIncludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getOption();
            }
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setIncludelist(v3);
        }
        this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(v2);
    }

    private static boolean isClassesEmpty(SupertypeClassListType param0) {
        return param0 == null || param0.getClasses().isEmpty();
    }

    private static <T> boolean isEmptyList(List<T> param0) {
        if (param0 == null) return true;
        if (!param0.isEmpty()) return false;
        return true;
    }

    private static boolean isRuleName(String param0) {
        if (param0 == null) return true;
        if (param0.trim().length() != 0) return false;
        return true;
    }

    public void setExcludelistForList(List<SupertypeClassesRow> param1) {
        StringEncryptType v2 = this.dasho.getStringencrypt();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                v2.setExcludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getOption();
            }
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setExcludelist(v3);
        }
        this.setDecrypterLevelImplementationsUseInternIncludelistExcludelistSeInputPathSeOutputPathCustomEncryptionStringencrypt(v2);
    }

    private final ResourceEncryptionType getResourceencryption() {
        ResourceEncryptionType v1 = this.objectFactory.createResourceEncryptionType();
        this.dasho.setResourceencryption(v1);
        return v1;
    }

    private final AssetEncryptionType getAssetencrypt(@NonNull ResourceEncryptionType param1) {
        AssetEncryptionType v2 = this.objectFactory.createAssetEncryptionType();
        param1.setAssetencrypt(v2);
        return v2 = null;
    }

    private final RawResourceEncryptionType getRawresourceencrypt(@NonNull ResourceEncryptionType param1) {
        RawResourceEncryptionType v2 = this.objectFactory.createRawResourceEncryptionType();
        param1.setRawresourceencrypt(v2);
        return v2 = null;
    }

    public void setOptionForBoolean6(boolean param1) {
        ResourceEncryptionType v2 = this.dasho.getResourceencryption();
        if (!param1) {
            if (v2 != null) {
                v2.setOption("off");
            }
        } else {
            if (v2 == null) {
                v2 = this.getResourceencryption();
            }
            v2.setOption("on");
        }
        this.fireBooleanChange("resourceEncryption", !param1, param1);
        this.setResourceencryption();
    }

    public boolean isOptionForDefault() {
        ResourceEncryptionType v1 = this.dasho.getResourceencryption();
        if (v1 == null) return false;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    public boolean isOptionForDefault7() {
        AssetEncryptionType v1 = this.getResourceencryptionForBoolean(false);
        if (v1 == null) return true;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    public void setOptionForBoolean3(boolean param1) {
        AssetEncryptionType v2 = this.getResourceencryptionForBoolean(!param1);
        if (v2 != null) {
            v2.setOption(param1 ? "on" : "off");
        }
        this.fireBooleanChange("assetEncryption", !param1, param1);
        this.setResourceencryption();
    }

    public ItemsMatchListType getRenamingIncludeList() {
        AssetEncryptionType v1 = this.getResourceencryptionForBoolean(false);
        if (v1 == null) {
            return null;
        }
        return v1.getIncludelist();
    }

    public void setEmptyItemsIncludelistForList(@NonNull List<ItemsMatchType> param1) {
        AssetEncryptionType v2 = this.getResourceencryptionForBoolean(!param1.isEmpty());
        if (v2 != null) {
            ItemsMatchListType v3 = new ItemsMatchListType();
            v3.getItems().addAll(param1);
            v2.setIncludelist(v3);
            this.setResourceencryption();
            return;
        }
    }

    public ItemsMatchListType getRenamingExcludeList() {
        AssetEncryptionType v1 = this.getResourceencryptionForBoolean(false);
        if (v1 == null) {
            return null;
        }
        return v1.getExcludelist();
    }

    public void setEmptyItemsExcludelist(@NonNull List<ItemsMatchType> param1) {
        AssetEncryptionType v2 = this.getResourceencryptionForBoolean(!param1.isEmpty());
        if (v2 != null) {
            ItemsMatchListType v3 = new ItemsMatchListType();
            v3.getItems().addAll(param1);
            v2.setExcludelist(v3);
            this.setResourceencryption();
            return;
        }
    }

    private final AssetEncryptionType getResourceencryptionForBoolean(boolean param1) {
        AssetEncryptionType v3 = null;
        ResourceEncryptionType v2 = this.dasho.getResourceencryption();
        if (v2 == null) {
            if (!param1) {
                return null;
            }
            v2 = this.getResourceencryption();
        }
        if ((v3 = v2.getAssetencrypt()) != null) return v3;
        if (param1) return this.getAssetencrypt(v2);
        return null;
    }

    public boolean isOptionForDefault2() {
        RawResourceEncryptionType v1 = this.getResourceencryptionForBoolean2(false);
        if (v1 == null) return true;
        if (!BooleanFlagParser.isEnabled(v1.getOption())) return false;
        return true;
    }

    public void setOptionForBoolean5(boolean param1) {
        RawResourceEncryptionType v2 = this.getResourceencryptionForBoolean2(!param1);
        if (v2 != null) {
            v2.setOption(param1 ? "on" : "off");
        }
        this.fireBooleanChange("rawResourceEncryption", !param1, param1);
        this.setResourceencryption();
    }

    public ItemsMatchListType getStringEncryptIncludeList() {
        RawResourceEncryptionType v1 = this.getResourceencryptionForBoolean2(false);
        if (v1 == null) {
            return null;
        }
        return v1.getIncludelist();
    }

    public void setEmptyItemsIncludelist(@NonNull List<ItemsMatchType> param1) {
        RawResourceEncryptionType v2 = this.getResourceencryptionForBoolean2(!param1.isEmpty());
        if (v2 != null) {
            ItemsMatchListType v3 = new ItemsMatchListType();
            v3.getItems().addAll(param1);
            v2.setIncludelist(v3);
            this.setResourceencryption();
            return;
        }
    }

    public ItemsMatchListType getStringEncryptExcludeList() {
        RawResourceEncryptionType v1 = this.getResourceencryptionForBoolean2(false);
        if (v1 == null) {
            return null;
        }
        return v1.getExcludelist();
    }

    public void setEmptyForList(@NonNull List<ItemsMatchType> param1) {
        RawResourceEncryptionType v2 = this.getResourceencryptionForBoolean2(!param1.isEmpty());
        if (v2 == null) {
            return;
        }
        ItemsMatchListType v3 = new ItemsMatchListType();
        v3.getItems().addAll(param1);
        v2.setExcludelist(v3);
        this.setResourceencryption();
    }

    private final RawResourceEncryptionType getResourceencryptionForBoolean2(boolean param1) {
        RawResourceEncryptionType v3 = null;
        ResourceEncryptionType v2 = this.dasho.getResourceencryption();
        if (v2 == null) {
            if (!param1) {
                return null;
            }
            v2 = this.getResourceencryption();
        }
        if ((v3 = v2.getRawresourceencrypt()) != null) return v3;
        if (param1) return this.getRawresourceencrypt(v2);
        return null;
    }

    private final boolean isResourceencryption() {
        block6: {
            RawResourceEncryptionType v3 = null;
            block5: {
                ResourceEncryptionType v1 = this.dasho.getResourceencryption();
                if (v1 == null) {
                    return false;
                }
                AssetEncryptionType v2 = v1.getAssetencrypt();
                v3 = v1.getRawresourceencrypt();
                if (v2 == null && v3 == null) {
                    return false;
                }
                if (v2 == null) break block5;
                if (this.countItems(v2.getIncludelist()) > 0) return true;
                if (this.countItems(v2.getExcludelist()) > 0) break block6;
            }
            if (v3 == null) return false;
            if (this.countItems(v3.getIncludelist()) > 0) return true;
            if (this.countItems(v3.getExcludelist()) <= 0) return false;
            return true;
        }
        return true;
    }

    private final int countItems(ItemsMatchListType param1) {
        if (param1 == null) {
            return 0;
        }
        if (param1.getItems() == null) {
            return 0;
        }
        return param1.getItems().size();
    }

    public boolean isOptionForDefault6() {
        OptimizationType v1 = this.dasho.getOptimization();
        return v1 != null && BooleanFlagParser.isEnabled(v1.getOption());
    }

    private final OptimizationType getOptionForDefault() {
        OptimizationType v1 = this.objectFactory.createOptimizationType();
        this.dasho.setOptimization(v1);
        v1.setOption("off");
        return v1;
    }

    public void setOption(boolean param1) {
        OptimizationType v2 = this.dasho.getOptimization();
        if (!param1) {
            if (v2 != null) {
                v2.setOption("off");
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault();
            }
            v2.setOption("on");
        }
        this.fireBooleanChange("optimization", !param1, param1);
        this.setIncludelistExcludelistOptimization(v2);
    }

    public List<SupertypeClassesRow> getExcludelistClasses() {
        SupertypeClassListType v2 = null;
        OptimizationType v1 = this.dasho.getOptimization();
        if (v1 != null && (v2 = v1.getExcludelist()) != null) {
            return this.supertypeClassList.toAdapters(v2.getClasses(), ObfuscationStep.Optimization);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public List<SupertypeClassesRow> getIncludelistClassesForDefault2() {
        SupertypeClassListType v2 = null;
        OptimizationType v1 = this.dasho.getOptimization();
        if (v1 != null && (v2 = v1.getIncludelist()) != null) {
            return this.supertypeClassList.toAdapters(v2.getClasses(), ObfuscationStep.Optimization);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public void setExcludelistForList3(List<SupertypeClassesRow> param1) {
        OptimizationType v2 = this.dasho.getOptimization();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                v2.setExcludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault();
            }
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setExcludelist(v3);
        }
        this.setIncludelistExcludelistOptimization(v2);
    }

    public void setIncludelistForList2(List<SupertypeClassesRow> param1) {
        OptimizationType v2 = this.dasho.getOptimization();
        if (Project.isEmptyList(param1)) {
            if (v2 != null) {
                v2.setIncludelist(null);
            }
        } else {
            if (v2 == null) {
                v2 = this.getOptionForDefault();
            }
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setIncludelist(v3);
        }
        this.setIncludelistExcludelistOptimization(v2);
    }

    public boolean isMakePublic() {
        return this.makePublic;
    }

    public void setMakePublic(boolean param1) {
        this.makePublic = param1;
    }

    public boolean isNoMakePublic() {
        return this.noMakePublic;
    }

    public void setNoMakePublic(boolean param1) {
        this.noMakePublic = param1;
    }

    public boolean isIgnoreNotFoundClasses() {
        return this.ignoreNotFoundClasses;
    }

    public void setIgnoreNotFoundClasses(boolean param1) {
        this.ignoreNotFoundClasses = param1;
    }

    public boolean isForNameDetection() {
        return this.forNameDetection;
    }

    public void setForNameDetection(boolean param1) {
        this.forNameDetection = param1;
    }

    public boolean isIgnoreMissingMembers() {
        return this.ignoreMissingMembers;
    }

    public void setIgnoreMissingMembers(boolean param1) {
        this.ignoreMissingMembers = param1;
    }

    public boolean isIgnoreMissingEntryPoints() {
        return this.ignoreMissingEntryPoints;
    }

    public void setIgnoreMissingEntryPoints(boolean param1) {
        this.ignoreMissingEntryPoints = param1;
    }

    public boolean isForceGlobal() {
        return this.forceGlobal;
    }

    public void setForceGlobal(boolean param1) {
        this.forceGlobal = param1;
    }

    public boolean isAdvancedRenaming() {
        return this.advancedRenaming;
    }

    public void setAdvancedRenaming(boolean param1) {
        this.advancedRenaming = param1;
        this.fireBooleanChange("renameMode", !param1, param1);
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public void setInitialized(boolean param1) {
        this.initialized = param1;
    }

    public boolean isInjectDecryptersGlobally() {
        return this.injectDecryptersGlobally;
    }

    public String getClasspath() {
        ClasspathType v1 = this.dasho.getClasspath();
        if (v1 == null) {
            return null;
        }
        String string = v1.getJDKHome();
        return string;
    }

    public String getSpringBootVersion() {
        return this.propertyResolver.getProperty(this.getClasspath(), PropertyResolver.JDK_HOME_KEYS);
    }

    public void setJDKHome(String param1) {
        ClasspathType v2 = this.getClasspathForDefault();
        v2.setJDKHome(param1);
        this.setPathelementOrDirOrJarEmptyUseJDKHomeSetJDKHomePropertiesJDKHomeClasspath(v2);
    }

    private final ClasspathType getClasspathForDefault() {
        ClasspathType v1 = this.dasho.getClasspath();
        if (v1 == null) {
            v1 = this.objectFactory.createClasspathType();
            this.dasho.setClasspath(v1);
        }
        return v1;
    }

    public boolean isUseJDKHome() {
        ClasspathType v1 = this.dasho.getClasspath();
        if (v1 == null) return false;
        if (!v1.isUseJDKHome()) return false;
        return true;
    }

    public void setUseJDKHome(boolean param1) {
        ClasspathType v2 = this.getClasspathForDefault();
        if (param1 != v2.isUseJDKHome()) {
            v2.setUseJDKHome(Boolean.valueOf(param1));
        }
        this.setPathelementOrDirOrJarEmptyUseJDKHomeSetJDKHomePropertiesJDKHomeClasspath(v2);
    }

    public final boolean isReadOnly() {
        return this.readOnly;
    }

    public boolean isRenameForName() {
        return this.renameForName;
    }

    public void setRenameForName(boolean param1) {
        this.renameForName = param1;
    }

    public boolean isSpringBoot() {
        if (!this.isSpring()) return false;
        if (!this.isOptionForDefault5()) return false;
        if (!new File(this.getDoxFile(), "AndroidManifest_pre_ob.xml").canRead()) return false;
        return true;
    }

    public boolean isSpring() {
        Object v5 = null;
        if (this.isMode()) {
            return true;
        }
        boolean v1 = false;
        EntryPointsType v2 = this.dasho.getEntrypoints();
        if (v2 == null) return v1;
        List v3 = v2.getClassesOrUnconditionalOrQuickjar();
        Iterator v4 = v3.iterator();
        do {
            if (!v4.hasNext()) return v1;
        } while (!((v5 = v4.next()) instanceof AndroidType));
        return true;
    }

    public InstrumentationConfig getOutputSettings() {
        return this.outputSettings;
    }

    public InjectionSettings getInjectionSettings() {
        return this.injectionSettings;
    }

    public boolean isInstrumentation() {
        if (this.getDashoModel().getInstrumentation() == null) return false;
        return true;
    }

    public ChecksModelBuilder getClassRules() {
        return this.classRules;
    }

    public ShelfLifeSettings getShelfLifeSettings() {
        return this.shelfLifeSettings;
    }

    public ProjectSettings getAndroidSettings() {
        return this.androidSettings;
    }

    public DoxClassEntry createEntryClassEntry(String param1, String param2, String param3, String param4, boolean param5, boolean param6, boolean param7) {
        DoxClassEntry v8 = this.entryClassesFactory.create(ObfuscationStep.EntryPoint);
        v8.setModifierText(StringUtils.reverse(param1));
        v8.setName(StringUtils.uncapitalize(param2));
        v8.getJavaType().setPatternText(StringUtils.reverse(param3));
        v8.setStatic(param5);
        v8.getRuleKind().setSupertype(param4);
        v8.asBooleanOption().setOptionEnabled(param6);
        v8.setIncludeInherited(param7);
        return v8;
    }

    public ExcludeClass createGlobalExclude(String param1, String param2, String param3, boolean param4, boolean param5) {
        ExcludeClass v6 = this.globalExcludesFactory.create(ObfuscationStep.GlobalExclude);
        v6.setModifierText(StringUtils.reverse(param1));
        v6.setName(StringUtils.uncapitalize(param2));
        v6.getJavaType().setPatternText(StringUtils.reverse(param3));
        v6.setInterface(param4);
        v6.setExcludedFromRenaming(param5);
        return v6 = null;
    }

    public RemovalExcludeClassesOption createRemovalExclude(String param1, String param2, String param3, boolean param4, boolean param5, String param6) {
        RemovalExcludeClassesOption v7 = this.removalExcludesFactory.create(ObfuscationStep.Removal);
        v7.setModifierText(StringUtils.reverse(param1));
        v7.setName(StringUtils.uncapitalize(param2));
        v7.getJavaType().setPatternText(StringUtils.reverse(param3));
        v7.setEnabled(param4);
        v7.setEnabled(param5);
        v7.getRuleKind().setSupertype(param6);
        return v7;
    }

    public RenamingClassesOption createRenamingClass(String param1, String param2, String param3, String param4, boolean param5, boolean param6) {
        RenamingClassesOption v7 = this.renamingClassesFactory.create(ObfuscationStep.Renaming);
        v7.setModifierText(StringUtils.reverse(param1));
        v7.setName(StringUtils.uncapitalize(param2));
        v7.getJavaType().setPatternText(StringUtils.reverse(param3));
        v7.setEnabled(param5);
        v7.setEnabled(param6);
        v7.getRuleKind().setSupertype(param4);
        return v7;
    }

    public SupertypeClassesRow createSupertypeClass(ObfuscationStep param1, String param2, String param3, String param4, String param5, boolean param6, boolean param7) {
        SupertypeClassesRow v8 = this.supertypeClassesFactory.create(param1);
        v8.setModifierText(StringUtils.reverse(param2));
        v8.setName(StringUtils.uncapitalize(param3));
        v8.getJavaType().setPatternText(StringUtils.reverse(param4));
        v8.setEnabled(param6);
        v8.setEnabled(param7);
        v8.getRuleKind().setSupertype(param5);
        return v8;
    }

    private static boolean isValue(SimpleValueType param0) {
        if (param0 == null) return true;
        if (!StringUtils.isNumeric(param0.getValue())) return false;
        return true;
    }

    private static String getSimpleValue(SimpleValueType param0) {
        if (param0 == null) {
            return null;
        }
        String string = StringUtils.reverse(param0.getValue());
        return string;
    }

    private final SimpleValueType createSimpleValue(String param1) {
        if (StringUtils.isNumeric(param1)) {
            return null;
        }
        SimpleValueType v2 = this.objectFactory.createSimpleValueType();
        v2.setValue(param1);
        return v2 = null;
    }

    public boolean isUseCustomEncryption() {
        CustomEncryptionType v1 = this.getCustomEncryption(false);
        return v1 != null && v1.isUseCustomEncryption();
    }

    public void setUseCustomEncryptionStringencrypt(boolean param1) {
        CustomEncryptionType v2 = this.getCustomEncryption(true);
        v2.setUseCustomEncryption(Boolean.valueOf(param1));
        this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(this.dasho.getStringencrypt(), v2);
    }

    public String getEncryptionJar() {
        CustomEncryptionType v1 = this.getCustomEncryption(false);
        return v1 == null ? "" : v1.getEncryptionJar();
    }

    public void setEncryptionJarStringencrypt(String param1) {
        CustomEncryptionType v2 = this.getCustomEncryption(true);
        v2.setEncryptionJar(param1);
        this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(this.dasho.getStringencrypt(), v2);
    }

    public String getConstantPoolTag() {
        CustomEncryptionType v1 = this.getCustomEncryption(false);
        if (v1 == null) {
            return "";
        }
        String string = v1.getEncryptionClass();
        return string;
    }

    public void setEncryptionClassStringencrypt(String param1) {
        CustomEncryptionType v2 = this.getCustomEncryption(true);
        v2.setEncryptionClass(param1);
        this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(this.dasho.getStringencrypt(), v2);
    }

    public String getEncryptionMethod() {
        CustomEncryptionType v1 = this.getCustomEncryption(false);
        return v1 == null ? "" : v1.getEncryptionMethod();
    }

    public void setEncryptionMethodStringencrypt(String param1) {
        CustomEncryptionType v2 = this.getCustomEncryption(true);
        v2.setEncryptionMethod(param1);
        this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(this.dasho.getStringencrypt(), v2);
    }

    public String getConstantPoolTag2() {
        CustomEncryptionType v1 = this.getCustomEncryption(false);
        if (v1 == null) {
            return "";
        }
        String string = v1.getDecryptionClass();
        return string;
    }

    public void setDecryptionClassStringencrypt(String param1) {
        CustomEncryptionType v2 = this.getCustomEncryption(true);
        v2.setDecryptionClass(param1);
        this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(this.dasho.getStringencrypt(), v2);
    }

    public String getDecryptionMethod() {
        CustomEncryptionType v1 = this.getCustomEncryption(false);
        return v1 == null ? "" : v1.getDecryptionMethod();
    }

    public void setDecryptionMethodStringencrypt(String param1) {
        CustomEncryptionType v2 = this.getCustomEncryption(true);
        v2.setDecryptionMethod(param1);
        this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(this.dasho.getStringencrypt(), v2);
    }

    public List<SupertypeClassesRow> getCustomEncryptionIncludelistClasses() {
        SupertypeClassListType v3 = null;
        CustomEncryptionType v2 = null;
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 != null && (v2 = v1.getCustomEncryption()) != null && (v3 = v2.getIncludelist()) != null) {
            return this.supertypeClassList.toAdapters(v3.getClasses(), ObfuscationStep.CustomEncryption);
        }
        return new ArrayList<SupertypeClassesRow>();
    }

    public void setIncludelistClassesIncludelist(List<SupertypeClassesRow> param1) {
        CustomEncryptionType v2 = this.getCustomEncryption(true);
        if (Project.isEmptyList(param1)) {
            v2.setIncludelist(null);
        } else {
            SupertypeClassListType v3 = this.objectFactory.createSupertypeClassListType();
            v3.getClasses().addAll(this.supertypeClassList.toDoxTypes(param1));
            v2.setIncludelist(v3);
        }
        this.isUseCustomEncryptionDecryptionClassDecryptionMethodEncryptionClassEncryptionMethodEncryptionJarIncludelistCustomEncryption(this.dasho.getStringencrypt(), v2);
    }

    private final CustomEncryptionType getCustomEncryption(boolean param1) {
        CustomEncryptionType v2 = null;
        StringEncryptType v3 = this.dasho.getStringencrypt();
        if (v3 == null) {
            if (param1) {
                v3 = this.getOption();
                v2 = this.objectFactory.createCustomEncryptionType();
                v3.setCustomEncryption(v2);
            }
        } else {
            v2 = v3.getCustomEncryption();
            if (v2 == null && param1) {
                v2 = this.objectFactory.createCustomEncryptionType();
                v3.setCustomEncryption(v2);
            }
        }
        return v2 = null;
    }

   private final void refreshConstantPoolTag() {
      List v1 = new ArrayList();

      for (DoxClassEntry v4 : this.getEntryClassEntries()) {
         List<? extends PatternMatcher<? extends AnnotatedJavaType>> v5 = v4.getEntries();
         if (v5.size() > 0) {
            List v6 = new ArrayList();
            EntryMethodWrapper v7 = null;
            EntryMethodWrapper v8 = null;

            for (Object v10 : v5) {
               if (v10 instanceof EntryMethodWrapper) {
                  EntryMethodWrapper v11 = (EntryMethodWrapper)v10;
                  if ("<init>".equals(v11.getName()) && "public".equals(v11.getModifierText())) {
                     if ("android.content.Context,android.util.AttributeSet".equals(v11.getSignature())) {
                        v7 = v11;
                        v10 = null;
                     } else if ("android.content.Context,android.util.AttributeSet,int".equals(v11.getSignature())) {
                        v8 = v11;
                        v10 = null;
                     }
                  }
               }

               if (v10 != null) {
                  v6.add(v10);
               }
            }

            if (v7 != null && v8 != null) {
               v7.setSignature("**");
               v6.add(v7);
            } else {
               if (v7 != null) {
                  v6.add(v7);
               }

               if (v8 != null) {
                  v6.add(v8);
               }
            }

            v4.setEntries(v6);
         }

         v1.add(v4);
      }

      this.setEntryClassEntries(v1);
   }

    private final void setNumberOfImplementationsSetImplementations() {
        StringEncryptType v1;
        block6: {
            block5: {
                v1 = this.dasho.getStringencrypt();
                if (v1 == null) break block5;
                if (!v1.isNumberOfImplementationsSet()) {
                    v1.setImplementations(Integer.valueOf(1));
                }
                if (!v1.isLevelSet()) break block6;
            }
            return;
        }
        v1.setLevel(Integer.valueOf(1));
    }

    private final void refreshOutput() {
        Properties v1 = this.getPropertyNameValue();
        v1.put("INJECT_DECRYPTERS_GLOBALLY", "true");
        this.setEmptyNameValueProperty(v1);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final void setEmptyForDefault() {
      var v1 = this.getRenamingNames();
      if (!v1.isEmpty()) {
         TaskProgressReporter.reportError(Messages.CONVERT_JAR_MODE_PROJECT);
         var v2 = DashoLogger.getInstance();
         v2.warning("Quick-Jar Mode is no longer supported. Your project has been automatically migrated.");
         this.setRemovalForMe3(UnusedMemberMode.NONE);
         this.setRemovalForBj(DebugInfoConfig.toDebugConfig());
         this.setRemovalForMe(UnusedMemberMode.NONE);
         this.acceptRemovalExclude(AccessScope.NONE);
         if (this.isOptionForDefault3() && this.getSeOutputPath() == null) {
            this.alignMappingFileName();
         }

         this.setForNameDetection(true);
         var v3 = this.getEntryClassEntries();
         var v4 = new HashSet();
         var v5 = this.getDoxFile();

         for (String v7 : (java.util.List<String>)v1) {
            File v8 = FileUtils.getFileOrNull(v5, this.propertyResolver.getProperty(v7));

            try {
               boolean var21 = false /* VF: Semaphore variable */;

               try (JarFile v9 = new JarFile(v8)) {
                  var21 = true;
                  var v11 = v9.getManifest();
                  if (v11 != null) {
                     var v12 = v11.getMainAttributes();
                     if (v12 != null) {
                        var v13 = v12.getValue("Main-Class");
                        if (v13 != null) {
                           var v14 = this.createEntryClassEntry("", v13.replace('/', '.'), null, null, false, true, false);
                           v14.createMethod("", "public static", "main", "java.lang.String[]");
                           v3.add(v14);
                           var21 = false;
                        } else {
                           var21 = false;
                        }
                     } else {
                        var21 = false;
                     }
                  } else {
                     var21 = false;
                  }
               }

            } catch (IOException | SecurityException var25) {
               v2.warning(String.format("Could not open jar %s for analysis; assuming that it is a library.", v7));
               v4.add(v7);
            }
         }

         this.setRenamingNames(Collections.emptyList());
         if (v3.isEmpty()) {
            var var26 = this.getLibraries();

            for (String var29 : (java.util.List<String>)v1) {
               var var30 = new LibraryType();
               var var31 = new JarType();
               var31.setPath(var29);
               var30.setJar(var31);
               if (v4.contains(var29)) {
                  var30.setPublic("off");
               }

               var26.add(var30);
            }

            this.setLibraries(var26);
         } else {
            this.setEntryClassEntries(v3);
            var var27 = this.getLocation();
            var27.addAll(v1);
            this.setClassPathEntriesForList(var27);
            this.setMemberOptionsAlphabet(true);
         }
      }
   }

    public String getProperty() {
        return this.getPropertyNameValue().getProperty("ANDROID_BUILD_TOOLS_HOME");
    }

    public void setConstantPoolTag(String param1) {
        Properties v2 = this.getPropertyNameValue();
        if (StringUtils.isNumeric(param1)) {
            if (!v2.containsKey("ANDROID_BUILD_TOOLS_HOME")) return;
            v2.remove("ANDROID_BUILD_TOOLS_HOME");
            this.setEmptyNameValueProperty(v2);
            return;
        }
        if (param1.equals(v2.getProperty("ANDROID_BUILD_TOOLS_HOME"))) return;
        v2.setProperty("ANDROID_BUILD_TOOLS_HOME", param1);
        this.setEmptyNameValueProperty(v2);
    }

    public boolean hasOutputPath() {
        return Boolean.parseBoolean(this.getPropertyResolver().getProperty(ANDROID_DALVIK_COMPATIBILITY_DEFAULT));
    }

    public void setPropertyForBoolean(boolean param1) {
        Properties v2 = this.getPropertyNameValue();
        v2.setProperty("ANDROID_DALVIK_COMPATIBILITY", Boolean.toString(param1));
        this.setEmptyNameValueProperty(v2);
    }

    public List<ExcludeClass> getGlobalProcessingExcludeClasses() {
        GlobalExcludeClassListType v1 = this.dasho.getGlobalProcessingExclude();
        if (v1 != null) {
            return this.globalExcludeClassList.toAdapters(v1.getClasses(), ObfuscationStep.GlobalExclude);
        }
        return new ArrayList<ExcludeClass>();
    }

    public List<ExcludeClass> getRuleList() {
        return this.getGlobalProcessingExcludeClasses().stream().filter(param0 -> param0.isExcludedFromRenaming()).collect(Collectors.toList());
    }

    public List<ExcludeClass> getAllRules() {
        return this.getGlobalProcessingExcludeClasses().stream().filter(param0 -> {
            if (param0.isExcludedFromRenaming()) return false;
            return true;
        }).collect(Collectors.toList());
    }

    public void setGlobalProcessingExclude(List<ExcludeClass> param1) {
        GlobalExcludeClassListType v2 = this.dasho.getGlobalProcessingExclude();
        if (Project.isEmptyList(param1)) {
            if (v2 == null) return;
            this.dasho.setGlobalProcessingExclude(null);
            return;
        }
        if (v2 == null) {
            v2 = this.objectFactory.createGlobalExcludeClassListType();
            this.dasho.setGlobalProcessingExclude(v2);
        } else {
            v2.getClasses().clear();
        }
        v2.getClasses().addAll(this.globalExcludeClassList.toDoxTypes(param1));
    }

    public boolean isGlobalProcessingExclude(List<ExcludeClass> param12) {
        GlobalExcludeClassListType v2 = this.dasho.getGlobalProcessingExclude();
        if (Project.isEmptyList(param12)) return false;
        if (v2 == null) {
            v2 = this.objectFactory.createGlobalExcludeClassListType();
            this.dasho.setGlobalProcessingExclude(v2);
        }
        if (!Project.isEmptyList(v2.getClasses())) {
            List<String> v3 = new ArrayList<String>();
            for (Object v5 : v2.getClasses()) {
                v3.add(((JavaType)v5).getName());
            }
            List v4 = param12.stream().filter(param1 -> !v3.contains(param1.getName())).collect(Collectors.toList());
            v2.getClasses().addAll(this.globalExcludeClassList.toDoxTypes(v4));
            if (v4.isEmpty()) return false;
            return true;
        }
        v2.getClasses().addAll(this.globalExcludeClassList.toDoxTypes(param12));
        return true;
    }

   public boolean isApplet() {
      if (!this.injectionSettings.isInjectionActive()) {
         return false;
      } else {
      var v1 = this.getDashoModel().getInjection();
      var v2 = v1.getInstrumentation();
      if (v2 != null) {
         for (Object v4 : v2.getClasses()) {
            AnnotationClassesType v5 = (AnnotationClassesType)v4;
            if (this.isName(v5.getAnnotation())) {
               return true;
            }

            for (Object v6 : v5.getMethod()) {
               AnnotationClassesType.Method v8 = (AnnotationClassesType.Method)v6;
               if (this.isName(v8.getAnnotation())) {
                  return true;
               }
            }
         }
      }

      var var7 = v1.getChecks();
      if (var7 == null) {
         return false;
      } else {
         for (Object var9 : var7.getTamperCheckOrTamperResponseOrDebuggingCheck()) {
            if (((InjectableType)var9).isSendMessage()) {
               return true;
            }
         }

         return false;
      }
         }
      }

    public void setSetJDKHomeProperties(boolean param1) {
        ClasspathType v2 = this.getClasspathForDefault();
        if (param1 != v2.isSetJDKHomeProperties()) {
            v2.setSetJDKHomeProperties(Boolean.valueOf(param1));
        }
        this.setPathelementOrDirOrJarEmptyUseJDKHomeSetJDKHomePropertiesJDKHomeClasspath(v2);
    }

    public boolean isSetJDKHomeProperties() {
        ClasspathType v1 = this.dasho.getClasspath();
        if (v1 == null) return true;
        if (!v1.isSetJDKHomeProperties()) return false;
        return true;
    }

    private final void setClasspathForDefault() {
        ClasspathType v1 = this.dasho.getClasspath();
        if (v1 == null) {
            return;
        }
        Boolean v2 = v1.isAppendrtjar();
        v1.setAppendrtjar(null);
        if (v2 == null || v2.booleanValue()) {
            DashoLogger.getInstance().log(Level.WARNING, "The \"Append current Java runtime\" option is no longer supported. Use Include JDK instead.");
        }
        if (v1.getSystemclasspath() == null) return;
        v1.setSystemclasspath(null);
        DashoLogger.getInstance().log(Level.WARNING, "The \"Use Classpath from Environment\" option is no longer supported. Use Include JDK instead.");
    }

    private final boolean isName(Collection<AnnotationType> param1) {
        AnnotationType v3 = null;
        Iterator<AnnotationType> v2 = param1.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (this.field_bt.isAnalyticsProperty((v3 = v2.next()).getName()));
        return true;
    }

    private final void setInjectionForDefault() {
        InjectionType v1 = this.getDashoModel().getInjection();
        if (v1 == null) {
            return;
        }
        InstrumentationType v2 = v1.getInstrumentation();
        if (v2 != null) {
            v1.setHonorAnnotations(Boolean.valueOf(v2.isHonorAnnotations()));
            v1.setStripAnnotations(Boolean.valueOf(v2.isStripAnnotations()));
            v1.setRuntime(this.toInjectionRuntime(v2.getRuntime()));
            v1.setOption(v2.getOption());
            ExpiryType v3 = v2.getExpiry();
            if (v3 == null) return;
            ShelfLifeType v4 = new ShelfLifeType();
            v4.setDate(v3.getDate());
            v4.setKey(v3.getKey());
            v4.setPeriod(v3.getPeriod());
            v4.setWarningDate(v3.getWarningdate());
            v4.setWarningPeriod(v3.getWarningperiod());
            v2.setExpiry(null);
            v1.setShelflife(v4);
            return;
        }
        v1.setOption("off");
    }

    private final InjectionType.Runtime toInjectionRuntime(InstrumentationType.Runtime param1) {
        if (param1 == null) {
            return null;
        }
        InjectionType.Runtime v2 = new InjectionType.Runtime();
        if (param1.getTarget().startsWith("java")) {
            v2.setTarget("java");
        } else {
            v2.setTarget("android");
        }
        v2.setMerge(Boolean.valueOf(param1.isMerge()));
        return v2 = null;
    }

    private final void setShelflife() {
        this.setOutputForMap(Collections.singletonMap("ExpiryKeyFile", (param1, param2, param3, param4, param5, param6) -> {
            InjectionType v7 = this.dasho.getInjection();
            ShelfLifeType v8 = v7.getShelflife();
            if (v8 == null) {
                v8 = new ShelfLifeType();
                v7.setShelflife(v8);
            }
            String v9 = param2.getValue();
            String v10 = v8.getKey();
            if (v10 == null) {
                v8.setKey(v9);
                return;
            }
            if (!v10.equals(v9)) throw new DashOError("Could not migrate virtual @ExpiryKeyFile annotation with value \"" + v9 + "\". A default key file (" + v10 + ") has already been provided.");
        }));
    }

    private final void refreshStringEncrypt() {
        if (this.androidSettings.isEnabled() && StringUtils.reverse(this.androidSettings.getKeyStorePath()) == null) {
            this.androidSettings.setKeyStorePath("jarsigner");
        }
    }

    private final void refreshControlFlow() {
        AttributeSelection2 v1 = this.getRemoval();
        if (v1.hasUnknown()) {
            v1.includeMethodParameters();
            this.setRemoval(v1);
        }
    }

    private final void setGlobal() {
        GlobalType v1 = this.dasho.getGlobal();
        if (v1 == null) {
            return;
        }
        List v2 = v1.getOptionOrExclude();
        boolean v3 = v2.removeIf(param0 -> param0 instanceof String && ((String)param0).trim().equalsIgnoreCase("IGNOREBROKENCALLS"));
        if (v3) {
            this.setIgnoreMissingMembers(true);
        }
    }

    private final void setUseIntern() {
        StringEncryptType v1 = this.dasho.getStringencrypt();
        if (v1 != null) {
            v1.setUseIntern(Boolean.valueOf(true));
        }
    }

    private final void setGlobalProcessingExcludeClassesUpdateReferences() {
        List v2 = null;
        GlobalExcludeClassListType v1 = this.dasho.getGlobalProcessingExclude();
        if (v1 != null && (v2 = v1.getClasses()) != null) {
            for (GlobalExcludeClassesType v4 : (java.util.List<GlobalExcludeClassesType>)v2) {
                v4.setUpdateReferences(Boolean.valueOf(true));
            }
        }
    }

    public boolean isInjection() {
        boolean v1 = false;
        InjectionType v2 = this.dasho.getInjection();
        if (v2 == null) {
            return false;
        }
        InstrumentationType v3 = v2.getInstrumentation();
        if (v3 != null) {
            if (v3.getApplication() != null || v3.getEndpoint() != null || v3.getCompany() != null || !v3.getClasses().isEmpty()) {
                v1 = true;
            }
            v2.setInstrumentation(null);
        }
        Iterator<BuildContext> v4 = this.classRules.getCheckList().iterator();
        boolean bl = true;
        while (true) {
            BuildContext v5 = null;
            if (!bl || (bl = false) || !true) {
                if (v5.getEncoding() != null) {
                    v5.setEncoding(null);
                    v1 = true;
                }
            }
            if (!v4.hasNext()) {
                return v1;
            }
            v5 = v4.next();
            if (!v5.isSendMessage()) continue;
            v5.setSendMessage(false);
            v1 = true;
        }
    }

    public boolean isMode() {
        return "android".equalsIgnoreCase(this.dasho.getMode());
    }

    public void refreshRemoval() {
        this.setMode("android");
    }

    public void setMode(String param1) {
        this.dasho.setMode(param1);
    }

    public List<UnsupportedFormatException> getAndroidModeWarnings() {
        ArrayList<UnsupportedFormatException> v1 = new ArrayList<UnsupportedFormatException>();
        Iterator<UnsupportedAndroidFeature> v2 = this.androidModeWarnings.iterator();
        while (v2.hasNext()) {
            UnsupportedAndroidFeature v3 = v2.next();
            if (!v3.isEnabled()) continue;
            v1.add(v3.createWarning());
        }
        return v1;
    }

    public void setInstrumented(boolean param1) {
        this.instrumented = param1;
    }

    private final SemanticVersion getSupportedJavaVersion() {
        return CURRENT_JAVA;
    }

    public boolean isIncludeNonClassFiles() {
        return this.includeNonClassFiles;
    }

    public void setIncludeNonClassFiles(boolean param1) {
        this.includeNonClassFiles = param1;
    }

    public static String getFeatureDocumentElementNodeNameElementsByTagNameLengthNodeTypeAttribute(File param0) {
        String v1 = null;
        DocumentBuilderFactory v2 = DocumentBuilderFactory.newInstance();
        try {
            v2.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
            DocumentBuilder v3 = v2.newDocumentBuilder();
            Document v4 = v3.parse(param0);
            v4.getDocumentElement().normalize();
            System.out.println("Root Element :" + v4.getDocumentElement().getNodeName());
            System.out.println("------");
            NodeList v5 = v4.getElementsByTagName("property");
            int v6 = 0;
            while (v6 < v5.getLength()) {
                Node v7 = v5.item(v6);
                if (v7.getNodeType() == 1) {
                    Element v8 = (Element)v7;
                    String v9 = v8.getAttribute("name");
                    String v10 = v8.getAttribute("value");
                    System.out.println("name :" + v9);
                    System.out.println("value :" + v10);
                    if ("WAR_FILE".equalsIgnoreCase(v9)) {
                        v1 = v10;
                    }
                }
                ++v6;
            }
            return v1;
        }
        catch (ParserConfigurationException v3) {
            v3.printStackTrace();
            return v1;
        }
        catch (SAXException v3) {
            v3.printStackTrace();
            return v1;
        }
        catch (IOException v3) {
            v3.printStackTrace();
            return v1;
        }
    }

    private final void setAbsolutePathForDefault() {
        projectEncoding = this.getDoxFile().getAbsolutePath() + File.separator + ".unwar";
        try {
            File v1 = FileUtils.createTempDirectory("dasho-unwar");
            projectEncoding = v1.getAbsolutePath();
            return;
        }
        catch (IOException v1) {
            v1.printStackTrace();
        }
    }

    public String getDefaultEncoding() {
        return projectEncoding;
    }

    public void setAbsolutePathForDefault2() {
        File v1 = new File(this.getDoxFile().getAbsolutePath() + File.separator + "obfuscate.xml");
        this.setAbsolutePathForDefault();
        if (v1.exists()) {
            String v2 = Project.getFeatureDocumentElementNodeNameElementsByTagNameLengthNodeTypeAttribute(v1);
            try {
                File v3 = new File(v2);
                JarExtractor.extract(v3, projectEncoding, null);
                return;
            }
            catch (IOException v3) {
                v3.printStackTrace();
                return;
            }
        }
        List<String> v2 = this.getLocation();
        if (v2 == null) return;
        if (v2.size() <= 0) return;
        if (v2.get(0).contains(File.pathSeparator)) return;
        if (v2.get(0).contains("{gradleInput}")) return;
        File v3 = FileUtils.getFileOrNull(this.getDoxFile(), this.getPropertyResolver().getProperty(v2.get(0)));
        if (v3.isDirectory()) return;
        try {
            JarExtractor.extract(v3, projectEncoding, null);
            return;
        }
        catch (IOException v4) {
            v4.printStackTrace();
            return;
        }
    }

    public void setAbsolutePath() {
        try {
            File v1 = new File(this.getDoxFile().getAbsolutePath() + File.separator + "obfuscate.properties");
            if (v1.exists()) {
                // empty if block
            }
            if ((v1 = new File(this.getDoxFile().getAbsolutePath() + File.separator + "obfuscate.xml")).exists()) {
                // empty if block
            }
            FileUtilities.deleteRecursively(new File(projectEncoding));
            return;
        }
        catch (Exception v1) {
            v1.printStackTrace();
            return;
        }
    }

    public void refreshReports() {
        try {
            File v1 = new File(this.getDoxFile(), "build/dashOTransformOutput/EXTERNAL_LIBRARIES");
            if (!v1.exists()) {
                System.out.println("EXTERNAL_LIBRARIES directory does not exist.");
                return;
            }
            FileUtilities.deleteRecursively(v1);
            System.out.println("Deleted EXTERNAL_LIBRARIES directory.");
            return;
        }
        catch (Exception v1) {
            v1.printStackTrace();
        }
    }

    static {
        SIGN_WITH_PLAINTEXT_PASSWORDS_PROPERTY = "${SIGN_WITH_PLAINTEXT_PASSWORDS:-}";
        SUPPRESS_OUT_OF_DATE_WARNING_PROPERTY = "${SUPPRESS_OUT_OF_DATE_WARNING:-}";
        PROVISIONAL_MODULE_SUPPORT_PROPERTY = "${PROVISIONAL_MODULE_SUPPORT:-}";
        MODULE_EXPORTS_DETECTION_PROPERTY = "${MODULE_EXPORTS_DETECTION:-}";
        SIMPLIFIED_STACKMAP_PROPERTY = "${SIMPLIFIED_STACKMAP:-}";
        SE_MAPPING_FILE_SUFFIX = "${dasho.project}-se.map";
        JDK_HOME_PROPERTY = "${JDK_HOME:-}";
        ANDROID_DALVIK_COMPATIBILITY_PROPERTY = "ANDROID_DALVIK_COMPATIBILITY";
        ANDROID_DALVIK_COMPATIBILITY_DEFAULT = "${" + ANDROID_DALVIK_COMPATIBILITY_PROPERTY + ":-}";
        CREATE_DEFAULT_DOX_OPTION = "CREATE_DEFAULT_DOX";
        IGNORE_BROKEN_CALLS = "IGNOREBROKENCALLS";
        IGNORE_MISSING_MEMBERS_OPTION = "IGNORE_MISSING_MEMBERS";
        IGNORE_NOT_FOUND_CLASSES_OPTION = "IGNORENOTFOUNDCLASSES";
        defaultEncoding = TextCodec2.defaultCodecName();
        JAVA_4_1 = new SemanticVersion(4, 1, -1);
        JAVA_5_0 = new SemanticVersion(5, 0, -1);
        JAVA_5_1 = new SemanticVersion(5, 1, 1);
        JAVA_5_2 = new SemanticVersion(5, 2, -1);
        JAVA_6 = new SemanticVersion(6, -1, -1);
        JAVA_6_4 = new SemanticVersion(6, 4, 1);
        JAVA_6_7 = new SemanticVersion(6, 7, 1);
        JAVA_6_10 = new SemanticVersion(6, 10, 3);
        JAVA_6_13 = new SemanticVersion(6, 13, 0);
        JAVA_7 = new SemanticVersion(7, 0, 0);
        JAVA_8 = new SemanticVersion(8, 0, 0);
        JAVA_8_1 = new SemanticVersion(8, 1, 0);
        JAVA_9 = new SemanticVersion(9, 0, 0);
        JAVA_10 = new SemanticVersion(10, 0, 0);
        JAVA_10_1 = new SemanticVersion(10, 1, 0);
        JAVA_11 = new SemanticVersion(11, 0, 0);
        JAVA_11_1 = new SemanticVersion(11, 1, 0);
        JAVA_11_2 = new SemanticVersion(11, 2, 0);
        CURRENT_JAVA = JAVA_11_3 = new SemanticVersion(11, 3, 0);
        try {
            sortTemplates = TransformerFactory.newInstance().newTemplates(new StreamSource(new StringReader("<?xml version=\"1.0\"?><xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\" xmlns:xalan=\"http://xml.apache.org/xslt\"><xsl:output method=\"xml\" encoding=\"UTF-8\" version=\"1.0\" indent=\"yes\" standalone=\"yes\" xalan:indent-amount=\"4\"/><xsl:template match=\"*\"><xsl:copy><xsl:apply-templates select=\"@*\"><xsl:sort select=\"name()\"/></xsl:apply-templates><xsl:apply-templates/></xsl:copy></xsl:template><xsl:template match=\"@*|comment()|processing-instruction()\"><xsl:copy/></xsl:template></xsl:stylesheet>")));
        }
        catch (TransformerConfigurationException v0) {
            throw new DashOError("Unable to compile XSL transform for processing project files", v0);
        }
        HashMap<String, String> v0 = new HashMap<String, String>();
        v0.put("ExpiryDate", "expirationDate");
        v0.put("WarningDate", "warningDate");
        v0.put("StartDateSource", "startDateSource");
        v0.put("ExpiryPeriod", "expirationPeriod");
        v0.put("WarningPeriod", "warningPeriod");
        v0.put("ExpiryTokenSource", "tokenSource");
        dateAttributeAliases = Collections.unmodifiableMap(v0);
    }

    public static boolean accessPropertyMemberForProject13(Project inst) {
        return inst.forceGlobal;
    }

    public static boolean accessPropertyMemberForProject4(Project inst) {
        return inst.forNameDetection;
    }

    public static boolean accessPropertyMemberForProject5(Project inst) {
        return inst.ignoreMissingMembers;
    }

    public static boolean accessPropertyMemberForProject3(Project inst) {
        return inst.ignoreNotFoundClasses;
    }

    public static boolean accessPropertyMemberForProject11(Project inst) {
        return inst.ignoreMissingEntryPoints;
    }

    public static boolean accessPropertyMemberForProject2(Project inst) {
        return inst.excludeLargeMethods;
    }

    public static boolean accessPropertyMemberForProject12(Project inst) {
        return inst.ignoreModuleInfoInputs;
    }

    public static boolean accessPropertyMemberForProject10(Project inst) {
        return inst.makePublic;
    }

    public static boolean accessPropertyMemberForProject7(Project inst) {
        return inst.noMakePublic;
    }

    public static boolean accessPropertyMemberForProject(Project inst) {
        return inst.renameForName;
    }

    public static Dasho accessPropertyMemberForProject14(Project inst) {
        return inst.dasho;
    }

    public static List accessPropertyMemberForProject9(Project inst) {
        return inst.classPathEntries;
    }
}
