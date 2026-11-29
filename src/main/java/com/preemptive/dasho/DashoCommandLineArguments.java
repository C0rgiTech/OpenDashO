package com.preemptive.dasho;

import com.preemptive.dasho.CommandLineArguments2;
import com.preemptive.dasho.LicenseOption;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.OptionSpecification;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.StringUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;

public final class DashoCommandLineArguments
extends CommandLineArguments2 {
    private final LogPrintStream log;
    public String outputName;
    private boolean printStackTraces;
    public boolean verbose;
    public boolean quiet;
    public File inputFile = null;
    public String projectPath;

    public DashoCommandLineArguments(final LogPrintStream param1) {
        this.log = param1;
        this.addOption(new OptionSpecification("-e", "Print stack traces for exceptions"){
            {
                this.alias = "--printStackTraces";
            }

            @Override
            public boolean handleOption() {
                param1.setDebugEnabled(true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("-v", "Print verbose messages"){
            {
                this.alias = "--verbose";
            }

            @Override
            public boolean handleOption() {
                if (!param1.isPrintStackTraces()) {
                    param1.setVerboseEnabled(true);
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("-q", "Print minimal amount of messages"){
            {
                this.alias = "--quiet";
            }

            @Override
            public boolean handleOption() {
                param1.setVerboseEnabled(false);
                param1.setQuiet(false);
                param1.setPrintStackTraces(true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("-p", 1, "Load system properties from a file"){
            {
                this.alias = "--properties";
            }

            @Override
            public String getValueLabel(int param1) {
                return "filename";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                File v3 = new File(param2);
                if (!v3.exists() || !v3.isFile()) {
                    DashoCommandLineArguments.this.printUsageLine("Could not find properties file: " + param2);
                    DashoCommandLineArguments.this.setError();
                    return false;
                }
                try (FileInputStream v4 = new FileInputStream(v3)) {
                    Properties v6 = new Properties();
                    v6.load(v4);
                    System.getProperties().putAll(v6);
                    return true;
                }
                catch (IOException | IllegalArgumentException v4) {
                    DashoCommandLineArguments.this.printUsageLine("Error reading " + param2 + ": " + v4.getMessage());
                    DashoCommandLineArguments.this.setError();
                    return false;
                }
            }
        });
        this.addOption(new OptionSpecification("--version", "Show version and exit"){

            @Override
            public boolean handleOption() {
                DashoCommandLineArguments.accessVerbose(DashoCommandLineArguments.this, true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("--file-version", "Show project file version and exit"){

            @Override
            public boolean handleOption() {
                DashoCommandLineArguments.this.verbose = true;
                return false;
            }
        });
        this.addOption(new OptionSpecification("-f", "Force execution"){
            {
                this.alias = "--force";
            }

            @Override
            public boolean handleOption() {
                ProjectConfig.setVerbose(true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("-d", "Print verbose messages with additional debug information"){
            {
                this.alias = "--debug";
            }

            @Override
            public boolean handleOption() {
                if (!param1.isPrintStackTraces()) {
                    param1.setQuiet(true);
                    param1.setVerboseEnabled(true);
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("--pathMap", 1, "Use a path map file to specify inputs and outputs"){

            @Override
            public String getValueLabel(int param1) {
                return "filename";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                File v3 = new File(param2);
                if (!v3.exists() || !v3.isFile()) {
                    DashoCommandLineArguments.this.printUsageLine("Could not find path map file: " + param2);
                    DashoCommandLineArguments.this.setError();
                    return false;
                }
                DashoCommandLineArguments.this.inputFile = v3;
                return true;
            }
        });
        this.addOption(new OptionSpecification("--secretKeyVariable", 1, "Environment variable that contains the secret key to be used with Resource Encryption"){

            @Override
            public String getValueLabel(int param1) {
                return "environment variable name";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                if (StringUtils.isNumeric(param2)) {
                    DashoCommandLineArguments.this.printUsageLine("secret key environment variable not provided");
                    DashoCommandLineArguments.this.setError();
                    return false;
                }
                DashoCommandLineArguments.this.projectPath = System.getenv(param2);
                if (StringUtils.isNumeric(DashoCommandLineArguments.this.projectPath)) {
                    DashoCommandLineArguments.this.printUsageLine("secret key should be in ${" + param2 + "} but is not set");
                    DashoCommandLineArguments.this.setError();
                    return false;
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("--save", "Do not build: load, migrate (if appropriate), and save the project."){
            {
                this.enabled = false;
            }

            @Override
            public boolean handleOption() {
                DashoCommandLineArguments.this.quiet = true;
                return true;
            }
        });
        this.addOption(LicenseOption.createTask());
    }

    @Override
    public void printUsage() {
        this.printUsageLine("dashocmd [options] [projectfile]");
        this.printUsageLine("\tprojectfile");
        this.printUsageLine("\t\tDashO project file");
        super.printUsage();
    }

    @Override
    public void printUsageLine(String param1) {
        if (param1 != null && param1.length() > 0) {
            this.log.println(param1);
            return;
        }
        this.log.println();
    }

    @Override
    public void parseArguments(String[] param1) {
        super.parseArguments(param1);
        if (this.hasError()) return;
        if (this.isHelpRequested()) return;
        if (this.printStackTraces) return;
        if (this.verbose) {
            return;
        }
        if (!StringUtils.isNumeric(this.outputName)) return;
        this.printUsageLine("No project file specified");
        if (param1.length == 0) {
            this.printUsageLine("Use --help for more information.");
        }
        this.setError();
    }

    @Override
    public boolean handleArgument(String param1) {
        if (param1.length() <= 0) return true;
        if (param1.charAt(0) == '-') {
            return this.isValidPath(param1);
        }
        if (this.outputName != null) {
            this.printUsageLine("Extra argument " + param1);
            this.setError();
            return false;
        }
        this.outputName = param1;
        return true;
    }

    private final boolean isValidPath(String param1) {
        int v2 = param1.length();
        if (v2 < 2) {
            this.handleUnknownOption(param1);
            this.setError();
            return false;
        }
        block6: for (int v3 = 1; v3 < param1.length(); ++v3) {
            switch (Character.toLowerCase(param1.charAt(v3))) {
                case 'f': {
                    ProjectConfig.setVerbose(true);
                    continue block6;
                }
                case 'q': {
                    this.log.setPrintStackTraces(true);
                    continue block6;
                }
                case 'v': {
                    this.log.setVerboseEnabled(true);
                    continue block6;
                }
                case 'e': {
                    this.log.setDebugEnabled(true);
                    continue block6;
                }
            }
            this.handleUnknownOption(param1);
            this.setError();
            return false;
        }
        return true;
    }

    @Override
    public boolean isPrintStackTraces() {
        return this.printStackTraces;
    }

    public static /* synthetic */ boolean accessVerbose(DashoCommandLineArguments param0, boolean param1) {
        param0.printStackTraces = param1;
        return param1;
    }
}

