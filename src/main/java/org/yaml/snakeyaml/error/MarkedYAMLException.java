package org.yaml.snakeyaml.error;

import com.preemptive.dasho.ParseErrorLocation;
import org.yaml.snakeyaml.error.YAMLException;

public class MarkedYAMLException
extends YAMLException {
    private static final long serialVersionUID = -9119388488683035101L;
    private String context;
    private ParseErrorLocation contextMark;
    private String problem;
    private ParseErrorLocation problemMark;
    private String note;

    public MarkedYAMLException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4, String param5) {
        this(param1, param2, param3, param4, param5, null);
    }

    public MarkedYAMLException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4, String param5, Throwable param6) {
        super(param1 + "; " + param3 + "; " + param4, param6);
        this.context = param1;
        this.contextMark = param2;
        this.problem = param3;
        this.problemMark = param4;
        this.note = param5;
    }

    public MarkedYAMLException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4) {
        this(param1, param2, param3, param4, null, null);
    }

    public MarkedYAMLException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4, Throwable param5) {
        this(param1, param2, param3, param4, null, param5);
    }

    @Override
    public String getMessage() {
        return this.toString();
    }

    @Override
    public String toString() {
        StringBuilder v1 = new StringBuilder();
        if (this.context != null) {
            v1.append(this.context);
            v1.append("\n");
        }
        if (this.contextMark != null && (this.problem == null || this.problemMark == null || this.contextMark.getFullMessage().equals(this.problemMark.getFullMessage()) || this.contextMark.getLineNumber() != this.problemMark.getLineNumber() || this.contextMark.getColumnNumber() != this.problemMark.getColumnNumber())) {
            v1.append(this.contextMark.toString());
            v1.append("\n");
        }
        if (this.problem != null) {
            v1.append(this.problem);
            v1.append("\n");
        }
        if (this.problemMark != null) {
            v1.append(this.problemMark.toString());
            v1.append("\n");
        }
        if (this.note == null) return v1.toString();
        v1.append(this.note);
        v1.append("\n");
        return v1.toString();
    }
}

