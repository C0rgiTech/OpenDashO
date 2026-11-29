package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.asm.AbstractClassVisitor;

public class SignatureParser {
    private final String descriptor;

    public SignatureParser(String param1) {
        this.descriptor = param1;
    }

   public void parseSignature(AbstractClassVisitor param1) {
      var v2 = this.descriptor;
      int v3 = v2.length();
      int var7;
      if (v2.charAt(0) == '<') {
         var7 = 2;

         char var11;
         do {
            int v5 = v2.indexOf(58, var7);
            param1.visitFormalTypeParameter(v2.substring(var7 - 1, v5));
            var7 = v5 + 1;
            var11 = v2.charAt(var7);
            if (var11 == 'L' || var11 == '[' || var11 == 'T') {
               var7 = parseType(v2, var7, param1.disableHtmlEscaping());
            }

            while ((var11 = v2.charAt(var7++)) == ':') {
               var7 = parseType(v2, var7, param1.visitInterfaceBound());
            }
         } while (var11 != '>');
      } else {
         var7 = 0;
      }

      if (v2.charAt(var7) == '(') {
         var7++;

         while (v2.charAt(var7) != ')') {
            var7 = parseType(v2, var7, param1.beginMethodName());
         }

         var7 = parseType(v2, var7 + 1, param1.visitAnnotationBegin());

         while (var7 < v3) {
            var7 = parseType(v2, var7 + 1, param1.visitAnnotationEnd());
         }
      } else {
         var7 = parseType(v2, var7, param1.setFieldNamingPolicy());

         while (var7 < v3) {
            var7 = parseType(v2, var7, param1.setPrettyPrinting());
         }
      }
   }

    public void parse(AbstractClassVisitor param1) {
        SignatureParser.parseType(this.descriptor, 0, param1);
    }

   private static int parseType(String param0, int param1, AbstractClassVisitor param2) {
      int v3 = param1 + 1;
      char v4 = param0.charAt(param1);
      switch (v4) {
         case 'B':
         case 'C':
         case 'D':
         case 'F':
         case 'I':
         case 'J':
         case 'S':
         case 'V':
         case 'Z':
            param2.addTypeHierarchyAdapter(v4);
            return v3;
         case 'E':
         case 'G':
         case 'H':
         case 'K':
         case 'M':
         case 'N':
         case 'O':
         case 'P':
         case 'Q':
         case 'R':
         case 'U':
         case 'W':
         case 'X':
         case 'Y':
         default:
            throw new IllegalArgumentException();
         case 'L':
            int v6 = v3;
            boolean v7 = false;
            boolean v8 = false;

            while (true) {
               v4 = param0.charAt(v3++);
               if (v4 != '.' && v4 != ';') {
                  if (v4 == '<') {
                     var var12 = param0.substring(v6, v3 - 1);
                     if (v8) {
                        param2.addSerializationFilter(var12);
                     } else {
                        param2.visitAttributeName(var12);
                     }

                     v7 = true;

                     while ((v4 = param0.charAt(v3)) != '>') {
                        switch (v4) {
                           case '*':
                              v3++;
                              param2.reset();
                              break;
                           case '+':
                           case '-':
                              v3 = parseType(param0, v3 + 1, param2.setLongSerializationPolicy(v4));
                              break;
                           case ',':
                           default:
                              v3 = parseType(param0, v3, param2.setLongSerializationPolicy('='));
                        }
                     }
                  }
               } else {
                  if (!v7) {
                     var v9 = param0.substring(v6, v3 - 1);
                     if (v8) {
                        param2.addSerializationFilter(v9);
                     } else {
                        param2.visitAttributeName(v9);
                     }
                  }

                  if (v4 == ';') {
                     param2.appendOpenParen();
                     return v3;
                  }

                  v6 = v3;
                  v7 = false;
                  v8 = true;
               }
            }
         case 'T':
            int v5 = param0.indexOf(59, v3);
            param2.visitTypeVariable(param0.substring(v3, v5));
            return v5 + 1;
         case '[':
            return parseType(param0, v3, param2.enableComplexMapKeys());
      }
   }
}
