package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.io.BytecodeSink;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public abstract class AbstractMessageWriter<T extends ResourceArchive>
implements MessageWriter<T> {
    public final BytecodeSink sessionBuffer;
    public final GrowableCharBuffer buffer;
    public final HttpLineFormatter lineFormatter;

    public AbstractMessageWriter(BytecodeSink param1, HttpLineFormatter param2) {
        this.sessionBuffer = ArgumentAssertions.checkNotNull(param1, "Session input buffer");
        this.lineFormatter = param2 != null ? param2 : HttpLineGenerator.INSTANCE;
        this.buffer = new GrowableCharBuffer(128);
    }

    public abstract void preProcessRequest(T var1) throws IOException;

    @Override
    public void writeMessage(T param1) throws IOException, ParseException {
        ArgumentAssertions.checkNotNull(param1, "HTTP message");
        this.preProcessRequest(param1);
        AttributeIterator v2 = param1.getProtocolVersionByName(null);
        while (true) {
            if (!v2.hasNext()) {
                this.buffer.clear();
                this.sessionBuffer.writeEntry(this.buffer);
                return;
            }
            AttributeValue v3 = v2.nextHeader();
            this.sessionBuffer.writeEntry(this.lineFormatter.generateHeader(this.buffer, v3));
        }
    }
}
