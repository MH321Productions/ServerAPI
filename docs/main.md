# Module ServerAPI

This is the main documentation for the PixelGames ServerAPI plugin.

## Using the API

To use the API, You have to perform four steps:

1. Import the library via Gradle
2. Add the `ServerAPI` plugin as a dependency in the `plugin.yml` (and `paper-plugin.yml`) file
3. Write your own implementation of the `SubPlugin` interface (see its documentation in the `api` package)
4. Obtain an instance of the `ServerAPI` interface via the `RegisteredServiceProvider`

### Gradle Import

Add the following import to your `build.gradle.kts`:

```kotlin
dependencies {
    compileOnly("io.github.MH321Productions:ServerAPI:<version>")
}
```

### Plugin dependency

Add the dependency to your `plugin.yml`:

```yaml
depend:
  - ServerAPI
```

If You also use a `paper-plugin.yml`, add the dependency there as well:

```yaml
dependencies:
  server:
    ServerAPI:
      load: BEFORE
      required: false
      join-classpath: false
```

### API Instance
Obtaining in Kotlin:

```kotlin
val apiResult = server.servicesManager.getRegistration(ServerAPI::class.java)
if (apiResult == null) {
    logger.severe("The Server API could not be loaded, shutting down")
    server.pluginManager.disablePlugin(this)
    return
}
val api = apiResult.provider
```

Obtaining in Java:

```java
RegisteredServiceProvider<ServerAPI> apiResult = server.servicesManager.getRegistration(ServerAPI.class);
if (apiResult == null) {
    logger.severe("The Server API could not be loaded, shutting down");
    server.pluginManager.disablePlugin(this);
    return;
}
ServerAPI api = apiResult.provider;
```

### Own config/stats classes

The API uses the [GSON](https://github.com/google/gson) library to
serialize the player config and stats. Sub plugins may also register their
player configs and stats, so that the API handles the I/O and (de-)serialization.

Implement the Serialization classes in Kotlin:

```kotlin
class TestStat {
    var numGames: Int = 0
}
```

or in Java:

```java
public class TestConfig {
    public int count = 0;
    public String customName = "Hi";
}
```

Then create the [ConfigInfo](https://mh321productions.github.io/ServerAPI/-pixel-games%20-server-a-p-i/io.github.mh321productions.serverapi.module.config/-config-info/index.html) instance in Kotlin

```kotlin
val info = ConfigInfo("test", TestConfig::class.java, TestStat::class.java)
```

or in Java

```java
ConfigInfo info = new ConfigInfo("test", TestConfig.class, TestStat.class);
```

and pass it via the SubPlugin.

For more information about the GSON serialization, see [their documentation](https://google.github.io/gson/UserGuide.html).