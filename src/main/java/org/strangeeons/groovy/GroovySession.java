package org.strangeeons.groovy;

import groovy.lang.Binding;
import groovy.lang.GroovyRuntimeException;
import groovy.lang.GroovyShell;
import groovy.lang.MissingMethodException;
import groovy.lang.MissingPropertyException;
import groovy.lang.Script;
import org.codehaus.groovy.control.CompilationFailedException;
import org.strangeeons.scripts.ScriptException;
import org.strangeeons.scripts.ScriptSession;

/**
 * {@link ScriptSession} backed by a {@link GroovyShell}. Top-level
 * declarations in evaluated source become methods on the parsed
 * {@link Script}; subsequent calls dispatch through Groovy's MOP.
 */
final class GroovySession implements ScriptSession {

    private final Binding binding = new Binding();
    private final GroovyShell shell = new GroovyShell(binding);
    private Script lastScript;

    @Override
    public Object eval(String source, String sourceName) throws ScriptException {
        try {
            Script script = shell.parse(source, sourceName);
            lastScript = script;
            return script.run();
        } catch (CompilationFailedException e) {
            throw new ScriptException("Groovy compilation failed: " + sourceName, e);
        } catch (GroovyRuntimeException e) {
            throw new ScriptException(e);
        }
    }

    @Override
    public Object call(String name, Object... args) throws ScriptException {
        Script script = lastScript;
        if (script == null) {
            throw new ScriptException("no script evaluated yet; cannot call " + name);
        }
        try {
            return script.invokeMethod(name, args);
        } catch (MissingMethodException e) {
            throw new ScriptException("function not defined: " + name, e);
        } catch (GroovyRuntimeException e) {
            throw new ScriptException(e);
        }
    }

    @Override
    public Object callIfDefined(String name, Object... args) throws ScriptException {
        Script script = lastScript;
        if (script == null) {
            return null;
        }
        if (script.getMetaClass().respondsTo(script, name).isEmpty()) {
            return null;
        }
        try {
            return script.invokeMethod(name, args);
        } catch (MissingMethodException e) {
            return null;
        } catch (GroovyRuntimeException e) {
            throw new ScriptException(e);
        }
    }

    @Override
    public void bind(String name, Object value) {
        binding.setVariable(name, value);
    }

    @Override
    public void close() {
        // GroovyShell holds no resources that need explicit release; the
        // shell, binding, and parsed scripts become eligible for GC once
        // the session is dereferenced.
        lastScript = null;
        try {
            // Drop variables to avoid retaining bound objects through the
            // session reference.
            binding.getVariables().clear();
        } catch (UnsupportedOperationException ignore) {
            // Some Binding implementations may return an unmodifiable view.
        }
    }

    /** Visible for testing — exposes a binding for assertion. */
    Binding getBinding() {
        return binding;
    }
}
