# ServerAPI

The Plugin API of the PixelGames server.

## Documentation

You can read the documentation [here](https://mh321productions.github.io/ServerAPI/)

## Using the API

To use the API, You have to perform four steps:

1. Import the library via Gradle
2. Add the `ServerAPI` plugin as a dependency in the `plugin.yml` (and `paper-plugin.yml`) file
3. Write your own implementation of the `SubPlugin` interface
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

## `SubPlugin` implementation

Implement Your own implementation of the [SubPlugin](https://mh321productions.github.io/ServerAPI/-pixel-games%20-server-a-p-i/io.github.mh321productions.serverapi.api/-sub-plugin/index.html) interface, either in Kotlin:

```kotlin

```

or in Java:

```java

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