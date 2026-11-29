package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;

public class BlockSequenceFirstEntryEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   BlockSequenceFirstEntryEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      var v1 = this.this$0.scanner.getToken();
      ParserImpl.getMarks(this.this$0).push(v1.getStartMark());
      try {
         java.lang.reflect.Constructor<BlockSequenceEntryEventProducer> v2 = BlockSequenceEntryEventProducer.class.getDeclaredConstructor(ParserImpl.class);
         v2.setAccessible(true);
         return v2.newInstance(this.this$0).getEvent();
      } catch (ReflectiveOperationException v3) {
         throw new IllegalStateException("Unable to instantiate " + BlockSequenceEntryEventProducer.class.getName(), v3);
      }
   }
}
