package org.strangeeons.groovy;

import org.junit.jupiter.api.Test;
import org.strangeeons.scripts.ScriptSession;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Probe — not a regression test; exists so we can document what
 * Groovy actually does with top-level identifiers.
 */
class BindingResolutionProbeTest {

    @Test
    void bareIdentifierAlone() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.bind("greeting", "hello");
            assertEquals("hello", s.eval("greeting", "probe.groovy"));
        }
    }

    @Test
    void bareIdentifierAsMethodCall() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.bind("greeting", "hello");
            assertEquals(5, s.eval("greeting.length()", "probe.groovy"));
        }
    }

    @Test
    void bareIdentifierInOperator() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.bind("greeting", "hello");
            assertEquals("hello, world", s.eval("greeting + ', world'", "probe.groovy"));
        }
    }

    @Test
    void bareIdentifierInGString() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.bind("greeting", "hello");
            assertEquals("hello, world", s.eval("\"$greeting, world\".toString()", "probe.groovy"));
        }
    }

    @Test
    void bareIdentifierInBracedGString() throws Exception {
        try (ScriptSession s = new GroovyLanguage().createSession()) {
            s.bind("greeting", "hello");
            assertEquals("hello, world", s.eval("\"${greeting}, world\".toString()", "probe.groovy"));
        }
    }
}
