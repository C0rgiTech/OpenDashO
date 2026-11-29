package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.MappingEndEvent;
import org.yaml.snakeyaml.tokens.Token;

public class BlockMappingKeyEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   BlockMappingKeyEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      if (this.this$0.scanner.checkToken(Token.ID.KEY)) {
         var var4 = this.this$0.scanner.getToken();
         if (!this.this$0.scanner.checkToken(Token.ID.KEY, Token.ID.VALUE, Token.ID.BLOCK_END)) {
            ParserImpl.getStates(this.this$0).push(new BlockMappingValueEventProducer(this.this$0));
            return ParserImpl.access$parseBlockNode(this.this$0);
         } else {
            ParserImpl.setState(this.this$0, new BlockMappingValueEventProducer(this.this$0));
            return ParserImpl.access$createScalarEvent(this.this$0, var4.getEndMark());
         }
      } else if (!this.this$0.scanner.checkToken(Token.ID.BLOCK_END)) {
         var var3 = this.this$0.scanner.peekToken();
         throw new ParserException(
            "while parsing a block mapping",
            (ParseErrorLocation)ParserImpl.getMarks(this.this$0).pop(),
            "expected <block end>, but found '" + var3.getTokenId() + "'",
            var3.getStartMark()
         );
      } else {
         var v1 = this.this$0.scanner.getToken();
         var v2 = new MappingEndEvent(v1.getStartMark(), v1.getEndMark());
         ParserImpl.setState(this.this$0, (YamlEventProvider)ParserImpl.getStates(this.this$0).pop());
         ParserImpl.getMarks(this.this$0).pop();
         return v2;
      }
   }
}
