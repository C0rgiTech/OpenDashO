package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.bytecode.model.ClassMemberReference;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.project.rules.RuleSetProvider;
import com.preemptive.dasho.support.logging.UserMessageListener;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.netbeans.spi.wizard.WizardPage;

public abstract class SupportJarWizard
implements UserMessageListener,
WizardPage.WizardResultProducer {
    private final UserMessageListener supportJarFile;
    public final ProductInfo entryPoints;
    public File resultFile;
    public File resultCollection;

    public SupportJarWizard(UserMessageListener param1, ProductInfo param2) {
        this.supportJarFile = param1;
        this.entryPoints = param2;
    }

    @Override
    public void setAnalyzerInstance(String param1) {
        this.supportJarFile.setAnalyzerInstance(param1);
    }

    @Override
    public void handleException(Exception param1) {
        AnalyticsEventSender.recordFailure(param1, 1);
        this.supportJarFile.handleException(param1);
    }

    private final void setEntryPoints(Collection param1) {
        for (Object v3 : param1) {
            this.setAnalyzerInstance("\t" + v3);
        }
    }

    public File getOutputFile() {
        return this.resultFile;
    }

    public File getSupportJarFile() {
        return this.resultCollection;
    }

    public void produceResult(@NonNull String param1, @NonNull Collection<?> param2, @NonNull Collection<?> param3, @NonNull Collection<MemberDescriptor> param4, @NonNull Collection<ClassMemberReference> param5, @NonNull Collection<RuleSetProvider> param6) {
        this.setAnalyzerInstance("Results for " + param1);
        if (!param2.isEmpty()) {
            this.setAnalyzerInstance("Input:");
            this.setEntryPoints(param2);
        }
        if (!param3.isEmpty()) {
            this.setAnalyzerInstance("Support Jar" + SupportJarWizard.collectEntries(param3) + ":");
            this.setEntryPoints(param3);
        }
        if (!param4.isEmpty() || !param5.isEmpty()) {
            this.setAnalyzerInstance("Entry Point" + SupportJarWizard.mergeResults(param4, param5) + ":");
            this.setEntryPoints(param4);
            this.setEntryPoints(param5);
        }
        this.setAnalyzerInstance("");
    }

    private static String collectEntries(Collection<?> param0) {
        return SupportJarWizard.getStepLabel(param0.size());
    }

    private static String mergeResults(Collection<?> ... param0) {
        return SupportJarWizard.getStepLabel(Arrays.stream(param0).mapToInt(Collection::size).reduce(0, Integer::sum));
    }

    private static String getStepLabel(int param0) {
        return param0 == 1 ? "" : "s";
    }

    public final boolean cancel(Map param1) {
        this.setAnalyzerInstance("Wizard cancelled");
        return true;
    }

    public void writeSupportJar(File param1, List<String> param2) throws IOException {
        if (param1.exists()) {
            File v3 = FileUtils.createBackup(param1);
            this.setAnalyzerInstance("Created backup copy - " + v3.getPath());
        }
        if (!param1.delete()) {
            this.setAnalyzerInstance("Could not delete - " + param1.getPath());
        }
        if (!param1.exists()) {
            this.setAnalyzerInstance("Updating " + param1.getPath());
            Files.write(param1.toPath(), param2, StandardCharsets.UTF_8, new OpenOption[0]);
        }
    }
}
