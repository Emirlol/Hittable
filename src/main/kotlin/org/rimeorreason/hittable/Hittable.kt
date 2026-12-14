package org.rimeorreason.hittable

import com.mojang.brigadier.Command
import org.rimeorreason.hittable.config.ConfigHandler
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal

object Hittable {
	@Suppress("unused")
	fun onInitializeClient() {
		check(ConfigHandler.load()) { "Failed to load config." }
		ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
			dispatcher.register(
				literal(NAMESPACE).then(literal("config").executes { context ->
					context.source.client.let {
						it.execute {
							it.gui.setScreen(ConfigHandler.createGui(it.gui.screen()))
						}
					}
					Command.SINGLE_SUCCESS
				})
			)
		}
	}

	const val NAMESPACE = "hittable"
}