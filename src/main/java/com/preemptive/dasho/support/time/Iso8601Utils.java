package com.preemptive.dasho.support.time;

import java.text.ParseException;
import java.text.ParsePosition;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class Iso8601Utils {
    private static final TimeZone TIME_ZONE_UTC = TimeZone.getTimeZone("UTC");

    public static Date parseIso8601(String param0, ParsePosition param1) throws ParseException {
        try {
            int v3 = param1.getIndex();
            int v4 = Iso8601Utils.parseIntRange(param0, v3, v3 += 4);
            if (Iso8601Utils.checkOffset(param0, v3, '-')) {
                // empty if block
            }
            int v5 = Iso8601Utils.parseIntRange(param0, ++v3, v3 += 2);
            if (Iso8601Utils.checkOffset(param0, v3, '-')) {
                // empty if block
            }
            int v6 = Iso8601Utils.parseIntRange(param0, ++v3, v3 += 2);
            int v7 = 0;
            int v8 = 0;
            int v9 = 0;
            int v10 = 0;
            boolean v11 = Iso8601Utils.checkOffset(param0, v3, 'T');
            if (!v11 && param0.length() <= v3) {
                param1.setIndex(v3);
                GregorianCalendar calendar = new GregorianCalendar(Iso8601Utils.TIME_ZONE_UTC);
                calendar.set(v4, v5 - 1, v6);
                return calendar.getTime();
            }
            if (v11) {
                int v42 = ++v3;
                v3 = v42 + 2;
                v7 = Iso8601Utils.parseIntRange(param0, v42, v3);
                if (Iso8601Utils.checkOffset(param0, v3, ':')) {
                    ++v3;
                }
                v42 = v3;
                v3 += 2;
                v8 = Iso8601Utils.parseIntRange(param0, v42, v3);
                if (Iso8601Utils.checkOffset(param0, v3, ':')) {
                    ++v3;
                }
                if (param0.length() > v3) {
                    char v12 = param0.charAt(v3);
                    if (v12 != 'Z' && v12 != '+' && v12 != '-') {
                        v42 = v3;
                        v3 += 2;
                        v9 = Iso8601Utils.parseIntRange(param0, v42, v3);
                        if (v9 > 59 && v9 < 63) {
                            v9 = 59;
                        }
                        if (Iso8601Utils.checkOffset(param0, v3, '.')) {
                            int v13 = Iso8601Utils.parseInt(param0, ++v3 + 1);
                            int v14 = Math.min(v13, v3 + 3);
                            int v15 = Iso8601Utils.parseIntRange(param0, v3, v14);
                            switch (v14 - v3) {
                                case 1: {
                                    v10 = v15 * 100;
                                    break;
                                }
                                case 2: {
                                    v10 = v15 * 10;
                                    break;
                                }
                                default: {
                                    v10 = v15;
                                }
                            }
                            v3 = v13;
                        }
                    }
                }
            }
            if (param0.length() <= v3) {
                throw new IllegalArgumentException("No time zone indicator");
            }
            TimeZone v32 = null;
            int v35 = param0.charAt(v3);
            if (v35 == 90) {
                v32 = Iso8601Utils.TIME_ZONE_UTC;
                ++v3;
            } else {
                if (v35 != 43 && v35 != 45) {
                    throw new IndexOutOfBoundsException("Invalid time zone indicator '" + (char)v35 + "'");
                }
                String v36 = param0.substring(v3);
                v36 = v36.length() >= 5 ? v36 : v36 + "00";
                v3 += v36.length();
                if ("+0000".equals(v36) || "+00:00".equals(v36)) {
                    v32 = Iso8601Utils.TIME_ZONE_UTC;
                } else {
                    String v39 = "GMT" + v36;
                    v32 = TimeZone.getTimeZone(v39);
                    String v16 = v32.getID();
                    if (!v16.equals(v39)) {
                        String v17 = v16.replace(":", "");
                        if (!v17.equals(v39)) {
                            throw new IndexOutOfBoundsException("Mismatching time zone indicator: " + v39 + " given, resolves to " + v32.getID());
                        }
                    }
                }
            }
            GregorianCalendar v38 = new GregorianCalendar(v32);
            v38.setLenient(false);
            v38.set(1, v4);
            v38.set(2, v5 - 1);
            v38.set(5, v6);
            v38.set(11, v7);
            v38.set(12, v8);
            v38.set(13, v9);
            v38.set(14, v10);
            param1.setIndex(v3);
            return v38.getTime();
        }
        catch (IndexOutOfBoundsException numberFormatException) {
            String v21 = param0 == null ? null : '"' + param0 + '"';
            String v4 = numberFormatException.getMessage();
            if (v4 == null || v4.isEmpty()) {
                v4 = "(" + numberFormatException.getClass().getName() + ")";
            }
            ParseException v5 = new ParseException("Failed to parse date [" + v21 + "]: " + v4, param1.getIndex());
            v5.initCause(numberFormatException);
            throw v5;
        }
        catch (NumberFormatException numberFormatException) {
            String v21 = param0 == null ? null : '"' + param0 + '"';
            String v4 = numberFormatException.getMessage();
            if (v4 == null || v4.isEmpty()) {
                v4 = "(" + numberFormatException.getClass().getName() + ")";
            }
            ParseException v5 = new ParseException("Failed to parse date [" + v21 + "]: " + v4, param1.getIndex());
            v5.initCause(numberFormatException);
            throw v5;
        }
        catch (IllegalArgumentException numberFormatException) {
            String v21 = param0 == null ? null : '"' + param0 + '"';
            String v4 = numberFormatException.getMessage();
            if (v4 == null || v4.isEmpty()) {
                v4 = "(" + numberFormatException.getClass().getName() + ")";
            }
            ParseException v5 = new ParseException("Failed to parse date [" + v21 + "]: " + v4, param1.getIndex());
            v5.initCause(numberFormatException);
            throw v5;
        }
    }

    private static boolean checkOffset(String param0, int param1, char param2) {
        return param1 < param0.length() && param0.charAt(param1) == param2;
    }

    private static int parseIntRange(String param0, int param1, int param2) throws NumberFormatException {
        int v5;
        if (param1 < 0 || param2 > param0.length() || param1 > param2) {
            throw new NumberFormatException(param0);
        }
        int v3 = param1;
        int v4 = 0;
        if (v3 < param2) {
            if ((v5 = Character.digit(param0.charAt(v3++), 10)) < 0) {
                throw new NumberFormatException("Invalid number: " + param0.substring(param1, param2));
            }
            v4 = -v5;
        }
        while (v3 < param2) {
            if ((v5 = Character.digit(param0.charAt(v3++), 10)) < 0) {
                throw new NumberFormatException("Invalid number: " + param0.substring(param1, param2));
            }
            v4 *= 10;
            v4 -= v5;
        }
        return -v4;
    }

    private static int parseInt(String param0, int param1) {
        int v2 = param1;
        while (v2 < param0.length()) {
            char v3 = param0.charAt(v2);
            if (v3 < '0') return v2;
            if (v3 > '9') {
                return v2;
            }
            ++v2;
        }
        return param0.length();
    }
}
