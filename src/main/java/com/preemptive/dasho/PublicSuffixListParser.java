package com.preemptive.dasho;

import com.preemptive.dasho.DomainSuffixRule;
import com.preemptive.dasho.PublicSuffixType;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public final class PublicSuffixListParser {
   public List<DomainSuffixRule> parse(Reader param1) throws IOException {
      var v2 = new ArrayList(2);
      var v3 = new BufferedReader(param1);
      PublicSuffixType v4 = null;
      List<String> v5 = null;
      List<String> v6 = null;

      String v7;
      while ((v7 = v3.readLine()) != null) {
         if (!v7.isEmpty()) {
            if (v7.startsWith("//")) {
               if (v4 == null) {
                  if (v7.contains("===BEGIN ICANN DOMAINS===")) {
                     v4 = PublicSuffixType.ICANN;
                  } else if (v7.contains("===BEGIN PRIVATE DOMAINS===")) {
                     v4 = PublicSuffixType.PRIVATE;
                  }
               } else if (v7.contains("===END ICANN DOMAINS===") || v7.contains("===END PRIVATE DOMAINS===")) {
                  if (v5 != null) {
                     v2.add(new DomainSuffixRule(v4, v5, v6));
                  }

                  v4 = null;
                  v5 = null;
                  v6 = null;
               }
            } else if (v4 != null) {
               if (v7.startsWith(".")) {
                  v7 = v7.substring(1);
               }

               boolean v8 = v7.startsWith("!");
               if (v8) {
                  v7 = v7.substring(1);
               }

               if (v8) {
                  if (v6 == null) {
                     v6 = new ArrayList<String>();
                  }

                  v6.add(v7);
               } else {
                  if (v5 == null) {
                     v5 = new ArrayList<String>();
                  }

                  v5.add(v7);
               }
            }
         }
      }

      return v2;
   }
}

