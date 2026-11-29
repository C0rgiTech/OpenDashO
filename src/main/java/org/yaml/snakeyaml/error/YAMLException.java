package org.yaml.snakeyaml.error;

public class YAMLException
extends RuntimeException {
    private static final long serialVersionUID = -4738336175050337570L;

    public YAMLException(String param1) {
        super(param1);
    }

    public YAMLException(Throwable param1) {
        super(param1);
    }

    public YAMLException(String param1, Throwable param2) {
        super(param1, param2);
    }
}

