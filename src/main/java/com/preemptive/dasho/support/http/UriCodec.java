package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.text.PercentEscaper;
import com.preemptive.dasho.support.text.StringTransformer;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import org.yaml.snakeyaml.error.YAMLException;

public abstract class UriCodec {
    private static final CharsetDecoder DECODER = Charset.forName("UTF-8").newDecoder().onMalformedInput(CodingErrorAction.REPORT);
    private static final StringTransformer CODEC = new PercentEscaper("-_.!~*'()@:$&,;=[]/", false);

    public static String encode(String param0) {
        return CODEC.escapeSurrogates(param0);
    }

    public static String decode(ByteBuffer param0) throws CharacterCodingException {
        CharBuffer v1 = DECODER.decode(param0);
        return v1.toString();
    }

    public static String decode(String param0) {
        String string;
        try {
            string = URLDecoder.decode(param0, "UTF-8");
        }
        catch (UnsupportedEncodingException v1) {
            throw new YAMLException(v1);
        }
        return string;
    }
}
