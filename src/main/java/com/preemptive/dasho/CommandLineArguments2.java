package com.preemptive.dasho;

import com.preemptive.dasho.OptionSpecification;
import com.preemptive.dasho.PathSegmentComparator;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Stack;

public class CommandLineArguments2 {
    private final ArrayList<OptionSpecification> options = new ArrayList();
    private final Stack<String> arguments = new Stack();
    private boolean error;
    private boolean helpRequested;

    public CommandLineArguments2() {
        this.addOption(new OptionSpecification("-h", "Display command line help"){
            {
                this.alias = "--help";
            }

            @Override
            public boolean matches(String param1) {
                if (super.matches(param1)) return true;
                if (param1.equalsIgnoreCase("-help")) return true;
                if (!param1.equalsIgnoreCase("-?")) return false;
                return true;
            }

            @Override
            public boolean handleOption() {
                CommandLineArguments2.accessSetHelp(CommandLineArguments2.this, true);
                return false;
            }
        });
    }

    public void parseArguments(String[] param1) {
        this.error = false;
        this.helpRequested = false;
        int v2 = param1.length;
        while (v2 > 0) {
            this.arguments.push(param1[v2 += -1]);
        }
        while (!this.arguments.isEmpty() && this.parseNext()) {
        }
    }

    public void printUsage() {
        this.printOptionList(System.err);
    }

   public void printOptionList(PrintStream param1) {
      ArrayList<OptionSpecification> v2 = new ArrayList<>(this.options);
      v2.sort(new PathSegmentComparator());

      for (OptionSpecification v4 : v2) {
         if (v4.enabled) {
            String v5;
            if (v4.alias == null) {
               v5 = v4.toString();
            } else {
               v5 = v4.name + ", " + v4.alias;
               if (v4.parameterCount > 0) {
                  v5 = v5 + " " + v4.getParameterSummary();
               }
            }

            this.printOption(param1, v5, v4.defaultValue);
         }
      }
   }

    public void printOption(PrintStream param1, String param2, String param3) {
        if (param3 == null) {
            this.printLine(param1, "\t" + param2);
            return;
        }
        int v4 = param2.length();
        if (v4 >= 8) {
            this.printLine(param1, "\t" + param2);
            this.printLine(param1, "\t\t" + param3);
            return;
        }
        this.printLine(param1, "\t" + param2 + "\t" + param3);
    }

    public void addOption(OptionSpecification param1) {
        if (param1 != null) {
            this.options.remove(param1);
            this.options.add(param1);
        }
    }

    private final String popArgument() {
        return this.arguments.pop();
    }

    private final boolean parseNext() {
        OptionSpecification v3;
        String v1 = this.popArgument();
        Iterator<OptionSpecification> v2 = this.options.iterator();
        do {
            if (v2.hasNext()) continue;
            return this.handleArgument(v1);
        } while (!(v3 = v2.next()).matches(v1));
        int v4 = v3.parameterCount;
        if (v4 == 0) {
            return v3.handleOption();
        }
        if (v4 > this.arguments.size()) {
            return this.reportMissingValues(v1, v3);
        }
        boolean v5 = v3.handleOption();
        int v6 = 0;
        while (v5 && v6 < v4) {
            v5 = v3.applyValue(v6++, this.popArgument());
        }
        return v5;
    }

    public final void setError() {
        this.error = true;
    }

    public boolean hasError() {
        return this.error;
    }

    public boolean isHelpRequested() {
        return this.helpRequested;
    }

    public boolean isPrintStackTraces() {
        return false;
    }

    public boolean reportMissingValues(String param1, OptionSpecification param2) {
        this.printUsageLine("Insufficient values for " + param1 + " " + param2.getParameterSummary());
        this.setError();
        return false;
    }

    public boolean handleArgument(String param1) {
        if (param1.length() > 0 && param1.charAt(0) == '-') {
            return this.handleUnknownOption(param1);
        }
        return true;
    }

    public boolean handleUnknownOption(String param1) {
        this.printUsageLine("Option " + param1 + " not understood");
        return true;
    }

    public void printUsageLine(String param1) {
        this.printLine(System.err, param1);
    }

    public void printLine(PrintStream param1, String param2) {
        param1.println(param2 == null ? "" : param2);
    }

    public static /* synthetic */ boolean accessSetHelp(CommandLineArguments2 param0, boolean param1) {
        param0.helpRequested = param1;
        return param1;
    }
}

