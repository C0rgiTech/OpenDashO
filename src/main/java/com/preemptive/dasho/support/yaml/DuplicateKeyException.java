package com.preemptive.dasho.support.yaml;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import org.yaml.snakeyaml.constructor.ConstructorException;

public class DuplicateKeyException
extends ConstructorException {
    public DuplicateKeyException(ParseErrorLocation param1, Object param2, ParseErrorLocation param3) {
        super("while constructing a mapping", param1, "found duplicate key " + String.valueOf(param2), param3);
    }
}
