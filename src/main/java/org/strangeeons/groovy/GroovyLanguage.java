package org.strangeeons.groovy;

import groovy.lang.GroovyClassLoader;
import java.net.URL;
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

    /**
     * Wraps the bundle's base classloader with a {@link GroovyClassLoader}
     * so {@code .groovy} source files inside the bundle are JIT-compiled
     * when their fully-qualified class names are looked up — letting a
     * plug-in author reference Groovy classes from {@code eons-plugin},
     * class maps, DIY handlers, etc. without a {@code groovyc} build step.
     */
    @Override
    public ClassLoader wrapBundleClassLoader(URL bundle, ClassLoader baseCl) {
        return new GroovyClassLoader(baseCl);
    }
}
