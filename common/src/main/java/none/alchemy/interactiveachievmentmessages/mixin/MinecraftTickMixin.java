package none.alchemy.interactiveachievmentmessages.mixin;

import none.alchemy.interactiveachievmentmessages.advancement.ClientAdvancementNavigator;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftTickMixin {
    @Inject(method = "tick", at = @At("RETURN"))
    private void tickAdvancementFlash(CallbackInfo ci) {
        ClientAdvancementNavigator.tick();
    }
}
