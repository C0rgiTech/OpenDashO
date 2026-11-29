package com.preemptive.dasho;

import com.preemptive.dasho.IntFlagPredicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.WeakHashMap;

public final class PredicateRegistry {
    private static int defaultGroup = 7;
    private static int primaryGroup = 25088;
    private static int secondaryGroup = 8704;
    private static final HashMap<String, IntFlagPredicate> CACHE = new HashMap();
    private static final WeakHashMap<String, IntFlagPredicate> WEAK_CACHE = new WeakHashMap();
    private static IntFlagPredicate DEFAULT;

    private static void register(IntFlagPredicate param0) {
        CACHE.put(param0.toString(), param0);
    }

   public static IntFlagPredicate lookup(String param0) {
      if (param0 == null) {
         return DEFAULT;
      } else {
         param0 = param0.trim().toLowerCase();
         var v1 = WEAK_CACHE.get(param0);
         if (v1 != null) {
            return v1;
         } else if (param0.length() == 0) {
            return DEFAULT;
         } else {
            var v2 = param0.split("\\s");
            if (v2.length == 1) {
               var var10 = CACHE.get(v2[0]);
               return var10 == null ? DEFAULT : var10;
            } else {
               var v3 = new PredicateRegistry.PredicateList();

               for (Object v7 : v2) {
                  var v8 = CACHE.get(v7);
                  if (v8 != null && !v3.contains(v8)) {
                     v3.add(v8);
                  }
               }

               int v4 = v3.size();
               if (v4 == 0) {
                  return DEFAULT;
               } else if (v4 == 1) {
                  return v3.get(0);
               } else {
                  v3.trimToSize();
                  WEAK_CACHE.put(param0, v3);
                  return v3;
               }
            }
         }
      }
   }

    public static boolean isKnown(String param0) {
        if (param0 == null) {
            return true;
        }
        if ((param0 = param0.trim().toLowerCase()).length() == 0) {
            return true;
        }
        IntFlagPredicate v1 = CACHE.get(param0);
        return v1 != null;
    }

    public static List<String> find(String param0, String param1, String param2) {
        if (param0 == null) return new ArrayList<String>();
        if (param0.length() == 0) {
            return new ArrayList<String>();
        }
        ArrayList<String> v3 = new ArrayList<String>();
        String[] v4 = param0.split("\\s");
        int v5 = v4.length;
        int v6 = 0;
        while (v6 < v5) {
            String v7 = v4[v6];
            boolean v8 = PredicateRegistry.isKnown(v7 = v7.toLowerCase().trim());
            if (!v8) {
                String v9 = param1.replace("$1", v7);
                v9 = v9.replace("$2", param2);
                v3.add(v9);
            }
            ++v6;
        }
        return v3;
    }

    public static /* synthetic */ int getPrimaryGroup() {
        return 7;
    }

    public static /* synthetic */ int getSecondaryGroup() {
        return 25088;
    }

    public static /* synthetic */ int getDefaultGroup() {
        return 8704;
    }

    static {
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x400) != 0;
            }

            public String toString() {
                return "abstract";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x400) == 0;
            }

            public String toString() {
                return "!abstract";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x10) != 0;
            }

            public String toString() {
                return "final";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x10) != 0) return false;
                return true;
            }

            public String toString() {
                return "!final";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 8) == 0) return false;
                return true;
            }

            public String toString() {
                return "static";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 8) != 0) return false;
                return true;
            }

            public String toString() {
                return "!static";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 7) == 0;
            }

            public String toString() {
                return "default";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 7) == 0) return false;
                return true;
            }

            public String toString() {
                return "!default";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 1) == 0) return false;
                return true;
            }

            public String toString() {
                return "public";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 1) != 0) return false;
                return true;
            }

            public String toString() {
                return "!public";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 4) == 0) return false;
                return true;
            }

            public String toString() {
                return "protected";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 4) == 0;
            }

            public String toString() {
                return "!protected";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 2) == 0) return false;
                return true;
            }

            public String toString() {
                return "private";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 2) != 0) return false;
                return true;
            }

            public String toString() {
                return "!private";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x100) != 0;
            }

            public String toString() {
                return "native";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x100) != 0) return false;
                return true;
            }

            public String toString() {
                return "!native";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x800) == 0) return false;
                return true;
            }

            public String toString() {
                return "strictfp";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x800) == 0;
            }

            public String toString() {
                return "!strictfp";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x20) == 0) return false;
                return true;
            }

            public String toString() {
                return "synchronized";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x20) != 0) return false;
                return true;
            }

            public String toString() {
                return "!synchronized";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x80) != 0;
            }

            public String toString() {
                return "transient";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x80) != 0) return false;
                return true;
            }

            public String toString() {
                return "!transient";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x40) != 0;
            }

            public String toString() {
                return "volatile";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x40) != 0) return false;
                return true;
            }

            public String toString() {
                return "!volatile";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x6200) != 0) return false;
                return true;
            }

            public String toString() {
                return "class";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x6200) == 0) return false;
                return true;
            }

            public String toString() {
                return "!class";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x6200) == 512;
            }

            public String toString() {
                return "interface";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x6200) == 512) return false;
                return true;
            }

            public String toString() {
                return "!interface";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x6200) == 16384;
            }

            public String toString() {
                return "enum";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x6200) == 16384) return false;
                return true;
            }

            public String toString() {
                return "!enum";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x2200) == 8704;
            }

            public String toString() {
                return "annotation";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x2200) != 8704;
            }

            public String toString() {
                return "!annotation";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                if ((param1 & 0x1000) == 0) return false;
                return true;
            }

            public String toString() {
                return "synthetic";
            }
        });
        PredicateRegistry.register(new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return (param1 & 0x1000) == 0;
            }

            public String toString() {
                return "!synthetic";
            }
        });
        DEFAULT = new IntFlagPredicate(){

            @Override
            public boolean accept(int param1) {
                return true;
            }

            public String toString() {
                return "";
            }
        };
    }

    private static class PredicateList
    extends ArrayList<IntFlagPredicate>
    implements IntFlagPredicate {
        private PredicateList() {
        }

        @Override
        public boolean accept(int param1) {
            for (IntFlagPredicate v3 : this) {
                if (v3.accept(param1)) continue;
                return false;
            }
            return true;
        }

        @Override
        public String toString() {
            StringBuilder v1 = new StringBuilder();
            Iterator v2 = this.iterator();
            while (v2.hasNext()) {
                IntFlagPredicate v3 = (IntFlagPredicate)v2.next();
                v1.append(v1.length() > 0 ? " " : "").append(v3.toString());
            }
            return v1.toString();
        }

    }
}

