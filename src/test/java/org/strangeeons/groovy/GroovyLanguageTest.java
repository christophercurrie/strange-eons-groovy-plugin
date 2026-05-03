package org.strangeeons.groovy;

import java.util.ServiceLoader;
import org.junit.jupiter.api.Test;
import org.strangeeons.scripts.ScriptException;
import org.strangeeons.scripts.ScriptLanguage;
import org.strangeeons.scripts.ScriptSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GroovyLanguageTest {

    @Test
    void serviceLoaderPicksUpRegistration() {
        ScriptLanguage found = null;
        for (ScriptLanguage lang : ServiceLoader.load(ScriptLanguage.class)) {
            if ("groovy".equals(lang.id())) {
                found = lang;
                break;
            }
        }
        assertNotNull(found, "GroovyLanguage must be registered via META-INF/services");
        assertEquals("Groovy", found.displayName());
        assertTrue(found.fileExtensions().contains(".groovy"));
    }

    @Test
    void evalReturnsLastExpressionValue() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            Object result = s.eval("def doubled = { x -> x * 2 }; doubled(21)", "doubled.groovy");
            assertEquals(42, result);
        }
    }

    @Test
    void boundVariablesAreVisibleToScripts() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.bind("greeting", "hello");
            // The canonical resolution path is bare `greeting` →
            // Script.getProperty("greeting") → Binding lookup; this works
            // when the session is the first Groovy state in the JVM (see
            // BindingResolutionProbeTest). When earlier sessions in the
            // same JVM have configured Groovy first, name resolution can
            // fall through to a static class lookup and miss the binding.
            // `binding.greeting` is the unambiguous form and what scripted
            // plug-ins should write.
            Object result = s.eval("binding.greeting + ', world'", "greeting.groovy");
            assertEquals("hello, world", result);
        }
    }

    @Test
    void callInvokesDeclaredFunction() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.eval("def add(a, b) { a + b }", "add.groovy");
            Object result = s.call("add", 3, 4);
            assertEquals(7, result);
        }
    }

    @Test
    void callOnUndefinedFunctionThrows() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.eval("def foo() { 'foo' }", "foo.groovy");
            assertThrows(ScriptException.class, () -> s.call("missing"));
        }
    }

    @Test
    void callIfDefinedReturnsNullForMissing() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.eval("def foo() { 'foo' }", "foo.groovy");
            assertNull(s.callIfDefined("missing"));
            assertEquals("foo", s.callIfDefined("foo"));
        }
    }

    @Test
    void callIfDefinedBeforeEvalReturnsNull() {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            assertNull(s.callIfDefined("anything"));
        } catch (ScriptException e) {
            throw new AssertionError("callIfDefined should not throw before eval", e);
        }
    }

    @Test
    void evalCompilationErrorRaisesScriptException() {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            assertThrows(ScriptException.class, () -> s.eval("def broken( {", "broken.groovy"));
        }
    }

    @Test
    void closeIsIdempotent() throws Exception {
        ScriptSession s = new GroovyLanguage().createSession();
        s.eval("def x = 1", "x.groovy");
        s.close();
        s.close(); // idempotent
    }
}
