package org.yaml.snakeyaml.reader;

import org.yaml.snakeyaml.error.YAMLException;

public class ReaderException
extends YAMLException {
    private static final long serialVersionUID = 8710781187529689083L;
    private final String inputName;
    private final int codePoint;
    private final int position;

    public ReaderException(String param1, int param2, int param3, String param4) {
        super(param4);
        this.inputName = param1;
        this.codePoint = param3;
        this.position = param2;
    }

    @Override
    public String toString() {
        String v1 = new String(Character.toChars(this.codePoint));
        return "unacceptable code point '" + v1 + "' (0x" + Integer.toHexString(this.codePoint).toUpperCase() + ") " + this.getMessage() + "\nin \"" + this.inputName + "\", position " + this.position;
    }
}

