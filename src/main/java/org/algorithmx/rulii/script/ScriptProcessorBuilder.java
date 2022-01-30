package org.algorithmx.rulii.script;

import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.lib.spring.util.Assert;

import javax.script.ScriptEngineFactory;

public class ScriptProcessorBuilder {

    private static final ScriptProcessorBuilder instance = new ScriptProcessorBuilder();

    private ScriptProcessorBuilder() {
        super();
    }

    public static ScriptProcessorBuilder getInstance() {
        return instance;
    }

    public ScriptProcessor with(String language) {
        Assert.notNull(language, "language cannot be null.");
        ScriptEngineFactory factory = ScriptLanguageManager.get(language);

        if (factory == null) {
            throw new UnrulyException("Unable to find scripting support for language [" + language
                    + "]. Make sure language is registered with ScriptLanguageManager.");
        }

        return new DefaultScriptProcessor(factory.getScriptEngine());
    }
}
