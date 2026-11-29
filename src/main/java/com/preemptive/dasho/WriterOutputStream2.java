package com.preemptive.dasho;

import com.preemptive.dasho.BufferedTokenWriter;
import com.preemptive.dasho.HttpOutput;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.io.Writer;

public class WriterOutputStream2
extends BufferedTokenWriter {
    public final Writer writer;

    public WriterOutputStream2(HttpOutput param1, String param2) {
        super(param1);
        try {
            this.writer = new OutputStreamWriter((OutputStream)this.tokenFormatter, param2);
            return;
        }
        catch (UnsupportedEncodingException v3) {
            throw new RuntimeException(v3);
        }
    }

    @Override
    public void write(char[] param1, int param2, int param3) throws IOException {
        HttpOutput v4 = this.outputStream;
        while (param3 > 0) {
            this.tokenFormatter.reset();
            int v5 = Math.min(param3, 512);
            this.writer.write(param1, param2, v5);
            this.writer.flush();
            this.tokenFormatter.writeTo(v4);
            param3 -= v5;
            param2 += v5;
        }
        return;
    }
}

