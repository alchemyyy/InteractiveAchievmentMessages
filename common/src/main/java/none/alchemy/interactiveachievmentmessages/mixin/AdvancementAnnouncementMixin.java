package none.alchemy.interactiveachievmentmessages.mixin;

import none.alchemy.interactiveachievmentmessages.advancement.AdvancementClickHelper;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AdvancementType.class)
public class AdvancementAnnouncementMixin {
    @Inject(method = "createAnnouncement", at = @At("RETURN"), cancellable = true)
    private void makeAnnouncementClickable(AdvancementHolder advancement, ServerPlayer player, CallbackInfoReturnable<MutableComponent> cir) {
        MutableComponent component = cir.getReturnValue();
        if (component != null) {
            cir.setReturnValue(AdvancementClickHelper.makeClickable(component, advancement, player));
        }
    }
}
