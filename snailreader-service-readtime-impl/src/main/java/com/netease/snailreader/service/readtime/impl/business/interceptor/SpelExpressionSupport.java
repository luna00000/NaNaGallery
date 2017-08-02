package com.netease.snailreader.service.readtime.impl.business.interceptor;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.BeanResolver;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

/**
 * @author baizhichao
 */
public abstract class SpelExpressionSupport {

    private Map<ExpressionKey, Expression> cache = new HashMap<ExpressionKey, Expression>();

    private ExpressionParser expressionParser = new SpelExpressionParser();

    private ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    private BeanResolver beanResolver;

    public ExpressionParser getExpressionParser() {
        return expressionParser;
    }

    public void setExpressionParser(ExpressionParser expressionParser) {
        this.expressionParser = expressionParser;
    }

    public ParameterNameDiscoverer getParameterNameDiscoverer() {
        return parameterNameDiscoverer;
    }

    public void setParameterNameDiscoverer(ParameterNameDiscoverer parameterNameDiscoverer) {
        this.parameterNameDiscoverer = parameterNameDiscoverer;
    }

    public BeanResolver getBeanResolver() {
        return beanResolver;
    }

    public void setBeanResolver(BeanResolver beanResolver) {
        this.beanResolver = beanResolver;
    }

    public Expression parseExpression(String expressionString, AnnotatedElement element) {
        if (element == null) {
            return getExpressionParser().parseExpression(expressionString);
        }

        ExpressionKey expressionKey = new ExpressionKey(element, expressionString);
        Expression expression = cache.get(expressionKey);
        if (expression == null) {
            expression = getExpressionParser().parseExpression(expressionString);
            cache.put(expressionKey, expression);
        }
        return expression;
    }

    public Object evaluate(String expressionString, EvaluationContext context) {
        return parseExpression(expressionString, null).getValue(context);
    }

    public <T> T evaluate(String expressionString, EvaluationContext context, Class<T> resultType) {
        return parseExpression(expressionString, null).getValue(context, resultType);
    }

    public Object evaluate(String expressionString, Method method, Object[] arguments) {
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(null, method, arguments,
                                                                                getParameterNameDiscoverer());
        context.setBeanResolver(getBeanResolver());
        return parseExpression(expressionString, method).getValue(context);
    }

    public <T> T evaluate(String expressionString, Method method, Object[] arguments, Class<T> resultType) {
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(null, method, arguments,
                                                                                getParameterNameDiscoverer());
        context.setBeanResolver(getBeanResolver());
        return parseExpression(expressionString, method).getValue(context, resultType);
    }

    public Object evaluate(String expressionString, Method method, Object[] arguments, Map<String, Object> variables) {
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(null, method, arguments,
                                                                                getParameterNameDiscoverer());
        context.setBeanResolver(getBeanResolver());
        if (variables != null) {
            context.setVariables(variables);
        }
        return parseExpression(expressionString, method).getValue(context);
    }

    public <T> T evaluate(String expressionString, Method method, Object[] arguments, Map<String, Object> variables,
                          Class<T> resultType) {
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(null, method, arguments,
                                                                                getParameterNameDiscoverer());
        context.setBeanResolver(getBeanResolver());
        if (variables != null) {
            context.setVariables(variables);
        }
        return parseExpression(expressionString, method).getValue(context, resultType);
    }

    public Object evaluate(String expressionString, Map<String, Object> variables) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setBeanResolver(getBeanResolver());
        if (variables != null) {
            context.setVariables(variables);
        }
        return evaluate(expressionString, context);
    }

    public <T> T evaluate(String expressionString, Map<String, Object> variables, Class<T> resultType) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setBeanResolver(getBeanResolver());
        if (variables != null) {
            context.setVariables(variables);
        }
        return evaluate(expressionString, context, resultType);
    }

    protected static class ExpressionKey {

        private final AnnotatedElement element;

        private final String expression;

        protected ExpressionKey(AnnotatedElement element, String expression) {
            this.element = element;
            this.expression = expression;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ExpressionKey)) {
                return false;
            }
            ExpressionKey otherKey = (ExpressionKey) other;
            return (this.element.equals(otherKey.element) && StringUtils.equals(this.expression, otherKey.expression));
        }

        @Override
        public int hashCode() {
            return this.element.hashCode() + (this.expression != null ? this.expression.hashCode() * 29 : 0);
        }
    }
}
