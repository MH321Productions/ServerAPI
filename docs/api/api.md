# Package io.github.mh321productions.serverapi.api

This package contains the two main classes to interact with the API: 

- The `ServerAPI` interface: To access the API from other plugins ("sub plugins")
- The `SubPlugin` interface: Plugins wanting to use the API ("sub plugins") have to implement this interface to be able to register with the API

## `SubPlugin` implementation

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