package org.rimeorreason.hittable.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.rimeorreason.hittable.config.ConfigHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow
    @Nullable
    public Entity crosshairPickEntity;

    @WrapMethod(method = "shouldEntityAppearGlowing")
    private boolean hittable$shouldEntityAppearGlowing(Entity entity, Operation<Boolean> original) {
        return (crosshairPickEntity == entity && ConfigHandler.INSTANCE.getConfig().getEnabled())
                || original.call(entity);
    }
}
