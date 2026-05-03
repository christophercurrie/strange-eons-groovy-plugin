# strange-eons-groovy-plugin

Registers Groovy as a scripting language with Strange Eons through the
`org.strangeeons.scripts.ScriptLanguage` SPI.

When a plug-in's `eons-plugin` manifest declares `script-language = groovy`,
SE's loader looks up this implementation via `ServiceLoader` and routes the
plug-in's script through `GroovySession` (a Groovy `GroovyShell` wrapper).

## Status

Spike. Implements:

- `org.strangeeons.groovy.GroovyLanguage` — `ScriptLanguage` impl with id
  `groovy`, file extensions `.groovy`/`.gvy`/`.gy`.
- `org.strangeeons.groovy.GroovySession` — `ScriptSession` backed by
  `GroovyShell`. Uses `Script.invokeMethod` for `call`/`callIfDefined`.

Not yet:

- `.seplugin` / `.seext` bundle packaging.
- A scripted Groovy plug-in sample that exercises the SE plug-in lifecycle
  end-to-end inside a running Strange Eons.
- Distribution through the SE update catalog.

## Build

Requires JDK 25 and the Strange Eons `strange-eons-script-api` jar
installed in the local Maven repo (run `mvn install` in the SE checkout
on a branch that includes the script-api module — Gradle reads it from
`mavenLocal`).

```
./gradlew test
```

## License

Apache 2.0 (matches Apache Groovy).
