package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;

public class BlockNodeEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   public BlockNodeEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      return ParserImpl.access$parseNode(this.this$0, true, false);
   }
}
