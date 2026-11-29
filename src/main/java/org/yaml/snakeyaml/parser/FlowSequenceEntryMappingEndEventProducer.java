package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.MappingEndEvent;

public class FlowSequenceEntryMappingEndEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   FlowSequenceEntryMappingEndEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      ParserImpl.setState(this.this$0, new FlowSequenceEntryEventProducer(this.this$0, false));
      var v1 = this.this$0.scanner.peekToken();
      return new MappingEndEvent(v1.getStartMark(), v1.getEndMark());
   }
}
