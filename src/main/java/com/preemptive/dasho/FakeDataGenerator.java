package com.preemptive.dasho;

import com.preemptive.dasho.RandomSource;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class FakeDataGenerator {
    public RandomSource random = RandomSource.getInstance();
    private static final List<String> TEXT_SAMPLES;
    private static final List<String> ENCODED_SAMPLES;
    private static final List<String> SYMBOL_SAMPLES;

    private static List<String> charRange(int param0, int param1) {
        ArrayList<String> v2 = new ArrayList<String>();
        int v3 = param0;
        while (v3 <= param1) {
            v2.add(new String(Character.toChars(v3)));
            ++v3;
        }
        return v2;
    }

    public String nextValue() {
        int v1 = this.random.nextInt(6);
        switch (v1) {
            case 1: {
                return this.randomIpAddress();
            }
            default: {
                return this.random.pickElement(ENCODED_SAMPLES);
            }
            case 0: {
                return this.randomUuid();
            }
            case 4: {
                return this.random.pickElement(TEXT_SAMPLES);
            }
            case 2: {
                return this.randomMacAddress();
            }
            case 3: 
        }
        return this.random.pickElement(SYMBOL_SAMPLES);
    }

    private final String randomUuid() {
        return UUID.randomUUID().toString();
    }

    private final String randomIpAddress() {
        switch (this.random.nextInt(3)) {
            default: {
                return String.format("192.168.%d.%d", this.random.nextInt(256), this.random.nextInt(256));
            }
            case 0: {
                return String.format("10.%d.%d.%d", this.random.nextInt(256), this.random.nextInt(256), this.random.nextInt(256));
            }
            case 1: 
        }
        return String.format("172.%d.%d.%d", this.random.nextInt(16) + 16, this.random.nextInt(256), this.random.nextInt(256));
    }

    private final String randomMacAddress() {
        StringBuilder v1 = new StringBuilder(String.format("fd%02x", this.random.nextInt(256)));
        int v2 = 0;
        while (v2 < 7) {
            v1.append(String.format(":%04x", this.random.nextInt(65536)));
            ++v2;
        }
        return v1.toString();
    }

    static {
        ArrayList<String> v0 = new ArrayList<String>();
        v0.add("127.0.0.1");
        v0.add("localhost");
        v0.add("http://localhost/%s");
        v0.add("https://localhost/%s");
        v0.add("Error occurred in %s.");
        v0.add("Exception occurred in %s.");
        v0.add("Login");
        v0.add("Password");
        v0.add("Error");
        v0.add("Warning");
        v0.add("Info");
        v0.add("forty-two");
        v0.add("3.1415926536");
        v0.add("112358132134");
        v0.add("235711131719");
        v0.add("12345");
        v0.add("123456");
        v0.add("1234567");
        v0.add("12345678");
        v0.add("123456789");
        v0.add("111111");
        v0.add("123123");
        v0.add("1q2w3e4r");
        v0.add("admin");
        v0.add("root");
        v0.add("qwerty");
        v0.add("password");
        v0.add("password1");
        v0.add("p@$$w0rd");
        v0.add("Cupcake");
        v0.add("Donut");
        v0.add("Eclair");
        v0.add("Froyo");
        v0.add("Gingerbread");
        v0.add("Honeycomb");
        v0.add("Ice Cream Sandwich");
        v0.add("Jelly Bean");
        v0.add("KitKat");
        v0.add("Lollipop");
        v0.add("Marshmallow");
        v0.add("Nougat");
        v0.add("Oreo");
        v0.add("Pie");
        v0.add("Accabl\u00c3\u00a9 de paresse et de m\u00c3\u00a9lancolie,");
        v0.add("Je resve dans un lict o\u00c3\u00b9 je suis fagot\u00c3\u00a9,");
        v0.add("Comme un li\u00c3\u00a8vre sans os qui dort dans un past\u00c3\u00a9");
        v0.add("Ou comme un Dom Quichot en sa morne folie.");
        v0.add("L\u00c3\u00a0, sans me soucier des guerres d\u00e2\u20ac\u2122Italie,");
        v0.add("Du comte Palatin, ny de sa royaut\u00c3\u00a9,");
        v0.add("Je consacre un bel hymne \u00c3\u00a0 cette oisivet\u00c3\u00a9");
        v0.add("O\u00c3\u00b9 mon ame en langueur est comme ensevelie.");
        v0.add("Je trouve ce plaisir si doux et si charmant,");
        v0.add("Que je croy que les biens me viendront en dormant,");
        v0.add("Puisque je voy des-j\u00c3\u00a0 s\u00e2\u20ac\u2122en enfler ma bedaine,");
        v0.add("Et hay tant le travail, que, les yeux entr\u00e2\u20ac\u2122ouverts,");
        v0.add("Une main hors des draps, cher Baudoin, \u00c3\u00a0 peine");
        v0.add("Ay-je pu me r\u00c3\u00a9soudre \u00c3\u00a0 t\u00e2\u20ac\u2122escrire ces vers.");
        v0.add("WHO is Silvia? What is she?");
        v0.add("That all our swains commend her?");
        v0.add("Holy, fair, and wise is she;");
        v0.add("The heaven such grace did lend her,");
        v0.add("That she might admired be.");
        v0.add("Is she kind as she is fair?");
        v0.add("For beauty lives with kindness:");
        v0.add("Love doth to her eyes repair,");
        v0.add("To help him of his blindness;");
        v0.add("And, being help'd, inhabits there.");
        v0.add("Then to Silvia let us sing,");
        v0.add("That Silvia is excelling;");
        v0.add("She excels each mortal thing");
        v0.add("Upon the dull earth dwelling:");
        v0.add("To her let us garlands bring.");
        TEXT_SAMPLES = Collections.unmodifiableList(v0);
        v0 = new ArrayList();
        Base64.Encoder v1 = Base64.getEncoder();
        for (String v3 : TEXT_SAMPLES) {
            v0.add(v1.encodeToString(v3.getBytes(StandardCharsets.UTF_8)));
        }
        ENCODED_SAMPLES = Collections.unmodifiableList(v0);
        v0 = new ArrayList();
        v0.add(":)");
        v0.add(":-)");
        v0.add(";)");
        v0.add(";-)");
        v0.add(":(");
        v0.add(";(");
        v0.add(">>------>");
        v0.add("(^_^)");
        v0.add("[o_o]");
        v0.add("(^.^)");
        v0.add("(\".\")");
        v0.add("($.$)");
        v0.add("|_|>");
        v0.add("<%%%%|==========>");
        v0.add("`o##o>");
        v0.add(">++('>");
        v0.add("//O\\\\");
        v0.add("___/<^>\\___");
        v0.add("(<>..<>)");
        v0.add("=(:o)");
        v0.add("O='`o");
        v0.add("]:->");
        v0.add("=):-)");
        v0.add(".-=-.");
        v0.add(".-=o=-.");
        v0.add("=_O");
        v0.add("=^_^=");
        v0.addAll(FakeDataGenerator.charRange(128512, 128576));
        v0.addAll(FakeDataGenerator.charRange(128581, 128591));
        v0.addAll(FakeDataGenerator.charRange(128640, 128709));
        v0.addAll(FakeDataGenerator.charRange(128768, 128883));
        SYMBOL_SAMPLES = Collections.unmodifiableList(v0);
    }
}

