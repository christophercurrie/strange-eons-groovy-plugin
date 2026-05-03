package org.strangeeons.groovy;

import java.util.Set;
import org.strangeeons.scripts.ScriptLanguage;
import org.strangeeons.scripts.ScriptSession;

/**
 * Registers Groovy as a scripting language available to Strange Eons
 * plug-ins. Discovered via {@link java.util.ServiceLoader} when SE's
 * plug-in loader resolves a manifest with {@code script-language = groovy}.
 */
public final class GroovyLanguage implements ScriptLanguage {

    @Override
    public String id() {
        return "groovy";
    }

    @Override
    public String displayName() {
        return "Groovy";
    }

    @Override
    public Set<String> fileExtensions() {
        return Set.of(".groovy", ".gvy", ".gy");
    }

    @Override
    public ScriptSession createSession() {
        return new GroovySession();
    }
}
