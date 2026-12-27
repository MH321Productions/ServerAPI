package de._321productions.pixelgames.module.chat

import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.Module
import org.bukkit.entity.Player

interface ChatModule : Module {
    /**
     * Registriert einen Chat, damit Spieler dem zugewiesen werden können
     * @param sub Das Sub-Plugin, dem der Chat gehört
     * @param chat Der Chat
     */
    fun registerChat(sub: SubPlugin, chat: Chat)

    /**
     * Schließt einen Chat und entfernt ihn
     * @param sub Das Sub-Plugin, dem der Chat gehört
     * @param chat Der Chat
     */
    fun unregisterChat(sub: SubPlugin, chat: Chat)

    /**
     * Weist einem Spieler einen Chat zu, sprich: Die Nachrichten werden nur über diesen Chat gesendet. <br></br>
     * Wenn der übergebene Chat `null` ist, wird der Spieler dem globalen (normalen) Chat zugewiesen. <br></br>
     * Sollte der Spieler bereits in einem Chat registriert sein, wird er nur entfernt, wenn er vom neuen <br></br>
     * Chat akzeptiert wird (siehe [Chat.canJoin]).
     * @param player Der Spieler
     * @param chat Der neue Chat, oder `null`
     * @return Ob die Zuweisung erfolgreich war
     */
    fun setPlayerChat(player: Player, chat: Chat?): Boolean

    /**
     * Convenience-Funktion für [setPlayerChat]: Ruft die Funktion mit `null` als Chat auf
     * @param player Der Spieler, der in den globalen Chat gesetzt werden soll
     */
    fun removePlayerChat(player: Player) = setPlayerChat(player, null)

    /**
     * Sucht nach Chats
     * @param internalName Der interne Name des Chats
     * @return Der geladene Chat oder `null`
     */
    fun getChat(internalName: String): Chat?

    fun getVisibleChats(player: Player): List<Chat>
}