package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import org.yaml.snakeyaml.error.MarkedYAMLException;

public class ParserException
extends MarkedYAMLException {
    private static final long serialVersionUID = -2349253802798398038L;

    public ParserException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4) {
        super(param1, param2, param3, param4, null, null);
    }
}

