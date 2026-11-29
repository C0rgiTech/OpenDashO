package com.preemptive.dasho;

import com.preemptive.dasho.Gson;
import com.preemptive.dasho.HttpGeneratorStub;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.JsonArray;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonObject;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonTreeReader;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.ScalarValueNode;
import com.preemptive.dasho.SerializedName;
import com.preemptive.dasho.StringBackedNumber;
import com.preemptive.dasho.TypeAdapter;
import com.preemptive.dasho.TypeAdapterFactory2;
import com.preemptive.dasho.TypeToken3;
import com.preemptive.dasho.UnitValue;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Calendar;
import java.util.Currency;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

public final class TypeAdapters {
    public static final TypeAdapter<Class> CLASS_ADAPTER = new TypeAdapter<Class>(){

        @Override
        public void write(JsonWriter2 param1, Class param2) throws IOException {
            throw new UnsupportedOperationException("Attempted to serialize java.lang.Class: " + param2.getName() + ". Forgot to register a type adapter?");
        }

        @Override
        public Class read(JsonReader param1) throws IOException {
            throw new UnsupportedOperationException("Attempted to deserialize a java.lang.Class. Forgot to register a type adapter?");
        }
    }.nullSafe();
    public static final TypeAdapterFactory2 CLASS_FACTORY = TypeAdapters.newClassFactory(Class.class, CLASS_ADAPTER);
    public static final TypeAdapter<BitSet> BIT_SET_ADAPTER = new TypeAdapter<BitSet>(){

        @Override
      public BitSet read(JsonReader param1) throws IOException {
         var v2 = new BitSet();
         param1.beginArray();
         int v3 = 0;

         for (JsonToken v4 = param1.peek(); v4 != JsonToken.END_ARRAY; v4 = param1.peek()) {
            boolean v5;
            switch (v4) {
               case NUMBER:
                  v5 = param1.nextInt() != 0;
                  break;
               case BOOLEAN:
                  v5 = param1.nextBoolean();
                  break;
               case STRING:
                  String v6 = param1.nextString();

                  try {
                     v5 = Integer.parseInt(v6) != 0;
                     break;
                  } catch (NumberFormatException var7) {
                     throw new HttpParserStub("Error: Expecting: bitset number value (1, 0), Found: " + v6);
                  }
               default:
                  throw new HttpParserStub("Invalid bitset value type: " + v4);
            }

            if (v5) {
               v2.set(v3);
            }

            v3++;
         }

         param1.endArray();
         return v2;
      }

        @Override
        public void write(JsonWriter2 param1, BitSet param2) throws IOException {
            param1.beginArray();
            int v3 = param2.length();
            for (int v4 = 0; v4 < v3; ++v4) {
                param1.valueLong(param2.get(v4) ? 1L : 0L);
            }
            param1.endArray();
        }
    }.nullSafe();
    public static final TypeAdapterFactory2 BIT_SET_FACTORY = TypeAdapters.newClassFactory(BitSet.class, BIT_SET_ADAPTER);
    public static final TypeAdapter<Boolean> BOOLEAN_ADAPTER = new TypeAdapter<Boolean>(){

        @Override
        public Boolean read(JsonReader param1) throws IOException {
            JsonToken v2 = param1.peek();
            if (v2 == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            if (v2 != JsonToken.STRING) {
                return param1.nextBoolean();
            }
            return Boolean.parseBoolean(param1.nextString());
        }

        @Override
        public void write(JsonWriter2 param1, Boolean param2) throws IOException {
            param1.valueBooleanObject(param2);
        }
    };
    public static final TypeAdapter<Boolean> BOOLEAN_AS_STRING_ADAPTER = new TypeAdapter<Boolean>(){

        @Override
        public Boolean read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return Boolean.valueOf(param1.nextString());
        }

        @Override
        public void write(JsonWriter2 param1, Boolean param2) throws IOException {
            param1.valueString(param2 == null ? "null" : param2.toString());
        }
    };
    public static final TypeAdapterFactory2 BOOLEAN_FACTORY = TypeAdapters.newPrimitiveFactory(Boolean.TYPE, Boolean.class, BOOLEAN_ADAPTER);
    public static final TypeAdapter<Number> BYTE_ADAPTER = new TypeAdapter<Number>(){

        @Override
        public Number read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            try {
                int v2 = param1.nextInt();
                return (byte)v2;
            }
            catch (NumberFormatException v2) {
                throw new HttpParserStub(v2);
            }
        }

        @Override
        public void write(JsonWriter2 param1, Number param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapterFactory2 BYTE_FACTORY = TypeAdapters.newPrimitiveFactory(Byte.TYPE, Byte.class, BYTE_ADAPTER);
    public static final TypeAdapter<Number> SHORT_ADAPTER = new TypeAdapter<Number>(){

        @Override
        public Number read(JsonReader param1) throws IOException {
            Short s;
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            try {
                s = (short)param1.nextInt();
            }
            catch (NumberFormatException v2) {
                throw new HttpParserStub(v2);
            }
            return s;
        }

        @Override
        public void write(JsonWriter2 param1, Number param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapterFactory2 SHORT_FACTORY = TypeAdapters.newPrimitiveFactory(Short.TYPE, Short.class, SHORT_ADAPTER);
    public static final TypeAdapter<Number> INTEGER_ADAPTER = new TypeAdapter<Number>(){

        @Override
        public Number read(JsonReader param1) throws IOException {
            Integer n;
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            try {
                n = param1.nextInt();
            }
            catch (NumberFormatException v2) {
                throw new HttpParserStub(v2);
            }
            return n;
        }

        @Override
        public void write(JsonWriter2 param1, Number param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapterFactory2 INTEGER_FACTORY = TypeAdapters.newPrimitiveFactory(Integer.TYPE, Integer.class, INTEGER_ADAPTER);
    public static final TypeAdapter<AtomicInteger> ATOMIC_INTEGER_ADAPTER = new TypeAdapter<AtomicInteger>(){

        @Override
        public AtomicInteger read(JsonReader param1) throws IOException {
            AtomicInteger atomicInteger;
            try {
                atomicInteger = new AtomicInteger(param1.nextInt());
            }
            catch (NumberFormatException v2) {
                throw new HttpParserStub(v2);
            }
            return atomicInteger;
        }

        @Override
        public void write(JsonWriter2 param1, AtomicInteger param2) throws IOException {
            param1.valueLong(param2.get());
        }
    }.nullSafe();
    public static final TypeAdapterFactory2 ATOMIC_INTEGER_FACTORY = TypeAdapters.newClassFactory(AtomicInteger.class, ATOMIC_INTEGER_ADAPTER);
    public static final TypeAdapter<AtomicBoolean> ATOMIC_BOOLEAN_ADAPTER = new TypeAdapter<AtomicBoolean>(){

        @Override
        public AtomicBoolean read(JsonReader param1) throws IOException {
            return new AtomicBoolean(param1.nextBoolean());
        }

        @Override
        public void write(JsonWriter2 param1, AtomicBoolean param2) throws IOException {
            param1.valueBoolean(param2.get());
        }
    }.nullSafe();
    public static final TypeAdapterFactory2 ATOMIC_BOOLEAN_FACTORY = TypeAdapters.newClassFactory(AtomicBoolean.class, ATOMIC_BOOLEAN_ADAPTER);
    public static final TypeAdapter<AtomicIntegerArray> ATOMIC_INTEGER_ARRAY_ADAPTER = new TypeAdapter<AtomicIntegerArray>(){

        @Override
      public AtomicIntegerArray read(JsonReader param1) throws IOException {
         var v2 = new ArrayList();
         param1.beginArray();

         while (param1.hasNext()) {
            try {
               int v3 = param1.nextInt();
               v2.add(v3);
            } catch (NumberFormatException var6) {
               throw new HttpParserStub(var6);
            }
         }

         param1.endArray();
         int var7 = v2.size();
         var v4 = new AtomicIntegerArray(var7);

         for (int v5 = 0; v5 < var7; v5++) {
            v4.set(v5, (Integer)v2.get(v5));
         }

         return v4;
      }

        @Override
        public void write(JsonWriter2 param1, AtomicIntegerArray param2) throws IOException {
            param1.beginArray();
            int v4 = param2.length();
            for (int v3 = 0; v3 < v4; ++v3) {
                param1.valueLong(param2.get(v3));
            }
            param1.endArray();
        }
    }.nullSafe();
    public static final TypeAdapterFactory2 ATOMIC_INTEGER_ARRAY_FACTORY = TypeAdapters.newClassFactory(AtomicIntegerArray.class, ATOMIC_INTEGER_ARRAY_ADAPTER);
    public static final TypeAdapter<Number> LONG_ADAPTER = new TypeAdapter<Number>(){

        @Override
        public Number read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            try {
                return param1.nextLong();
            }
            catch (NumberFormatException v2) {
                throw new HttpParserStub(v2);
            }
        }

        @Override
        public void write(JsonWriter2 param1, Number param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapter<Number> FLOAT_ADAPTER = new TypeAdapter<Number>(){

        @Override
        public Number read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return Float.valueOf((float)param1.nextDouble());
        }

        @Override
        public void write(JsonWriter2 param1, Number param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapter<Number> DOUBLE_ADAPTER = new TypeAdapter<Number>(){

        @Override
        public Number read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return param1.nextDouble();
        }

        @Override
        public void write(JsonWriter2 param1, Number param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapter<Character> CHARACTER_ADAPTER = new TypeAdapter<Character>(){

        @Override
        public Character read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            String v2 = param1.nextString();
            if (v2.length() != 1) {
                throw new HttpParserStub("Expecting character, got: " + v2);
            }
            return Character.valueOf(v2.charAt(0));
        }

        @Override
        public void write(JsonWriter2 param1, Character param2) throws IOException {
            param1.valueString(param2 == null ? null : String.valueOf(param2));
        }
    };
    public static final TypeAdapterFactory2 CHARACTER_FACTORY = TypeAdapters.newPrimitiveFactory(Character.TYPE, Character.class, CHARACTER_ADAPTER);
    public static final TypeAdapter<String> STRING_ADAPTER = new TypeAdapter<String>(){

        @Override
        public String read(JsonReader param1) throws IOException {
            JsonToken v2 = param1.peek();
            if (v2 == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            if (v2 != JsonToken.BOOLEAN) {
                return param1.nextString();
            }
            return Boolean.toString(param1.nextBoolean());
        }

        @Override
        public void write(JsonWriter2 param1, String param2) throws IOException {
            param1.valueString(param2);
        }
    };
    public static final TypeAdapter<BigDecimal> BIG_DECIMAL_ADAPTER = new TypeAdapter<BigDecimal>(){

        @Override
        public BigDecimal read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            try {
                return new BigDecimal(param1.nextString());
            }
            catch (NumberFormatException v2) {
                throw new HttpParserStub(v2);
            }
        }

        @Override
        public void write(JsonWriter2 param1, BigDecimal param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapter<BigInteger> BIG_INTEGER_ADAPTER = new TypeAdapter<BigInteger>(){

        @Override
        public BigInteger read(JsonReader param1) throws IOException {
            BigInteger bigInteger;
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            try {
                bigInteger = new BigInteger(param1.nextString());
            }
            catch (NumberFormatException v2) {
                throw new HttpParserStub(v2);
            }
            return bigInteger;
        }

        @Override
        public void write(JsonWriter2 param1, BigInteger param2) throws IOException {
            param1.valueNumber(param2);
        }
    };
    public static final TypeAdapterFactory2 BIG_INTEGER_FACTORY = TypeAdapters.newClassFactory(String.class, STRING_ADAPTER);
    public static final TypeAdapter<StringBuilder> STRING_BUILDER_ADAPTER = new TypeAdapter<StringBuilder>(){

        @Override
        public StringBuilder read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return new StringBuilder(param1.nextString());
        }

        @Override
        public void write(JsonWriter2 param1, StringBuilder param2) throws IOException {
            param1.valueString(param2 == null ? null : param2.toString());
        }
    };
    public static final TypeAdapterFactory2 STRING_BUILDER_FACTORY = TypeAdapters.newClassFactory(StringBuilder.class, STRING_BUILDER_ADAPTER);
    public static final TypeAdapter<StringBuffer> STRING_BUFFER_ADAPTER = new TypeAdapter<StringBuffer>(){

        @Override
        public StringBuffer read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return new StringBuffer(param1.nextString());
        }

        @Override
        public void write(JsonWriter2 param1, StringBuffer param2) throws IOException {
            param1.valueString(param2 == null ? null : param2.toString());
        }
    };
    public static final TypeAdapterFactory2 STRING_BUFFER_FACTORY = TypeAdapters.newClassFactory(StringBuffer.class, STRING_BUFFER_ADAPTER);
    public static final TypeAdapter<URL> URL_ADAPTER = new TypeAdapter<URL>(){

        @Override
        public URL read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            String v2 = param1.nextString();
            if ("null".equals(v2)) return null;
            URL uRL = new URL(v2);
            return uRL;
        }

        @Override
        public void write(JsonWriter2 param1, URL param2) throws IOException {
            param1.valueString(param2 == null ? null : param2.toExternalForm());
        }
    };
    public static final TypeAdapterFactory2 URL_FACTORY = TypeAdapters.newClassFactory(URL.class, URL_ADAPTER);
    public static final TypeAdapter<URI> URI_ADAPTER = new TypeAdapter<URI>(){

        @Override
        public URI read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            try {
                String v2 = param1.nextString();
                if ("null".equals(v2)) return null;
                URI uRI = new URI(v2);
                return uRI;
            }
            catch (URISyntaxException v2) {
                throw new HttpGeneratorStub(v2);
            }
        }

        @Override
        public void write(JsonWriter2 param1, URI param2) throws IOException {
            param1.valueString(param2 == null ? null : param2.toASCIIString());
        }
    };
    public static final TypeAdapterFactory2 URI_FACTORY = TypeAdapters.newClassFactory(URI.class, URI_ADAPTER);
    public static final TypeAdapter<InetAddress> INET_ADDRESS_ADAPTER = new TypeAdapter<InetAddress>(){

        @Override
        public InetAddress read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return InetAddress.getByName(param1.nextString());
        }

        @Override
        public void write(JsonWriter2 param1, InetAddress param2) throws IOException {
            param1.valueString(param2 == null ? null : param2.getHostAddress());
        }
    };
    public static final TypeAdapterFactory2 INET_ADDRESS_FACTORY = TypeAdapters.newSingleTypeFactory(InetAddress.class, INET_ADDRESS_ADAPTER);
    public static final TypeAdapter<UUID> UUID_ADAPTER = new TypeAdapter<UUID>(){

        @Override
        public UUID read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return UUID.fromString(param1.nextString());
        }

        @Override
        public void write(JsonWriter2 param1, UUID param2) throws IOException {
            param1.valueString(param2 == null ? null : param2.toString());
        }
    };
    public static final TypeAdapterFactory2 UUID_FACTORY = TypeAdapters.newClassFactory(UUID.class, UUID_ADAPTER);
    public static final TypeAdapter<Currency> CURRENCY_ADAPTER = new TypeAdapter<Currency>(){

        @Override
        public Currency read(JsonReader param1) throws IOException {
            return Currency.getInstance(param1.nextString());
        }

        @Override
        public void write(JsonWriter2 param1, Currency param2) throws IOException {
            param1.valueString(param2.getCurrencyCode());
        }
    }.nullSafe();
    public static final TypeAdapterFactory2 CURRENCY_FACTORY = TypeAdapters.newClassFactory(Currency.class, CURRENCY_ADAPTER);
    public static final TypeAdapter<Calendar> CALENDAR_ADAPTER = new TypeAdapter<Calendar>(){

        @Override
      public Calendar read(JsonReader param1) throws IOException {
         if (param1.peek() == JsonToken.NULL) {
            param1.nextNull();
            return null;
         } else {
            param1.beginObject();
            int v2 = 0;
            int v3 = 0;
            int v4 = 0;
            int v5 = 0;
            int v6 = 0;
            int v7 = 0;

            while (param1.peek() != JsonToken.END_OBJECT) {
               var v8 = param1.nextName();
               int v9 = param1.nextInt();
               if ("year".equals(v8)) {
                  v2 = v9;
               } else if ("month".equals(v8)) {
                  v3 = v9;
               } else if ("dayOfMonth".equals(v8)) {
                  v4 = v9;
               } else if ("hourOfDay".equals(v8)) {
                  v5 = v9;
               } else if ("minute".equals(v8)) {
                  v6 = v9;
               } else if ("second".equals(v8)) {
                  v7 = v9;
               }
            }

            param1.endObject();
            return new GregorianCalendar(v2, v3, v4, v5, v6, v7);
         }
      }

        @Override
        public void write(JsonWriter2 param1, Calendar param2) throws IOException {
            if (param2 == null) {
                param1.nullValue();
                return;
            }
            param1.beginObject();
            param1.name("year");
            param1.valueLong(param2.get(1));
            param1.name("month");
            param1.valueLong(param2.get(2));
            param1.name("dayOfMonth");
            param1.valueLong(param2.get(5));
            param1.name("hourOfDay");
            param1.valueLong(param2.get(11));
            param1.name("minute");
            param1.valueLong(param2.get(12));
            param1.name("second");
            param1.valueLong(param2.get(13));
            param1.endObject();
        }
    };
    public static final TypeAdapterFactory2 CALENDAR_FACTORY = TypeAdapters.newHierarchyFactory(Calendar.class, GregorianCalendar.class, CALENDAR_ADAPTER);
    public static final TypeAdapter<Locale> LOCALE_ADAPTER = new TypeAdapter<Locale>(){

        @Override
        public Locale read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            String v2 = param1.nextString();
            StringTokenizer v3 = new StringTokenizer(v2, "_");
            String v4 = null;
            String v5 = null;
            String v6 = null;
            if (v3.hasMoreElements()) {
                v4 = v3.nextToken();
            }
            if (v3.hasMoreElements()) {
                v5 = v3.nextToken();
            }
            if (v3.hasMoreElements()) {
                v6 = v3.nextToken();
            }
            if (v5 == null && v6 == null) {
                return new Locale(v4);
            }
            if (v6 != null) {
                return new Locale(v4, v5, v6);
            }
            return new Locale(v4, v5);
        }

        @Override
        public void write(JsonWriter2 param1, Locale param2) throws IOException {
            param1.valueString(param2 == null ? null : param2.toString());
        }
    };
    public static final TypeAdapterFactory2 LOCALE_FACTORY = TypeAdapters.newClassFactory(Locale.class, LOCALE_ADAPTER);
    public static final TypeAdapter<JsonElement> JSON_ELEMENT_ADAPTER = new TypeAdapter<JsonElement>(){

        @Override
      public JsonElement read(JsonReader param1) throws IOException {
         if (param1 instanceof JsonTreeReader) {
            return ((JsonTreeReader)param1).nextJsonElement();
         } else {
            switch (param1.peek()) {
               case NUMBER:
                  var v2 = param1.nextString();
                  return new ScalarValueNode(new StringBackedNumber(v2));
               case BOOLEAN:
                  return new ScalarValueNode(param1.nextBoolean());
               case STRING:
                  return new ScalarValueNode(param1.nextString());
               case NULL:
                  param1.nextNull();
                  return UnitValue.INSTANCE;
               case BEGIN_ARRAY:
                  var v3 = new JsonArray();
                  param1.beginArray();

                  while (param1.hasNext()) {
                     v3.addElement(this.read(param1));
                  }

                  param1.endArray();
                  return v3;
               case BEGIN_OBJECT:
                  var v4 = new JsonObject();
                  param1.beginObject();

                  while (param1.hasNext()) {
                     v4.add(param1.nextName(), this.read(param1));
                  }

                  param1.endObject();
                  return v4;
               case END_DOCUMENT:
               case NAME:
               case END_OBJECT:
               case END_ARRAY:
               default:
                  throw new IllegalArgumentException();
            }
         }
      }

        @Override
        public void write(JsonWriter2 param1, JsonElement param2) throws IOException {
            if (param2 == null || param2.isJsonNull()) {
                param1.nullValue();
                return;
            }
            if (!param2.isJsonPrimitive()) {
                if (!param2.isJsonArray()) {
                    if (!param2.isJsonObject()) throw new IllegalArgumentException("Couldn't write " + param2.getClass());
                    param1.beginObject();
                    Iterator<Map.Entry<String, JsonElement>> v3 = param2.getAsJsonObject().entrySet().iterator();
                    while (true) {
                        if (!v3.hasNext()) {
                            param1.endObject();
                            return;
                        }
                        Map.Entry<String, JsonElement> v4 = v3.next();
                        param1.name(v4.getKey());
                        this.write(param1, v4.getValue());
                    }
                }
            } else {
                ScalarValueNode v3 = param2.getAsJsonPrimitive();
                if (v3.isNumber()) {
                    param1.valueNumber(v3.asNumber());
                    return;
                }
                if (v3.isBoolean()) {
                    param1.valueBoolean(v3.asBoolean());
                    return;
                }
                param1.valueString(v3.getAsString());
                return;
            }
            param1.beginArray();
            Iterator<JsonElement> v3 = param2.getAsJsonArray().iterator();
            while (true) {
                if (!v3.hasNext()) {
                    param1.endArray();
                    return;
                }
                JsonElement v4 = v3.next();
                this.write(param1, v4);
            }
        }
    };
    public static final TypeAdapterFactory2 JSON_ELEMENT_FACTORY = TypeAdapters.newSingleTypeFactory(JsonElement.class, JSON_ELEMENT_ADAPTER);
    public static final TypeAdapterFactory2 NEW_FACTORY = new TypeAdapterFactory2(){

        @Override
        public <T> TypeAdapter<T> create(Gson param1, TypeToken3<T> param2) {
            Class<? super T> v3 = param2.getRawType();
            if (Enum.class.isAssignableFrom(v3) && v3 != Enum.class) {
                if (!v3.isEnum()) {
                    v3 = v3.getSuperclass();
                }
                return new EnumTypeAdapter((Class)v3);
            }
            return null;
        }
    };

    public static <TT> TypeAdapterFactory2 newTypeTokenFactory(final TypeToken3<TT> param0, final TypeAdapter<TT> param1) {
        return new TypeAdapterFactory2(){

            @Override
            public <T> TypeAdapter<T> create(Gson param12, TypeToken3<T> param2) {
                return param2.equals(param0) ? (TypeAdapter<T>)(TypeAdapter)param1 : null;
            }
        };
    }

    public static <TT> TypeAdapterFactory2 newClassFactory(final Class<TT> param0, final TypeAdapter<TT> param1) {
        return new TypeAdapterFactory2(){

            @Override
            public <T> TypeAdapter<T> create(Gson param12, TypeToken3<T> param2) {
                if (param2.getRawType() != param0) return null;
                TypeAdapter typeAdapter = param1;
                return typeAdapter;
            }

            public String toString() {
                return "Factory[type=" + param0.getName() + ",adapter=" + param1 + "]";
            }
        };
    }

    public static <TT> TypeAdapterFactory2 newPrimitiveFactory(final Class<TT> param0, final Class<TT> param1, final TypeAdapter<? super TT> param2) {
        return new TypeAdapterFactory2(){

            @Override
            public <T> TypeAdapter<T> create(Gson param12, TypeToken3<T> param22) {
                Class<?> v3 = param22.getRawType();
                if (v3 != param0) {
                    if (v3 != param1) return null;
                }
                TypeAdapter typeAdapter = param2;
                return typeAdapter;
            }

            public String toString() {
                return "Factory[type=" + param1.getName() + "+" + param0.getName() + ",adapter=" + param2 + "]";
            }
        };
    }

    public static <TT> TypeAdapterFactory2 newHierarchyFactory(final Class<TT> param0, final Class<? extends TT> param1, final TypeAdapter<? super TT> param2) {
        return new TypeAdapterFactory2(){

            @Override
            public <T> TypeAdapter<T> create(Gson param12, TypeToken3<T> param22) {
                Class<?> v3 = param22.getRawType();
                if (v3 != param0) {
                    if (v3 != param1) return null;
                }
                TypeAdapter typeAdapter = param2;
                return typeAdapter;
            }

            public String toString() {
                return "Factory[type=" + param0.getName() + "+" + param1.getName() + ",adapter=" + param2 + "]";
            }
        };
    }

    public static <T1> TypeAdapterFactory2 newSingleTypeFactory(final Class<T1> param0, final TypeAdapter<T1> param1) {
        return new TypeAdapterFactory2(){

            public <T2> TypeAdapter<T2> create(Gson param12, TypeToken3<T2> param2) {
                final Class<?> v3 = param2.getRawType();
                if (!param0.isAssignableFrom(v3)) {
                    return null;
                }
                return (TypeAdapter<T2>)(TypeAdapter)new TypeAdapter<T1>(){

                    @Override
                    public void write(JsonWriter2 param8, T1 param9) throws IOException {
                        param1.write(param8, param9);
                    }

                    @Override
                    public T1 read(JsonReader param8) throws IOException {
                        T1 v2 = param1.read(param8);
                        if (v2 != null && !v3.isInstance(v2)) {
                            throw new HttpParserStub("Expected a " + v3.getName() + " but was " + v2.getClass().getName());
                        }
                        return v2;
                    }
                };
            }

            public String toString() {
                return "Factory[typeHierarchy=" + param0.getName() + ",adapter=" + param1 + "]";
            }
        };
    }

    private static final class EnumTypeAdapter<T extends Enum<T>>
    extends TypeAdapter<T> {
        private final Map<String, T> nameToConstant = new HashMap<String, T>();
        private final Map<T, String> constantToName = new HashMap<T, String>();

        public EnumTypeAdapter(Class<T> param1) {
            try {
                Field[] v2 = param1.getDeclaredFields();
                int v3 = v2.length;
                for (int v4 = 0; v4 < v3; ++v4) {
                    final Field v5 = v2[v4];
                    if (!v5.isEnumConstant()) continue;
                    AccessController.doPrivileged(new PrivilegedAction<Void>(){

                        public Void run() {
                            v5.setAccessible(true);
                            return null;
                        }
                    });
                    T v6 = (T)v5.get(null);
                    String v7 = v6.name();
                    SerializedName v8 = v5.getAnnotation(SerializedName.class);
                    if (v8 != null) {
                        v7 = v8.name();
                        for (String v12 : v8.alternateNames()) {
                            this.nameToConstant.put(v12, v6);
                        }
                    }
                    this.nameToConstant.put(v7, v6);
                    this.constantToName.put(v6, v7);
                }
            }
            catch (IllegalAccessException v29) {
                throw new AssertionError((Object)v29);
            }
        }

        @Override
        public T read(JsonReader param1) throws IOException {
            if (param1.peek() == JsonToken.NULL) {
                param1.nextNull();
                return null;
            }
            return (T)((Enum)this.nameToConstant.get(param1.nextString()));
        }

        @Override
        public void write(JsonWriter2 param1, T param2) throws IOException {
            param1.valueString(param2 == null ? null : this.constantToName.get(param2));
        }
    }
}

