package org.yaml.snakeyaml.tokens;

import com.preemptive.dasho.ParseErrorLocation;
import java.util.List;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.tokens.Token;

public final class DirectiveToken<T>
extends Token {
    private final String name;
    private final List<T> values;

    public DirectiveToken(String param1, List<T> param2, ParseErrorLocation param3, ParseErrorLocation param4) {
        super(param3, param4);
        this.name = param1;
        if (param2 != null && param2.size() != 2) {
            throw new YAMLException("Two strings must be provided instead of " + String.valueOf(param2.size()));
        }
        this.values = param2;
    }

    public String getName() {
        return this.name;
    }

    public List<T> getValues() {
        return this.values;
    }

    @Override
    public Token.ID getTokenId() {
        return Token.ID.DIRECTIVE;
    }
}

