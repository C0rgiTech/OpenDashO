package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import org.yaml.snakeyaml.error.MarkedYAMLException;

public class ConstructorException
extends MarkedYAMLException {
    private static final long serialVersionUID = -8816339931365239910L;

    public ConstructorException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4, Throwable param5) {
        super(param1, param2, param3, param4, param5);
    }

    public ConstructorException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4) {
        this(param1, param2, param3, param4, (Throwable)null);
    }
}

