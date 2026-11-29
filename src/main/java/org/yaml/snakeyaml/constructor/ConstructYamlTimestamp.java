package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.YamlScalarNodeView;
import java.util.Calendar;
import java.util.TimeZone;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlTimestamp extends AbstractConstruct {
   private Calendar calendar;

   public Calendar getCalendar() {
      return this.calendar;
   }

   @Override
   public Object construct(Node param1) {
      var v2 = (YamlScalarNodeView)param1;
      var v3 = v2.getValue();
      var v4 = SafeConstructor.accessTimestampPattern().matcher(v3);
      if (v4.matches()) {
         var var21 = v4.group(1);
         var var22 = v4.group(2);
         var var23 = v4.group(3);
         this.calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
         this.calendar.clear();
         this.calendar.set(1, Integer.parseInt(var21));
         this.calendar.set(2, Integer.parseInt(var22) - 1);
         this.calendar.set(5, Integer.parseInt(var23));
         return this.calendar.getTime();
      } else {
         v4 = SafeConstructor.accessDatePattern().matcher(v3);
         if (!v4.matches()) {
            throw new YAMLException("Unexpected timestamp: " + v3);
         } else {
            var v5 = v4.group(1);
            var v6 = v4.group(2);
            var v7 = v4.group(3);
            var v8 = v4.group(4);
            var v9 = v4.group(5);
            var v10 = v4.group(6);
            var v11 = v4.group(7);
            if (v11 != null) {
               v10 = v10 + "." + v11;
            }

            double v12 = Double.parseDouble(v10);
            int v14 = (int)Math.round(Math.floor(v12));
            int v15 = (int)Math.round((v12 - v14) * 1000.0);
            var v16 = v4.group(8);
            var v17 = v4.group(9);
            TimeZone v19;
            if (v16 != null) {
               var v18 = v17 != null ? ":" + v17 : "00";
               v19 = TimeZone.getTimeZone("GMT" + v16 + v18);
            } else {
               v19 = TimeZone.getTimeZone("UTC");
            }

            this.calendar = Calendar.getInstance(v19);
            this.calendar.set(1, Integer.parseInt(v5));
            this.calendar.set(2, Integer.parseInt(v6) - 1);
            this.calendar.set(5, Integer.parseInt(v7));
            this.calendar.set(11, Integer.parseInt(v8));
            this.calendar.set(12, Integer.parseInt(v9));
            this.calendar.set(13, v14);
            this.calendar.set(14, v15);
            return this.calendar.getTime();
         }
      }
   }
}
