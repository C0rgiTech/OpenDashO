package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.collections.InnerValue;
import com.preemptive.dasho.support.json.JsonElement;
import com.preemptive.dasho.support.json.JsonObject;
import com.preemptive.dasho.support.json.JsonSerializer;
import com.preemptive.dasho.app.licensing.ProductInfo;
import java.lang.reflect.Type;
import java.util.Locale;

public class ProductLocalePayload
extends PayloadWriter {
    public final PayloadWriter.ProductPayload product = new PayloadWriter.ProductPayload();
    public final PayloadWriter.KeyPayload locale = new PayloadWriter.KeyPayload();

    public ProductLocalePayload(ProductInfo param1) {
        this.product.code = param1.getMaxJavaVersion();
        this.product.version = param1.getFullVersionNumber();
        this.locale.key = Locale.getDefault().toLanguageTag();
    }

    public static class PayloadSerializer
    implements JsonSerializer<ProductLocalePayload> {
        @Override
        public JsonElement serialize(ProductLocalePayload param1, Type param2, InnerValue param3) {
            JsonObject v4 = new JsonObject();
            PayloadWriter.writeProduct(v4, param1.product);
            PayloadWriter.writeKey(v4, param1.locale);
            return v4;
        }
    }
}
