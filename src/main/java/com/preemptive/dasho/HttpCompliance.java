package com.preemptive.dasho;

import com.preemptive.dasho.HttpComplianceOption;
import com.preemptive.dasho.HttpUri;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

public enum HttpCompliance {
    LEGACY(HttpCompliance.parseViolations("0,METHOD_CASE_SENSITIVE")),
    RFC2616_LEGACY(HttpCompliance.parseViolations("RFC2616,-FIELD_COLON,-METHOD_CASE_SENSITIVE,-TRANSFER_ENCODING_WITH_CONTENT_LENGTH,-MULTIPLE_CONTENT_LENGTHS")),
    RFC2616(HttpCompliance.parseViolations("RFC2616")),
    RFC7230_LEGACY(HttpCompliance.parseViolations("RFC7230,-METHOD_CASE_SENSITIVE")),
    RFC7230(HttpCompliance.parseViolations("RFC7230")),
    RFC7230_STRICT(HttpCompliance.parseViolations("RFC7230,NO_AMBIGUOUS_PATH_SEGMENTS,NO_AMBIGUOUS_PATH_SEPARATORS")),
    @Deprecated
    CUSTOM0(HttpCompliance.fromPropertyValue("CUSTOM0")),
    @Deprecated
    CUSTOM1(HttpCompliance.fromPropertyValue("CUSTOM1")),
    @Deprecated
    CUSTOM2(HttpCompliance.fromPropertyValue("CUSTOM2")),
    @Deprecated
    CUSTOM3(HttpCompliance.fromPropertyValue("CUSTOM3"));

    private static final Map<HttpComplianceOption, HttpCompliance> BY_VIOLATION = new HashMap<HttpComplianceOption, HttpCompliance>();
    private final EnumSet<HttpComplianceOption> allowed;
    private static EnumMap<HttpUri.UriCompliance, HttpComplianceOption> VIOLATION_SECTIONS;

    private static EnumSet<HttpComplianceOption> fromPropertyValue(String param0) {
        String string;
        String v1 = System.getProperty(HttpCompliance.class.getName() + param0);
        if (v1 == null) {
            string = "*";
            return HttpCompliance.parseViolations(string);
        }
        string = v1;
        return HttpCompliance.parseViolations(string);
    }

   public static EnumSet<HttpComplianceOption> parseViolations(String param0) {
      String[] v1 = param0.split("\\s*,\\s*");
      int v2 = 0;
      String v3 = v1[0];
      EnumSet<HttpComplianceOption> v5;
      switch (v3) {
         case "0":
            v5 = EnumSet.noneOf(HttpComplianceOption.class);
            v2 = 1;
            break;
         case "RFC2616":
            v2 = 1;
            v5 = EnumSet.complementOf(
               EnumSet.of(
                  HttpComplianceOption.NO_LINE_FOLDING,
                  HttpComplianceOption.NO_HTTP_0_9,
                  HttpComplianceOption.NO_AMBIGUOUS_PATH_SEGMENTS,
                  HttpComplianceOption.NO_AMBIGUOUS_PATH_SEPARATORS,
                  HttpComplianceOption.UTF16_ENCODING,
                  HttpComplianceOption.NO_AMBIGUOUS_EMPTY_SEGMENT,
                  HttpComplianceOption.NO_AMBIGUOUS_PATH_ENCODING
               )
            );
            break;
         case "*":
         case "RFC7230":
            v2 = 1;
            v5 = EnumSet.complementOf(
               EnumSet.of(
                  HttpComplianceOption.NO_AMBIGUOUS_PATH_SEGMENTS,
                  HttpComplianceOption.NO_AMBIGUOUS_PATH_SEPARATORS,
                  HttpComplianceOption.UTF16_ENCODING,
                  HttpComplianceOption.NO_AMBIGUOUS_EMPTY_SEGMENT,
                  HttpComplianceOption.NO_AMBIGUOUS_PATH_ENCODING
               )
            );
            break;
         default:
            v5 = EnumSet.noneOf(HttpComplianceOption.class);
      }

      while (v2 < v1.length) {
         v3 = v1[v2++];
         boolean var8 = v3.startsWith("-");
         if (var8) {
            v3 = v3.substring(1);
         }

         HttpComplianceOption v6 = HttpComplianceOption.valueOf(v3);
         if (var8) {
            v5.remove(v6);
         } else {
            v5.add(v6);
         }
      }

      return v5;
   }

    public static HttpCompliance ofViolation(HttpComplianceOption param0) {
        return BY_VIOLATION.get(param0);
    }

    private HttpCompliance(EnumSet<HttpComplianceOption> param3) {
        this.allowed = param3;
    }

    public EnumSet<HttpComplianceOption> getAllowed() {
        return this.allowed;
    }

   public static String getSectionName(HttpCompliance param0, HttpUri param1) {
      for (HttpUri.UriCompliance v5 : HttpUri.UriCompliance.values()) {
         if (param1.hasViolation(v5) && (param0 == null || param0.getAllowed().contains(VIOLATION_SECTIONS.get(v5)))) {
            return v5.getName();
         }
      }

      return null;
   }

    static {
        for (HttpComplianceOption v3 : HttpComplianceOption.values()) {
            for (HttpCompliance v7 : HttpCompliance.values()) {
                if (!v7.getAllowed().contains(v3)) continue;
                HttpCompliance.BY_VIOLATION.put(v3, v7);
                break;
            }
        }
        HttpCompliance.VIOLATION_SECTIONS = new EnumMap<HttpUri.UriCompliance, HttpComplianceOption>(HttpUri.UriCompliance.class);
        for (HttpUri.UriCompliance v11 : HttpUri.UriCompliance.values()) {
            switch (v11) {
                case LEGACY: {
                    HttpCompliance.VIOLATION_SECTIONS.put(v11, HttpComplianceOption.NO_AMBIGUOUS_PATH_SEPARATORS);
                    break;
                }
                case NONE: {
                    HttpCompliance.VIOLATION_SECTIONS.put(v11, HttpComplianceOption.NO_AMBIGUOUS_PATH_SEGMENTS);
                    break;
                }
                case STRICT: {
                    HttpCompliance.VIOLATION_SECTIONS.put(v11, HttpComplianceOption.NO_AMBIGUOUS_PATH_PARAMETERS);
                    break;
                }
                case DEFAULT: {
                    HttpCompliance.VIOLATION_SECTIONS.put(v11, HttpComplianceOption.NO_AMBIGUOUS_PATH_ENCODING);
                    break;
                }
                case SPECIAL: {
                    HttpCompliance.VIOLATION_SECTIONS.put(v11, HttpComplianceOption.NO_AMBIGUOUS_EMPTY_SEGMENT);
                    break;
                }
                case AMBIGUOUS: {
                    HttpCompliance.VIOLATION_SECTIONS.put(v11, HttpComplianceOption.UTF16_ENCODING);
                    break;
                }
                default: {
                    throw new IllegalStateException();
                }
            }
        }
    }


}
