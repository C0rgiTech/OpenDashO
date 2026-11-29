package com.preemptive.dasho.support.json;

import com.preemptive.dasho.support.collections.InnerValue;
import com.preemptive.dasho.android.dex.instructions.PayloadWriter;
import java.lang.reflect.Type;

public class CompositeJsonSerializer
extends PayloadWriter {
    public final PayloadWriter.RegistrationPayload firstSerializer = new PayloadWriter.RegistrationPayload();
    public final PayloadWriter.ProductPayload secondSerializer = new PayloadWriter.ProductPayload();
    public final PayloadWriter.LicensePayload thirdSerializer = new PayloadWriter.LicensePayload();

    public static class CompositeSerializer
    implements JsonSerializer<CompositeJsonSerializer> {
        @Override
        public JsonElement serialize(CompositeJsonSerializer param1, Type param2, InnerValue param3) {
            JsonObject v4 = new JsonObject();
            PayloadWriter.writeLicense(v4, param1.firstSerializer);
            PayloadWriter.writeProduct(v4, param1.secondSerializer);
            PayloadWriter.writeLicenseData(v4, param1.thirdSerializer);
            return v4;
        }
    }
}
