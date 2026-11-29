package org.yaml.snakeyaml.scanner;

import com.preemptive.dasho.support.text.CharacterClass;
import com.preemptive.dasho.bytecode.analysis.ObjectArrayStack;
import com.preemptive.dasho.support.logging.ParseErrorLocation;
import com.preemptive.dasho.support.collections.SimpleKey;
import com.preemptive.dasho.support.collections.SuffixedNamePair;
import com.preemptive.dasho.support.http.UriCodec;
import com.preemptive.dasho.support.yaml.YamlDumperOptions;
import com.preemptive.dasho.support.yaml.YamlTokenScanner;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.reader.Reader;
import org.yaml.snakeyaml.tokens.AliasToken;
import org.yaml.snakeyaml.tokens.AnchorToken;
import org.yaml.snakeyaml.tokens.BlockEndToken;
import org.yaml.snakeyaml.tokens.BlockEntryToken;
import org.yaml.snakeyaml.tokens.BlockMappingStartToken;
import org.yaml.snakeyaml.tokens.BlockSequenceStartToken;
import org.yaml.snakeyaml.tokens.DirectiveToken;
import org.yaml.snakeyaml.tokens.DocumentEndToken;
import org.yaml.snakeyaml.tokens.DocumentStartToken;
import org.yaml.snakeyaml.tokens.FlowEntryToken;
import org.yaml.snakeyaml.tokens.FlowMappingEndToken;
import org.yaml.snakeyaml.tokens.FlowMappingStartToken;
import org.yaml.snakeyaml.tokens.FlowSequenceEndToken;
import org.yaml.snakeyaml.tokens.FlowSequenceStartToken;
import org.yaml.snakeyaml.tokens.KeyToken;
import org.yaml.snakeyaml.tokens.ScalarToken;
import org.yaml.snakeyaml.tokens.StreamEndToken;
import org.yaml.snakeyaml.tokens.StreamStartToken;
import org.yaml.snakeyaml.tokens.TagToken;
import org.yaml.snakeyaml.tokens.Token;
import org.yaml.snakeyaml.tokens.ValueToken;

public final class ScannerImpl
implements YamlTokenScanner {
    private static final Pattern NON_HEX_PATTERN = Pattern.compile("[^0-9A-Fa-f]");
    public static final Map<Character, String> ESCAPE_REPLACEMENTS = new HashMap<Character, String>();
    public static final Map<Character, Integer> ESCAPE_CODES = new HashMap<Character, Integer>();
    private final Reader reader;
    private boolean streamEndProduced = false;
    private int flowLevel = 0;
    private List<Token> tokens;
    private int tokensTaken = 0;
    private int indent = -1;
    private ObjectArrayStack<Integer> indents;
    private boolean allowSimpleKey = true;
    private Map<Integer, SimpleKey> possibleSimpleKeys;

    public ScannerImpl(Reader param1) {
        this.reader = param1;
        this.tokens = new ArrayList<Token>(100);
        this.indents = new ObjectArrayStack(10);
        this.possibleSimpleKeys = new LinkedHashMap<Integer, SimpleKey>();
        this.fetchStreamStart();
    }

    @Override
    public boolean checkToken(Token.ID ... param1) {
        block5: {
            while (this.needMoreTokens()) {
                this.fetchMoreTokens();
            }
            if (!this.tokens.isEmpty()) {
                if (param1.length == 0) {
                    return true;
                }
                Token.ID v2 = this.tokens.get(0).getTokenId();
                int v3 = 0;
                boolean bl = true;
                do {
                    if (!bl || (bl = false) || !true) {
                        ++v3;
                    }
                    if (v3 >= param1.length) break block5;
                } while (v2 != param1[v3]);
                return true;
            }
        }
        return false;
    }

    @Override
    public Token peekToken() {
        while (this.needMoreTokens()) {
            this.fetchMoreTokens();
        }
        return this.tokens.get(0);
    }

    @Override
    public Token getToken() {
        ++this.tokensTaken;
        return this.tokens.remove(0);
    }

    private final boolean needMoreTokens() {
        if (this.streamEndProduced) {
            return false;
        }
        if (this.tokens.isEmpty()) {
            return true;
        }
        this.stalePossibleSimpleKeys();
        if (this.nextPossibleSimpleKey() != this.tokensTaken) return false;
        return true;
    }

   private final void fetchMoreTokens() {
      this.scanToNextToken();
      this.stalePossibleSimpleKeys();
      this.unwindIndent(this.reader.getColumn());
      int v1 = this.reader.peek();
      switch (v1) {
         case 0:
            this.fetchStreamEnd();
            return;
         case 33:
            this.fetchTag();
            return;
         case 34:
            this.fetchDouble();
            return;
         case 37:
            if (this.checkDirective()) {
               this.fetchDirective();
               return;
            }
            break;
         case 38:
            this.fetchAnchor();
            return;
         case 39:
            this.fetchSingle();
            return;
         case 42:
            this.fetchAlias();
            return;
         case 44:
            this.fetchFlowEntry();
            return;
         case 45:
            if (this.checkDocumentStart()) {
               this.fetchDocumentStart();
               return;
            }

            if (this.checkBlockEntry()) {
               this.fetchBlockEntry();
               return;
            }
            break;
         case 46:
            if (this.checkDocumentEnd()) {
               this.fetchDocumentEnd();
               return;
            }
            break;
         case 58:
            if (this.checkValue()) {
               this.fetchValue();
               return;
            }
            break;
         case 62:
            if (this.flowLevel == 0) {
               this.fetchFolded();
               return;
            }
            break;
         case 63:
            if (this.checkKey()) {
               this.fetchKey();
               return;
            }
            break;
         case 91:
            this.fetchFlowSequenceStart();
            return;
         case 93:
            this.fetchFlowSequenceEnd();
            return;
         case 123:
            this.fetchFlowMappingStart();
            return;
         case 124:
            if (this.flowLevel == 0) {
               this.fetchLiteral();
               return;
            }
            break;
         case 125:
            this.fetchFlowMappingEnd();
            return;
      }

      if (this.checkPlain()) {
         this.fetchPlain();
      } else {
         var v2 = String.valueOf(Character.toChars(v1));

         for (Object v4 : ESCAPE_REPLACEMENTS.keySet()) {
            var v5 = ESCAPE_REPLACEMENTS.get(v4);
            if (v5.equals(v2)) {
               v2 = "\\" + v4;
               break;
            }
         }

         if (v1 == 9) {
            v2 = v2 + "(TAB)";
         }

         var var6 = String.format("found character '%s' that cannot start any token. (Do not use %s for indentation)", v2, v2);
         throw new ScannerException("while scanning for the next token", null, var6, this.reader.getMark());
      }
   }

    private final int nextPossibleSimpleKey() {
        if (!this.possibleSimpleKeys.isEmpty()) {
            return this.possibleSimpleKeys.values().iterator().next().getTokenNumber();
        }
        return -1;
    }

    private final void stalePossibleSimpleKeys() {
        if (!this.possibleSimpleKeys.isEmpty()) {
            Iterator<SimpleKey> v1 = this.possibleSimpleKeys.values().iterator();
            while (v1.hasNext()) {
                SimpleKey v2 = v1.next();
                if (v2.getColumn() == this.reader.getLine() && this.reader.getIndex() - v2.getLine() <= 1024) continue;
                if (v2.isRequired()) {
                    throw new ScannerException("while scanning a simple key", v2.getErrorLocation(), "could not find expected ':'", this.reader.getMark());
                }
                v1.remove();
            }
        }
    }

    private final void savePossibleSimpleKey() {
        boolean v1;
        boolean bl = v1 = this.flowLevel == 0 && this.indent == this.reader.getColumn();
        if (!this.allowSimpleKey) {
            if (v1) throw new YAMLException("A simple key is required only if it is the first token in the current line");
        }
        if (!this.allowSimpleKey) return;
        this.removePossibleSimpleKey();
        int v2 = this.tokensTaken + this.tokens.size();
        SimpleKey v3 = new SimpleKey(v2, v1, this.reader.getIndex(), this.reader.getLine(), this.reader.getColumn(), this.reader.getMark());
        this.possibleSimpleKeys.put(this.flowLevel, v3);
    }

    private final void removePossibleSimpleKey() {
        SimpleKey v1 = this.possibleSimpleKeys.remove(this.flowLevel);
        if (v1 != null && v1.isRequired()) {
            throw new ScannerException("while scanning a simple key", v1.getErrorLocation(), "could not find expected ':'", this.reader.getMark());
        }
    }

    private final void unwindIndent(int param1) {
        if (this.flowLevel != 0) {
            return;
        }
        while (this.indent > param1) {
            ParseErrorLocation v2 = this.reader.getMark();
            this.indent = this.indents.pop();
            this.tokens.add(new BlockEndToken(v2, v2));
        }
    }

    private final boolean addIndent(int param1) {
        if (this.indent < param1) {
            this.indents.push(this.indent);
            this.indent = param1;
            return true;
        }
        return false;
    }

    private final void fetchStreamStart() {
        ParseErrorLocation v1 = this.reader.getMark();
        StreamStartToken v2 = new StreamStartToken(v1, v1);
        this.tokens.add(v2);
    }

    private final void fetchStreamEnd() {
        this.unwindIndent(-1);
        this.removePossibleSimpleKey();
        this.allowSimpleKey = false;
        this.possibleSimpleKeys.clear();
        ParseErrorLocation v1 = this.reader.getMark();
        StreamEndToken v2 = new StreamEndToken(v1, v1);
        this.tokens.add(v2);
        this.streamEndProduced = true;
    }

    private final void fetchDirective() {
        this.unwindIndent(-1);
        this.removePossibleSimpleKey();
        this.allowSimpleKey = false;
        Token v1 = this.scanDirective();
        this.tokens.add(v1);
    }

    private final void fetchDocumentStart() {
        this.fetchDocumentIndicator(true);
    }

    private final void fetchDocumentEnd() {
        this.fetchDocumentIndicator(false);
    }

    private final void fetchDocumentIndicator(boolean param1) {
        this.unwindIndent(-1);
        this.removePossibleSimpleKey();
        this.allowSimpleKey = false;
        ParseErrorLocation v2 = this.reader.getMark();
        this.reader.forwardBy(3);
        ParseErrorLocation v3 = this.reader.getMark();
        Token v4 = param1 ? new DocumentStartToken(v2, v3) : new DocumentEndToken(v2, v3);
        this.tokens.add(v4);
    }

    private final void fetchFlowSequenceStart() {
        this.fetchFlowCollectionStart(false);
    }

    private final void fetchFlowMappingStart() {
        this.fetchFlowCollectionStart(true);
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   private final void fetchFlowCollectionStart(boolean param1) {
      this.savePossibleSimpleKey();
      this.flowLevel++;
      this.allowSimpleKey = true;
      var v2 = this.reader.getMark();
      this.reader.forwardBy(1);
      var v3 = this.reader.getMark();
      Object v4;
      if (param1) {
         v4 = new FlowMappingStartToken(v2, v3);
      } else {
         v4 = new FlowSequenceStartToken(v2, v3);
      }

      this.tokens.add((Token)v4);
   }

    private final void fetchFlowSequenceEnd() {
        this.fetchFlowCollectionEnd(false);
    }

    private final void fetchFlowMappingEnd() {
        this.fetchFlowCollectionEnd(true);
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   private final void fetchFlowCollectionEnd(boolean param1) {
      this.removePossibleSimpleKey();
      this.flowLevel--;
      this.allowSimpleKey = false;
      var v2 = this.reader.getMark();
      this.reader.forward();
      var v3 = this.reader.getMark();
      Object v4;
      if (param1) {
         v4 = new FlowMappingEndToken(v2, v3);
      } else {
         v4 = new FlowSequenceEndToken(v2, v3);
      }

      this.tokens.add((Token)v4);
   }

    private final void fetchFlowEntry() {
        this.allowSimpleKey = true;
        this.removePossibleSimpleKey();
        ParseErrorLocation v1 = this.reader.getMark();
        this.reader.forward();
        ParseErrorLocation v2 = this.reader.getMark();
        FlowEntryToken v3 = new FlowEntryToken(v1, v2);
        this.tokens.add(v3);
    }

    private final void fetchBlockEntry() {
        ParseErrorLocation v1;
        if (this.flowLevel == 0) {
            if (!this.allowSimpleKey) {
                throw new ScannerException(null, null, "sequence entries are not allowed here", this.reader.getMark());
            }
            if (this.addIndent(this.reader.getColumn())) {
                v1 = this.reader.getMark();
                this.tokens.add(new BlockSequenceStartToken(v1, v1));
            }
        }
        this.allowSimpleKey = true;
        this.removePossibleSimpleKey();
        v1 = this.reader.getMark();
        this.reader.forward();
        ParseErrorLocation v2 = this.reader.getMark();
        BlockEntryToken v3 = new BlockEntryToken(v1, v2);
        this.tokens.add(v3);
    }

    private final void fetchKey() {
        ParseErrorLocation v1;
        if (this.flowLevel == 0) {
            if (!this.allowSimpleKey) {
                throw new ScannerException(null, null, "mapping keys are not allowed here", this.reader.getMark());
            }
            if (this.addIndent(this.reader.getColumn())) {
                v1 = this.reader.getMark();
                this.tokens.add(new BlockMappingStartToken(v1, v1));
            }
        }
        this.allowSimpleKey = this.flowLevel == 0;
        this.removePossibleSimpleKey();
        v1 = this.reader.getMark();
        this.reader.forward();
        ParseErrorLocation v2 = this.reader.getMark();
        KeyToken v3 = new KeyToken(v1, v2);
        this.tokens.add(v3);
    }

    private final void fetchValue() {
        ParseErrorLocation v2;
        SimpleKey v1 = this.possibleSimpleKeys.remove(this.flowLevel);
        if (v1 == null) {
            if (this.flowLevel == 0 && !this.allowSimpleKey) {
                throw new ScannerException(null, null, "mapping values are not allowed here", this.reader.getMark());
            }
            if (this.flowLevel == 0 && this.addIndent(this.reader.getColumn())) {
                v2 = this.reader.getMark();
                this.tokens.add(new BlockMappingStartToken(v2, v2));
            }
            this.allowSimpleKey = this.flowLevel == 0;
            this.removePossibleSimpleKey();
        } else {
            this.tokens.add(v1.getTokenNumber() - this.tokensTaken, new KeyToken(v1.getErrorLocation(), v1.getErrorLocation()));
            if (this.flowLevel == 0 && this.addIndent(v1.getIndex())) {
                this.tokens.add(v1.getTokenNumber() - this.tokensTaken, new BlockMappingStartToken(v1.getErrorLocation(), v1.getErrorLocation()));
            }
            this.allowSimpleKey = false;
        }
        v2 = this.reader.getMark();
        this.reader.forward();
        ParseErrorLocation v3 = this.reader.getMark();
        ValueToken v4 = new ValueToken(v2, v3);
        this.tokens.add(v4);
    }

    private final void fetchAlias() {
        this.savePossibleSimpleKey();
        this.allowSimpleKey = false;
        Token v1 = this.scanAnchor(false);
        this.tokens.add(v1);
    }

    private final void fetchAnchor() {
        this.savePossibleSimpleKey();
        this.allowSimpleKey = false;
        Token v1 = this.scanAnchor(true);
        this.tokens.add(v1);
    }

    private final void fetchTag() {
        this.savePossibleSimpleKey();
        this.allowSimpleKey = false;
        Token v1 = this.scanTag();
        this.tokens.add(v1);
    }

    private final void fetchLiteral() {
        this.fetchBlockScalar('|');
    }

    private final void fetchFolded() {
        this.fetchBlockScalar('>');
    }

    private final void fetchBlockScalar(char param1) {
        this.allowSimpleKey = true;
        this.removePossibleSimpleKey();
        Token v2 = this.scanBlockScalar(param1);
        this.tokens.add(v2);
    }

    private final void fetchSingle() {
        this.fetchFlowScalar('\'');
    }

    private final void fetchDouble() {
        this.fetchFlowScalar('\"');
    }

    private final void fetchFlowScalar(char param1) {
        this.savePossibleSimpleKey();
        this.allowSimpleKey = false;
        Token v2 = this.scanFlowScalar(param1);
        this.tokens.add(v2);
    }

    private final void fetchPlain() {
        this.savePossibleSimpleKey();
        this.allowSimpleKey = false;
        Token v1 = this.scanPlainScalar();
        this.tokens.add(v1);
    }

    private final boolean checkDirective() {
        if (this.reader.getColumn() != 0) return false;
        return true;
    }

    private final boolean checkDocumentStart() {
        return this.reader.getColumn() == 0 && "---".equals(this.reader.prefix(3)) && CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(3));
    }

    private final boolean checkDocumentEnd() {
        return this.reader.getColumn() == 0 && "...".equals(this.reader.prefix(3)) && CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(3));
    }

    private final boolean checkBlockEntry() {
        return CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(1));
    }

    private final boolean checkKey() {
        if (this.flowLevel != 0) {
            return true;
        }
        return CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(1));
    }

    private final boolean checkValue() {
        if (this.flowLevel != 0) {
            return true;
        }
        return CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(1));
    }

    private final boolean checkPlain() {
        int v1 = this.reader.peek();
        if (CharacterClass.XML_NAME.isStartOf(v1, "-?:,[]{}#&*!|>'\"%@`")) return true;
        if (!CharacterClass.XML_NAME.isIdentifierPart(this.reader.peekAt(1))) return false;
        if (v1 == 45) return true;
        if (this.flowLevel != 0) return false;
        if ("?:".indexOf(v1) == -1) return false;
        return true;
    }

    private final void scanToNextToken() {
        if (this.reader.getIndex() == 0 && this.reader.peek() == 65279) {
            this.reader.forward();
        }
        boolean v1 = false;
        while (!v1) {
            int v2 = 0;
            while (this.reader.peekAt(v2) == 32) {
                ++v2;
            }
            if (v2 > 0) {
                this.reader.forwardBy(v2);
            }
            if (this.reader.peek() == 35) {
                v2 = 0;
                while (CharacterClass.LETTER_OR_DIGIT.isIdentifierPart(this.reader.peekAt(v2))) {
                    ++v2;
                }
                if (v2 > 0) {
                    this.reader.forwardBy(v2);
                }
            }
            if (this.scanLineBreak().length() == 0) return;
            if (this.flowLevel != 0) continue;
            this.allowSimpleKey = true;
        }
        return;
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   private final Token scanDirective() {
      var v1 = this.reader.getMark();
      this.reader.forward();
      var v2 = this.scanDirectiveName(v1);
      List v3 = null;
      ParseErrorLocation v4;
      if ("YAML".equals(v2)) {
         v3 = this.scanVersionDirectiveValue(v1);
         v4 = this.reader.getMark();
      } else if ("TAG".equals(v2)) {
         v3 = this.scanTagDirectiveValue(v1);
         v4 = this.reader.getMark();
      } else {
         v4 = this.reader.getMark();
         int v5 = 0;

         while (CharacterClass.LETTER_OR_DIGIT.isIdentifierPart(this.reader.peekAt(v5))) {
            v5++;
         }

         if (v5 > 0) {
            this.reader.forwardBy(v5);
         }
      }

      this.scanDirectiveIgnoredLine(v1);
      return new DirectiveToken(v2, v3, v1, v4);
   }

    private final String scanDirectiveName(ParseErrorLocation param1) {
        int v2 = 0;
        int v3 = this.reader.peekAt(0);
        while (CharacterClass.UNICODE.isIdentifierStart(v3)) {
            v3 = this.reader.peekAt(++v2);
        }
        if (v2 == 0) {
            String v4 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a directive", param1, "expected alphabetic or numeric character, but found " + v4 + "(" + v3 + ")", this.reader.getMark());
        }
        String v4 = this.reader.consumePrefix(v2);
        v3 = this.reader.peek();
        if (CharacterClass.JAVA_IDENTIFIER.isIdentifierPart(v3)) {
            String v5 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a directive", param1, "expected alphabetic or numeric character, but found " + v5 + "(" + v3 + ")", this.reader.getMark());
        }
        return v4;
    }

    private final List<Integer> scanVersionDirectiveValue(ParseErrorLocation param1) {
        while (this.reader.peek() == 32) {
            this.reader.forward();
        }
        Integer v2 = this.scanVersionDirectiveNumber(param1);
        int v3 = this.reader.peek();
        if (v3 != 46) {
            String v4 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a directive", param1, "expected a digit or '.', but found " + v4 + "(" + v3 + ")", this.reader.getMark());
        }
        this.reader.forward();
        Integer v4 = this.scanVersionDirectiveNumber(param1);
        v3 = this.reader.peek();
        if (CharacterClass.JAVA_IDENTIFIER.isIdentifierPart(v3)) {
            String v5 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a directive", param1, "expected a digit or ' ', but found " + v5 + "(" + v3 + ")", this.reader.getMark());
        }
        ArrayList<Integer> v5 = new ArrayList<Integer>(2);
        v5.add(v2);
        v5.add(v4);
        return v5;
    }

    private final Integer scanVersionDirectiveNumber(ParseErrorLocation param1) {
        int v2 = this.reader.peek();
        if (!Character.isDigit(v2)) {
            String v3 = String.valueOf(Character.toChars(v2));
            throw new ScannerException("while scanning a directive", param1, "expected a digit, but found " + v3 + "(" + v2 + ")", this.reader.getMark());
        }
        int v3 = 0;
        while (true) {
            if (!Character.isDigit(this.reader.peekAt(v3))) {
                Integer v4 = Integer.parseInt(this.reader.consumePrefix(v3));
                return v4;
            }
            ++v3;
        }
    }

    private final List<String> scanTagDirectiveValue(ParseErrorLocation param1) {
        while (this.reader.peek() == 32) {
            this.reader.forward();
        }
        String v2 = this.scanTagDirectiveHandle(param1);
        while (true) {
            if (this.reader.peek() != 32) {
                String v3 = this.scanTagDirectivePrefix(param1);
                ArrayList<String> v4 = new ArrayList<String>(2);
                v4.add(v2);
                v4.add(v3);
                return v4;
            }
            this.reader.forward();
        }
    }

    private final String scanTagDirectiveHandle(ParseErrorLocation param1) {
        String v2 = this.scanTagHandle("directive", param1);
        int v3 = this.reader.peek();
        if (v3 != 32) {
            String v4 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a directive", param1, "expected ' ', but found " + v4 + "(" + v3 + ")", this.reader.getMark());
        }
        return v2;
    }

    private final String scanTagDirectivePrefix(ParseErrorLocation param1) {
        String v2 = this.scanTagUri("directive", param1);
        int v3 = this.reader.peek();
        if (CharacterClass.JAVA_IDENTIFIER.isIdentifierPart(v3)) {
            String v4 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a directive", param1, "expected ' ', but found " + v4 + "(" + v3 + ")", this.reader.getMark());
        }
        return v2;
    }

    private final void scanDirectiveIgnoredLine(ParseErrorLocation param1) {
        while (this.reader.peek() == 32) {
            this.reader.forward();
        }
        if (this.reader.peek() == 35) {
            while (CharacterClass.LETTER_OR_DIGIT.isIdentifierPart(this.reader.peek())) {
                this.reader.forward();
            }
        }
        int v2 = this.reader.peek();
        String v3 = this.scanLineBreak();
        if (v3.length() != 0 || v2 == 0) {
            return;
        }
        String v4 = String.valueOf(Character.toChars(v2));
        throw new ScannerException("while scanning a directive", param1, "expected a comment or a line break, but found " + v4 + "(" + v2 + ")", this.reader.getMark());
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   private final Token scanAnchor(boolean param1) {
      var v2 = this.reader.getMark();
      int v3 = this.reader.peek();
      var v4 = v3 == 42 ? "alias" : "anchor";
      this.reader.forward();
      int v5 = 0;
      int v6 = this.reader.peekAt(0);

      while (CharacterClass.XML_NAME.isStartOf(v6, ":,[]{}")) {
         v6 = this.reader.peekAt(++v5);
      }

      if (v5 == 0) {
         var var11 = String.valueOf(Character.toChars(v6));
         throw new ScannerException("while scanning an " + v4, v2, "unexpected character found " + var11 + "(" + v6 + ")", this.reader.getMark());
      } else {
         var v7 = this.reader.consumePrefix(v5);
         v6 = this.reader.peek();
         if (CharacterClass.XML_NAME.isStartOf(v6, "?:,]}%@`")) {
            var var12 = String.valueOf(Character.toChars(v6));
            throw new ScannerException("while scanning an " + v4, v2, "unexpected character found " + var12 + "(" + v6 + ")", this.reader.getMark());
         } else {
            var v8 = this.reader.getMark();
            Object v9;
            if (param1) {
               v9 = new AnchorToken(v7, v2, v8);
            } else {
               v9 = new AliasToken(v7, v2, v8);
            }

            return (Token)v9;
         }
      }
    }

   private final Token scanTag() {
      var v1 = this.reader.getMark();
      int v2 = this.reader.peekAt(1);
      String v3 = null;
      String v4 = null;
      if (v2 == 60) {
         this.reader.forwardBy(2);
         v4 = this.scanTagUri("tag", v1);
         v2 = this.reader.peek();
         if (v2 != 62) {
            var v5 = String.valueOf(Character.toChars(v2));
            throw new ScannerException("while scanning a tag", v1, "expected '>', but found '" + v5 + "' (" + v2 + ")", this.reader.getMark());
         }

         this.reader.forward();
      } else if (CharacterClass.XML_NAME.isIdentifierStart(v2)) {
         v4 = "!";
         this.reader.forward();
      } else {
         var var10 = 1;

         boolean v6;
         for (v6 = false; CharacterClass.JAVA_IDENTIFIER.isIdentifierPart(v2); v2 = this.reader.peekAt(++var10)) {
            if (v2 == 33) {
               v6 = true;
               break;
            }
         }

         if (v6) {
            v3 = this.scanTagHandle("tag", v1);
         } else {
            v3 = "!";
            this.reader.forward();
         }

         v4 = this.scanTagUri("tag", v1);
      }

      v2 = this.reader.peek();
      if (CharacterClass.JAVA_IDENTIFIER.isIdentifierPart(v2)) {
         var var12 = String.valueOf(Character.toChars(v2));
         throw new ScannerException("while scanning a tag", v1, "expected ' ', but found '" + var12 + "' (" + v2 + ")", this.reader.getMark());
      } else {
         SuffixedNamePair var11 = new SuffixedNamePair(v3, v4);
         ParseErrorLocation var13 = this.reader.getMark();
         return new TagToken(var11, v1, var13);
      }
   }

   private final Token scanBlockScalar(char param1) {
      boolean v2;
      if (param1 == '>') {
         v2 = true;
      } else {
         v2 = false;
      }

      var v3 = new StringBuilder();
      var v4 = this.reader.getMark();
      this.reader.forward();
      var v5 = this.scanBlockScalarIndicators(v4);
      int v6 = v5.getIncrement();
      this.scanBlockScalarIgnoredLine(v4);
      int v7 = this.indent + 1;
      if (v7 < 1) {
         v7 = 1;
      }

      String v9;
      ParseErrorLocation v11;
      int v12;
      if (v6 == -1) {
         var v8 = this.scanBlockScalarIndentation();
         v9 = (String)v8[0];
         int v10 = (Integer)v8[1];
         v11 = (ParseErrorLocation)v8[2];
         v12 = Math.max(v7, v10);
      } else {
         v12 = v7 + v6 - 1;
         var var16 = this.scanBlockScalarBreaks(v12);
         v9 = (String)var16[0];
         v11 = (ParseErrorLocation)var16[1];
      }

      var var17 = "";

      while (this.reader.getColumn() == v12 && this.reader.peek() != 0) {
         v3.append(v9);
         boolean v13 = " \t".indexOf(this.reader.peek()) == -1;
         int v14 = 0;

         while (CharacterClass.LETTER_OR_DIGIT.isIdentifierPart(this.reader.peekAt(v14))) {
            v14++;
         }

         v3.append(this.reader.consumePrefix(v14));
         var17 = this.scanLineBreak();
         var v15 = this.scanBlockScalarBreaks(v12);
         v9 = (String)v15[0];
         v11 = (ParseErrorLocation)v15[1];
         if (this.reader.getColumn() != v12 || this.reader.peek() == 0) {
            break;
         }

         if (!v2 || !"\n".equals(var17) || !v13 || " \t".indexOf(this.reader.peek()) != -1) {
            v3.append(var17);
         } else if (v9.length() == 0) {
            v3.append(" ");
         }
      }

      if (v5.isAuto()) {
         v3.append(var17);
      }

      if (v5.isStrict()) {
         v3.append(v9);
      }

      return new ScalarToken(v3.toString(), false, v4, v11, YamlDumperOptions.ScalarStyle.fromIndicatorChar(param1));
   }

    private final Chomping scanBlockScalarIndicators(ParseErrorLocation param1) {
        String v5;
        int v4;
        int v3;
        Boolean v2;
        v2 = null;
        v3 = -1;
        v4 = this.reader.peek();
        if (v4 == 45 || v4 == 43) {
            v2 = v4 == 43 ? Boolean.TRUE : Boolean.FALSE;
            this.reader.forward();
            v4 = this.reader.peek();
            if (Character.isDigit(v4)) {
                v5 = String.valueOf(Character.toChars(v4));
                v3 = Integer.parseInt(v5);
                if (v3 == 0) {
                    throw new ScannerException("while scanning a block scalar", param1, "expected indentation indicator in the range 1-9, but found 0", this.reader.getMark());
                }
                this.reader.forward();
                v4 = this.reader.peek();
                if (v4 == 45 || v4 == 43) {
                    v2 = v4 == 43 ? Boolean.TRUE : Boolean.FALSE;
                    this.reader.forward();
                }
            }
        } else if (Character.isDigit(v4)) {
            v5 = String.valueOf(Character.toChars(v4));
            v3 = Integer.parseInt(v5);
            if (v3 == 0) {
                throw new ScannerException("while scanning a block scalar", param1, "expected indentation indicator in the range 1-9, but found 0", this.reader.getMark());
            }
            this.reader.forward();
            v4 = this.reader.peek();
            if (v4 == 45 || v4 == 43) {
                v2 = v4 == 43 ? Boolean.TRUE : Boolean.FALSE;
                this.reader.forward();
            }
        }
        if (!CharacterClass.JAVA_IDENTIFIER.isIdentifierPart(v4 = this.reader.peek())) {
            return new Chomping(v2, v3);
        }
        v5 = String.valueOf(Character.toChars(v4));
        throw new ScannerException("while scanning a block scalar", param1, "expected chomping or indentation indicators, but found " + v5 + "(" + v4 + ")", this.reader.getMark());
    }

    private final String scanBlockScalarIgnoredLine(ParseErrorLocation param1) {
        while (this.reader.peek() == 32) {
            this.reader.forward();
        }
        if (this.reader.peek() == 35) {
            while (CharacterClass.LETTER_OR_DIGIT.isIdentifierPart(this.reader.peek())) {
                this.reader.forward();
            }
        }
        int v2 = this.reader.peek();
        String v3 = this.scanLineBreak();
        if (v3.length() != 0 || v2 == 0) {
            return v3;
        }
        String v4 = String.valueOf(Character.toChars(v2));
        throw new ScannerException("while scanning a block scalar", param1, "expected a comment or a line break, but found " + v4 + "(" + v2 + ")", this.reader.getMark());
    }

    private final Object[] scanBlockScalarIndentation() {
        StringBuilder v1 = new StringBuilder();
        int v2 = 0;
        ParseErrorLocation v3 = this.reader.getMark();
        while (true) {
            while (this.reader.peek() == 32) {
                this.reader.forward();
                if (this.reader.getColumn() > v2) {
                    v2 = this.reader.getColumn();
                }
            }
            if (!CharacterClass.LETTER.isMemberOf(this.reader.peek(), " \r")) {
                return new Object[]{v1.toString(), v2, v3};
            }
            if (this.reader.peek() == 32) {
                continue;
            }
            v1.append(this.scanLineBreak());
            v3 = this.reader.getMark();
        }
    }

   private final Object[] scanBlockScalarBreaks(int param1) {
      var v2 = new StringBuilder();
      var v3 = this.reader.getMark();

      for (int v4 = this.reader.getColumn(); v4 < param1 && this.reader.peek() == 32; v4++) {
         this.reader.forward();
      }

      String v5;
      while ((v5 = this.scanLineBreak()).length() != 0) {
         v2.append(v5);
         v3 = this.reader.getMark();

         for (int var6 = this.reader.getColumn(); var6 < param1 && this.reader.peek() == 32; var6++) {
            this.reader.forward();
         }
      }

      return new Object[]{v2.toString(), v3};
   }

    private final Token scanFlowScalar(char param1) {
        boolean v2 = param1 == '\"';
        StringBuilder v3 = new StringBuilder();
        ParseErrorLocation v4 = this.reader.getMark();
        int v5 = this.reader.peek();
        this.reader.forward();
        v3.append(this.scanFlowScalarNonSpaces(v2, v4));
        while (true) {
            if (this.reader.peek() == v5) {
                this.reader.forward();
                ParseErrorLocation v6 = this.reader.getMark();
                return new ScalarToken(v3.toString(), false, v4, v6, YamlDumperOptions.ScalarStyle.fromIndicatorChar(Character.valueOf(param1)));
            }
            v3.append(this.scanFlowScalarSpaces(v4));
            v3.append(this.scanFlowScalarNonSpaces(v2, v4));
        }
    }

    private final String scanFlowScalarNonSpaces(boolean param1, ParseErrorLocation param2) {
        StringBuilder v3 = new StringBuilder();
        boolean bl = true;
        while (true) {
            int v4;
            block9: {
                int v5;
                block11: {
                    String v6;
                    block10: {
                        if (bl && !(bl = false) && true) break block9;
                        v5 = this.reader.peek();
                        if (param1 || v5 != 39 || this.reader.peekAt(1) != 39) break block10;
                        v3.append("'");
                        this.reader.forwardBy(2);
                        break block9;
                    }
                    if (param1 && v5 == 39 || !param1 && "\"\\".indexOf(v5) != -1) break block11;
                    if (!param1 || v5 != 92) {
                        return v3.toString();
                    }
                    this.reader.forward();
                    v5 = this.reader.peek();
                    if (!Character.isSupplementaryCodePoint(v5) && ESCAPE_REPLACEMENTS.containsKey(Character.valueOf((char)v5))) {
                        v3.append(ESCAPE_REPLACEMENTS.get(Character.valueOf((char)v5)));
                        this.reader.forward();
                        break block9;
                    } else if (!Character.isSupplementaryCodePoint(v5) && ESCAPE_CODES.containsKey(Character.valueOf((char)v5))) {
                        v4 = ESCAPE_CODES.get(Character.valueOf((char)v5));
                        this.reader.forward();
                        v6 = this.reader.prefix(v4);
                        if (NON_HEX_PATTERN.matcher(v6).find()) {
                            throw new ScannerException("while scanning a double-quoted scalar", param2, "expected escape sequence of " + v4 + " hexadecimal numbers, but found: " + v6, this.reader.getMark());
                        }
                        int v7 = Integer.parseInt(v6, 16);
                        String v8 = new String(Character.toChars(v7));
                        v3.append(v8);
                        this.reader.forwardBy(v4);
                        break block9;
                    } else {
                        if (this.scanLineBreak().length() == 0) {
                            v6 = String.valueOf(Character.toChars(v5));
                            throw new ScannerException("while scanning a double-quoted scalar", param2, "found unknown escape character " + v6 + "(" + v5 + ")", this.reader.getMark());
                        }
                        v3.append(this.scanFlowScalarBreaks(param2));
                    }
                    break block9;
                }
                v3.appendCodePoint(v5);
                this.reader.forward();
            }
            v4 = 0;
            while (CharacterClass.XML_NAME.isStartOf(this.reader.peekAt(v4), "'\"\\")) {
                ++v4;
            }
            if (v4 == 0) continue;
            v3.append(this.reader.consumePrefix(v4));
        }
    }

    private final String scanFlowScalarSpaces(ParseErrorLocation param1) {
        StringBuilder v2 = new StringBuilder();
        int v3 = 0;
        while (" \t".indexOf(this.reader.peekAt(v3)) != -1) {
            ++v3;
        }
        String v4 = this.reader.consumePrefix(v3);
        int v5 = this.reader.peek();
        if (v5 == 0) {
            throw new ScannerException("while scanning a quoted scalar", param1, "found unexpected end of stream", this.reader.getMark());
        }
        String v6 = this.scanLineBreak();
        if (v6.length() == 0) {
            v2.append(v4);
            return v2.toString();
        }
        String v7 = this.scanFlowScalarBreaks(param1);
        if (!"\n".equals(v6)) {
            v2.append(v6);
        } else if (v7.length() == 0) {
            v2.append(" ");
        }
        v2.append(v7);
        return v2.toString();
    }

    private final String scanFlowScalarBreaks(ParseErrorLocation param1) {
        String v3;
        StringBuilder v2 = new StringBuilder();
        while (!"---".equals(v3 = this.reader.prefix(3)) && !"...".equals(v3) || !CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(3))) {
            while (" \t".indexOf(this.reader.peek()) != -1) {
                this.reader.forward();
            }
            String v4 = this.scanLineBreak();
            if (v4.length() == 0) {
                return v2.toString();
            }
            v2.append(v4);
        }
        throw new ScannerException("while scanning a quoted scalar", param1, "found unexpected document separator", this.reader.getMark());
    }

   private final Token scanPlainScalar() {
      var v1 = new StringBuilder();
      var v2 = this.reader.getMark();
      var v3 = v2;
      int v4 = this.indent + 1;
      var v5 = "";

      while (true) {
         int v6 = 0;
         if (this.reader.peek() == 35) {
            return new ScalarToken(v1.toString(), v2, v3, true);
         }

         while (true) {
            int v7 = this.reader.peekAt(v6);
            if (CharacterClass.XML_NAME.isIdentifierStart(v7)
               || v7 == 58 && CharacterClass.XML_NAME.isMemberOf(this.reader.peekAt(v6 + 1), this.flowLevel != 0 ? ",[]{}" : "")
               || this.flowLevel != 0 && ",?[]{}".indexOf(v7) != -1) {
               if (v6 == 0) {
                  return new ScalarToken(v1.toString(), v2, v3, true);
               }

               this.allowSimpleKey = false;
               v1.append(v5);
               v1.append(this.reader.consumePrefix(v6));
               v3 = this.reader.getMark();
               v5 = this.scanPlainSpaces();
               if (v5.length() == 0 || this.reader.peek() == 35 || this.flowLevel == 0 && this.reader.getColumn() < v4) {
                  return new ScalarToken(v1.toString(), v2, v3, true);
               }
               break;
            }

            v6++;
         }
      }
   }

   private final String scanPlainSpaces() {
      int v1 = 0;

      while (this.reader.peekAt(v1) == 32 || this.reader.peekAt(v1) == 9) {
         v1++;
      }

      var v2 = this.reader.consumePrefix(v1);
      var v3 = this.scanLineBreak();
      if (v3.length() == 0) {
         return v2;
      } else {
         this.allowSimpleKey = true;
         var v4 = this.reader.prefix(3);
         if (!"---".equals(v4) && (!"...".equals(v4) || !CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(3)))) {
            var v5 = new StringBuilder();

            do {
               while (this.reader.peek() == 32) {
                  this.reader.forward();
               }

               var v6 = this.scanLineBreak();
               if (v6.length() == 0) {
                  if (!"\n".equals(v3)) {
                     return v3 + v5;
                  }

                  if (v5.length() == 0) {
                     return " ";
                  }

                  return v5.toString();
               }

               v5.append(v6);
               v4 = this.reader.prefix(3);
            } while (!"---".equals(v4) && (!"...".equals(v4) || !CharacterClass.XML_NAME.isIdentifierStart(this.reader.peekAt(3))));

            return "";
         } else {
            return "";
         }
      }
   }

    private final String scanTagHandle(String param1, ParseErrorLocation param2) {
        int v3 = this.reader.peek();
        if (v3 != 33) {
            String v4 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a " + param1, param2, "expected '!', but found " + v4 + "(" + v3 + ")", this.reader.getMark());
        }
        int v4 = 1;
        v3 = this.reader.peekAt(1);
        if (v3 == 32) return this.reader.consumePrefix(v4);
        while (CharacterClass.UNICODE.isIdentifierStart(v3)) {
            v3 = this.reader.peekAt(++v4);
        }
        if (v3 != 33) {
            this.reader.forwardBy(v4);
            String v5 = String.valueOf(Character.toChars(v3));
            throw new ScannerException("while scanning a " + param1, param2, "expected '!', but found " + v5 + "(" + v3 + ")", this.reader.getMark());
        }
        ++v4;
        return this.reader.consumePrefix(v4);
    }

   private final String scanTagUri(String param1, ParseErrorLocation param2) {
      var v3 = new StringBuilder();
      int v4 = 0;

      int v5;
      for (v5 = this.reader.peekAt(0); CharacterClass.ASCII.isIdentifierStart(v5); v5 = this.reader.peekAt(v4)) {
         if (v5 == 37) {
            v3.append(this.reader.consumePrefix(v4));
            v4 = 0;
            v3.append(this.scanUriEscapes(param1, param2));
         } else {
            v4++;
         }
      }

      if (v4 != 0) {
         v3.append(this.reader.consumePrefix(v4));
      }

      if (v3.length() == 0) {
         var v6 = String.valueOf(Character.toChars(v5));
         throw new ScannerException("while scanning a " + param1, param2, "expected URI, but found " + v6 + "(" + v5 + ")", this.reader.getMark());
      } else {
         return v3.toString();
      }
   }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final String scanUriEscapes(String param1, ParseErrorLocation param2) {
        int v7;
        int v3 = 1;
        while (this.reader.peekAt(v3 * 3) == 37) {
            ++v3;
        }
        ParseErrorLocation v4 = this.reader.getMark();
        ByteBuffer v5 = ByteBuffer.allocate(v3);
        while (true) {
            block7: {
                block6: {
                    if (this.reader.peek() != 37) break block6;
                    this.reader.forward();
                    try {}
                    catch (NumberFormatException numberFormatException) {
                        v7 = this.reader.peek();
                        break;
                    }
                    break block7;
                }
                v5.flip();
                try {
                    return UriCodec.decode(v5);
                }
                catch (java.nio.charset.CharacterCodingException v6x) {
                    throw new ScannerException("while scanning a tag", param2, "problem decoding URI", this.reader.getMark());
                }
            }
            byte v6 = (byte)Integer.parseInt(this.reader.prefix(2), 16);
            v5.put(v6);
            this.reader.forwardBy(2);
        }
        String v8 = String.valueOf(Character.toChars(v7));
        int v9 = this.reader.peekAt(1);
        String v10 = String.valueOf(Character.toChars(v9));
        throw new ScannerException("while scanning a " + param1, param2, "expected URI escape sequence of 2 hexadecimal numbers, but found " + v8 + "(" + v7 + ") and " + v10 + "(" + v9 + ")", this.reader.getMark());
    }

    private final String scanLineBreak() {
        int v1 = this.reader.peek();
        if (v1 != 13 && v1 != 10 && v1 != 133) {
            if (v1 != 8232 && v1 != 8233) return "";
        } else {
            if (v1 != 13 || 10 != this.reader.peekAt(1)) {
                this.reader.forward();
                return "\n";
            }
            this.reader.forwardBy(2);
            return "\n";
        }
        this.reader.forward();
        return String.valueOf(Character.toChars(v1));
    }

    static {
        ESCAPE_REPLACEMENTS.put(Character.valueOf('0'), "\u0000");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('a'), "\u0007");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('b'), "\b");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('t'), "\t");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('n'), "\n");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('v'), "\u000b");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('f'), "\f");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('r'), "\r");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('e'), "\u001b");
        ESCAPE_REPLACEMENTS.put(Character.valueOf(' '), " ");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('\"'), "\"");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('\\'), "\\");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('N'), "\u0085");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('_'), "\u00a0");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('L'), "\u2028");
        ESCAPE_REPLACEMENTS.put(Character.valueOf('P'), "\u2029");
        ESCAPE_CODES.put(Character.valueOf('x'), 2);
        ESCAPE_CODES.put(Character.valueOf('u'), 4);
        ESCAPE_CODES.put(Character.valueOf('U'), 8);
    }
}

