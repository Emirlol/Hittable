package org.rimeorreason.hittable.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import org.rimeorreason.hittable.config.ConfigHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Entity.class)
public class EntityMixin {
	@WrapMethod(method = "getTeamColor")
	private int hittable$getTeamColor(Operation<Integer> original) {
		//noinspection ConstantValue
		return (Minecraft.getInstance().crosshairPickEntity == (Object) this) && ConfigHandler.INSTANCE.getConfig().getEnabled()
			   ? ConfigHandler.INSTANCE.getConfig().getColor().getRGB()
			   : original.call();
	}
}
