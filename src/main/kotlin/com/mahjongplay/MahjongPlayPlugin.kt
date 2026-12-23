package com.mahjongplay

import com.mahjongplay.interaction.EntityInteractionListener
import com.mahjongplay.table.MahjongCommand
import com.mahjongplay.table.MahjongTableManager
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.world.EntitiesLoadEvent
import org.bukkit.plugin.java.JavaPlugin
import fr.skytasul.glowingentities.GlowingEntities

class MahjongPlayPlugin : JavaPlugin(), Listener {

    companion object {
        lateinit var instance: MahjongPlayPlugin
            private set
    }

    lateinit var tableManager: MahjongTableManager
        private set

    /**
     * Makes matching tiles in the discard pile glow for one player only.
     * GlowingEntities uses reflection on server internals, so it fails to
     * initialize on unsupported server versions. Then this is null: only the
     * glow is disabled, and mahjong still works.
     */
    var glowingEntities: GlowingEntities? = null
        private set

    override fun onEnable() {
        instance = this
        glowingEntities = try {
            GlowingEntities(this)
        } catch (e: Exception) {
            logger.warning("GlowingEntities 初始化失败，已停用牌河高亮功能 (${e.message})")
            null
        }
        tableManager = MahjongTableManager()

        getCommand("mahjong")?.let {
            val cmd = MahjongCommand(tableManager)
            it.setExecutor(cmd)
            it.tabCompleter = cmd
        }

        server.pluginManager.registerEvents(EntityInteractionListener(tableManager), this)
        server.pluginManager.registerEvents(this, this)

        server.scheduler.runTaskLater(this, Runnable {
            tableManager.loadTables(dataFolder)
        }, 20L)

        logger.info("MahjongCraft v${pluginMeta.version} enabled!")
    }

    override fun onDisable() {
        glowingEntities?.disable()
        if (::tableManager.isInitialized) {
            tableManager.saveTables(dataFolder)
            tableManager.shutdown()
        }
        logger.info("MahjongCraft disabled.")
    }

    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        tableManager.notifyIfInterrupted(event.player.uniqueId.toString(), event.player)
    }

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        val uuid = event.player.uniqueId.toString()
        tableManager.leaveTable(uuid)
    }

    @EventHandler
    fun onEntitiesLoad(event: EntitiesLoadEvent) {
        tableManager.onChunkEntitiesLoaded(event.chunk)
    }

    @EventHandler
    fun onBlockBreak(event: BlockBreakEvent) {
        if (tableManager.isProtectedBlock(event.block.location)) {
            event.isCancelled = true
        }
    }
}
