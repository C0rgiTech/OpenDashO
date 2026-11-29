package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.app.CommandLineArguments2;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.app.OptionSpecification;
import com.preemptive.dasho.project.model.ShelfLifeSettings;
import com.preemptive.dasho.support.text.StringUtils;
import java.io.File;
import java.util.Date;
import java.util.Properties;

public class TokenGeneratorOptions
extends CommandLineArguments2 {
    private final LogPrintStream log;
    public File keyFile;
    public File tokenFile;
    public Date expirationDate;
    public Date warningDate;
    public int expirationPeriod = -1;
    public int warningPeriod = -1;
    public final Properties tokenProperties = new Properties();
    public boolean generateOnly;

    public TokenGeneratorOptions(final LogPrintStream param1) {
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
        this.addOption(new OptionSpecification("-k", 1, "Shelf Life key file"){
            {
                this.alias = "--key";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                TokenGeneratorOptions.this.keyFile = new File(param2);
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "key-file";
            }
        });
        this.addOption(new OptionSpecification("-d", 1, "Expiration date (MM/DD/YYYY)"){
            {
                this.alias = "--date";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                TokenGeneratorOptions.this.expirationDate = ShelfLifeSettings.parseDate(param2);
                if (TokenGeneratorOptions.this.expirationDate == null) {
                    TokenGeneratorOptions.this.printUsageLine("Invalid date for " + this.alias + ": " + param2);
                    TokenGeneratorOptions.this.setError();
                    return false;
                }
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "date";
            }
        });
        this.addOption(new OptionSpecification("-w", 1, "Expiration warning date (MM/DD/YYYY)"){
            {
                this.alias = "--warningdate";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                TokenGeneratorOptions.this.warningDate = ShelfLifeSettings.parseDate(param2);
                if (TokenGeneratorOptions.this.warningDate == null) {
                    TokenGeneratorOptions.this.printUsageLine("Invalid date for " + this.alias + ": " + param2);
                    TokenGeneratorOptions.this.setError();
                    return false;
                }
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "date";
            }
        });
        this.addOption(new OptionSpecification("--period", 1, "Expiration period"){

            @Override
            public boolean applyValue(int param1, String param2) {
                try {
                    TokenGeneratorOptions.this.expirationPeriod = Integer.parseInt(param2);
                    if (TokenGeneratorOptions.this.expirationPeriod > 0) return true;
                    throw new NumberFormatException(param2);
                }
                catch (NumberFormatException numberFormatException) {
                    TokenGeneratorOptions.this.printUsageLine("Invalid day count for " + this.name + ": " + param2);
                }
                TokenGeneratorOptions.this.setError();
                return false;
            }

            @Override
            public String getValueLabel(int param1) {
                return "days";
            }
        });
        this.addOption(new OptionSpecification("--warningperiod", 1, "Expiration warning period"){

            @Override
            public boolean applyValue(int param1, String param2) {
                try {
                    TokenGeneratorOptions.this.warningPeriod = Integer.parseInt(param2);
                    if (TokenGeneratorOptions.this.warningPeriod > 0) return true;
                    throw new NumberFormatException(param2);
                }
                catch (NumberFormatException numberFormatException) {
                    TokenGeneratorOptions.this.printUsageLine("Invalid day count for " + this.name + ": " + param2);
                }
                TokenGeneratorOptions.this.setError();
                return false;
            }

            @Override
            public String getValueLabel(int param1) {
                return "days";
            }
        });
        this.addOption(new OptionSpecification("-p", 1, "Token property"){
            {
                this.alias = "--property";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                int v3 = param2.indexOf(61);
                if (v3 < 0) {
                    TokenGeneratorOptions.this.printUsageLine("Missing = in " + this.alias + ": " + param2);
                    TokenGeneratorOptions.this.setError();
                    return false;
                }
                if (v3 != 0) {
                    TokenGeneratorOptions.this.tokenProperties.setProperty(param2.substring(0, v3), param2.substring(v3 + 1));
                    return true;
                }
                TokenGeneratorOptions.this.printUsageLine("Missing name in " + this.alias + ": " + param2);
                TokenGeneratorOptions.this.setError();
                return false;
            }

            @Override
            public String getValueLabel(int param1) {
                return "name=value";
            }
        });
        this.addOption(new OptionSpecification("-f", 1, "The token file"){
            {
                this.alias = "--file";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                TokenGeneratorOptions.this.tokenFile = new File(param2);
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "token-file";
            }
        });
        this.addOption(new OptionSpecification("--print", "Print a token file"){

            @Override
            public boolean handleOption() {
                TokenGeneratorOptions.this.generateOnly = true;
                return true;
            }
        });
    }

    @Override
    public void printUsage() {
        this.printUsageLine("tokengenerator [options]");
        super.printUsage();
    }

    @Override
    public boolean handleArgument(String param1) {
        super.handleArgument(param1);
        this.setError();
        return false;
    }

    @Override
    public void parseArguments(String[] param1) {
        super.parseArguments(param1);
        if (this.hasError()) return;
        if (this.isHelpRequested()) {
            return;
        }
        if (this.generateOnly) return;
        if (this.keyFile == null) {
            this.printUsageLine("Missing key file");
            this.setError();
            return;
        }
        if (this.expirationDate == null && this.expirationPeriod <= 0) {
            this.printUsageLine("Either --date or --period must be specified");
            this.setError();
            return;
        }
        if (this.expirationDate != null && this.expirationPeriod > 0) {
            this.printUsageLine("--date and --period are mutually exclusive");
            this.setError();
            return;
        }
        if (this.warningDate == null) return;
        if (this.warningPeriod <= 0) return;
        this.printUsageLine("--warningdate and --warningperiod are mutually exclusive");
        this.setError();
    }

    @Override
    public void printUsageLine(String param1) {
        if (StringUtils.isNumeric(param1)) {
            this.log.println();
            return;
        }
        this.log.println(param1);
    }
}
