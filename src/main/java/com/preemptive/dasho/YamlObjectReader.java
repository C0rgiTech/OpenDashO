package com.preemptive.dasho;

import com.preemptive.dasho.BomAwareReader;
import com.preemptive.dasho.YamlConstructor;
import com.preemptive.dasho.YamlConstructorOptions;
import com.preemptive.dasho.YamlDumperOptions;
import com.preemptive.dasho.YamlObjectConstructor;
import java.io.InputStream;
import org.yaml.snakeyaml.composer.Composer;
import org.yaml.snakeyaml.constructor.BaseConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.parser.ParserImpl;
import org.yaml.snakeyaml.reader.Reader;
import org.yaml.snakeyaml.resolver.Resolver;

public class YamlObjectReader {
    public final Resolver constructor;
    private String representer;
    public BaseConstructor dumperOptions;
    public YamlConstructor resolver;
    public YamlDumperOptions yaml;
    public YamlConstructorOptions indent;

    public YamlObjectReader() {
        this(new YamlObjectConstructor(), new YamlConstructor(), new YamlDumperOptions(), new YamlConstructorOptions(), new Resolver());
    }

    public YamlObjectReader(BaseConstructor param1, YamlConstructor param2, YamlDumperOptions param3, YamlConstructorOptions param4, Resolver param5) {
        if (!param1.hasLoaderOptions()) {
            param1.setLoaderOptions(param2.getTypeDefinitions());
        } else if (!param2.isAllowRecursiveKeys()) {
            param2.setTypeDefinitions(param1.getLoaderOptions());
        }
        this.dumperOptions = param1;
        this.dumperOptions.setAllowDuplicateKeys(param4.allowDuplicateKeys());
        this.dumperOptions.setWrapExceptions(param4.allowRecursiveKeys());
        if (param3.getIndent() <= param3.getIndicatorIndent()) {
            throw new YAMLException("Indicator indent must be smaller then indent.");
        }
        param2.setDuplicateKeyBehaviour(param3.getDefaultFlowStyle());
        param2.setLoaderOptions(param3.getDefaultScalarStyle());
        param2.getTypeDefinitions().setCacheEnabled(param3.isPrettyFlow());
        param2.setDefaultTimeZone(param3.getTimeZone());
        this.resolver = param2;
        this.yaml = param3;
        this.indent = param4;
        this.constructor = param5;
        this.representer = "Yaml:" + System.identityHashCode(this);
    }

    public <T> T readFromStream(InputStream param1, Class<T> param2) {
        return (T)this.readFromReader(new Reader(new BomAwareReader(param1)), param2);
    }

    private final Object readFromReader(Reader param1, Class<?> param2) {
        Composer v3 = new Composer(new ParserImpl(param1), this.constructor, this.indent);
        this.dumperOptions.setComposer(v3);
        return this.dumperOptions.loadType(param2);
    }

    public String toString() {
        return this.representer;
    }
}

