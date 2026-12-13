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

### `SubPlugin` implementation

Implement Your own implementation of the [SubPlugin](https://mh321productions.github.io/ServerAPI/-pixel-games%20-server-a-p-i/io.github.mh321productions.serverapi.api/-sub-plugin/index.html) interface, either in Kotlin:

```kotlin
class TestSubPlugin(private val main: Main) : SubPlugin { //Main extends JavaPlugin
    override val name = main.name
    override val dataFolder = main.dataFolder
    override val logger = main.logger
    
    override val startTriggers = listOf<Trigger>() //TODO: Add own triggers, if needed

    override val configInfo = ConfigInfo("test", null, null) //TODO: Implement own config/stat classes

    override fun isPlayerInGame(player: Player) = false //TODO: Implement, if needed

    override fun getWorldName(world: World) = world.name //TODO: Implement own naming system, if needed

    override fun getPlayersRelativeTo(focus: Player, filter: SubPlugin.PlayerFilter) = listOf<Player>() //TODO: Implement
}
```

or in Java:

```java
public class TestSubPlugin implements SubPlugin {

    private final Main main; //Main extends JavaPlugin

    public TestSubPlugin(Main main) {
        this.main = main;
    }

    @Override
    public @NonNull String getName() {
        return main.getName();
    }

    @Override
    public @NonNull File getDataFolder() {
        return main.getDataFolder();
    }

    @Override
    public @NonNull Logger getLogger() {
        return main.getLogger();
    }

    @Override
    public @NonNull ConfigInfo getConfigInfo() {
        return new ConfigInfo("test", null, null); //TODO: Implement own config/stat classes
    }

    @Override
    public @NonNull List<Trigger> getStartTriggers() {
        return List.of(); //TODO: Add own triggers, if needed
    }

    @Override
    public boolean isPlayerInGame(@NonNull Player player) {
        return false; //TODO: Implement, if needed
    }

    @Override
    public @NonNull String getWorldName(@NonNull World world) {
        return world.getName(); //TODO: Implement own naming system, if needed
    }

    @Override
    public @NonNull List<Player> getPlayersRelativeTo(@NonNull Player player, SubPlugin.@NonNull PlayerFilter playerFilter) {
        return List.of(); //TODO: Implement
    }
}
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