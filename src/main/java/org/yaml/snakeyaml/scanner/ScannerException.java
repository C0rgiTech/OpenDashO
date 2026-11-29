package org.yaml.snakeyaml.scanner;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import org.yaml.snakeyaml.error.MarkedYAMLException;

public class ScannerException
extends MarkedYAMLException {
    private static final long serialVersionUID = 4782293188600445954L;

    public ScannerException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4, String param5) {
        super(param1, param2, param3, param4, param5);
    }

    public ScannerException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4) {
        this(param1, param2, param3, param4, (String)null);
    }
}

