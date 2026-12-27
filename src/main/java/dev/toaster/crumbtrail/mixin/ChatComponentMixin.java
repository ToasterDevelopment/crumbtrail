package dev.toaster.crumbtrail.mixin;

import dev.toaster.crumbtrail.ChatCoords;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Adds save and go buttons to coords in incoming chat. Only changes what is displayed, not the signed message. */
@Mixin(ChatComponent.class)
abstract class ChatComponentMixin {
	/** Server system messages are included because many servers send player chat that way. */
	@ModifyVariable(method = {"addPlayerMessage", "addServerSystemMessage"}, at = @At("HEAD"), argsOnly = true)
	private Component crumbtrail$linkCoords(Component message) {
		return ChatCoords.link(message);
	}
}
