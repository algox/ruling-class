package org.rulii.context;

import org.rulii.bind.match.BindingMatchingStrategy;
import org.rulii.bind.match.ParameterResolver;
import org.rulii.convert.ConverterRegistry;
import org.rulii.registry.RuleRegistry;
import org.rulii.text.MessageFormatter;
import org.rulii.text.MessageResolver;
import org.rulii.trace.EventProcessor;
import org.rulii.trace.ExecutionListener;
import org.rulii.trace.Tracer;
import org.rulii.util.reflect.ObjectFactory;

import java.time.Clock;
import java.util.Locale;

public interface RuleContextOptions {

    BindingMatchingStrategy getMatchingStrategy();

    ParameterResolver getParameterResolver();

    MessageResolver getMessageResolver();

    MessageFormatter getMessageFormatter();

    ObjectFactory getObjectFactory();

    Tracer getTracer();

    ConverterRegistry getConverterRegistry();

    RuleRegistry getRuleRegistry();

    Clock getClock();

    Locale getLocale();

    ExecutionListener[] getExecutionListeners();
}
