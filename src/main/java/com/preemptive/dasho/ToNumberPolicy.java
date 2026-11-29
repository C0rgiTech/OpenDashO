package com.preemptive.dasho;

import com.preemptive.dasho.DashORuntimeException2;
import com.preemptive.dasho.FileProcessingException;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.NumberTypeAdapter2;
import com.preemptive.dasho.StringBackedNumber;
import java.io.IOException;
import java.math.BigDecimal;

public enum ToNumberPolicy implements NumberTypeAdapter2
{
    DOUBLE{

        @Override
        public Double readNumber(JsonReader param1) throws IOException {
            return param1.nextDouble();
        }
    }
    ,
    LAZILY_PARSED_NUMBER{

        @Override
        public Number readNumber(JsonReader param1) throws IOException {
            return new StringBackedNumber(param1.nextString());
        }
    }
    ,
    LONG_OR_DOUBLE{

        @Override
        public Number readNumber(JsonReader param1) throws IOException, DashORuntimeException2 {
            String v2 = param1.nextString();
            try {
                return Long.parseLong(v2);
            }
            catch (NumberFormatException numberFormatException) {}
            try {
                Double v3 = Double.valueOf(v2);
                if ((v3.isInfinite() || v3.isNaN()) && !param1.isLenient()) throw new FileProcessingException("JSON forbids NaN and infinities: " + v3 + "; at path " + param1.getPath());
                return v3;
            }
            catch (NumberFormatException v3) {
                throw new DashORuntimeException2("Cannot parse " + v2 + "; at path " + param1.getPath(), v3);
            }
        }
    }
    ,
    BIG_DECIMAL{

        @Override
        public BigDecimal readNumber(JsonReader param1) throws IOException {
            String v2 = param1.nextString();
            try {
                return new BigDecimal(v2);
            }
            catch (NumberFormatException v3) {
                throw new DashORuntimeException2("Cannot parse " + v2 + "; at path " + param1.getPath(), v3);
            }
        }
    };


    private ToNumberPolicy() {
    }

    private /* synthetic */ ToNumberPolicy(String param1, int param2) {
        this();
    }
}

