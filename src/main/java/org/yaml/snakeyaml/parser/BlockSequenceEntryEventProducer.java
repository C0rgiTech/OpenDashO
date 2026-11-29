package org.yaml.snakeyaml.parser;

import com.preemptive.dasho.support.logging.ParseErrorLocation;
import com.preemptive.dasho.support.yaml.YamlEventProvider;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.SequenceEndEvent;
import org.yaml.snakeyaml.tokens.BlockEntryToken;
import org.yaml.snakeyaml.tokens.Token;

public class BlockSequenceEntryEventProducer implements YamlEventProvider {
    private final ParserImpl this$0;
   BlockSequenceEntryEventProducer(ParserImpl param1) {
      this.this$0 = param1;
   }

   @Override
   public Event getEvent() {
      if (this.this$0.scanner.checkToken(Token.ID.BLOCK_ENTRY)) {
         var var4 = (BlockEntryToken)this.this$0.scanner.getToken();
         if (!this.this$0.scanner.checkToken(Token.ID.BLOCK_ENTRY, Token.ID.BLOCK_END)) {
            ParserImpl.getStates(this.this$0).push(new BlockSequenceEntryEventProducer(this.this$0));
            return new BlockNodeEventProducer(this.this$0).getEvent();
         } else {
            ParserImpl.setState(this.this$0, new BlockSequenceEntryEventProducer(this.this$0));
            return ParserImpl.access$createScalarEvent(this.this$0, var4.getEndMark());
         }
      } else if (!this.this$0.scanner.checkToken(Token.ID.BLOCK_END)) {
         var var3 = this.this$0.scanner.peekToken();
         throw new ParserException(
            "while parsing a block collection",
            (ParseErrorLocation)ParserImpl.getMarks(this.this$0).pop(),
            "expected <block end>, but found '" + var3.getTokenId() + "'",
            var3.getStartMark()
         );
      } else {
         var v1 = this.this$0.scanner.getToken();
         SequenceEndEvent v2 = new SequenceEndEvent(v1.getStartMark(), v1.getEndMark());
         ParserImpl.setState(this.this$0, (YamlEventProvider)ParserImpl.getStates(this.this$0).pop());
         ParserImpl.getMarks(this.this$0).pop();
         return v2;
      }
   }
}
