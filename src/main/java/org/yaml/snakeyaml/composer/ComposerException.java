package org.yaml.snakeyaml.composer;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import org.yaml.snakeyaml.error.MarkedYAMLException;

public class ComposerException
extends MarkedYAMLException {
    private static final long serialVersionUID = 2146314636913113935L;

    public ComposerException(String param1, ParseErrorLocation param2, String param3, ParseErrorLocation param4) {
        super(param1, param2, param3, param4);
    }
}

