package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;

public class FlowMappingEmptyValueEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   FlowMappingEmptyValueEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      ParserImpl.setState(this.this$0, new FlowMappingKeyEventProducer(this.this$0, false));
      return ParserImpl.access$createScalarEvent(this.this$0, this.this$0.scanner.peekToken().getStartMark());
   }
}
