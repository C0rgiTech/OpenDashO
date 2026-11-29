package com.preemptive.dasho;

import org.yaml.snakeyaml.tokens.Token;

public interface YamlTokenScanner {
    public boolean checkToken(Token.ID ... var1);

    public Token peekToken();

    public Token getToken();
}

