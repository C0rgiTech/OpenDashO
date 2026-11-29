package com.preemptive.dasho.support.yaml;

import com.preemptive.dasho.support.logging.CounterBase;
import com.preemptive.dasho.project.rules.IntPropertyValue;
import java.util.Map;
import java.util.TimeZone;
import org.yaml.snakeyaml.error.YAMLException;

public class YamlDumperOptions {
    private ScalarStyle defaultScalarStyle = ScalarStyle.defaultStyle;
    private FlowStyle defaultFlowStyle = FlowStyle.tag;
    private boolean explicitStart = false;
    private boolean explicitEnd = true;
    private boolean prettyFlow = false;
    private int indent = 2;
    private int indicatorIndent = 0;
    private int width = 80;
    private boolean splitLines = true;
    private AnchorGenerator anchorGenerator = AnchorGenerator.defaultAnchor;
    private boolean allowUnicode = false;
    private boolean canonical = false;
    private TimeZone timeZone = null;
    private int maxSimpleKeyLength = 128;
    private NonPrintableStyle nonPrintableStyle = NonPrintableStyle.BINARY;
    private TagInspector tagInspector = null;
    private Map<String, String> customProperties = null;
    private Boolean useUnicode = false;
    private CounterBase resolver = new IntPropertyValue(0);

    public ScalarStyle getDefaultScalarStyle() {
        return this.defaultScalarStyle;
    }

    public int getIndent() {
        return this.indent;
    }

    public int getIndicatorIndent() {
        return this.indicatorIndent;
    }

    public FlowStyle getDefaultFlowStyle() {
        return this.defaultFlowStyle;
    }

    public boolean isPrettyFlow() {
        return this.prettyFlow;
    }

    public TimeZone getTimeZone() {
        return this.timeZone;
    }

    public NonPrintableStyle getNonPrintableStyle() {
        return this.nonPrintableStyle;
    }

    public static enum NonPrintableStyle {
        BINARY,
        ESCAPE;

    }

    public static enum TagInspector {
        tagName(new Integer[]{1, 0}),
        prefix(new Integer[]{1, 1});

        private Integer[] suffix;

        private TagInspector(Integer[] param3) {
            this.suffix = param3;
        }

        public String getTagName() {
            return this.suffix[0] + "." + this.suffix[1];
        }

        public String toString() {
            return "Version: " + this.getTagName();
        }
    }

    public static enum AnchorGenerator {
        prefix("\r\n"),
        suffix("\r"),
        defaultAnchor("\n");

        private String counter;

        private AnchorGenerator(String param3) {
            this.counter = param3;
        }

        public String toString() {
            return "Line break: " + this.name();
        }
    }

    public static enum FlowStyle {
        flowStyle(Boolean.TRUE),
        scalarStyle(Boolean.FALSE),
        tag(null);

        private Boolean explicitBlock;

        private FlowStyle(Boolean param3) {
            this.explicitBlock = param3;
        }

        public String toString() {
            return "Flow style: '" + this.explicitBlock + "'";
        }
    }

    public static enum ScalarStyle {
        indicator(Character.valueOf('\"')),
        blockStyle(Character.valueOf('\'')),
        flowStyle(Character.valueOf('|')),
        description(Character.valueOf('>')),
        defaultStyle(null);

        private Character code;

        private ScalarStyle(Character param3) {
            this.code = param3;
        }

        public String toString() {
            return "Scalar style: '" + this.code + "'";
        }

        public static ScalarStyle fromIndicatorChar(Character param0) {
            if (param0 == null) {
                return defaultStyle;
            }
            switch (param0.charValue()) {
                default: {
                    throw new YAMLException("Unknown scalar style character: " + param0);
                }
                case '\"': {
                    return indicator;
                }
                case '|': {
                    return flowStyle;
                }
                case '>': {
                    return description;
                }
                case '\'':
            }
            return blockStyle;
        }
    }
}
