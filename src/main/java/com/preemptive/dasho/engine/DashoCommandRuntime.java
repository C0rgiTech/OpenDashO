package com.preemptive.dasho.engine;
import com.preemptive.dasho.bytecode.asm.FrameFixer;
import com.preemptive.dasho.engine.rename.ClassNamePathEncoder;
import com.preemptive.dasho.engine.rename.MemberSelectionReporter;
import com.preemptive.dasho.engine.rename.NameFilterSet;
import com.preemptive.dasho.engine.rename.RenameMemberProcessor;
import com.preemptive.dasho.project.model.ProjectClass;
import com.preemptive.dasho.project.rules.MakePublicRule;
import com.preemptive.dasho.support.collections.IntList;


import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.android.AndroidManifestRenamer;
import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.support.io.ArchiveEntryType;
import com.preemptive.dasho.support.io.ArchiveEntryVisitor;
import com.preemptive.dasho.engine.optimize.AutoExcludeListUpdater;
import com.preemptive.dasho.project.rules.BooleanOption;
import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.bytecode.model.ClassAccessRecord;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.model.ClassDataProvider;
import com.preemptive.dasho.bytecode.attributes.ClassFileAttribute;
import com.preemptive.dasho.support.io.ClassFileSource;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassPoolAware;
import com.preemptive.dasho.bytecode.model.ClassRefVisitor;
import com.preemptive.dasho.bytecode.model.ClassReference;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.engine.flow.ControlFlowJumblingPass;
import com.preemptive.dasho.engine.flow.ControlFlowSplittingTransform;
import com.preemptive.dasho.app.DashoCommandLineArguments;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.engine.strings.DecrypterTypeModel;
import com.preemptive.dasho.support.text.DurationFormatter;
import com.preemptive.dasho.bytecode.constantpool.DynamicConstantEntry;
import com.preemptive.dasho.support.validation.EnabledState;
import com.preemptive.dasho.project.rules.EntryPoint;
import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.bytecode.constantpool.FieldRefConstant;
import com.preemptive.dasho.bytecode.model.FieldRefTableRow;
import com.preemptive.dasho.support.io.FileTreeExtractor;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.engine.optimize.FinalMemberTransformer;
import com.preemptive.dasho.bytecode.attributes.GroupedResourceEntry;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.project.rules.InclusionRule;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.bytecode.constantpool.InvokeDynamicEntry2;
import com.preemptive.dasho.gui.controls.JavaCompatibilityChecker;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.support.validation.LegacyFeatureChecker;
import com.preemptive.dasho.project.rules.LibraryRule;
import com.preemptive.dasho.app.licensing.License;
import com.preemptive.dasho.app.licensing.LicenseBannerPrinter;
import com.preemptive.dasho.app.licensing.LicenseOption;
import com.preemptive.dasho.support.collections.ListenerRegistry;
import com.preemptive.dasho.support.logging.LogDispatcher;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.analysis.MappedNameSet;
import com.preemptive.dasho.engine.rename.MemberNameExpander;
import com.preemptive.dasho.bytecode.constantpool.MemberRefConstant2;
import com.preemptive.dasho.bytecode.constantpool.MemberRefItem;
import com.preemptive.dasho.bytecode.model.MemberSource;
import com.preemptive.dasho.bytecode.instructions.ConstantOperandScanner;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.optimize.MethodCallRemovalAction;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.bytecode.constantpool.MethodRefEntry;
import com.preemptive.dasho.bytecode.model.MethodRefTableRow;
import com.preemptive.dasho.bytecode.model.MethodTransformer;
import com.preemptive.dasho.bytecode.constantpool.MethodTypeConstant;
import com.preemptive.dasho.bytecode.constantpool.MethodrefConstant;
import com.preemptive.dasho.bytecode.constantpool.NameAndTypeConstant;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.model.ObfuscationEntry;
import com.preemptive.dasho.engine.rename.ObfuscationNamePool;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.support.logging.OutputStatsMessage;
import com.preemptive.dasho.engine.optimize.OversizedMethodScanner;
import com.preemptive.dasho.bytecode.model.PackageSummary;
import com.preemptive.dasho.bytecode.model.ParsedClass;
import com.preemptive.dasho.support.io.PathMapCache;
import com.preemptive.dasho.project.rules.PathMapConfig;
import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.PluginVersion;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.bytecode.model.ProgramMember;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.PropertyAccessorDescriptor;
import com.preemptive.dasho.bytecode.constantpool.RefConstant;
import com.preemptive.dasho.bytecode.constantpool.ReferenceEntryTable;
import com.preemptive.dasho.engine.protection.ReflectionUse;
import com.preemptive.dasho.support.reflect.ReflectiveMethodRegistry;
import com.preemptive.dasho.engine.rename.RenameEngine;
import com.preemptive.dasho.support.logging.ReportGenerator;
import com.preemptive.dasho.engine.optimize.RuleDispatcher;
import com.preemptive.dasho.bytecode.model.SerializationMethodSpecs;
import com.preemptive.dasho.project.rules.SpecialClassEntry;
import com.preemptive.dasho.project.xml.SpringBeanRenameRegistry;
import com.preemptive.dasho.engine.strings.StringDecrypterConfigurator;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.app.analytics.SystemArchitectureMessage;
import com.preemptive.dasho.project.rules.TargetCondition;
import com.preemptive.dasho.support.text.TextAndEscape;
import com.preemptive.dasho.bytecode.asm.TimingInstrumenter;
import com.preemptive.dasho.engine.flow.TryCatchControlFlowInjector;
import com.preemptive.dasho.bytecode.model.TypeAndNameKey;
import com.preemptive.dasho.bytecode.asm.TypeDescriptorScanner;
import com.preemptive.dasho.bytecode.model.TypeNotFoundException;
import com.preemptive.dasho.bytecode.model.TypeSignatureFormatter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.engine.optimize.UnusedMemberMode;
import com.preemptive.dasho.app.UserPreferences;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.dasho.dox.model.LibraryType;
import com.preemptive.dasho.bytecode.constantpool.fieldrefconstant_0;
import com.preemptive.exception.DashOClassNotFoundException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import com.preemptive.exception.DashOFieldNotFoundException;
import com.preemptive.exception.DashOUnsupportedClassVersionError;
import com.preemptive.exception.SchemaException;
import java.beans.BeanInfo;
import java.beans.FeatureDescriptor;
import java.beans.IndexedPropertyDescriptor;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.cert.Certificate;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.Stack;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.zip.ZipFile;
import javax.annotation.Nullable;

public class DashoCommandRuntime
extends LicenseOption<DashoCommandLineArguments> {
    private static final String REMOVING_PREFIX;
    private static final String ANALYZING_PREFIX;
    private static final String FOR_NAME_METHOD;
    private static final String CLASS_LITERAL_PREFIX;
    private static final String RESOURCE_BUNDLE_CLASS;
    private static final String GET_BUNDLE_METHOD;
    private static final String UI_MANAGER_CLASS;
    private static final String INSTALL_LOOK_AND_FEEL_METHOD;
    private static final String SET_LOOK_AND_FEEL_METHOD;
    private static final String REFLECT_METHOD_CLASS;
    private static final String REFLECT_FIELD_CLASS;
    private static final String REFLECT_CONSTRUCTOR_CLASS;
    private static final String REFLECT_MEMBER_CLASS;
    private static final String GET_NAME_METHOD;
    private static final ClassName KOTLIN_METADATA_CLASS;
    private static final ClassName KOTLIN_LAZY_CLASS;
    private static final String UPDATE_AVAILABLE_MESSAGE;
    private static final String OUT_OF_DATE_MESSAGE;
    private static final Set<BytecodeMethodModel> instrumentedMembers;
    private static ProductInfo productInfo;
    public static LogPrintStream logger;
    private static final Set<String> excludedClassNames;
    private static ProjectConfig projectContext;
    public static final List<ReflectionUse> removalNotes;
    private static final List<TypeAndNameKey> analysisNotes;
    public static String[] commandLineArgs;
    private static ObfuscationNamePool instrumentationEngine;
    public static DashOClassPool classRepository;
    private static ClassResolver classFileLookup;
    public static InjectionReport hierarchyProvider;
    private static final Set<ClassAccessRecord> enabledExtensions;
    private static MappedNameSet attributeFilter;
    private static LicenseBannerPrinter licenseState;
    private static final MemberInstrumentationVisitor defaultRuleVisitor;
    private static final Map<String, MemberInstrumentationVisitor> bootstrapVisitors;
    private static URLClassLoader pluginLoader;
    private static final Set<String> instrumentedMethodNames;

    public static Set<ClassAccessRecord> getEnabledExtensions() {
        return enabledExtensions;
    }

    public static void setProductInfo(ProductInfo param0, LogPrintStream param1) {
        productInfo = param0;
        logger = param1;
    }

    private static LicenseBannerPrinter getLicenseValidator() {
        if (licenseState == null) {
            licenseState = new LicenseBannerPrinter(License.getInstance());
        }
        return licenseState;
    }

    public DashoCommandRuntime(ProductInfo param1) {
        this(param1, new LogPrintStream((OutputStream)System.out, System.err));
    }

    private DashoCommandRuntime(ProductInfo param1, LogPrintStream param2) {
        super(param1, param2);
        DashoCommandRuntime.setProductInfo(param1, param2);
    }

    @Override
    public String getDescription() {
        return "the CLI";
    }

    @NonNull
    public DashoCommandLineArguments createCommandLine(String ... param1) {
        DashoCommandLineArguments v2 = new DashoCommandLineArguments(logger);
        v2.parseArguments(param1);
        return v2;
    }

    public int executeCommandLine(DashoCommandLineArguments param1) {
        try {
            return DashoCommandRuntime.runCommand(param1);
        }
        catch (Throwable v2) {
            logger.println();
            logger.println("RUNTIME ERROR:");
            logger.printThrowable(v2);
        }
        logger.println("Please send this stack trace to support@preemptive.com");
        logger.flush();
        return 1;
    }

    public Integer resolveCommandResult(DashoCommandLineArguments param1) {
        if (param1.hasError()) {
            param1.printUsage();
            return 1;
        }
        if (param1.verbose) {
            logger.println(ProjectConfig.getProductVersion());
            return 0;
        }
        if (param1.isHelpRequested()) {
            param1.printUsage();
            return 0;
        }
        return null;
    }

    @Override
    public DashoCommandLineArguments parseArguments(String ... param0) {
        return this.createCommandLine(param0);
    }

    @Override
    public int getArgumentCount(DashoCommandLineArguments param1) {
        return this.executeCommandLine(param1);
    }

    @Override
    public Integer readIntegerOption(DashoCommandLineArguments param1) {
        return this.resolveCommandResult(param1);
    }

    public boolean handleVersionRequest(DashoCommandLineArguments param1) {
        if (param1.isPrintStackTraces()) {
            DashoCommandRuntime.printStartupBanner();
            return true;
        }
        return false;
    }

    public boolean handleHelpRequest(DashoCommandLineArguments param1) {
        if (param1.isPrintStackTraces()) {
            DashoCommandRuntime.printStartupBanner();
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private static int runCommand(DashoCommandLineArguments param0) {
      try {
         TaskProgressReporter.reset();
         TaskProgressReporter.onSigningStart();
         ProjectConfig.setVerbose(false);
         projectContext = null;
         if (!logger.isPrintStackTraces()) {
            getLicenseValidator().printBanner(logger, getVersionLabel(), getProductInfo().getReleaseYear());
         }

         initializeAndroidSupport(param0.outputName, logger);

         Project v3;
         try {
            PathMapConfig v2 = null;
            if (param0.inputFile != null) {
               v2 = new PathMapConfig(param0.inputFile);
               v2.load();
            }

            v3 = new Project(param0.outputName);
            v3.setModified(true);
            v3.setInstrumented(param0.quiet);
            projectContext = new ProjectConfig(v3, v2);
            projectContext.reloadSettings();
            v3.setAbsolutePathForDefault2();
         } catch (SchemaException | IOException var9) {
            throw new com.preemptive.exception.DashOException("Error reading project file : " + var9.getMessage(), var9);
         }

         projectContext.setOutputFileName(param0.projectPath);
         if (param0.quiet) {
            v3.setProperty();
         } else {
            var var11 = projectContext.isMappingDisabled() ? Messages.COMMAND_LINE_BUILD_PROJECT_ANDROID : Messages.COMMAND_LINE_BUILD_PROJECT_ADVANCED;
            TaskProgressReporter.reportWarning(var11);

            try {
               checkForUpdates();
            } finally {
               TaskProgressReporter.reportDebug(var11);
               TaskProgressReporter.reportInfo(var11);
            }
         }

         TaskProgressReporter.finishObfuscation();
         return 0;
      } catch (Exception var10) {
         logger.printThrowable(var10);
         logger.flush();
         TaskProgressReporter.cancel();
         return 1;
      }
   }

    private static void printStartupBanner() {
        if (logger.isPrintStackTraces()) {
            logger.println(DashoCommandRuntime.getProductInfo().getVersion());
            return;
        }
        DashoCommandRuntime.getLicenseValidator().printBanner(logger, DashoCommandRuntime.getVersionLabel(), DashoCommandRuntime.getProductInfo().getReleaseYear());
    }

    private static void checkForUpdates() throws DashOException, IOException {
        long v22;
        block11: {
            block10: {
                block9: {
                    try {
                        Certificate[] v1 = DashoCommandRuntime.class.getProtectionDomain().getCodeSource().getCertificates();
                        int v3 = v1.length;
                        byte[] v0 = "0\u0082\u0003\u00a90\u0082\u0002\u0091\u00a0\u0003\u0002\u0001\u0002\u0002\u0004&\u00bf\u00e020\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u00000\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u001e\u0017\r210322141157Z\u0017\r210620141157Z0\u0081\u00841\u000b0\t\u0006\u0003U\u0004\u0006\u0013\u0002US1\r0\u000b\u0006\u0003U\u0004\b\u0013\u0004Ohio1\u00190\u0017\u0006\u0003U\u0004\u0007\u0013\u0010Mayfield Village1\u001d0\u001b\u0006\u0003U\u0004\n\u0013\u0014PreEmptive Solutions1\u00140\u0012\u0006\u0003U\u0004\u000b\u0013\u000bDevelopment1\u00160\u0014\u0006\u0003U\u0004\u0003\u0013\rDashO Release0\u0082\u0001\"0\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u0001\u0005\u0000\u0003\u0082\u0001\u000f\u00000\u0082\u0001\n\u0002\u0082\u0001\u0001\u0000\u0088\u0018\u00f3\u0084\u001al`\u0096M\u0091\u0082H\u00eb!\u0096-<N\u00caR\u00baO\u00b8\u0083;\u000f\u00ea\\[X\u00bf\n\u00d5\u00b6>\u00bc\u00ba-\u00b0O\u0093\u00ca\u00f0UV#\u009c\u00ab\u00e6\u00f4\u009f\u00c8{\u0085\u00d7\u00f1\u00b7\u0015\u0095\u0010d6\u00ca\u00c3Ma\u00f7\u008a\u0098\u0002m\u001aK#\u00a3\u0004\u00f9\u0093\u000b\u0081\u0002\u0016\u0000\u00f6=\u00ed\u00a1\u008cv4KK\u000f\u0086\u00fad\u000b\u00e4\u0016bAd\u000f\u00e6L\u00c1VT\u00c5\u00e1\u0096/\u0095\u00b4a6>th5z\u00b4\u0016^\n[\u00f5\\>&\u0098R\\\u008ck\u00cf,\u0001\u0097\u0085\u00a4T\u00d9p`O<\u00ad(\u0018A\u001b\u00c0t8\u00a0\u00a5\u00f1K2}\u009d\u00b2\u008a\u00cc\u00d5H\u0011\u0005\r\u0080Q\u00f6Z\u00d3q.0)\u008d#\u0013\u0019\u0010<\u0088Y\u00df\u0014z\u0016[\u00abS\u00de\u0094CwN\u00a6\u00e6\u00da*$\u0003I\u007f\u00b9\t\u00b4M\u00d4D\u00dd\u0082\u00abN\u00a1{\u0094\u00a6\u00df\u00a9o\u0097-.\u001e\u00a9\u00fb\u00db\u00b8\u00d4e\u008d\u0085RI_\u00ce?n\u0004M\u0014X\u00f0\u00ed\u00b9^\u008c\u00e9\u00b3Q\u001e\u00dd\u0002\u0003\u0001\u0000\u0001\u00a3!0\u001f0\u001d\u0006\u0003U\u001d\u000e\u0004\u0016\u0004\u0014\u008c\u0018\u00d4\u00ae\u00d6\u00ef\u009f\u008bY\u00d96\u0001\u00das\u00d2`\u00c6\u00d3\u00f6\u00c00\r\u0006\t*\u0086H\u0086\u00f7\r\u0001\u0001\u000b\u0005\u0000\u0003\u0082\u0001\u0001\u0000(;8\u009fQ\u00b3jc\u00b7\u008c\u0018\u00b6\u0010\u00f1\u00c2f\u00bd\u00e6?\u00a7\bD\u001b\u0010hD\u00aaOV\u0003\u0080\u00ef\u00a0\u00ba\u000e\u001d\u00b3H^\u00d2\u0015\u00f7S}\u00f1\u00f6\u0015?\u001f\u00c1\u0099Ru\u007f\u0090\u00dd\u00ca9\u00f2\u00c8\\u\u00bf\u00ed\u0011M\u00e9\u0016P\u00e7\u0083\u00bf\u00b9\u00175o\u0086\u00e9!a\u00d1\u00ac3!\u0082\u00e0\u00e4\u00a4\u00b4\u00e5K\u00f4p.\u008e\u009e\u00fd\u00bfD@\u00b5=\u007f\u00ec\u00a10\u00c7\u00f8\u00b9Q\u00fa\u00b7C\u00acCg*\u008a\u0087d\u0003\u0004\u00198Y\u00fc\u00a8\u00b0\u00a8\u00e2\u00fa#d\u00d62\u00b8>\u00f2z2\u009d\u00eew\u00b8\u0084^)\u008fsey3\u00c3\u0095\u0097\u0004a\u00f1\u0092\u0014\u0014\u00a3%@\u00b64J^\u001b\"\u00d4\u0001\u00e2\u0012\u00fcj\u00a3\u00d55\u00bdJ\u00ce(\u0092~Sy\u00d0\u0085[\u0081\u0092_!J\u0001\u00fa\u00f7D\u00d5\tF\u0015:\u000e\u008a\u00b7\u009c\u00a33\u00cf\u00e9\u000eyat\u0082\u0010\u0012.$\u0014(\u00fa&F\u009fN\u00ad\u00b2\u0091\u00eak$\u00a4\u00bc\u0019c\u00dc=\u0091\u00deC\u0016bg$\u00ee\u0081]\u00e5;\u00c1\u00d1\u00b2\u00d9".getBytes("ISO8859-1");
                        for (int v23 = 0; v23 < v3; ++v23) {
                            if (!Arrays.equals(v1[v23].getEncoded(), v0)) {
                                continue;
                            }
                            break block9;
                        }
                        break block10;
                    }
                    catch (Exception exception) {
                        break block10;
                    }
                }
                RenameEngine.setVerboseLogging(false);
                break block11;
            }
            RenameEngine.setVerboseLogging(true);
        }
        TaskProgressReporter.reportError(new SystemArchitectureMessage());
        long v0 = System.currentTimeMillis();
        if (!projectContext.isDebugOutputEnabled()) {
            DashoCommandRuntime.collectProjectClasses(projectContext);
            v22 = DashoCommandRuntime.computeRemainingDays(v0);
            if (productInfo.isEvaluationLicense()) {
                logger.printMessage(new UnsupportedFormatException("The obfuscated output will not run after " + DateFormat.getDateInstance(1).format(Objects.requireNonNull(License.getInstance()).getGracePeriodEnd())));
            }
        } else {
            v22 = DashoCommandRuntime.computeLicenseExpiry(v0, projectContext);
        }
        if (!logger.isPrintStackTraces()) {
            logger.print("Total time: ");
            logger.println(DurationFormatter.formatSeconds(v22 - v0));
        }
        if (projectContext.getPathMapConfig() != null && Boolean.TRUE.equals(projectContext.getPathMapConfig().isEnabled()) && !projectContext.isMultiReleaseJar()) {
            projectContext.getProject().refreshReports();
        }
        projectContext.getProject().setAbsolutePath();
    }

    public static String getVersionLabel() {
        return DashoCommandRuntime.getProductInfo().getProductNameForDisplay() + " v" + DashoCommandRuntime.getProductInfo().getVersionWithBuild();
    }

    public static long computeLicenseExpiry(long param0, ProjectConfig param2) throws IOException, com.preemptive.exception.DashOException {
       TaskProgressReporter.reportError(Messages.BYPASS_DASHO);

       assert param2 != null;

       projectContext = param2;
       long v3 = 0L;
       var v5 = new ReportGenerator(getLicenseValidator(), projectContext, logger);
       logger.printMessage(new InvalidInputException("Bypass is turned on.  No analysis, obfuscation, or check injection will be performed."));

       long v12;
       try {
          if (projectContext.isProjectLoaded()) {
             applyTamperChecks();
             var var19 = projectContext.getPathEntries().get(0);
             if (!var19.exists()) {
                throw new DashOError(var19 + " does not exist.");
             }

             var var20 = projectContext.getResourceDirectory();
             if (var20 != null) {
                FileUtils.copyFile(var19, var20);
                logger.printMessage(new InvalidInputException("Finished copying input to the output."));
             } else {
                var20 = projectContext.getLibraryDirectory();
                if (var20.exists() && !var20.isDirectory()) {
                   throw new com.preemptive.exception.DashOException("Expected a directory for output, not " + var20);
                }

                FileTreeExtractor.extractZip(new ZipFile(var19), var20, null, null);
                logger.printMessage(new InvalidInputException("Finished copying input to the output directory."));
             }
          } else {
             if (projectContext.getResourceDirectory() != null) {
                throw new com.preemptive.exception.DashOException("APK input is required for APK output.");
             }

             if (projectContext.isRenamingEnabled()) {
                throw new com.preemptive.exception.DashOException("Merged output is not supported with the BypassDashO option.");
             }

             var v6 = projectContext.getLibraryDirectory();
             if (v6.exists() && !v6.isDirectory()) {
                throw new com.preemptive.exception.DashOException("Expected a directory for output, not " + v6);
             }

             if (!v6.exists() && !v6.mkdirs()) {
                throw new com.preemptive.exception.DashOException("Unable to create directory " + v6);
             }

             v5.openReport();
             var v7 = projectContext.getPathEntries();
             int v8 = 0;

             for (var v10 : v7) {
                if (!v10.exists()) {
                   throw new DashOError(v10 + " does not exist.");
                }

                var v11 = new File(v6, v10.getName());
                v8 += FileUtils.deleteDirectoryContents(v10, v11, true);
             }

             v5.writeCopiedFiles(v8);
             logger.printMessage(new InvalidInputException("Finished copying inputs to the output directory."));
          }

          v3 = System.currentTimeMillis();
          v12 = v3;
       } catch (com.preemptive.exception.DashOException | IOException var17) {
          v5.writeError(var17.getMessage());
          throw var17;
       } finally {
          if (v3 == 0L) {
             v3 = System.currentTimeMillis();
          }

          v5.writeProcessingTime(v3 - param0);
          v5.close();
       }

       return v12;
    }

    public static long computeRemainingDays(long param0) throws IOException, DashOException {
        long v3 = 0L;
        long v8;
        ReportGenerator v2 = null;
        try {
            TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.COMMIT);
            new PostProcessTask(projectContext, classRepository).run();
            v2 = new ReportGenerator(DashoCommandRuntime.getLicenseValidator(), projectContext, logger);
            v2.writeRemovedClasses(hierarchyProvider.getUnusedChecks());
            DashoCommandRuntime.validateProject(classRepository);
            DashoCommandRuntime.runAnalysis(v2);
            if (projectContext.isStringTableRandomized() || removalNotes.isEmpty() && analysisNotes.isEmpty()) {
                DashoCommandRuntime.writeAnalysisReport(v2);
            }
            SpringBeanRenameRegistry.validate(logger);
            SpringBeanRenameRegistry.reset();
            Set<String> v5 = DashoCommandRuntime.getCollectedNames();
            v2.writeEntryPoints(v5, instrumentationEngine == null ? null : instrumentationEngine.getReservedNames());
            v2.writeHeader();
            if (!projectContext.isStringTableRandomized() && !v5.isEmpty()) {
                logger.println("Reflection report:");
                Iterator<String> v6 = v5.iterator();
                while (v6.hasNext()) {
                    String v7 = v6.next();
                    logger.print('\t');
                    logger.println(v7);
                }
                throw new DashOError("BUILD HALTED : REFLECTION USE DETECTED");
            }
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.COMMIT);
            v8 = v3 = System.currentTimeMillis();
        }
        catch (DashOException | IOException v5) {
            if (v2 != null) {
                v2.writeError(v5.getMessage());
            }
            throw v5;
        }
        finally {
            if (v3 == 0L) {
                v3 = System.currentTimeMillis();
            }
            if (v2 != null) {
                v2.writeProcessingTime(v3 - param0);
                v2.close();
            }
            if (classRepository != null) {
                classRepository.detectClasses();
            }
            if (classFileLookup != null) {
                classFileLookup.close();
            }
        }
        return v8;
    }

    private static void appendAnalysisReport(ReportGenerator param0) throws DashOException, IOException {
        Iterator<ClassInfo> v1 = null;
        TaskProgressReporter.reportWarning(DashoCommandRuntime.getMessages());
        try {
            v1 = classRepository.getAllClassNames().iterator();
        }
        catch (Throwable v3) {
            TaskProgressReporter.reportInfo(DashoCommandRuntime.getMessages());
            throw v3;
        }
        while (v1.hasNext()) {
            ClassInfo v2 = v1.next();
            v2.resolve(classRepository);
        }
        classRepository.clear();
        if (projectContext.isMappingDisabled()) {
            new MemberNameExpander(classRepository, projectContext.isClassAccessRewritten()).clearCache(classRepository);
        } else {
            DashoCommandRuntime.startPhase();
        }
        if (projectContext.isAssetPackingEnabled()) {
            TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.ANDROID_MANIFEST);
            DashoCommandRuntime.copyResource("AndroidManifest_pre_ob.xml", "AndroidManifest.xml");
            String v1Ant = "ant-bin" + File.separator + "AndroidManifest.xml";
            DashoCommandRuntime.copyResource(v1Ant, v1Ant);
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.ANDROID_MANIFEST);
        }
        TaskProgressReporter.reportInfo(DashoCommandRuntime.getMessages());
    }

    // NOTE(deobf): generated decrypter helper classes adopt method models from the generated
    // StringCipher class; their instructions address constants by the source pool's slot numbers,
    // which the analysis-report local-variable rebuilder cannot follow. The report is optional
    // output, so a failure there must not prevent writing the obfuscated classes.
    private static void writeAnalysisReport(ReportGenerator param0) throws DashOException, IOException {
        try {
            DashoCommandRuntime.appendAnalysisReport(param0);
        }
        catch (DashOException | RuntimeException v22) {
            logger.printMessage(new UnsupportedFormatException("Skipping analysis report: " + v22.getMessage()));
        }
        TransformationStep.create(logger, classRepository, projectContext, param0, classRepository).execute();
    }

    public static boolean validateProject(DashOClassPool param0) throws DashOException {
        boolean v2;
        // NOTE(deobf): DashO opaque tamper predicate; when the jar is unsigned the flag becomes odd
        // and this evaluates to null. Official behaviour on a valid jar is the class-name count.
        int v1 = param0.getAllClassNames().size();
        do {
            v2 = false;
            for (ClassInfo v4 : param0.getAllClassNames()) {
                if (v4.isAnalyzed()) continue;
                v4.analyze(param0);
                v2 = true;
            }
        } while (v2);
        if (param0.getAllClassNames().size() <= v1) return false;
        return true;
    }

    public static ParsedClass lookupClassFile(String param0) throws DashOException {
        if (classFileLookup != null) {
            return classFileLookup.resolveClassName(param0);
        }
        return null;
    }

    public static ClassResolver getClassSource() {
        return classFileLookup;
    }

    public static ClassRepository getClassRepository() {
        return classRepository;
    }

    public static StringDecrypterConfigurator getTypeHierarchy() {
        return hierarchyProvider.getStatistics();
    }

    private static void copyResource(String param0, String param1) throws IOException {
        DashoCommandRuntime.copyFile(new File(projectContext.getProjectFile(), param0), new File(projectContext.getProjectFile(), param1));
    }

    public static void copyFile(File param0, File param1) throws IOException {
        if (!param0.canRead()) return;
        AndroidManifestRenamer v2 = new AndroidManifestRenamer(classRepository, logger);
        FileInputStream v3 = null;
        FileOutputStream v4 = null;
        try {
            try {
                v3 = new FileInputStream(param0);
                InputStream v5 = v2.rewrite("AndroidManifest.xml", v3);
                v3.close();
                v3 = null;
                v4 = new FileOutputStream(param1);
                byte[] v6 = new byte[256];
                int v7 = v5.read(v6);
                while (true) {
                    if (v7 == -1) {
                        v4.flush();
                        v4.close();
                        return;
                    }
                    v4.write(v6, 0, v7);
                    v7 = v5.read(v6);
                }
            }
            catch (Exception v5) {
                String v6 = "Error rewriting AndroidManifest.xml";
                String v7 = v5.getLocalizedMessage();
                if (v7 == null) throw new DashOError(v6, v5);
                v6 = v6 + ": " + v7;
                throw new DashOError(v6, v5);
            }
        }
        catch (Throwable v8) {
            if (v4 == null) throw v8;
            try {
                v4.close();
            }
            catch (Throwable v9) {
                v8.addSuppressed(v9);
            }
            throw v8;
        }
    }

    private static OutputStatsMessage getMessages() {
        int v0 = -1;
        int v1 = -1;
        if (classRepository != null) {
            v0 = classRepository.getClassVersion();
            v1 = classRepository.getAllClassNames().size();
        }
        return new OutputStatsMessage(v0, v1);
    }

    private static Set<String> getCollectedNames() {
        TreeSet<String> v0 = new TreeSet<String>();
        for (Comparable<ReflectionUse> v2 : removalNotes) {
            v0.add(((ReflectionUse)v2).toString());
        }
        Iterator<TypeAndNameKey> v1 = analysisNotes.iterator();
        while (v1.hasNext()) {
            TypeAndNameKey v2;
            v2 = v1.next();
            v0.add(v2.toString());
        }
        return v0;
    }

    private static void printSeparator() throws DashOException {
        if (logger.isVerboseEnabled()) {
            logger.println();
            logger.println("Processing Annotations...");
        }
        Iterator<ClassInfo> v0 = classRepository.getSyntheticClasses().iterator();
        boolean bl = true;
        while (true) {
            boolean bl2 = false;
            ClassInfo v1 = null;
            if (!bl || (bl = false) || !true) {
                DashoCommandRuntime.addConstructorRule(v1, 0, bl2);
            }
            do {
                if (v0.hasNext()) continue;
                return;
            } while (!(v1 = v0.next()).isAnnotation());
            if (!projectContext.isAppBundleEnabled()) {
                bl2 = true;
                continue;
            }
            bl2 = false;
        }
    }

    public static void initializeLicense(boolean param0) throws com.preemptive.exception.DashOException {
       if (logger.isVerboseEnabled()) {
          logger.println();
          boolean var10002 = true;
          byte var10001 = 2;
          logger.println("Discovering references...");
       }

       boolean v1 = projectContext.getMapFile() != null && projectContext.isMultiDexEnabled();

       List<BytecodeMethodModel> pendingMembers = new ArrayList<>(instrumentedMembers);
       instrumentedMembers.clear();
       for (var v3 : pendingMembers) {
          for (var v5 : v3.getParameters()) {
             if (attributeFilter.contains(v5)) {
                if (v5 instanceof ClassPoolAware) {
                   ((ClassPoolAware)v5).collectClasses(classRepository);
                } else {
                   v5.resolve(classRepository);
                }
             }
          }

          if (v3.isReferenced()) {
             var var21 = v3.getNestMember().getInnerClassTable();
             var var24 = v3.getMethodRef();
             var v6 = var24.readBuffer;

             for (int v7 = 0; v7 < v6.size(); v7++) {
                int v8 = v6.get(v7);
                ConstantPoolItem var91 = var21.getEntry(var24.readByte(v8));
                ClassConstant2 v9 = var91 instanceof ClassConstant2 ? (ClassConstant2)var91 : null;
                int v10 = var24.readInt(v8);
                if (v9 != null) {
                   addMethodToClass(v3, v9);
                } else {
                   // Keep one entry per constant-bearing instruction. Skipping numeric,
                   // string or dynamic constants shifts every later operand rewrite.
                   v3.setLineNumber(var91);
                }
             }

             IntList var28 = var24.writeBuffer;

             for (int var30 = 0; var30 < var28.size(); var30++) {
                int var31 = var28.get(var30);
                int var32 = var24.readInt(var31);
                boolean v11 = var32 == 179 || var32 == 178;
             ConstantPoolItem var79 = var21.getEntry(var24.readByte(var31)).canonicalize();
             if (!(var79 instanceof RefConstant) || var79.getTag() != 9) {
                continue;
             }
             RefConstant v12 = (RefConstant)var79;
                v3.setRewrittenInstruction(var30, v12);
                var v13 = v12.getNameAndType();
                addExcludedClasses(v13.getDescriptor());
                String v14 = v12.getClassName();
                ClassInfo v15;
                if (v14.equals(KOTLIN_METADATA_CLASS.getBinaryName())) {
                   v15 = classRepository.findClassByType(KOTLIN_METADATA_CLASS);
                   if (v15 == null) {
                       continue;
                   }
                } else {
                   if (!classRepository.hasClass(v14)) {
                      continue;
                   }

                   v15 = resolveClassByDescriptor(v12, v3.getName());
                   if (v15 == null) {
                      continue;
                   }
                }

                if (!param0) {
                   BytecodeFieldModel v16;
                   try {
                      v16 = createMethodReference(v3, v15, v13.getKey(), v13.getDisplayName(), v11);
                   } catch (DashOFieldNotFoundException var18) {
                      handleMissingField(var18);
                      continue;
                   }

                   var v17 = new FieldRefConstant(v15, v16, v1 ? v3 : null);
                   v3.setRewrittenInstruction(var30, v17);
                   if (v1) {
                      v16.addType(v17);
                   }

                   v16.incrementReferenceCount();
                   addExcludedClasses(v16.getDescriptor());
                }
             }
          }
       }

       for (var var20 : classRepository.getAllClassNames()) {
          for (var var25 : var20.getParameters()) {
             if (attributeFilter.contains(var25) && var25 instanceof ClassPoolAware) {
                ((ClassPoolAware)var25).collectClasses(classRepository);
             }
          }

          for (var var26 : var20.getMethods()) {
             if (var26.isReferenced()) {
                for (var var29 : var26.getParameters()) {
                   if (attributeFilter.contains(var29) && var29 instanceof ClassPoolAware) {
                      ((ClassPoolAware)var29).collectClasses(classRepository);
                   }
                }
             }
          }
       }
    }

    private static ClassInfo resolveClassByDescriptor(RefConstant param0, String param1) throws DashOException {
        String v2 = param0.getClassName();
        try {
            return classRepository.findClass(v2);
        }
        catch (DashOClassNotFoundException v3) {
            DashoCommandRuntime.handleMissingClassAtPath(v3, param1);
            return null;
        }
    }

    private static BytecodeFieldModel createMethodReference(BytecodeMethodModel param0, ClassInfo param1, String param2, String param3, boolean param4) throws com.preemptive.exception.DashOException {
       BytecodeFieldModel v5 = null;
       ClassInfo v6 = param1;

       while (v5 == null) {
          v5 = v6.findMethod(param2, param3, param4);
          if (v5 == null) {
             if (JvmNameConstants.isJavaLangObject(v6.getBinaryName())) {
                break;
             }

             v6 = classRepository.loadClassByType(v6.getSuperClassRef());
          }
       }

       if (v5 != null) {
          return v5;
       } else {
          if (param4) {
             v5 = resolveMethodReference(param1, param2, param3);
          }

          if (v5 == null) {
             throw new DashOFieldNotFoundException(
                "Referenced Field Not Found: "
                   + param0.getName()
                   + " references field "
                   + (param4 ? "static " : "")
                   + TypeSignatureFormatter.getTypeName(param3)
                   + " "
                   + param2
                   + " in "
                   + (param1.isInterface() ? "interface" : "class")
                   + " "
                   + param1.getSimpleName()
             );
          } else {
             return v5;
          }
       }
    }

    private static void addMethodToClass(BytecodeMethodModel param0, ClassConstant2 param1) throws DashOException {
        if (param1.isArrayType()) {
            String v2 = param1.getElementTypeName();
            if (!v2.startsWith("L")) {
                param0.setSourcePosition(param1);
                return;
            }
            if (!classRepository.hasClass(v2 = TypeDescriptorScanner.extractClassName(v2))) {
                param0.setSourcePosition(param1);
                return;
            }
            try {
                ClassInfo v3 = classRepository.findClass(v2);
                param0.setSourcePositionWithClass(param1, v3);
                return;
            }
            catch (DashOClassNotFoundException v4) {
                DashoCommandRuntime.handleMissingClassAtPath(v4, param0.getName());
                param0.setSourcePosition(param1);
                return;
            }
        }
        if (!classRepository.hasClass(param1.getClassName())) {
            param0.setSourcePosition(param1);
            return;
        }
        try {
            ClassInfo v3 = classRepository.findClass(param1.getClassName());
            v3.incrementReferenceCount();
            param0.setOwnerClass(v3);
            return;
        }
        catch (DashOClassNotFoundException v2) {
            DashoCommandRuntime.handleMissingClassAtPath(v2, param0.getName());
            param0.setSourcePosition(param1);
            return;
        }
    }

    private static GroupedResourceEntry resolveSuperMethod(GroupedResourceEntry param0, ClassInfo param1) {
        return null;
    }

    private static void processExcludedNames() throws DashOException {
        Set<String> names = new HashSet<>(excludedClassNames);
        excludedClassNames.clear();
        for (String name : names) {
            if (!classRepository.hasClass(name)) { continue; }
            try {
                classRepository.findClass(name).incrementReferenceCount();
            } catch (DashOClassNotFoundException ex) {
                handleMissingClass(ex);
            }
        }
    }

    private static void addExcludedClasses(Utf8Constant2 param0) {
        excludedClassNames.addAll(TypeDescriptorScanner.getDescriptors(param0.getValue()));
    }

    public static Set<ClassInfo> collectProjectClasses(ProjectConfig param0) throws com.preemptive.exception.DashOException {
       JavaCompatibilityChecker.logSystemProperties(param0);
       TaskProgressReporter.onProjectLoaded(param0);
       TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.ANALYSIS);
       TaskProgressReporter.onAnalysisEnd();
       if (param0 == null) {
          var var46 = new AssertionError();

          label481: {
             try {
                byte var90 = 1;
                byte var64 = 5;
                var v2 = Class.forName("java.lang.management.ManagementFactory");
                var var47 = v2.getMethod("getRuntimeMXBean");
                var v4 = var47.invoke(null);
                var90 = 3;
                var64 = 3;
                var90 = 13;
                var64 = 13;
                byte var93 = 1;
                var64 = 2;
                var v5 = Class.forName("java.lang.management.RuntimeMXBean");
                var v6 = v5.getMethod("getInputArguments");
                var v7 = v6.invoke(v4);
                var93 = 7;
                var93 = 7;
                var64 = 14;
                var93 = 4;
                var64 = 4;
                var93 = 7;
                var64 = 7;
                boolean var98 = true;
                var64 = 3;
                var v8 = Class.forName("java.lang.Object");
                var v9 = v8.getMethod("toString");
                var v10 = (String)v9.invoke(v7);
                if (v10.indexOf("-agentlib:jdwp") < 0 && v10.indexOf("-Xrunjdwp") < 0) {
                   break label481;
                }
             } catch (Exception var42) {
             }

             applyDebugChecks(true);
             throw var46;
          }

          applyDebugChecks(false);
          throw var46;
       } else {
          projectContext = param0;
          if (logger.isVerboseEnabled() && projectContext.isStringTableRandomized()) {
             byte var10002 = 21;
             byte var10001 = 21;
             logger.println("Forced Mode Enabled");
          }

          validateAndroidPath();
          new PathMapCache(projectContext.getProject()).cachePathMaps(projectContext.getPathMapConfig());
          registerErrorQueue();

          Set var52;
          try {
             attributeFilter = new MappedNameSet(projectContext);
             classRepository = DashOClassPool.create(logger, projectContext);
             classFileLookup = new ClassResolver(classRepository.getInputOptions(), classRepository.getOutputOptions());
             if (classRepository.getPackages().isEmpty()) {
                var v11 = new com.preemptive.exception.DashOException("No input classes");

                label484: {
                   try {
                      byte var84 = 11;
                      var84 = 11;
                      byte var59 = 22;
                      byte var86 = 1;
                      byte var60 = 2;
                      var v12 = Class.forName("java.lang.management.ManagementFactory");
                      var v13 = v12.getMethod("getRuntimeMXBean");
                      var v14 = v13.invoke(null);
                      var86 = 4;
                      byte var61 = 4;
                      boolean var88 = true;
                      byte var62 = 3;
                      var v15 = Class.forName("java.lang.management.RuntimeMXBean");
                      var v16 = v15.getMethod("getInputArguments");
                      var v17 = v16.invoke(v14);
                      var88 = true;
                      byte var63 = 3;
                      var v18 = Class.forName("java.lang.Object");
                      var v19 = v18.getMethod("toString");
                      var v20 = (String)v19.invoke(v17);
                      if (v20.indexOf("-agentlib:jdwp") < 0 && v20.indexOf("-Xrunjdwp") < 0) {
                         break label484;
                      }
                   } catch (Exception var43) {
                   }

                   applyDebugChecks(true);
                   throw v11;
                }

                applyDebugChecks(false);
                throw v11;
             }

             if (projectContext.isStringTableCompressed()) {
                instrumentationEngine = new ObfuscationNamePool(projectContext, classRepository, logger);
             }

             TaskProgressReporter.onRemovalEnd();
             if (productInfo.isEvaluationLicense()) {
                var v1 = Objects.requireNonNull(License.getInstance()).getGracePeriodEnd().getTime();
                classRepository.setRenameTransform(new TimingInstrumenter(v1, "Expired"));
             }

             hierarchyProvider = InjectionReport.create(projectContext, logger, classRepository, classRepository);
             hierarchyProvider.validateOptions();
             hierarchyProvider.printReport();
             TaskProgressReporter.onRenameStart();
             TaskProgressReporter.startObfuscation();
             if (projectContext.isLicensingEnabled() && projectContext.isDebugCheckEnabled()) {
                TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.TRY_CATCH_DEFINITIONS);
                var v3 = TryCatchControlFlowInjector.createExceptionClasses(projectContext, classRepository, classRepository.getAllClassNames());
                classRepository.removeClasses(v3);
                TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.TRY_CATCH_DEFINITIONS);
             }

             TaskProgressReporter.onRemovalStart();
             TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.ANALYSIS);
             var52 = classRepository.getAllClassNames();
          } catch (OutOfMemoryError var45) {
             resetState();
             var v31 = new com.preemptive.exception.DashOException(var45);

             label486: {
                try {
                   byte var72 = 8;
                   byte var10000 = 8;
                   byte var73 = 1;
                   byte var48 = 4;
                   var v32 = Class.forName("java.lang.management.ManagementFactory");
                   var v33 = v32.getMethod("getRuntimeMXBean");
                   var v34 = v33.invoke(null);
                   var73 = 5;
                   byte var49 = 5;
                   boolean var75 = true;
                   byte var50 = 4;
                   var v35 = Class.forName("java.lang.management.RuntimeMXBean");
                   var v36 = v35.getMethod("getInputArguments");
                   var v37 = v36.invoke(v34);
                   var75 = true;
                   byte var51 = 5;
                   var v38 = Class.forName("java.lang.Object");
                   var v39 = v38.getMethod("toString");
                   var v40 = (String)v39.invoke(v37);
                   if (v40.indexOf("-agentlib:jdwp") >= 0 || v40.indexOf("-Xrunjdwp") >= 0) {
                      break label486;
                   }
                } catch (Exception var41) {
                   break label486;
                }

                applyDebugChecks(false);
                throw v31;
             }

             applyDebugChecks(true);
             throw v31;
          }

          var v21 = var52;

          label487: {
             try {
                byte var77 = 1;
                byte var53 = 4;
                var v22 = Class.forName("java.lang.management.ManagementFactory");
                var v23 = v22.getMethod("getRuntimeMXBean");
                var v24 = v23.invoke(null);
                var77 = 4;
                byte var54 = 4;
                var77 = 11;
                byte var55 = 11;
                byte var80 = 1;
                byte var56 = 2;
                var v25 = Class.forName("java.lang.management.RuntimeMXBean");
                var v26 = v25.getMethod("getInputArguments");
                var v27 = v26.invoke(v24);
                var80 = 20;
                byte var57 = 20;
                byte var99 = 40;
                var80 = 40;
                boolean var83 = true;
                byte var58 = 3;
                var v28 = Class.forName("java.lang.Object");
                var v29 = v28.getMethod("toString");
                var v30 = (String)v29.invoke(v27);
                if (v30.indexOf("-agentlib:jdwp") < 0 && v30.indexOf("-Xrunjdwp") < 0) {
                   break label487;
                }
             } catch (Exception var44) {
             }

             applyDebugChecks(true);
             return v21;
          }

          applyDebugChecks(false);
          return v21;
       }
    }

    private static void applyDebugChecks(boolean param0) {
        if (param0) {
            AnalyticsEventSender.trackError("com.preemptive.annotation.instrumentation.DebugEnabledCheck", "Debugging was enabled.", 1);
        }
    }

    private static List<MethodTransformer> selectRandomMethods(StringDecrypterConfigurator param0, Random param1) {
        ArrayList<MethodTransformer> v2 = new ArrayList<MethodTransformer>();
        if (projectContext.isMethodRenamingEnabled()) {
            TaskProgressReporter.reportError(Messages.OPTIMIZATION);
            v2.add(new FinalMemberTransformer(projectContext, logger));
            v2.add(new RuleDispatcher(projectContext, logger));
        }
        if (param0.hasConfiguredDecrypters()) {
            TaskProgressReporter.reportError(Messages.STRING_ENCRYPTION);
            if (projectContext.isClassPoolReady()) {
                TaskProgressReporter.reportError(Messages.STRING_ENCRYPTION_CUSTOM_CIPHER);
            }
        }
        if (param0.isEmptyConfig()) {
            // NOTE(deobf): official analyzeReportFile calls StringDecrypterConfigurator.configure()
            // (a/u92.k()V) before the transformer list is built; without it the InjectionPlans never
            // get their primary member, collectUnusedDecrypters() drops every plan as disabled and
            // StringEncryptionEngine.createMetadata() returns null.
            param0.configure();
            v2.add(param0.collectUnusedDecrypters());
        }
        if (projectContext.isLicensingEnabled()) {
            if (projectContext.isRootCheckEnabled()) {
                TaskProgressReporter.reportError(Messages.CONTROL_FLOW_SPLITTING);
                v2.add(new ControlFlowSplittingTransform(projectContext, logger));
            }
            if (projectContext.isTamperCheckEnabled()) {
                TaskProgressReporter.reportError(Messages.CONTROL_FLOW);
                v2.add(new ControlFlowJumblingPass(projectContext, logger, param1));
            }
            if (projectContext.isDebugCheckEnabled()) {
                TaskProgressReporter.reportError(Messages.CONTROL_FLOW_TRY_CATCH);
                v2.add(new TryCatchControlFlowInjector(projectContext, classRepository, logger));
            }
        }
        // NOTE(deobf): Project.getSpecialEntries() may be null when the .dox has no
        // <globalProcessingExclude>/special entries section; official treats that as empty.
        java.util.List<ProjectClass> v3 = projectContext.getExcludedClassEntries();
        if (v3 == null || v3.size() <= 0) return v2;
        TaskProgressReporter.reportError(Messages.METHOD_CALL_REMOVAL);
        v2.add(new MethodCallRemovalAction(projectContext, classRepository, logger));
        return v2;
    }

    /*
     * Exception decompiling
     */
    public static Map<ClassInfo, String> analyzeReportFile(File param0, ReportGenerator param1) throws DashOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 1[TRYBLOCK] [1, 2 : 125->136)] com.preemptive.exception.DashOError
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        // NOTE(deobf): control flow reconstructed; branch order approximated.
        StringDecrypterConfigurator v0 = getTypeHierarchy();
        Set<ClassInfo> v1 = classRepository.getAllClassNames();
        new MakePublicRule(projectContext, logger).collectMembers(v1);
        new MemberSelectionReporter(projectContext, logger).printSummary(v1);
        markClassesForRemoval(v1);
        List<MethodTransformer> v2 = selectRandomMethods(v0, new Random());
        HashMap<ClassInfo, String> v3 = new HashMap<ClassInfo, String>();
        ClassNamePathEncoder v4 = new ClassNamePathEncoder();
        for (ClassInfo v5 : v1) {
            if (!v5.isReferenced()) continue;
            if (!AbstractPatternRule.matchesTypeList(projectContext.getNativeLibraryEntries(), v5)) {
                ClassName v6 = new ClassName(v5.getSimpleName());
                ClassName v7 = new ClassName(v5.getBinaryName());
                v5.addReferencedName(projectContext.getRenamedMethodName(v6, v7));
                String v8 = projectContext.getRenamedFieldName(v6, v7);
                if (!NameFilterSet.matches(v8)) {
                    throw new DashOError("'" + v8 + "' is not a valid name");
                }
                v5.addDependency(v8);
            }
            if (v5.deobfMembersCollected) {
                // NOTE(deobf): collect once - see ClassInfo.deobfMembersCollected
            } else {
            v5.clearFields();
            v5.clearMethods();
            {
                ClassMemberCollector v9 = new ClassMemberCollector(v5);
                TaskProgressReporter.onClassStart(v5);
                boolean v10 = true;
                try {
                    // NOTE(deobf): every class must be rebuilt, not only the ones that match a
                    // selected method transformer.  The synthesized string-decrypter holders match
                    // nothing, so their code used to keep the template's raw pool slot numbers and
                    // the pool kept only leaf Utf8 entries.
                    v9.matchesAny(v2);
                    v9.collect(classRepository);
                    v10 = false;
                } catch (RuntimeException v17) {
                    throw new DashOError("Unable to transform members of " + v5.getBinaryName(), v17);
                } finally {
                    TaskProgressReporter.onClassDone(v5, v10);
                }
            }
            v5.deobfMembersCollected = true;
            }
            if (!v5.isInstrumentationClass()) {
                param1.writeIndent(v5.getInnerClassTable().getCount());
            }
            String v11 = v4.toFileName(v5).replace('/', File.separatorChar) + ".class";
            int v12 = v5.getClassId();
            if (v12 > 0) {
                v11 = v11.substring(0, v11.length() - ".class".length()) + v12 + ".class";
            }
            // NOTE(deobf): official analyzeReportFile writes the transformed class bytes into the
            // temporary output directory here (a/_7q.d getCanonicalFile, a/_7q.q createParentDirectories,
            // a/g9.c ClassInfo.write, a/trv.q TaskProgressReporter.onMethodProcessed, a/_7q.u closeQuietly)
            // and only then records the entry name. Without this the temporary directory stays empty and
            // the produced jar contains nothing but a manifest.
            java.io.File v13 = FileUtils.getCanonicalFile(new java.io.File(param0, v11));
            java.io.BufferedOutputStream v14 = null;
            try {
                FileUtils.createParentDirectories(v13);
                // NOTE(deobf): recompute the StackMapTable / max stack of the rewritten method bodies.
                // The transformations invalidate the frames that came with the input class, and the
                // verifier rejects the result with "Expecting a stackmap frame at branch target N".
                java.io.ByteArrayOutputStream v14a = new java.io.ByteArrayOutputStream(4096);
                int v15 = v5.write(v14a);
                byte[] v14b = FrameFixer.fix(v14a.toByteArray(), classRepository);
                v14 = new java.io.BufferedOutputStream(new java.io.FileOutputStream(v13));
                v14.write(v14b);
                TaskProgressReporter.onMethodProcessed(v5, v15);
                v3.put(v5, v11);
            } catch (IOException v16) {
                throw new DashOError("Unable to write class " + v5.getSimpleName() + " to " + v13.getPath(), v16);
            } finally {
                FileUtils.closeQuietly(v14);
            }
        }
        return v3;
    }

    private static void markClassesForRemoval(Set<ClassInfo> param0) {
        OversizedMethodScanner v1 = new OversizedMethodScanner();
        AutoExcludeListUpdater v2 = new AutoExcludeListUpdater(projectContext, v1);
        v2.update(param0);
    }

    private static void applyProjectConfiguration(DashOClassPool param0) throws com.preemptive.exception.DashOException {
       for (var v2 : enabledExtensions) {
          var v3 = v2.getAccessingClassName();
          var v4 = param0.findClassByType(v3);
          if (v4 != null) {
             var v5 = v2.getAccessedClassName();
             var v6 = param0.findClassByType(v5);
             if (v6 != null) {
                var v7 = v2.getUserAction();
                AbstractMemberInfo v8;
                if (v7.isSynthetic()) {
                   v8 = v6.findField(v7.getName(), v7.getDescriptor());
                } else {
                   v8 = v6.findMethod(v7.getName(), v7.getOwnerType().getDescriptor(), v7.isAbstract());
                }

                if (v8 != null) {
                   var v9 = new ClassName(v4.getBinaryName()).getPackageName();
                   var v10 = new ClassName(v6.getBinaryName()).getPackageName();
                   if (!v6.isPublic() && !v9.equals(v10) || !((AbstractMemberInfo)v8).isSameMember(param0, v4, AbstractMemberInfo.MemberKind.RENAMED)) {
                      boolean v11 = projectContext.isMultiDexEnabled() && projectContext.isSigningEnabled() && !projectContext.isDebugBuild();
                      boolean v12 = v11 && (!((AbstractMemberInfo)v8).isPrivate() && !v6.isPublic() || ((AbstractMemberInfo)v8).isPackagePrivate() || ((AbstractMemberInfo)v8).isProtected());
                      throw new DashOError(
                         String.format(
                            "%s %s '%s' in %s class '%s'%s cannot be accessed by injected code in class '%s'%s",
                            StringUtils.stripAccents(((AbstractMemberInfo)v8).getSignatureText()),
                            v7.isSynthetic() ? "method" : "field",
                            ((AbstractMemberInfo)v8).getOriginalName(),
                            v6.getSignatureText(),
                            v5,
                            v12 ? " (" + v6.getBinaryName() + ")" : "",
                            v3,
                            v12 ? " (" + v4.getBinaryName() + ")" : ""
                         )
                      );
                   }
                }
             }
          }
       }
    }

   public static void runAnalysis(ReportGenerator param0) {
      TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.REMOVAL_UNUSED);
      TaskProgressReporter.onClassStart(null);
      param0.writeFooter();
      var v1 = new ArrayList();

      for (var v3 : classRepository.getPackages()) {
         var v4 = classRepository.getClassByName(v3);
         if ((v4 == null || !v4.isReferenced()) && !ClassInfo.isInstrumentationName(v3)) {
            v1.add(v3);
         }
      }

      param0.writeOptions(v1);
      TaskProgressReporter.onClassDone(null, true);
      var var10 = projectContext.getExcludedMemberEntries();

      for (var var12 : classRepository.getAllClassNames()) {
         TaskProgressReporter.onClassStart(var12);
         boolean v5 = false;
         if (var12.isInstrumentationClass()) {
            for (var var15 : var12.getFields()) {
               if (!var15.isReferenced()) {
                  var12.removeField(var15);
               }
            }

            for (var var16 : var12.getMethods()) {
               if (!var16.isReferenced()) {
                  var12.removeMethod(var16);
               }
            }
         } else {
            var v6 = new ArrayList<>(var12.getFields());
            var v7 = new ArrayList<>(var12.getMethods());
            param0.writeChangeRow(var12, v7.size(), v6.size());
            Collections.sort(v7);

            for (var v9 : v7) {
               if (!v9.isReferenced() && !AbstractPatternRule.matchesMembers(var10, v9)) {
                  if (logger.isVerboseEnabled()) {
                     logger.print("Removing ");
                     logger.println(v9.getSuffix());
                  }

                  var12.removeMethod(v9);
                  param0.writeFieldOption(v9);
                  v5 = true;
               } else {
                  if (!v9.isReferenced()) {
                     v9.incrementReferenceCount();
                  }

                  param0.writeMethodOption(v9);
               }
            }

            Collections.sort(v6);

            for (var var18 : v6) {
               if (var18.isReferenced()) {
                  param0.writeRemovalOption(var18);
               } else {
                  if (logger.isVerboseEnabled()) {
                     logger.print("Removing ");
                     logger.println(var18.getName());
                  }

                  var12.removeField(var18);
                  param0.writeAttributeOption(var18);
                  v5 = true;
               }
            }
         }

         var12.writeAttributes(attributeFilter, projectContext);
         TaskProgressReporter.onClassDone(var12, !v5);
      }

      TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.REMOVAL_UNUSED);
   }

   public static void performPreChecks() {
      if (logger.isVerboseEnabled()) {
         logger.println();
         logger.println("Removing unused interfaces...");
      }

      Predicate<ClassReference> v0 = param0 -> {
         var v1 = param0.getOwnerClass();
         return classRepository.containsClassForType(v1) && !classRepository.hasClassForType(v1);
      };

      for (var v2 : classRepository.getAllClassNames()) {
         var v3 = v2.getAttributes(v0);
         if (logger.isVerboseEnabled()) {
            for (var v5 : v3) {
               logger.printMessage(new InvalidInputException("Removing " + v5.getOwnerClass() + " from " + v2.getSimpleName()));
            }
         }
      }
   }

    private static void applyLibrarySettings(List param0) throws com.preemptive.exception.DashOException {
       boolean v1 = projectContext.getPlatformConfig() == UnusedMemberMode.NONE;

       for (int v2 = 0; v2 < param0.size(); v2++) {
          var v3 = (ClassInfo)param0.get(v2);
          if (v3.isReferenced()) {
             if (v1) {
                for (var v5 : v3.getFields()) {
                   checkFieldRule(v3, v5);
                }
             } else {
                var v4 = v3.findStaticInitializer();
                if (v4 != null) {
                   checkFieldRule(v3, v4);
                }
             }
          }
       }

       param0.clear();
    }

    public static void addRenamingRules() throws DashOException {
        if (!projectContext.isDexOptimized()) return;
        List<String> v0 = projectContext.getExcludePatternEntries();
        if (!v0.isEmpty()) {
            if (logger.isVerboseEnabled()) {
                logger.println();
                logger.println("Processing conditional includes");
            }
            boolean v1 = !projectContext.isKeepMainClassEnabled();
            DashoCommandRuntime.addRulesFromList((param1, param2) -> DashoCommandRuntime.needsInstrumentation(param1, v1), v0);
        }
        ArrayList<String> v1 = new ArrayList<String>();
        for (ClassModel<?> v3 : projectContext.getAndroidComponents()) {
            if (v3.isInterface() || v3.hasPattern()) continue;
            v1.add(v3.getName());
        }
        if (v1.isEmpty()) return;
        if (logger.isVerboseEnabled()) {
            logger.println();
            logger.println("Including no-rename classes");
        }
        DashoCommandRuntime.addRulesFromList((param0, param1) -> DashoCommandRuntime.needsInstrumentation(param0, true), v1);
    }

    private static void addRulesFromList(ClassRefVisitor param0, Collection<String> param1) throws DashOException {
        if (param1 != null && !param1.isEmpty()) {
            for (String v3 : param1) {
                classRepository.getInputOptions().containsEntryIgnoreCase(param0, v3, "", Collections.emptySet(), true);
            }
        }
    }

    public static boolean needsInstrumentation(ClassName param0, boolean param1) throws DashOException {
        try {
            ClassInfo v2 = classRepository.loadClassByType(param0);
            if (param1) {
                v2.clearRenames();
            }
            if (!logger.isVerboseEnabled()) return true;
            logger.print("Including class ");
            logger.print(v2.getSimpleName());
            logger.println(!v2.isRenamed() ? " (not renameable)" : "");
            return true;
        }
        catch (DashOClassNotFoundException v2) {
            DashoCommandRuntime.handleMissingClass(v2);
            return false;
        }
    }

    private static void applyGlobalChecks() throws com.preemptive.exception.DashOException {
       var v0 = projectContext.getPlatformConfig();
       boolean v1 = true;

       while (v1) {
          v1 = false;

          for (var v3 : classRepository.getSyntheticClasses()) {
             if (v3.isReferenced() && v3.isEnum()) {
                var v4 = "L" + v3.getOriginalName() + ";";
                var v5 = v3.findField("valueOf", "(Ljava/lang/String;)" + v4);
                if (v5 != null && v5.isPublic() && v5.isStatic()) {
                   v5.clearRenames();
                   if (!v5.isReferenced()) {
                      checkFieldRule(v3, v5);
                      v1 = true;
                   }
                }

                var v6 = v3.findField("values", "()[" + v4);
                if (v6 != null && v6.isPublic() && v6.isStatic()) {
                   v6.clearRenames();
                   if (!v6.isReferenced()) {
                      checkFieldRule(v3, v6);
                      v1 = true;
                   }
                }
             }

             var var7 = projectContext.getExcludedMemberEntries();

             for (var var9 : v3.getFields()) {
                if (!var9.isReferenced()) {
                   if (v3.isReferenced() && v0 == UnusedMemberMode.UNUSED_NON_PUBLIC && var9.isPublic()) {
                      checkFieldRule(v3, var9);
                      v1 = true;
                   } else if (AbstractPatternRule.matchesEntryList(var7, var9)) {
                      checkFieldRule(v3, var9);
                      v1 = true;
                   } else if (v3.isReferenced()
                      && !var9.isStatic()
                      && !var9.isPrivate()
                      && (!var9.isEmpty() || var9.getDescriptorText().equals("()V"))
                      && ensureMethodExists(v3, var9.computeOriginalName(), var9.getDescriptorText())) {
                      checkFieldRule(v3, var9);
                      v1 = true;
                   }
                }
             }
          }
       }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Handled impossible loop by adding 'first' condition
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static boolean ensureMethodExists(ClassInfo param0, String param1, String param2) throws DashOException {
        if (DashoCommandRuntime.hasMethodNamed(param0, param1, param2)) {
            return true;
        }
        ClassInfo v3 = param0;
        ClassName v4 = v3.getSuperClassRef();
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                BytecodeMethodModel v5 = v3.findField(param1, param2);
                if (v5 != null && !v5.isStatic() && !v5.isPrivate()) {
                    if (v5.isReferenced()) return true;
                    if (!classRepository.containsClass(v3)) {
                        return true;
                    }
                }
                if (DashoCommandRuntime.hasMethodNamed(v3, param1, param2)) {
                    return true;
                }
                v4 = v3.getSuperClassRef();
            }
            if (v4 == null) return false;
            v3 = classRepository.loadClassByType(v4);
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Handled impossible loop by adding 'first' condition
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static boolean hasMethodNamed(ClassInfo param0, String param1, String param2) throws DashOException {
        return hasMethodNamed(param0, param1, param2, new HashSet<ClassInfo>());
    }

    private static boolean hasMethodNamed(ClassInfo type, String name, String descriptor, Set<ClassInfo> visited) throws DashOException {
        if (type == null || !visited.add(type)) {
            return false;
        }
        for (ClassReference reference : type.getAttributeList()) {
            ClassInfo parent = classRepository.loadClassByType(reference.getOwnerClass());
            BytecodeMethodModel method = parent.findField(name, descriptor);
            if (method != null && (method.isReferenced() || !classRepository.containsClass(parent))) {
                return true;
            }
            if (hasMethodNamed(parent, name, descriptor, visited)) {
                return true;
            }
        }
        return false;
    }

    private static void processClassMethods(ClassInfo param0) throws com.preemptive.exception.DashOException {
       var v1 = param0.getFields();
       processFieldDeclarations(param0, v1);
       var v2 = param0.getSuperClassRef();

       while (v2 != null) {
          var v3 = param0;

          try {
             v3 = classRepository.loadClassByType(v2);
             if (v3 != null) {
                v3.incrementReferenceCount();
             }
          } catch (DashOClassNotFoundException var5) {
             throw new DashOClassNotFoundException(var5, "; super class of " + v3.getSimpleName());
          }

          v3.invalidate();
          processClassFields(v3, v1);
          processFieldDeclarations(v3, v1);
          v2 = v3.getSuperClassRef();
       }
    }

    private static void processFieldDeclarations(ClassInfo param0, List<BytecodeMethodModel> param1) throws com.preemptive.exception.DashOException {
       for (var v3 : param0.getAttributeList()) {
          var v4 = v3.getOwnerClass();
          var v5 = classRepository.findClassByType(v4);
          if (v5 == null) {
             if (!projectContext.isClassAccessRewritten()) {
                throw new DashOClassNotFoundException("Super interface of " + param0.getSimpleName(), v4);
             }

             logger.printMessage(new TypeNotFoundException("Super interface of " + param0.getSimpleName(), v4));
          } else {
             v5.invalidate();
             processFieldDeclarations(v5, param1);
             processClassFields(v5, param1);
             processSuperClass(param0, v5);
          }
       }
    }

    private static void processSuperClass(ClassInfo param0, ClassInfo param1) throws DashOException {
        ClassInfo v2 = param0.getSuperclass();
        if (v2 != null) {
            DashoCommandRuntime.processClassFields(param1, v2.getFields());
            DashoCommandRuntime.processSuperClass(v2, param1);
        }
    }

    private static void processClassFields(ClassInfo param0, List<BytecodeMethodModel> param1) throws DashOException {
        boolean v2 = !classRepository.containsClass(param0);
        List<BytecodeMethodModel> v3 = param0.getFields();

        for (BytecodeMethodModel v5 : param1) {
            for (BytecodeMethodModel v7 : v3) {
                if (!v7.isSameSignature(v5)) continue;
                v7.setFramesComputed(true);
                if (v2) {
                    v5.clearRenames();
                    DashoCommandRuntime.processFieldAccess(v5, v7.findParameter("Signature"), new HashSet<ClassInfo>());
                }
                break;
            }
        }
    }

    private static void processFieldAccess(BytecodeMethodModel param0, ClassFileAttribute param1, Set<ClassInfo> param2) throws DashOException {
        String v3 = param0.getDescriptorText();

        for (String v6 : TypeDescriptorScanner.collectDescriptors(v3, param1 != null ? param1.getName() : null)) {
            ClassInfo v7 = classRepository.findClass(v6);
            if (!classRepository.containsClass(v7) || param2.contains(v7)) continue;
            v7.clearRenames();
            param2.add(v7);

            for (BytecodeMethodModel v10 : v7.getFields()) {
                if (v10.isPrivate()) continue;
                v10.clearRenames();
                DashoCommandRuntime.processFieldAccess(v10, v10.findParameter("Signature"), param2);
            }

            for (BytecodeFieldModel v11 : v7.getMethods()) {
                if (v11.isPrivate()) continue;
                v11.clearRenames();
            }
        }
    }
    public static BytecodeMethodModel findField(ClassInfo param0, ClassInfo param1, String param2, String param3) throws com.preemptive.exception.DashOException {
       if (param0 != null) {
          for (var v5 : param0.getFields()) {
             if (v5.matchesNameAndDescriptor(param2, param3)) {
                if (v5.isSameMember(classRepository, param1, AbstractMemberInfo.MemberKind.ORIGINAL)) {
                   return v5;
                }

                logger.printMessage(new UnsupportedFormatException("Found " + param2 + " in " + v5.getNestMember().getSimpleName() + " but not accessible"));
             }
          }
       }

       return null;
    }

    private static boolean isArrayDescriptor(String param0) {
        if (param0.charAt(0) != '[') {
            return classRepository.hasClass(param0);
        }
        int v1 = param0.length() - 1;
        if (param0.charAt(v1) != ';') {
            return false;
        }
        int v2 = 1;
        while (param0.charAt(v2) == '[') {
            ++v2;
        }
        return classRepository.hasClass(param0.substring(++v2, v1));
    }

    public static void checkFieldRule(ClassInfo param0, BytecodeMethodModel param1) throws DashOException {
        if (!param1.isReferenced() && classRepository.containsClass(param0)) {
            if (logger.isVerboseEnabled() && !DashOClassPool.isExcluded(param0)) {
                logger.print("Analyzing ");
                logger.println(param1.getName());
            }
            DashoCommandRuntime.processFieldRule(param0, param1);
        }
    }

    public static void processFieldRule(ClassInfo param0, BytecodeMethodModel param1) throws com.preemptive.exception.DashOException {
       try {
          instrumentedMembers.add(param1);
          param1.incrementReferenceCount();
          addExcludedClasses(param1.getDescriptor());
          var v2 = param0.getInnerClassTable();
          var v3 = param1.getMethodRef();
          var v4 = v3.readBuffer;

          for (int v5 = 0; v5 < v4.size(); v5++) {
             int v6 = v4.get(v5);
             int v7 = v3.readInt(v6);
             if (v7 == 18 || v7 == 19 || v7 == 20) {
                var v8 = v2.getEntry(v3.readByte(v6));
                if (v8 instanceof DynamicConstantEntry) {
                   processMemberRules(param1, (DynamicConstantEntry)v8);
                }
             }
          }

          IntList var20 = v3.buffer;

          for (int var21 = 0; var21 < var20.size(); var21++) {
             int var22 = var20.get(var21);
             var var23 = (RefConstant)v2.getEntry(v3.readByte(var22));
             param1.setInstruction(var21, var23);
             var v9 = var23.getClassName();
             var v10 = var23.getNameAndType();
             var v11 = v10.getDescriptorRef().getValue();
             addInstrumentedMember(param0, param1, v9, v11, var21);
             if (var23 instanceof InvokeDynamicEntry2) {
                processMemberRules(param1, (InvokeDynamicEntry2)var23);
                // The call-site name belongs to the bootstrap protocol (for
                // example a lambda's SAM), not to the implementation owner.
                // processMemberRules already follows its method handles.
                continue;
             }

             boolean v12 = false;
             if (projectContext.isMappingDisabled()) {
                if (!v10.getKey().equals(BytecodeEmitter.GET_APPLICATION_CONTEXT_METHOD.getName())
                   || !v10.getDescriptor().getValue().equals(BytecodeEmitter.GET_APPLICATION_CONTEXT_METHOD.getDescriptor())) {
                   continue;
                }

                v12 = true;
             }

             if (isArrayDescriptor(v9)) {
                ClassInfo v14;
                try {
                   String var26;
                   if (v9.startsWith("[")) {
                      byte var10001 = 1;
                      byte var10000 = 2;
                      var10001 = 4;
                      byte var25 = 4;
                      var26 = "java/lang/Object";
                   } else {
                      var26 = v9;
                   }

                   var v13 = var26;
                   v14 = resolveTypeByName(param0, v13);
                   v14.incrementReferenceCount();
                } catch (DashOClassNotFoundException var18) {
                   handleMissingClass(var18);
                   continue;
                }

                var var24 = v10.getDescriptor().getValue();
                int v15 = v3.readInt(var22);
                BytecodeMethodModel v16;
                switch (v15) {
                   case 182:
                   case 184:
                      v16 = findFieldBySignature(v14, v11, var24);
                      break;
                   case 183:
                      v16 = findInheritedField(param0, v14, v11, var24);
                      break;
                   case 185:
                      v16 = findFieldByName(v14, v11, var24);
                      break;
                   case 186:
                      v16 = findMethodAsField(param0, (InvokeDynamicEntry2)var23);
                      break;
                   default:
                      StringBuilder var10002 = new StringBuilder();
                      byte var10004 = 10;
                      var10004 = 10;
                      byte var10003 = 20;
                      throw new RuntimeException(var10002.append("instruction = ").append(v15).toString());
                }

                if (v12) {
                   if (v16 == null) {
                      reportMissingMethod(param1, v14, v11, var24, false);
                   }
                } else {
                   int v17 = var21;
                   if (param0.isSerializable() && v16 == null) {
                      v16 = findFieldBySignature(v14, param1.computeOriginalName(), param1.getDescriptor().getValue());
                      if (v16 == null) {
                         continue;
                      }
                   }

                   applyFieldRule(param1, var23, v11, v14, var24, v16, v15 == 186 ? null : param2 -> param1.setInstruction(v17, param2));
                }
             }
          }
       } catch (DashOClassNotFoundException var19) {
          throw new DashOClassNotFoundException(var19, "; called from " + param1.getName());
       }
    }

    private static void applyFieldRule(@NonNull BytecodeMethodModel param0, RefConstant param1, String param2, ClassInfo param3, String param4, BytecodeMethodModel param5, Consumer<MethodRefEntry> param6) throws DashOException {
        if (param5 == null) {
            DashoCommandRuntime.reportMissingMethod(param0, param3, param2, param4, projectContext.isFieldAccessRewritten());
            return;
        }
        ClassInfo v7 = classRepository.findClassByType(KOTLIN_METADATA_CLASS);
        if (param1 instanceof MethodrefConstant && v7 != null && v7.isInterface()) {
            if (classRepository.containsClass(v7)) {
                DashoCommandRuntime.checkFieldRule(v7, param5);
            }
            v7 = param3;
            BytecodeMethodModel v8 = new BytecodeMethodModel(param5.getSize(), param5.getReturnType(), param5.getDescriptor());
            GroupedResourceEntry v9 = param5.getStackMapTable();
            if (v9 != null) {
                v9 = DashoCommandRuntime.resolveSuperMethod(v9, param3);
            }
            v8.setStackMapTable(v9);
            v8.setSyntheticImplementation(true);
            v8.setExceptionTable(param5.getExceptionTable());
            v7.addField(v8);
            param5 = v8;
        }
        if (param6 != null) {
            param6.accept(new MethodRefEntry(param3, param5));
        }
        if (!classRepository.containsClass(param3)) return;
        DashoCommandRuntime.checkFieldRule(param3, param5);
    }

    private static void applyMethodRule(BytecodeMethodModel param0, MemberRefConstant2 param1, Consumer<MethodRefEntry> param2) throws DashOException {
        String v8;
        if (!(param1 instanceof MethodrefConstant)) {
            return;
        }
        MethodrefConstant v3 = (MethodrefConstant)param1;
        ClassName v4 = new ClassName(v3.getClassName());
        ClassInfo v5 = DashoCommandRuntime.resolveType(classRepository.findClassByType(KOTLIN_METADATA_CLASS), v4);
        if (v5 == null) {
            return;
        }
        NameAndTypeConstant v6 = v3.getNameAndType();
        String v7 = v6.getKey();
        BytecodeMethodModel v9 = DashoCommandRuntime.findFieldBySignature(v5, v7, v8 = v6.getDisplayName());
        if (v9 == null || !v9.isReferenced()) {
            DashoCommandRuntime.applyFieldRule(param0, v3, v7, v5, v8, v9, param2);
        }
    }

    private static void processMemberRules(BytecodeMethodModel param0, ProgramMember param1) throws com.preemptive.exception.DashOException {
       if (!param1.isProcessed()) {
          param1.markProcessed();
          var v2 = param1.getAnnotations();
          applyClassRules(param0, param1, v2);
          if (!v2.isVisited()) {
             v2.clearVisited();
             var v3 = v2.getPool();
             var v4 = v3.getReference();
             applyMethodRule(param0, v4, v3::setReference);

             for (var v8 : v2.getEntries()) {
                if (v8 instanceof DynamicConstantEntry) {
                   processMemberRules(param0, (DynamicConstantEntry)v8);
                } else if (v8 instanceof ClassConstant2) {
                   var var13 = (ClassConstant2)v8;
                   var var14 = var13.isArrayType() ? new ClassName(TypeDescriptorScanner.extractClassName(var13.getElementTypeName())) : var13.toClassRef();
                   var var15 = resolveType(classRepository.findClassByType(KOTLIN_METADATA_CLASS), var14);
                   if (var15 != null) {
                      var15.incrementReferenceCount();
                   }
                } else if (v8 instanceof MemberRefItem) {
                   var var12 = (MemberRefItem)v8;
                   applyMethodRule(param0, var12.getReference(), var12::setReference);
                } else if (v8 instanceof MethodTypeConstant) {
                   var v9 = (MethodTypeConstant)v8;

                   for (var v11 : TypeDescriptorScanner.getDescriptors(v9.getDescriptor())) {
                      resolveType(classRepository.findClassByType(KOTLIN_METADATA_CLASS), new ClassName(v11));
                   }
                }
             }
          }
       }
    }

    @Nullable
    private static ClassInfo resolveType(@NonNull ClassInfo param0, @NonNull ClassName param1) throws DashOException {
        ClassInfo classInfo;
        try {
            ClassInfo v2 = DashoCommandRuntime.resolveTypeByName(param0, param1.getInternalName());
            classInfo = classRepository.containsClass(v2) ? v2 : null;
        }
        catch (DashOClassNotFoundException v2) {
            DashoCommandRuntime.handleMissingClass(v2);
            return null;
        }
        return classInfo;
    }

    private static ClassInfo resolveTypeByName(@NonNull ClassInfo param0, @NonNull String param1) throws DashOException {
        String v2 = DashOClassPool.toResourceName(param1);
        if (param0 != null && param0.getClassId() > 0 && param0.getOriginalName().equals(v2)) {
            return param0;
        }
        return classRepository.findClassWithFlags(v2, param0 == null ? 0 : param0.getClassId());
    }

    private static void applyClassRules(BytecodeMethodModel param0, ProgramMember param1, ReferenceEntryTable param2) throws DashOException {
        MemberRefItem v3 = param2.getPool();
        MemberRefConstant2 v4 = v3.getReference();
        if (!(v4 instanceof MethodrefConstant)) {
            return;
        }
        NameAndTypeConstant v5 = param1.getNameAndType();
        MethodrefConstant v6 = (MethodrefConstant)v4;
        String v7 = v6.getClassName();
        NameAndTypeConstant v8 = v6.getNameAndType();
        String v9 = v8.getKey();
        String v10 = v8.getDisplayName();
        String v11 = v7 + "." + v9 + v10;
        MemberInstrumentationVisitor v12 = bootstrapVisitors.get(v11);
        if (v12 != null) {
            v12.visit(param0, param1, param2, v5);
            return;
        }
        DashoCommandRuntime.addExcludedClasses(v5.getDescriptor());
    }

    private static ClassName buildMethodDescriptor(int param0, NameAndTypeConstant param1, ConstantPoolItem[] param2) {
        Set<String> v32;
        if (param0 == 2) {
            v32 = TypeDescriptorScanner.getDescriptors(param1.getDisplayName());
            if (v32.isEmpty()) {
                return null;
            }
        } else {
            ConstantPoolItem var33 = param2[param0 - 3];
            if (var33 instanceof ClassConstant2) {
                ClassConstant2 v4 = (ClassConstant2)var33;
                return v4.toClassRef();
            }
            return null;
        }
        if (v32.size() <= 1) {
            return new ClassName(v32.iterator().next());
        }
        throw new DashOError("Expected to find a single class name but found more than one.");
    }

    private static void reportMissingMethod(@NonNull BytecodeMethodModel param0, @NonNull ClassInfo param1, @NonNull String param2, @NonNull String param3, boolean param4) throws DashOException {
        String v5 = "Required Method Not Found: " + param0.getName() + " call to method " + param2 + "(" + TypeSignatureFormatter.getParameterTypes(param3) + ") in " + (param1.isInterface() ? "interface " : "class ") + param1.getSimpleName();
        if (!param4) {
            throw new DashOException(v5);
        }
        logger.printMessage(new UnsupportedFormatException(v5));
    }

    private static void handleMissingField(DashOFieldNotFoundException param0) throws DashOFieldNotFoundException {
        if (projectContext.isFieldAccessRewritten()) {
            LogDispatcher.getInstance().addListener(new UnsupportedFormatException(param0.getMessage()));
            return;
        }
        throw new DashOFieldNotFoundException(param0);
    }

    private static void handleMissingClass(DashOClassNotFoundException param0) throws DashOClassNotFoundException {
        DashoCommandRuntime.handleMissingClassWithContext(null, param0);
    }

    private static void handleMissingClassWithContext(String param0, DashOClassNotFoundException param1) throws DashOClassNotFoundException {
        DashoCommandRuntime.reportMissingClass(param0, param1, null);
    }

    private static void handleMissingClassAtPath(DashOClassNotFoundException param0, String param1) throws DashOClassNotFoundException {
        DashoCommandRuntime.reportMissingClass(null, param0, param1);
    }

    private static void reportMissingClass(String param0, DashOClassNotFoundException param1, String param2) throws DashOClassNotFoundException {
        DashOClassNotFoundException dashOClassNotFoundException;
        if (projectContext.isClassAccessRewritten()) {
            ClassName v3 = param1.getClassReference();
            LogDispatcher.getInstance().addListener(new TypeNotFoundException(param0, v3, param2));
            return;
        }
        throw new DashOClassNotFoundException(param1, param2 == null ? "" : "; used by " + param2);
    }

    private static BytecodeMethodModel findFieldBySignature(ClassInfo param0, String param1, String param2) throws DashOException {
        ClassInfo v3 = param0;
        while (true) {
            ClassName v5 = null;
            block5: {
                BytecodeMethodModel v4;
                block4: {
                    if ((v4 = DashoCommandRuntime.findField(v3, param0, param1, param2)) != null) break block4;
                    v5 = v3.getSuperClassRef();
                    if (v5 == null) {
                        return DashoCommandRuntime.resolveFieldReference(param0, param1, param2);
                    }
                    break block5;
                }
                return v4;
            }
            try {
                v3 = classRepository.findClassWithFlags(v5.getInternalName(), param0.getClassId());
            }
            catch (DashOClassNotFoundException v6) {
                throw new DashOClassNotFoundException(v6, "; super class of " + v3.getSimpleName());
            }
        }
    }

    private static BytecodeMethodModel findFieldByName(ClassInfo param0, String param1, String param2) throws DashOException {
        BytecodeMethodModel v3 = DashoCommandRuntime.findField(param0, param0, param1, param2);
        if (v3 == null) {
            v3 = DashoCommandRuntime.resolveFieldReference(param0, param1, param2);
        }
        if (v3 != null) return v3;
        return DashoCommandRuntime.createSyntheticField(param1, param2);
    }

    private static BytecodeMethodModel createSyntheticField(String param0, String param1) {
        try {
            ClassInfo v2 = classRepository.findClass("java/lang/Object");
            return DashoCommandRuntime.findField(v2, v2, param0, param1);
        }
        catch (DashOException dashOException) {
            return null;
        }
    }

    private static BytecodeMethodModel findInheritedField(ClassInfo param0, ClassInfo param1, String param2, String param3) throws DashOException {
        BytecodeMethodModel v4 = DashoCommandRuntime.findFieldBySignature(param1, param2, param3);
        if (v4 == null || !param0.isSuper() || classRepository.findClassByType(KOTLIN_METADATA_CLASS) != param0.getSuperClass(classRepository) || v4.isEmpty()) return v4;
        v4 = null;
        ClassInfo v5 = param0;
        while (v4 == null && v5 != null) {
            if ((v5 = v5.getSuperClass(classRepository)) == null) continue;
            v4 = DashoCommandRuntime.findField(v5, param1, param2, param3);
        }
        return v4;
    }

    private static BytecodeMethodModel findMethodAsField(ClassInfo param0, InvokeDynamicEntry2 param1) throws DashOException {
        ReferenceEntryTable v2 = param1.getAnnotations();
        ConstantPoolItem[] v3 = v2.getEntries();
        int v4 = v3.length;
        int v5 = 0;
        while (true) {
            if (v5 < v4) {
                MemberRefItem v7;
                ConstantPoolItem v6 = v3[v5];
                if (v6 instanceof MemberRefItem && (v7 = (MemberRefItem)v6).getTag() <= 9 && v7.getTag() >= 5) {
                    MemberRefConstant2 v8 = v7.getReference();
                    String v9 = v8.getClassName();
                    NameAndTypeConstant v10 = v8.getNameAndType();
                    ClassInfo v11 = DashoCommandRuntime.resolveTypeByName(param0, v9);
                    return v11.findField(v10.getKey(), v10.getDisplayName());
                }
            } else {
                return null;
            }
            ++v5;
        }
    }

    public static ProductInfo getProductInfo() {
        return productInfo;
    }

    private static void startPhase() throws DashOException {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.RENAMING);
        if (projectContext.isMultiDexEnabled()) {
            if (logger.isVerboseEnabled()) {
                logger.println();
                logger.println("Renaming...");
            }
            DashoCommandRuntime.initializeClassPool();
            classRepository.markDirty();
            RenameEngine v0 = new RenameEngine(logger, DashoCommandRuntime.getLicenseValidator(), projectContext, classRepository.getOutputOptions(), classRepository.getInputOptions());
            try {
                DashOClassPool dashOClassPool = classRepository;
                v0.sortClassesInRenameOrder(dashOClassPool, dashOClassPool.getExcludedClasses());
            }
            finally {
                v0.resetRenameState();
            }
            DashoCommandRuntime.applyInstrumentation();
            for (ClassInfo v2 : classRepository.getAllClassNames()) {
                v2.refreshSignatureFields();
            }
        } else {
            DashoCommandRuntime.applyInstrumentation();
        }
        new MemberNameExpander(classRepository, projectContext.isClassAccessRewritten()).clearCache(classRepository);
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.RENAMING);
    }

    public static void runTransforms() throws com.preemptive.exception.DashOException {
       int v0 = classRepository.getClassesByName().size();
       if (logger.isVerboseEnabled()) {
          logger.println("[MRJAR] Processing retained versioned classes for " + v0 + " base classes");
       }

       int v1 = 0;
       int v2 = 0;

       for (var v4 : classRepository.getClassesByName().entrySet()) {
          var v5 = (String)v4.getKey();
          var v6 = classRepository.getClassByName(v5);
          if (logger.isVerboseEnabled()) {
             logger.println("[MRJAR] Checking base class: " + v5 + " (found=" + (v6 != null) + ", tagged=" + (v6 != null ? v6.isReferenced() : "N/A") + ")");
          }

          if (v6 != null && v6.isReferenced()) {
              for (ClassInfo var17 : ((Map<Integer, ClassInfo>)v4.getValue()).values()) {
                var17.incrementReferenceCount();
                v1++;
                if (logger.isVerboseEnabled()) {
                   logger.println("[MRJAR] Retained versioned class: " + v5 + " v" + var17.getClassId());
                }
             }
          } else if (v6 == null) {
             var v7 = getOuterClassName(v5);
             var v8 = v7 != null ? classRepository.getClassByName(v7) : null;
             if (v8 != null && v8.isReferenced()) {
                 for (ClassInfo v10 : ((Map<Integer, ClassInfo>)v4.getValue()).values()) {
                   v10.incrementReferenceCount();
                   v1++;
                   if (logger.isVerboseEnabled()) {
                      logger.println("[MRJAR] Retained version-only class: " + v5 + " v" + v10.getClassId() + " (outer=" + v7 + " is tagged)");
                   }
                }
             } else {
                v2 += ((Map)v4.getValue()).size();
                if (logger.isVerboseEnabled()) {
                   logger.println("[MRJAR] Skipping version-only class: " + v5 + " (no tagged outer class found)");
                }
             }
          } else {
             v2 += ((Map)v4.getValue()).size();
             if (logger.isVerboseEnabled()) {
                logger.println("[MRJAR] Skipping versioned classes for: " + v5 + " (base not tagged)");
             }
          }
       }

       classRepository.clear();

       for (var var12 : classRepository.getClassesByName().values()) {
          for (var var14 : var12.values()) {
             if (var14.isReferenced()) {
                for (var var18 : var14.getFields()) {
                   checkFieldRule(var14, var18);
                }
             }
          }
       }

       if (logger.isVerboseEnabled()) {
          logger.println("[MRJAR] Retained " + v1 + " versioned classes, skipped " + v2);
       }
    }

    private static String getOuterClassName(String param0) {
        int v1 = param0.lastIndexOf(36);
        if (v1 <= 0) return null;
        String string = param0.substring(0, v1);
        return string;
    }

    private static void applyInstrumentation() throws com.preemptive.exception.DashOException {
       if (logger.isVerboseEnabled()) {
          logger.println("[MRJAR RENAME] Starting rename propagation for " + classRepository.getClassesByName().size() + " base classes");
       }

       int v0 = 0;
       int v1 = 0;

       for (var v3 : classRepository.getClassesByName().entrySet()) {
          var v4 = (String)v3.getKey();
          var v5 = classRepository.getClassByName(v4);
          if (v5 == null) {
             v1 += ((Map)v3.getValue()).size();
             if (logger.isVerboseEnabled()) {
                logger.println("[MRJAR RENAME] SKIP: Base class not found: " + v4);
             }
          } else if (v5.isLibrary()) {
             if (logger.isVerboseEnabled()) {
                logger.println("[MRJAR RENAME] SKIP: Version-only pseudo-base (no propagation needed): " + v4);
             }
          } else {
              for (ClassInfo v7 : ((Map<Integer, ClassInfo>)v3.getValue()).values()) {
                 int v8 = v7.getClassId();
                if (v5.getRenamedName() != null) {
                   if (v7.getRenamedName() != null && !v7.getRenamedName().equals(v5.getRenamedName())) {
                      v7.setInternalName(null);
                   }

                   v7.setInternalName(v5.getRenamedName());
                   if (logger.isVerboseEnabled()) {
                      logger.println("[MRJAR RENAME] Class rename: " + v4 + " v" + v8 + " -> " + v5.getRenamedName());
                   }

                   v0++;
                }

                for (var v10 : v7.getFields()) {
                   var v11 = findFieldInClass(v5, v10.getOriginalName(), v10.getDescriptorText());
                   if (v11 != null && v11.getRenamedName() != null && v10.isRenamed()) {
                      v10.setInternalName(v11.getRenamedName());
                   }
                }

                for (var var13 : v7.getMethods()) {
                   var var14 = findMethodInClass(v5, var13.getOriginalName(), var13.getDescriptorText());
                   if (var14 != null && var14.getRenamedName() != null && var13.isRenamed()) {
                      var13.setInternalName(var14.getRenamedName());
                   }
                }
             }
          }
       }

       if (logger.isVerboseEnabled()) {
          logger.println("[MRJAR RENAME] Summary: Renamed " + v0 + " versioned classes, skipped " + v1);
       }
    }

    private static BytecodeMethodModel findFieldInClass(ClassInfo param0, String param1, String param2) {
        for (BytecodeMethodModel v4 : param0.getFields()) {
            if (!v4.getOriginalName().equals(param1) || !v4.getDescriptorText().equals(param2)) continue;
            return v4;
        }
        return null;
    }

    private static BytecodeFieldModel findMethodInClass(ClassInfo param0, String param1, String param2) {
        BytecodeFieldModel v4;
        Iterator<BytecodeFieldModel> v3 = param0.getMethods().iterator();
        do {
            if (v3.hasNext()) continue;
            return null;
        } while (!(v4 = v3.next()).getOriginalName().equals(param1) || !v4.getDescriptorText().equals(param2));
        return v4;
    }

    private static void initializeClassPool() {
        ClassInfo v0;
        if (classRepository.containsClassForType(KOTLIN_METADATA_CLASS) && (v0 = classRepository.findClassByType(KOTLIN_METADATA_CLASS)) != null) {
            for (var v2 : v0.getFields()) {
                v2.clearRenames();
            }
        }
        if ((v0 = classRepository.findClassByType(KOTLIN_LAZY_CLASS)) != null) {
            Iterator<ClassInfo> v2;
            Set<ClassInfo> v1 = classRepository.getEntryPointNames();
            v2 = v1.iterator();
            while (v2.hasNext()) {
                BytecodeFieldModel v4;
                ClassInfo v3 = (ClassInfo)v2.next();
                if (!v3.hasSameMembers(v0) || (v4 = v3.findMethodByName("_value")) == null) continue;
                v4.clearRenames();
            }
        }
    }

    public static void applyRules(List<TargetCondition> param0) throws com.preemptive.exception.DashOException {
       for (var v2 : projectContext.getNamingExclusionEntries()) {
          addLibraryRules(param0, v2);
       }

       collectRuleActions(param0, projectContext.getIncludePatternEntries(), projectContext);

       for (var var8 : projectContext.getMappingExclusionEntries()) {
          var v3 = var8.getName();
          var v4 = var8.getAnnotations();
          var v5 = var8.getRuleKind().getAttributeNames();
          if (v3.length() == 0) {
             throw new DashOError("Blank class name for " + var8.getType() + " is not supported");
          }

          boolean v6;
          if (var8.isRegex()) {
             v6 = classRepository.getInputOptions().containsEntry(new DashoCommandRuntime.EntryPointCollector(param0, var8), v3, v4, v5, true);
          } else {
             v6 = classRepository.getInputOptions().containsEntryIgnoreCase(new DashoCommandRuntime.EntryPointCollector(param0, var8), v3, v4, v5, true);
          }

          if (!v6) {
             throw new DashOError(
                v3
                   + ClassRuleFormatter.formatMethodSuffix(var8.getRuleKind().getSupertype())
                   + ClassRuleFormatter.formatClassSuffix(v4)
                   + " did not match any classes in the input path."
             );
          }
       }
    }

    private static void collectRuleActions(final List<TargetCondition> param0, List<ClassModel<?>> param1, ProjectConfig param2) throws DashOException {
        new ObfuscationVisitor(classRepository.getInputOptions(), param2){

            @Override
            public void collectClassRules(String param1, Set<PatternSpec> param2, boolean param3) throws DashOException {
                ClassInfo v4 = this.collectClassRulesFor(param1, param2, param3);
                if (v4 == null) return;
                if (!param3) return;
                v4.incrementReferenceCount();
                param0.add(new InclusionRule(v4, !param3, true, false));
                if (!param3) return;
                v4.clearRenames();
            }

            @Override
            public ClassInfo collectClassRulesFor(String param1, Set<PatternSpec> param2, boolean param3) throws DashOException {
                ClassInfo v4;
                try {
                    v4 = classRepository.findClass(param1);
                }
                catch (DashOError | DashOException v55) {
                    throw v55;
                }
                catch (Exception v53) {
                    throw new DashOError("Issue visiting class: " + param1, v53);
                }
                if (!v4.containsAllTypes(param2)) {
                    return null;
                }
                if (param3) {
                    v4.incrementReferenceCount();
                    v4.clearRenames();
                }
                return v4;
            }

            @Override
            public void applyClassRule(ClassInfo param1, BytecodeFieldModel param2) {
                DashoCommandRuntime.addFieldRule(param0, param1, param2, true, true);
            }

            @Override
            public void applyFieldRule(ClassInfo param1, BytecodeMethodModel param2) throws DashOException {
                DashoCommandRuntime.addMethodRule(param0, param1, param2, true, true);
            }
        }.visitAll(param1);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void applyGlobalOptions() throws com.preemptive.exception.DashOException {
       var v0 = projectContext.getExcludedMemberEntries();
       if (v0.size() > 0) {
          byte var10001 = 15;
          byte var10000 = 15;
          applyConstraint("Removal Exclude", v0, true);

          for (var v2 : classRepository.getPackages()) {
             var v3 = classRepository.getClassByName(v2);
             if (v3 == null || !v3.isReferenced()) {
                List<AbstractPatternRule<?>> v4 = AbstractPatternRule.filterTypes(
                   v0,
                   new PackageSummary(
                      ClassInfo.normalizeName(v2),
                      classRepository.getInputOptions().getEntryCount(v2),
                      classRepository.getInputOptions().getEntryNames(v2).toArray(new String[0])
                   ),
                   false
                );
                if (v4.size() > 0) {
                   boolean v5 = hasConstraint(v4);
                   if (v3 == null) {
                      try {
                         v3 = classRepository.findClass(v2);
                         if (v5) {
                            v3.incrementReferenceCount();
                         }
                      } catch (DashOClassNotFoundException var7) {
                         handleMissingClass(var7);
                      }
                   } else if (v5) {
                      v3.incrementReferenceCount();
                   }
                }
             }
          }
       }
    }

    public static void verifyClassSet() throws DashOException {
        Set<ClassInfo> v0 = classRepository.getAllClassNames();
        Iterator<ClassInfo> v1 = v0.iterator();
        block0: while (v1.hasNext()) {
            ClassInfo v2 = v1.next();
            List<ClassReference> v3 = v2.getAttributeList();
            Iterator<ClassReference> v4 = v3.iterator();
            while (true) {
                if (!v4.hasNext()) continue block0;
                ClassReference v5 = v4.next();
                ClassName v6 = v5.getOwnerClass();
                ClassInfo v7 = classRepository.findClassByType(v6);
                if (v7 == null) continue;
                v7.incrementReferenceCount();
            }
        }
        return;
    }

    private static boolean hasConstraint(@NonNull List<AbstractPatternRule<?>> param0) {
        for (AbstractPatternRule<?> v2 : param0) {
            BooleanOption v3 = v2.asBooleanOption();
            if (v3 == null || !v3.isOptionEnabled()) continue;
            return true;
        }
        return false;
    }

    public static void applyConstraint(@NonNull String param0, @NonNull List<? extends AbstractPatternRule<?>> param1, boolean param2) {
        Iterator<? extends AbstractPatternRule<?>> v3 = param1.iterator();
        while (true) {
            String v5 = null;
            if (v3.hasNext()) {
                AbstractPatternRule<?> v4 = v3.next();
                if (v4.asBooleanOption() != null && v4.asBooleanOption().isOptionEnabled() || !v4.isExcludedFromOptimization()) continue;
                v5 = ClassRuleFormatter.formatAmbiguousMessage(param0, v4);
                if (param2) {
                    throw new DashOError(v5);
                }
            } else {
                return;
            }
            logger.printMessage(new UnsupportedFormatException(v5));
        }
    }

    private static BeanInfo getBeanInfo(String param0) throws DashOException, ClassNotFoundException, IntrospectionException, MalformedURLException {
        List v1 = null;
        if (pluginLoader == null) {
            v1 = projectContext.getPendingEntries();
            URL[] v2 = new URL[v1.size()];
            int v3 = 0;
            Iterator v4 = v1.iterator();
            while (v4.hasNext()) {
                File v5 = (File)v4.next();
                v2[v3++] = v5.toURI().toURL();
            }
            pluginLoader = new URLClassLoader(v2);
            Introspector.flushCaches();
        }
        try {
            Class<?> v6 = pluginLoader.loadClass(param0);
            return Introspector.getBeanInfo(v6, Object.class);
        }
        catch (UnsupportedClassVersionError v2) {
            throw new DashOUnsupportedClassVersionError(param0, "to introspect bean", v2);
        }
    }

    private static void processClassBean(ClassInfo param0, boolean param1) throws DashOException {
        BytecodeMethodModel v3;
        if (param1) {
            param0.clearRenames();
        }
        Iterator<BytecodeMethodModel> v2 = param0.getFields().iterator();
        do {
            if (v2.hasNext()) continue;
            return;
        } while ((v3 = v2.next()).isEmpty() || v3.isStatic() || !DashoCommandRuntime.ensureMethodExists(param0, v3.computeOriginalName(), v3.getDescriptorText()));
        v3.clearRenames();
        DashoCommandRuntime.checkFieldRule(param0, v3);
    }

    public static void addMethodRule(List<TargetCondition> param0, ClassInfo param1, BytecodeMethodModel param2, boolean param3, boolean param4) throws DashOException {
        if (logger.isVerboseEnabled()) {
            logger.print("Entry method: ");
            logger.println(param2.getName());
        }
        param0.add(new MethodRefTableRow(param2, !param3, !param4));
        if (param3) {
            param1.clearRenames();
        }
        if (param4) {
            projectContext.addEntry(param1.getBinaryName(), param2.getOriginalName(), param2.getOwnerName());
            param2.clearRenames();
        }
        DashoCommandRuntime.checkFieldRule(param1, param2);
    }

    private static void addFieldRule(List<TargetCondition> param0, ClassInfo param1, BytecodeFieldModel param2, boolean param3, boolean param4) {
        if (logger.isVerboseEnabled()) {
            logger.print("Entry field: ");
            logger.print(param1.getSimpleName());
            logger.print('.');
            logger.println(param2.getOriginalName());
        }
        param0.add(new FieldRefTableRow(param2, !param3, !param4));
        if (param3) {
            param1.clearRenames();
        }
        if (param4) {
            param2.clearRenames();
        }
        param2.incrementReferenceCount();
        DashoCommandRuntime.addExcludedClasses(param2.getDescriptor());
    }

    public static void addConstructorRule(ClassInfo param0, int param1, boolean param2) throws DashOException {
        for (BytecodeMethodModel v4 : param0.getFields()) {
            if (!v4.hasFlag(param1)) continue;
            if (logger.isVerboseEnabled()) {
                logger.println("Following call tree for " + v4.getName());
            }
            if (param2) {
                v4.clearRenames();
                projectContext.addEntry(param0.getBinaryName(), v4.getOriginalName(), v4.getOwnerName());
            }
            DashoCommandRuntime.checkFieldRule(param0, v4);
        }

        for (BytecodeFieldModel var6 : param0.getMethods()) {
            if (!var6.hasFlag(param1)) continue;
            if (param2) {
                var6.clearRenames();
            }
            var6.incrementReferenceCount();
        }
    }

    public static void addInitializerRule(List<TargetCondition> param0, ClassInfo param1, int param2, boolean param3, boolean param4) throws DashOException {
        param0.add(new LibraryRule(param1, param2, !param3, !param4));
        if (param3 && param1.hasFlag(param2)) {
            param1.clearRenames();
        }
        DashoCommandRuntime.addConstructorRule(param1, param2, param4);
    }

    public static void markClassIncluded(ClassInfo param0, boolean param1, boolean param2) throws DashOException {
        if (logger.isVerboseEnabled()) {
            logger.print("Unconditionally including ");
            logger.println(param0.getSimpleName());
        }
        if (param1) {
            param0.clearRenames();
        }
        DashoCommandRuntime.addConstructorRule(param0, 0, param2);
        Iterator<BytecodeMethodModel> v3 = param0.getFields().iterator();
        while (v3.hasNext()) {
            BytecodeMethodModel v4 = v3.next();
            v4.setFramesComputed(true);
        }
        return;
    }

    private static void addLibraryRules(List<TargetCondition> param0, LibraryType param1) throws DashOException {
        Set<File> v2 = projectContext.getLibraryEntriesForType(param1);
        for (File v4 : v2) {
            DashoCommandRuntime.addLibraryFileRules(param0, param1, v4);
        }
    }

    private static void addLibraryFileRules(final List<TargetCondition> param0, LibraryType param1, File param2) throws DashOException {
        int v4;
        AbstractClassArchive v3 = classRepository.getInputOptions().addArchive(param2, projectContext);
        if (v3 == null) {
            return;
        }
        int n = v4 = projectContext.hasLibraryType(param1) ? 1 : 5;
        if (logger.isVerboseEnabled()) {
            logger.print("Loading all classes from ");
            logger.print(v3.toString());
            logger.print(" (");
            logger.print(Modifier.toString(v4));
            logger.println(')');
        }
        v3.acceptEntries(new ArchiveEntryVisitor(){

            @Override
            public void visitEntry(ClassFileSource param1) throws DashOException {
                String v2 = param1.getClassName();
                if (classRepository.hasClass(v2)) {
                    ClassInfo v3 = classRepository.getClassByName(v2);
                    if (v3 == null) {
                        v3 = classRepository.createRule(v2);
                    }
                    DashoCommandRuntime.addInitializerRule(param0, v3, v4, true, true);
                }
            }
        });
    }

    /*
     * Exception decompiling
     */
    public static void executeTransforms() throws DashOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [7[UNCONDITIONALDOLOOP]], but top level block is 13[SIMPLE_IF_TAKEN]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        // NOTE(deobf): control flow reconstructed; branch order approximated.
        UnusedMemberMode v0 = projectContext.getPlatformConfig();
        RenameMemberProcessor v1 = new RenameMemberProcessor(projectContext, classRepository, logger, new RenameMemberProcessor.RenameVisitor() {
            @Override
            public void memberVisited(ClassInfo param1, BytecodeMethodModel param2) throws DashOException {
                try {
                    DashoCommandRuntime.checkFieldRule(param1, param2);
                }
                catch (DashOException dashOException) {
                    // ignore malformed field rules, matching original behaviour
                }
            }
        });
        int previousCount;
        do {
            previousCount = referencedEntityCount();
            applyLibrarySettings(new ArrayList<>(classRepository.getSyntheticClasses()));
            applyGlobalChecks();
            switch (v0) {
                case UNUSED: {
                    for (ClassInfo v2 : classRepository.getAllClassNames()) {
                        for (BytecodeFieldModel v3 : v2.getMethods()) {
                            if (!v3.isPublic() || v3.isReferenced()) continue;
                            v3.incrementReferenceCount();
                        }
                    }
                    break;
                }
                case UNUSED_NON_PUBLIC: {
                    for (ClassInfo v4 : classRepository.getAllClassNames()) {
                        for (BytecodeFieldModel v5 : v4.getMethods()) {
                            if (v5.isReferenced()) continue;
                            v5.incrementReferenceCount();
                        }
                    }
                    break;
                }
                default:
                    break;
            }
            for (ClassInfo v6 : classRepository.getAllClassNames()) {
                processClassMethods(v6);
            }
            classRepository.initialize();
            classRepository.setLibraryMode(false, classRepository.getSortedClasses());
            v1.processAllClasses();
            checkControlFlow();
            initializeLicense(false);
            printSeparator();
            processExcludedNames();
        } while (referencedEntityCount() > previousCount || !instrumentedMembers.isEmpty() || !excludedClassNames.isEmpty());

        classRepository.setLibraryMode(true, classRepository.getClassNamesInOrder());
    }

    private static int referencedEntityCount() {
        int count = 0;
        for (ClassInfo type : classRepository.getSyntheticClasses()) {
            if (type.isReferenced()) { count++; }
            for (BytecodeMethodModel method : type.getFields()) {
                if (method.isReferenced()) { count++; }
            }
            for (BytecodeFieldModel field : type.getMethods()) {
                if (field.isReferenced()) { count++; }
            }
        }
        return count;
    }

    private static void checkControlFlow() throws DashOException {
        Stack<ClassInfo> v0 = classRepository.getScopeStack();
        if (projectContext.isPackageRenamingEnabled()) {
            v0.clear();
            return;
        } else {
            while (!v0.isEmpty()) {
                ClassInfo v1 = v0.pop();
                for (BytecodeMethodModel v3 : v1.getFields()) {
                    if (!SerializationMethodSpecs.matches(v3)) continue;
                    v3.clearRenames();
                    DashoCommandRuntime.checkFieldRule(v1, v3);
                }
            }
        }
    }

    public static void resetState() {
        instrumentedMembers.clear();
        removalNotes.clear();
        analysisNotes.clear();
        instrumentationEngine = null;
        excludedClassNames.clear();
        commandLineArgs = null;
        hierarchyProvider = null;
        if (classRepository != null) {
            classRepository.detectClasses();
            classRepository = null;
        }
        if (classFileLookup != null) {
            classFileLookup.close();
            classFileLookup = null;
        }
        Utf8Constant2.clearPool();
        ConstantPoolItem.clearCache();
        projectContext = null;
        SpringBeanRenameRegistry.reset();
        pluginLoader = null;
        ClassFileAttribute.updateLength();
        enabledExtensions.clear();
        BytecodeEmitter.clearLabels();
        ListenerRegistry.clearAll();
    }

    private static BytecodeMethodModel resolveFieldReference(ClassInfo param0, String param1, String param2) throws com.preemptive.exception.DashOException {
       var v3 = param0.getAttributeList();

       for (var v5 : v3) {
          var v6 = classRepository.loadClassByType(v5.getOwnerClass());

          for (var v8 : v6.getFields()) {
             if (v8.matchesNameAndDescriptor(param1, param2)) {
                if (v8.isSameMember(classRepository, param0, AbstractMemberInfo.MemberKind.ORIGINAL)) {
                   return v8;
                }

                logger.printMessage(new UnsupportedFormatException("Found " + param1 + " in " + KOTLIN_METADATA_CLASS.getSimpleName() + " but not accessible"));
             }
          }
       }

       for (var var11 : v3) {
          var var12 = var11.getResolvedClass();
          if (var12 == null) {
             var12 = classRepository.loadClassByType(var11.getOwnerClass());
          }

          var var13 = resolveFieldReference(var12, param1, param2);
          if (var13 != null) {
             return var13;
          }
       }

       var var10 = param0.getSuperClassRef();
       return var10 != null ? resolveFieldReference(classRepository.loadClassByType(var10), param1, param2) : null;
    }

    private static BytecodeFieldModel resolveMethodReference(ClassInfo param0, String param1, String param2) throws com.preemptive.exception.DashOException {
       var v3 = param0.getAttributeList();

       for (var v5 : v3) {
          var v6 = classRepository.loadClassByType(v5.getOwnerClass());
          var v7 = v6.findMethod(param1, param2, true);
          if (v7 != null) {
             if (v7.isSameMember(classRepository, param0, AbstractMemberInfo.MemberKind.ORIGINAL)) {
                return v7;
             }

             logger.printMessage(new UnsupportedFormatException("Found field " + param2 + " " + param1 + " in " + KOTLIN_METADATA_CLASS.getSimpleName() + " but not accessible"));
          }
       }

       for (var var10 : v3) {
          var var11 = classRepository.loadClassByType(var10.getOwnerClass());
          var var12 = resolveMethodReference(var11, param1, param2);
          if (var12 != null) {
             return var12;
          }
       }

       var var9 = param0.getSuperClassRef();
       return var9 != null ? resolveMethodReference(classRepository.loadClassByType(var9), param1, param2) : null;
    }

    private static void skipInstrumentationField(BytecodeMethodModel param0, String param1, String param2) {
        if (param0.getName().contains("com.preemptive.instrumentation.impl")) {
            return;
        }
        TypeAndNameKey v3 = new TypeAndNameKey(param0, param1.replace('/', '.') + "." + param2 + "()");
        if (analysisNotes.contains(v3)) return;
        analysisNotes.add(v3);
        if (!logger.isVerboseEnabled()) return;
        logger.printMessage(new InvalidInputException(v3.toString()));
    }

    private static void addExcludedMember(ClassInfo param0, BytecodeMethodModel param1, String param2, String param3, int param4) throws DashOException {
        ReflectionUse v5 = new ReflectionUse(param1, param2.replace('/', '.') + "." + param3 + "()");
        if (instrumentationEngine != null) {
            ConstantOperandScanner v6 = param1.getMethodRef();
            instrumentationEngine.collectNames(v5, param0.getInnerClassTable(), v6, v6.buffer.get(param4));
        }
        if (param0.getBinaryName().startsWith("com/preemptive/instrumentation/impl")) {
            return;
        }
        if (removalNotes.contains(v5)) return;
        removalNotes.add(v5);
        if (!logger.isVerboseEnabled()) return;
        logger.printMessage(new InvalidInputException(v5.toString()));
    }

    private static void addInstrumentedMember(ClassInfo param0, BytecodeMethodModel param1, String param2, String param3, int param4) throws DashOException {
        boolean v5 = param1.ownerClass.isBeforeJava5();
        if (v5 && param1.computeOriginalName().equals("class$")) {
            return;
        }
        if (param2.equals("java/util/ResourceBundle") && param3.startsWith("getBundle")) {
            DashoCommandRuntime.addExcludedMember(param0, param1, param2, param3, param4);
            return;
        }
        if (!param2.equals("javax/swing/UIManager") || !param3.equals("installLookAndFeel") && !param3.equals("setLookAndFeel")) {
            if (v5 && param3.equals("class$")) {
                DashoCommandRuntime.addExcludedMember(param0, param1, param2, param3, param4);
                return;
            }
            boolean v6 = JvmNameConstants.isJavaLangClass(param2);
            if (v6 && (param3.equals("forName") || param3.equals("newInstance"))) {
                DashoCommandRuntime.addExcludedMember(param0, param1, param2, param3, param4);
                return;
            }
            if (v6 && instrumentedMethodNames.contains(param3)) {
                DashoCommandRuntime.skipInstrumentationField(param1, param2, param3);
                return;
            }
            if (!(param3.equals("getName") && (param2.equals("java/lang/reflect/Method") || param2.equals("java/lang/reflect/Field") || param2.equals("java/lang/reflect/Constructor") || param2.equals("java/lang/reflect/Member")))) {
                return;
            }
            DashoCommandRuntime.skipInstrumentationField(param1, param2, param3);
            return;
        }
        DashoCommandRuntime.addExcludedMember(param0, param1, param2, param3, param4);
    }

    private static void registerErrorQueue() throws DashOException {
        LogDispatcher.getInstance().setPrintStream(logger);
        new LegacyFeatureChecker(projectContext, logger).checkLegacyFeatures();
        boolean v0 = Boolean.parseBoolean(projectContext.getProperty(Project.SUPPRESS_OUT_OF_DATE_WARNING_PROPERTY));
        if (!v0) {
            if (productInfo.isBuildExpired()) {
                logger.printMessage(new UnsupportedFormatException("Your protection is out of date.  Learn more at https://www.preemptive.com/keep-your-protection-up-to-date. Upgrade at https://www.preemptive.com/products/dasho/downloads."));
            } else if (UserPreferences.isUpdateAvailable(productInfo.getFullVersionNumber())) {
                InvalidInputException invalidInputException;
                String v1 = HtmlTextUtils.collapseSpaces(HtmlTextUtils.linkToPlainText(UserPreferences.getUpdateMessage(productInfo.getFullVersionNumber())));
                invalidInputException = new InvalidInputException(v1 != null ? v1 : "A new version of DashO is available. Upgrade at https://www.preemptive.com/products/dasho/downloads.");
                logger.printMessage(invalidInputException);
            }
        }
        DashoCommandRuntime.validateInstrumentationSchema();
        if (projectContext.isMultiDexEnabled() && projectContext.isKeepSerializableEnabled() && projectContext.getMapFile() != null && projectContext.getReportFile() == null) {
            logger.printMessage(new UnsupportedFormatException("A renaming map has been provided, but not the string encryption map.  The decrypters will not match the ones created in a previous run."));
        }
        DashoCommandRuntime.applyPathChecks();
        DashoCommandRuntime.validateSchemaOptions();
        DashoCommandRuntime.applySourceFileChecks();
        boolean v1 = projectContext.isProjectLoaded();
        if (v1) {
            DashoCommandRuntime.applyTamperChecks();
            if (projectContext.isStringEncryptionEnabled() && "".equals(projectContext.getProperty("${ANDROID_BUILD_TOOLS_HOME:-}"))) {
                throw new DashOException("ANDROID_BUILD_TOOLS_HOME is not set.  This is required for zip align.");
            }
        }
        if (projectContext.getResourceDirectory() != null && !v1) {
            throw new DashOException("APK Output requires an APK as input.");
        }
        DashoCommandRuntime.validateEncryptionSettings();
        DashoCommandRuntime.validateControlFlowOptions();
        DashoCommandRuntime.validateOutputDirectory();
        DashoCommandRuntime.validateLibraryPaths();
        DashoCommandRuntime.validateRenameSettings();
        DashoCommandRuntime.validateControlFlowSettings();
    }

    private static void applyTamperChecks() throws DashOException {
        block5: {
            block4: {
                if (projectContext.getPathEntries().size() > 1) {
                    throw new DashOException("An APK cannot have additional inputs.");
                }
                if (projectContext.getResourceDirectory() != null) break block4;
                if (projectContext.isRenamingEnabled()) throw new DashOException("Only unmerged directory and APK output are supported for APK input.");
                if (projectContext.getLibraryDirectory() == null) break block5;
            }
            AndroidToolRunner v0 = new AndroidToolRunner(PlatformUtils.getInstance(), projectContext, logger, DashoInstallation.getInstance());
            v0.getSdkDirectory();
            return;
        }
        throw new DashOException("Only unmerged directory and APK output are supported for APK input.");
    }

    private static void applyPathChecks() throws DashOError {
        File v3;
        File v0 = projectContext.getJarFile();
        if (v0 != null) {
            if (v0.exists() && v0.isDirectory()) {
                throw new DashOError("Output is configured for a single jar. " + v0.getName() + " is a directory.  Please correct the output setting.");
            }
        } else {
            v0 = projectContext.getLibraryDirectory();
            if (v0 != null && v0.exists() && !v0.isDirectory()) {
                throw new DashOError("Output is configured for a directory.  " + v0.getName() + " is a file.  Please correct the output setting.");
            }
        }
        if (v0 == null) return;
        List<File> v1 = projectContext.getPathEntries();
        Iterator<File> v2 = v1.iterator();
        do {
            if (!v2.hasNext()) return;
        } while (!FileUtils.isSameOrChild(v3 = v2.next(), v0));
        throw new DashOError("The configured output '" + v0 + "' is contained within the configured input '" + v3 + ".'");
    }

    private static void applySourceFileChecks() throws DashOError {
        BuildContext v22 = null;
        boolean v1 = false;
        for (BuildContext v2 : projectContext.getUnregisteredClassEntries()) {
            v22 = v2;
            List<CheckLocationTypeAdapter> v3 = v2.getSourceFiles();
            if (v3 != null && !v3.isEmpty()) continue;
            v1 = true;
            break;
        }
        if (!v1) {
            return;
        }
        throw new DashOError("You must configure where to inject the the " + v22.getDisplayName() + ".");
    }

    private static void validateAndroidPath() throws DashOException {
        if (projectContext.isMappingDisabled() && projectContext.getPathMapConfig() == null) {
            throw new DashOError("This Android Mode project requires a '--pathMap'.");
        }
        if (!projectContext.isMappingDisabled() && "Android_Gradle".equals(System.getProperty("dasho_plugin"))) {
            throw new DashOException("You must use an Android Mode configuration file with the DashO Gradle Plugin for Android.");
        }
        if (projectContext.getPathMapConfig() == null || projectContext.isMappingDisabled()) {
            return;
        }
        throw new DashOException("Using a path map file is only allowed in Android Mode.");
    }

    private static void validateLibraryPaths() throws DashOException {
        List<File> v0 = projectContext.getPendingEntries();
        for (File v2 : v0) {
            if (!FileUtils.matchesFileName(v2, FileUtils.KOTLIN_PATTERN)) continue;
            TaskProgressReporter.reportError(Messages.KOTLIN_USED);
            break;
        }
    }

    private static void validateControlFlowSettings() throws DashOException {
        if (!projectContext.isMappingDisabled()) {
            return;
        }
        if (!projectContext.isNameMappingLoaded()) {
            return;
        }
        PluginVersion v0 = PluginVersion.current();
        if (v0 != null && v0.compareTo(PluginVersion.INSTANCE) >= 0) {
            return;
        }
        throw new DashOException(String.format("Resource Encryption is enabled but is not supported by version %s of the DashO Gradle Plugin for Android.", v0));
    }

    private static void validateRenameSettings() {
        if (!projectContext.isMappingDisabled()) {
            return;
        }
        Project v0 = projectContext.getProject();
        List<UnsupportedFormatException> v1 = v0.getAndroidModeWarnings();
        Iterator<UnsupportedFormatException> v2 = v1.iterator();
        while (v2.hasNext()) {
            UnsupportedFormatException v3 = v2.next();
            logger.printMessage(v3);
        }
        return;
    }

    private static void validateOutputDirectory() {
        File v0;
        if (projectContext.isOptimizationSafe() && !(v0 = new File(projectContext.getProjectName())).isDirectory()) {
            if (v0.getName().isEmpty()) {
                throw new DashOError("You must specify a JDK home directory.");
            }
        } else {
            return;
        }
        throw new DashOError(String.format("'%s' is not a valid JDK home directory.", v0));
    }

    private static void validateEncryptionSettings() {
        int v0;
        block5: {
            block4: {
                if (!projectContext.isRootCheckEnabled()) break block4;
                v0 = projectContext.getEmulatorCheckLevel();
                if (v0 < 1) {
                    throw new DashOError(String.format("Block splitting size, configured to %d, cannot be smaller than %d.", v0, 1));
                }
                if (v0 > Short.MAX_VALUE) break block5;
            }
            return;
        }
        throw new DashOError(String.format("Block splitting size,configured to %d, cannot be larger than %d.", v0, Short.MAX_VALUE));
    }

    private static void validateControlFlowOptions() {
        if (projectContext.isLicensingEnabled() && !projectContext.isTamperCheckEnabled() && !projectContext.isDebugCheckEnabled() && !projectContext.isRootCheckEnabled()) {
            throw new DashOError("Control flow is enabled, but all types of control flow are disabled.");
        }
    }

    private static void validateSchemaOptions() {
        DecrypterTypeModel watermarkConfig = projectContext.getWatermarkConfig();
        projectContext.clearAnnotations();
        if (projectContext.isKeepSerializableEnabled() && watermarkConfig.isInterface()) {
            try {
                Pattern.compile(watermarkConfig.getName());
            }
            catch (PatternSyntaxException v1) {
                throw new DashOError("Invalid Regular Expression used in String Encryption: '" + watermarkConfig.getName() + "' : " + v1.getDescription(), v1);
            }
        }
        List<TextAndEscape> v0 = projectContext.getLibraryEntries();
        Iterator v1 = v0.iterator();
        while (v1.hasNext()) {
            TextAndEscape v2 = (TextAndEscape)v1.next();
            try {
                String v3 = v2.escapeSource();
                if (!StringUtils.isNumeric(v3)) {
                    Pattern.compile(v3);
                }
                Pattern.compile(v2.getEscapedText());
            }
            catch (PatternSyntaxException v3) {
                throw new DashOError("Invalid Regular Expression used in Removal: '" + v3.getPattern() + "' : " + v3.getDescription(), v3);
            }
        }
    }

    private static void validateInstrumentationSchema() throws DashOError {
        if (projectContext.isAssertionEnabled()) {
            throw new DashOError("Invalid Schema Use: <instrumentation> must only exist under the <injection> section.");
        }
    }

    public static void initializeAndroidSupport(String param0, LogPrintStream param1) throws IOException {
        if (param0 == null) return;
        if (!"android".equalsIgnoreCase(System.getProperty(Project.CREATE_DEFAULT_DOX_OPTION, "none"))) return;
        File v2 = new File(param0);
        PluginVersion v3 = PluginVersion.current();
        boolean v4 = v3 != null && v3.compareTo(PluginVersion.INSTANCE) >= 0;
        if (v2.exists()) return;
        Project v5 = new Project(v2);
        v5.setSeInputSeOutput();
        v5.setOptionForBoolean6(v4);
        v5.setProperty();
        param1.println("Created new Android Mode project: " + v2.getName());
    }

    private static /* synthetic */ void accessApplyFieldRule(BytecodeMethodModel param0, int param1, MethodRefEntry param2) {
        param0.setInstruction(param1, param2);
    }

    private static /* synthetic */ boolean accessTestMember(ClassReference param0) {
        ClassName v1 = param0.getOwnerClass();
        return classRepository.containsClassForType(v1) && !classRepository.hasClassForType(v1);
    }

    public static /* synthetic */ void accessReportClassPathError(DashOClassNotFoundException param0, String param1) throws DashOClassNotFoundException {
        DashoCommandRuntime.handleMissingClassAtPath(param0, param1);
    }

    public static /* synthetic */ void accessProcessClass(ClassInfo param0, boolean param1) throws DashOException {
        DashoCommandRuntime.processClassBean(param0, param1);
    }

    public static /* synthetic */ BeanInfo accessGetBeanInfo(String param0) throws DashOException, ClassNotFoundException, IntrospectionException, MalformedURLException {
        return DashoCommandRuntime.getBeanInfo(param0);
    }

    public static /* synthetic */ void accessCollectRules(List param0, List param1, ProjectConfig param2) throws DashOException {
        DashoCommandRuntime.collectRuleActions(param0, param1, param2);
    }

    static {
        KOTLIN_METADATA_CLASS = new ClassName("kotlin.Metadata");
        KOTLIN_LAZY_CLASS = new ClassName("kotlin.Lazy");
        REMOVING_PREFIX = "Removing ";
        ANALYZING_PREFIX = "Analyzing ";
        FOR_NAME_METHOD = "forName";
        CLASS_LITERAL_PREFIX = "class$";
        RESOURCE_BUNDLE_CLASS = "java/util/ResourceBundle";
        GET_BUNDLE_METHOD = "getBundle";
        UI_MANAGER_CLASS = "javax/swing/UIManager";
        INSTALL_LOOK_AND_FEEL_METHOD = "installLookAndFeel";
        SET_LOOK_AND_FEEL_METHOD = "setLookAndFeel";
        REFLECT_METHOD_CLASS = "java/lang/reflect/Method";
        REFLECT_FIELD_CLASS = "java/lang/reflect/Field";
        REFLECT_CONSTRUCTOR_CLASS = "java/lang/reflect/Constructor";
        REFLECT_MEMBER_CLASS = "java/lang/reflect/Member";
        GET_NAME_METHOD = "getName";
        OUT_OF_DATE_MESSAGE = "Your protection is out of date.  Learn more at https://www.preemptive.com/keep-your-protection-up-to-date. Upgrade at https://www.preemptive.com/products/dasho/downloads.";
        UPDATE_AVAILABLE_MESSAGE = "A new version of DashO is available. Upgrade at https://www.preemptive.com/products/dasho/downloads.";
        ListenerRegistry.register(param0 -> {
            licenseState = null;
        }, ArchiveEntryType.TEXT);
        instrumentedMembers = new HashSet<BytecodeMethodModel>();
        excludedClassNames = new HashSet<String>();
        removalNotes = new ArrayList<ReflectionUse>();
        analysisNotes = new ArrayList<TypeAndNameKey>();
        enabledExtensions = new HashSet<ClassAccessRecord>();
        defaultRuleVisitor = new MemberInstrumentationVisitor(){

            @Override
            public void visit(BytecodeMethodModel param1, ProgramMember param2, ReferenceEntryTable param3, NameAndTypeConstant param4) {
            }
        };
        Map<String, MemberInstrumentationVisitor> v0 = new HashMap<String, MemberInstrumentationVisitor>();
        v0.put("java/lang/invoke/ConstantBootstraps.arrayVarHandle(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/invoke/VarHandle;", defaultRuleVisitor);
        v0.put("java/lang/invoke/ConstantBootstraps.enumConstant(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Enum;", new ConditionalVisitor(2, 2, true, false));
        v0.put("java/lang/invoke/ConstantBootstraps.fieldVarHandle(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/invoke/VarHandle;", new ConditionalVisitor(4, 3, false, true));
        v0.put("java/lang/invoke/ConstantBootstraps.getStaticFinal(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;", new ConditionalVisitor(2, 2, true, true));
        v0.put("java/lang/invoke/ConstantBootstraps.getStaticFinal(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/Object;", new ConditionalVisitor(2, 3, true, true));
        v0.put("java/lang/invoke/ConstantBootstraps.invoke(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;Ljava/lang/invoke/MethodHandle;[Ljava/lang/Object;)Ljava/lang/Object;", new AccessorVisitor());
        v0.put("java/lang/invoke/ConstantBootstraps.nullConstant(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;", new AccessorVisitor());
        v0.put("java/lang/invoke/ConstantBootstraps.primitiveClass(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Class;", defaultRuleVisitor);
        v0.put("java/lang/invoke/ConstantBootstraps.staticFieldVarHandle(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/invoke/VarHandle;", new ConditionalVisitor(4, 3, true, true));
        v0.put("java/lang/invoke/LambdaMetafactory.metafactory(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;", new MethodNameMangler());
        v0.put("java/lang/invoke/LambdaMetafactory.altMetafactory(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;", new MethodNameMangler());
        v0.put("java/lang/invoke/StringConcatFactory.makeConcat(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;", defaultRuleVisitor);
        v0.put("java/lang/invoke/StringConcatFactory.makeConcatWithConstants(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;", defaultRuleVisitor);
        bootstrapVisitors = Collections.unmodifiableMap(v0);
        pluginLoader = null;
        HashSet<String> v1 = new HashSet<String>();
        v1.add("getCanonicalName");
        v1.add("getDeclaredField");
        v1.add("getDeclaredMethod");
        v1.add("getField");
        v1.add("getMethod");
        v1.add("getName");
        v1.add("getResource");
        v1.add("getResourceAsStream");
        v1.add("getSimpleName");
        instrumentedMethodNames = Collections.unmodifiableSet(v1);
    }

    private static class EntryPointCollector implements ClassRefVisitor {
       private final List<TargetCondition> entryClasses;
       private final ObfuscationEntry projectOptions;

       public EntryPointCollector(List<TargetCondition> param1, ObfuscationEntry param2) {
          this.entryClasses = param1;
          this.projectOptions = param2;
       }

       @Override
       public void collectEntryClass(ClassName param1, boolean param2) throws com.preemptive.exception.DashOException {
          if (DashoCommandRuntime.classRepository.containsClassForType(param1)) {
             this.processEntryClass(param1);
          } else {
             DashoCommandRuntime.logger
                .printMessage(
                   new UnsupportedFormatException("Entry class " + param1.getDottedName() + " is not included because it was not defined in the input classes.")
                );
          }
       }

       private final void processEntryClass(ClassName param1) throws com.preemptive.exception.DashOException {
          ClassInfo v2;
          try {
             v2 = DashoCommandRuntime.classRepository.loadClassByType(param1);
             if (v2 != null) {
                v2.incrementReferenceCount();
             }
          } catch (DashOClassNotFoundException var33) {
             DashoCommandRuntime.handleMissingClassAtPath(var33, this.projectOptions.getType().getDescription());
             return;
          }

          if (this.projectOptions.getRuleKind().containsAttribute(v2)) {
             boolean v3 = this.projectOptions.isDefaultPackage();
              boolean v4 = this.projectOptions.isRenamePackage();
             var v5 = this.projectOptions.getType();
             switch (v5.getTypeId()) {
                case 0:
                case 1:
                case 2:
                case 5:
                case 7:
                   this.entryClasses.add(new SpecialClassEntry(v2, v3, v5));
                   if (DashoCommandRuntime.logger.isVerboseEnabled()) {
                      DashoCommandRuntime.logger.println("Following call tree for " + v2.getSimpleName());
                   }

                   if (v5 == EntryPointType.ANDROID_CLASS && !v4) {
                      for (var var36 : v2.getFields()) {
                         var36.clearRenames();
                      }

                      for (var var37 : v2.getMethods()) {
                         var37.clearRenames();
                      }
                   }

                   DashoCommandRuntime.processClassBean(v2, !v3);
                   break;
                case 3:
                case 4:
                   if (v5 == EntryPointType.ENTERPRISE_JAVA_BEAN) {
                      this.entryClasses.add(new SpecialClassEntry(v2, v3, v5));
                   } else {
                      this.entryClasses.add(new LibraryRule(v2, 1, v3, v4));
                   }

                   if (!v3) {
                      v2.clearRenames();
                   }

                   DashoCommandRuntime.addConstructorRule(v2, 1, !v4);
                   break;
                case 6:
                   this.entryClasses.add(new InclusionRule(v2, v3, v4, true));
                   DashoCommandRuntime.markClassIncluded(v2, !v3, !v4);
                   break;
                case 8:
                   var v6 = this.projectOptions.getFlagAttribute("rpm", false);
                   var v7 = this.projectOptions.getFlagAttribute("rep", false);
                   this.entryClasses.add(new SpecialClassEntry(v2, v3, v5));
                   if (DashoCommandRuntime.logger.isVerboseEnabled()) {
                      DashoCommandRuntime.logger.println("Following call tree for Spring Bean " + v2.getSimpleName());
                   }

                   try {
                      var v8 = v2.getSimpleName();
                      var v9 = DashoCommandRuntime.getBeanInfo(v8);
                      var v10 = new ArrayList();
                      var v11 = v9.getPropertyDescriptors();
                      var v12 = new HashSet();
                      var v13 = new HashSet<Method>();
                      var v14 = new ReflectiveMethodRegistry(v8);
                      var v15 = new HashSet();
                      var v16 = new HashSet();
                      var v17 = new HashSet();
                      var v18 = new HashSet();

                      for (var v22 : v11) {
                         var v23 = v22.getName();
                         v12.add(v23);
                         Method v24 = v22.getReadMethod();
                         if (v24 != null) {
                            if (!v24.getDeclaringClass().getName().equals(v8)) {
                               v15.add(v22);
                            } else {
                               v13.add(v24);
                               v14.setGetter(v23, v24);
                               this.collectMethod(v6, v8, v23, v24, true);
                            }
                         }

                         var v25 = v22.getWriteMethod();
                         if (v25 != null) {
                            if (!v25.getDeclaringClass().getName().equals(v8)) {
                               v16.add(v22);
                            } else {
                               v13.add(v25);
                               v14.addGetter(v23, v25);
                               this.collectMethod(v6, v8, v23, v25, false);
                            }
                         }

                         if (v22 instanceof IndexedPropertyDescriptor) {
                            var v26 = (IndexedPropertyDescriptor)v22;
                            var v27 = v26.getIndexedReadMethod();
                            if (v27 != null) {
                               if (!v27.getDeclaringClass().getName().equals(v8)) {
                                  v17.add(v26);
                               } else {
                                  v13.add(v27);
                                  v14.setSetter(v23, v27);
                                  this.collectMethod(v6, v8, v23, v27, true);
                               }
                            }

                            var v28 = v26.getIndexedWriteMethod();
                            if (v28 != null) {
                               if (!v28.getDeclaringClass().getName().equals(v8)) {
                                  v18.add(v26);
                               } else {
                                  v13.add(v28);
                                  v14.addSetter(v23, v28);
                                  this.collectMethod(v6, v8, v23, v28, false);
                               }
                            }
                         }
                      }

                      SpringBeanRenameRegistry.getOrCreateConfig(v2.getSimpleName(), v3, v14, v6, this.projectOptions.getAttribute("ep", ""), v7, true);
                      var var38 = DashoCommandRuntime.projectContext.getProject().createEntryClassEntry("", v2.getName2(), null, null, false, true, v3);
                      var38.createMethod("", "public", "<init>", "**");
                      HashSet<String> var39 = new HashSet<String>();
                      HashSet<String> var40 = new HashSet<String>();

                      for (var var45 : v13) {
                         String var49 = var45.getName();
                         var39.add(var49);
                         var40.add(var49);
                         ((EnabledState)var38.createMethod("", "public", var49, MethodParameters.formatParameters(var45))).setIncludeInherited(v6);
                      }

                      if (this.projectOptions instanceof EntryPoint) {
                         var var42 = (EntryPoint)this.projectOptions;

                         for (String var50 : var42.getEntryPointSet()) {
                            var39.add(var50);
                            if (var50 != null && var50.trim().length() > 0) {
                               ((EnabledState)var38.createMethod("", "", var50, "**")).setIncludeInherited(v7);
                            }
                         }
                      }

                      if (!v4) {
                         for (var var47 : v2.getFields()) {
                            if (!var39.contains(var47.getOriginalName())) {
                               var47.clearRenames();
                            } else if (var40.contains(var47.getOriginalName())) {
                               boolean var51 = false;
                               var var52 = v13.iterator();

                               while (true) {
                                  if (var52.hasNext()) {
                                     var var53 = (Method)var52.next();
                                     if (!var47.computeOriginalName().equals(var53.getName()) || !var47.getMethodDescriptor().equals(MethodParameters.formatParameters(var53))) {
                                        continue;
                                     }

                                     var51 = true;
                                  }

                                  if (!var51) {
                                     var47.clearRenames();
                                  }
                                  break;
                               }
                            }
                         }
                      }

                      for (var var48 : v2.getMethods()) {
                         if (isExcluded(var48.getOriginalName(), v12)) {
                            if (!v6) {
                               var48.clearRenames();
                            }
                         } else if (!v4) {
                            var48.clearRenames();
                         }
                      }

                      this.collectAccessibleMembers(v10, v15, v17, v16, v18, v3, v4, v6);
                      v10.add(var38);
                      DashoCommandRuntime.collectRuleActions(this.entryClasses, v10, DashoCommandRuntime.projectContext);
                      break;
                   } catch (MalformedURLException var29) {
                      throw new DashOError("Unable to lookup bean: " + v2.getSimpleName(), var29);
                   } catch (ClassNotFoundException var30) {
                      throw new DashOError("Unable to find bean: " + v2.getSimpleName(), var30);
                   } catch (NoClassDefFoundError var31) {
                      throw new DashOError("Problem loading bean " + v2.getSimpleName(), var31);
                   } catch (IntrospectionException var32) {
                      throw new DashOError("Issue introspecting bean: " + v2.getSimpleName(), var32);
                   }
                default:
                   throw new IllegalStateException(this.projectOptions.getType().getDescription());
             }
          }
       }

       private static boolean isExcluded(String param0, Set<String> param1) {
          boolean v2 = param1.contains(param0);
          if (!v2) {
             char v3 = param0.charAt(0);
             int v4 = Character.toLowerCase(v3);
             param0 = (char)v4 + param0.substring(1);
             v2 = param1.contains(param0);
          }

          return v2;
       }

       private final void collectMethod(boolean param1, String param2, String param3, Method param4, boolean param5) {
          if (param1 && !PropertyAccessorDescriptor.matchesProperty(param4.getName(), param3)) {
             DashoCommandRuntime.logger
                .printMessage(
                   new UnsupportedFormatException(
                      "Non-standard naming conventions were found in the "
                         + (param5 ? "getter" : "setter")
                         + " method '"
                         + param4.getName()
                         + "' for the Spring Bean "
                         + param2
                         + ".  This may cause run-time failures.  You may need to disable renaming for this class or methods."
                   )
                );
          }
       }

       private final void collectAccessibleMembers(
          List<ClassModel<?>> param1,
          Set<PropertyDescriptor> param2,
          Set<IndexedPropertyDescriptor> param3,
          Set<PropertyDescriptor> param4,
          Set<IndexedPropertyDescriptor> param5,
          boolean param6,
          boolean param7,
          boolean param8
       ) throws com.preemptive.exception.DashOException {
          var v9 = new HashMap<String, Map<Boolean, Set<Method>>>();
          var v10 = new HashMap<Method, String>();

          for (var v12 : param2) {
             var v13 = v12.getReadMethod();
             var v14 = v13.getDeclaringClass().getName();
             this.collectOverrideMethods(v14, true, v9).add(v13);
             v10.put(v13, v12.getName());
          }

          for (var var26 : param3) {
             var var30 = var26.getIndexedReadMethod();
             var var34 = var30.getDeclaringClass().getName();
             this.collectOverrideMethods(var34, true, v9).add(var30);
             v10.put(var30, var26.getName());
          }

          for (var var27 : param4) {
             var var31 = var27.getWriteMethod();
             var var35 = var31.getDeclaringClass().getName();
             this.collectOverrideMethods(var35, false, v9).add(var31);
             v10.put(var31, var27.getName());
          }

          for (var var28 : param5) {
             var var32 = var28.getIndexedWriteMethod();
             var var36 = var32.getDeclaringClass().getName();
             this.collectOverrideMethods(var36, false, v9).add(var32);
             v10.put(var32, var28.getName());
          }

          for (var var29 : v9.keySet()) {
             var var33 = DashoCommandRuntime.classRepository.findClass(var29);
             if (DashoCommandRuntime.classRepository.containsClass(var33)) {
                var var37 = DashoCommandRuntime.projectContext.getProject().createEntryClassEntry("", var33.getName2(), null, null, false, true, param6);
                var v15 = new HashSet();
                var v16 = new HashSet();
                var v17 = new ReflectiveMethodRegistry(var33.getSimpleName());

                for (var v19 : this.collectOverrideMethods(var29, true, v9)) {
                   var v20 = (String)v10.get(v19);
                   v16.add(v20);
                   v17.setGetter(v20, v19);
                   this.collectMethod(param8, var29, v20, v19, true);
                   var v21 = v19.getName();
                   v15.add(v21);
                   ((EnabledState)var37.createMethod("", "public", v21, MethodParameters.formatParameters(v19))).setIncludeInherited(param8);
                }

                for (var var39 : this.collectOverrideMethods(var29, false, v9)) {
                   var var40 = (String)v10.get(var39);
                   v16.add(var40);
                   v17.addGetter(var40, var39);
                   this.collectMethod(param8, var29, var40, var39, false);
                   var var41 = var39.getName();
                   v15.add(var41);
                   ((EnabledState)var37.createMethod("", "public", var41, MethodParameters.formatParameters(var39))).setIncludeInherited(param8);
                }

                SpringBeanRenameRegistry.getOrCreateConfig(var29, param6, v17, param8, "", false, false);
                param1.add(var37);
             }
          }
       }

       private final Set<Method> collectOverrideMethods(String param1, boolean param2, Map<String, Map<Boolean, Set<Method>>> param3) {
          var v4 = (Map)param3.get(param1);
          if (v4 == null) {
             var v5 = new HashSet();
             var v6 = new HashSet();
             v4 = new HashMap();
             v4.put(Boolean.TRUE, v5);
             v4.put(Boolean.FALSE, v6);
             param3.put(param1, v4);
          }

          return (Set<Method>)v4.get(param2);
       }
    }

    private static class AccessorVisitor
    extends MemberInstrumentationVisitor {
        private AccessorVisitor() {
        }

        @Override
        public void visit(BytecodeMethodModel param1, ProgramMember param2, ReferenceEntryTable param3, NameAndTypeConstant param4) throws DashOException {
            this.resolveReturnType(param1, param3, param4, 2);
        }

    }

    private static class MethodNameMangler
    extends MemberInstrumentationVisitor {
        private MethodNameMangler() {
        }

        @Override
        public void visit(BytecodeMethodModel param1, ProgramMember param2, ReferenceEntryTable param3, NameAndTypeConstant param4) throws DashOException {
            NameAndTypeConstant v5 = param2.getNameAndType();
            String v6 = v5.getDisplayName();
            String v7 = TypeDescriptorScanner.extractClassName(TypeSignatureFormatter.getReturnDescriptor(v6));
            ClassInfo v8 = DashoCommandRuntime.resolveType(classRepository.findClassByType(KOTLIN_METADATA_CLASS), new ClassName(v7));
            if (v8 == null) {
                return;
            }
            String v9 = param4.getKey();
            ConstantPoolItem[] v10 = param3.getEntries();
            if (v10.length == 0) return;
            if (v10[0] == null) return;
            if (!(v10[0] instanceof MethodTypeConstant)) {
                return;
            }
            MethodTypeConstant v11 = (MethodTypeConstant)v10[0];
            String v12 = v11.getDescriptor();
            BytecodeMethodModel v13 = DashoCommandRuntime.findFieldByName(v8, v9, v12);
            if (v13 == null) {
                boolean v14 = projectContext.isFieldAccessRewritten();
                DashoCommandRuntime.reportMissingMethod(param1, v8, v9, v12, v14);
                return;
            }
            v13.getMethodRef();
            v13.incrementReferenceCount();
            if (!(param2 instanceof InvokeDynamicEntry2)) return;
            ((InvokeDynamicEntry2)param2).setMethodReference(v13);
        }

    }

    public static class ConditionalVisitor
    extends MemberInstrumentationVisitor {
        public final int firstLimit;
        public final int secondLimit;
        public final boolean inclusiveStart;
        public final boolean inclusiveEnd;

        public ConditionalVisitor(int param1, int param2, boolean param3, boolean param4) {
            this.firstLimit = param1;
            this.secondLimit = param2;
            this.inclusiveStart = param3;
            this.inclusiveEnd = param4;
        }

        @Override
        public void visit(BytecodeMethodModel param1, ProgramMember param2, ReferenceEntryTable param3, NameAndTypeConstant param4) throws DashOException {
            BytecodeFieldModel v10;
            ClassInfo v5 = this.resolveReturnType(param1, param3, param4, this.secondLimit);
            if (v5 == null) {
                return;
            }
            ConstantPoolItem[] v6 = param3.getEntries();
            ClassName v7 = DashoCommandRuntime.buildMethodDescriptor(this.firstLimit, param4, v6);
            if (v7 == null) {
                return;
            }
            String v8 = param4.getKey();
            String v9 = v7.getTypeDescriptor();
            try {
                v10 = DashoCommandRuntime.createMethodReference(param1, v5, v8, v9, this.inclusiveStart);
            }
            catch (DashOFieldNotFoundException v11) {
                DashoCommandRuntime.handleMissingField(v11);
                return;
            }
            v10.incrementReferenceCount();
            if (!this.inclusiveEnd) return;
            if (!(param2 instanceof DynamicConstantEntry)) return;
            DynamicConstantEntry v11 = (DynamicConstantEntry)param2;
            v11.setMemberReference(v10);
        }
    }

    public static abstract class MemberInstrumentationVisitor {
        public abstract void visit(BytecodeMethodModel var1, ProgramMember var2, ReferenceEntryTable var3, NameAndTypeConstant var4) throws DashOException;

        public ClassInfo resolveReturnType(BytecodeMethodModel param1, ReferenceEntryTable param2, NameAndTypeConstant param3, int param4) throws DashOException {
            ConstantPoolItem[] v5 = param2.getEntries();
            ClassName v6 = DashoCommandRuntime.buildMethodDescriptor(param4, param3, v5);
            if (v6 == null) {
                return null;
            }
            return DashoCommandRuntime.resolveType(classRepository.findClassByType(KOTLIN_METADATA_CLASS), v6);
        }
    }

    public static ProjectConfig accessGetContext() {
        return projectContext;
    }
}
