package none.alchemy.interactiveachievmentmessages.mixin;

import none.alchemy.interactiveachievmentmessages.advancement.ClientAdvancementNavigator;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
public class ScreenClickMixin {
    @Inject(method = "handleComponentClicked", at = @At("HEAD"), cancellable = true)
    private void handleAdvancementClick(Style style, CallbackInfoReturnable<Boolean> cir) {
        if (style == null) {
            return;
        }

        ClickEvent event = style.getClickEvent();
        if (event != null && ClientAdvancementNavigator.handleClickValue(event.getValue())) {
            cir.setReturnValue(false);
        }
    }
}
