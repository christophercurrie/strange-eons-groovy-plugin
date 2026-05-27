# strange-eons-groovy-plugin

Registers Groovy as a scripting language with Strange Eons through the
`org.strangeeons.scripts.ScriptLanguage` SPI.

When a plug-in's `eons-plugin` manifest declares `script-language = groovy`,
SE's loader looks up this implementation via `ServiceLoader` and routes the
plug-in's script through `GroovySession` (a Groovy `GroovyShell` wrapper).

## Status

Pre-release, depends on unreleased changes in strange-eons.

- `org.strangeeons.groovy.GroovyLanguage` — `ScriptLanguage` impl with id
  `groovy`, file extensions `.groovy`/`.gvy`/`.gy`.
- `org.strangeeons.groovy.GroovySession` — `ScriptSession` backed by
  `GroovyShell`. Uses `Script.invokeMethod` for `call`/`callIfDefined`.
- `.selibrary` bundle packaging via Gradle ShadowJar (Apache Groovy
  shaded in, `META-INF/services` registration preserved, `eons-plugin`
  manifest at JAR root).

## Usage

Consuming this plugin currently requires using the code editor on a plugin's
`eons-plugin file`:

```properties
script-language = groovy
# Handler definition does not use res:// like javascript plugins, instead
# specifying a class name like a java plugin. The class *does* need to
# implement `ca.cgjennings.apps.arkham.plugins.AbstractPlugin`, but it *does 
# not* need to be pre-compiled; the plugin registers a JIT classloader to
# compile the script on-demand. Because of this, groovy scripts should _not_
# go into the `resources` folder of the plugin.
mygame.plugin.MyGamePlugin
```

## Build

Requires JDK 25 and the Strange Eons `strange-eons-script-api` jar
installed in the local Maven repo (run `mvn install` in the SE checkout
on a branch that includes the script-api module — Gradle reads it from
`mavenLocal`).

```
./gradlew test          # run unit tests
./gradlew shadowJar     # build the installable .selibrary bundle
```

The bundle is written to
`build/libs/strange-eons-groovy-plugin.selibrary`.

## Install

Copy the produced `.selibrary` file into your Strange Eons user plug-ins
folder (Strange Eons → Toolbox → Manage Plug-ins shows its location) and
restart Strange Eons. Once loaded, plug-ins whose `eons-plugin` manifest
contains `script-language = groovy` are routed to this runtime.

## License

Apache 2.0 (matches Apache Groovy).
