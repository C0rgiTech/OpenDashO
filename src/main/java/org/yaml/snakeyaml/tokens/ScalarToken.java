package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import org.yaml.snakeyaml.tokens.Token;

public final class ScalarToken
extends Token {
    private final String value;
    private final boolean plain;
    private final YamlDumperOptions.ScalarStyle style;

    public ScalarToken(String param1, ParseErrorLocation param2, ParseErrorLocation param3, boolean param4) {
        this(param1, param4, param2, param3, YamlDumperOptions.ScalarStyle.defaultStyle);
    }

    public ScalarToken(String param1, boolean param2, ParseErrorLocation param3, ParseErrorLocation param4, YamlDumperOptions.ScalarStyle param5) {
        super(param3, param4);
        this.value = param1;
        this.plain = param2;
        if (param5 == null) {
            throw new NullPointerException("Style must be provided.");
        }
        this.style = param5;
    }

    public boolean isPlain() {
        return this.plain;
    }

    public String getValue() {
        return this.value;
    }

    public YamlDumperOptions.ScalarStyle getStyle() {
        return this.style;
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.SCALAR;
    }
}

