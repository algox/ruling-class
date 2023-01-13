package org.algorithmx.rulii.core.context;

import org.algorithmx.rulii.bind.match.BindingMatchingStrategy;
import org.algorithmx.rulii.bind.match.ParameterResolver;
import org.algorithmx.rulii.convert.ConverterRegistry;
import org.algorithmx.rulii.core.registry.RuleRegistry;
import org.algorithmx.rulii.text.MessageFormatter;
import org.algorithmx.rulii.text.MessageResolver;
import org.algorithmx.rulii.trace.EventProcessor;
import org.algorithmx.rulii.trace.ExecutionListener;
import org.algorithmx.rulii.util.reflect.ObjectFactory;

import java.time.Clock;
import java.util.Locale;

public interface RuleContextOptions {

    BindingMatchingStrategy getMatchingStrategy();

    ParameterResolver getParameterResolver();

    MessageResolver getMessageResolver();

    MessageFormatter getMessageFormatter();

    ObjectFactory getObjectFactory();

    EventProcessor getEventProcessor();

    ConverterRegistry getConverterRegistry();

    RuleRegistry getRuleRegistry();

    Clock getClock();

    Locale getLocale();

    ExecutionListener[] getExecutionListeners();
}
