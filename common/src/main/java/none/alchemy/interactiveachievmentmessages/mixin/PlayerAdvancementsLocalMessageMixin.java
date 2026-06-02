package none.alchemy.interactiveachievmentmessages.mixin;

import none.alchemy.interactiveachievmentmessages.InteractiveAchievmentMessages;
import none.alchemy.interactiveachievmentmessages.config.InteractiveAchievmentConfig;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsLocalMessageMixin {
    @Shadow
    private ServerPlayer player;

    @Inject(
            method = "award",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/PlayerAdvancements;markForVisibilityUpdate(Lnet/minecraft/advancements/AdvancementHolder;)V")
    )
    private void sendLocalClickableAdvancement(AdvancementHolder advancementHolder, String criterionKey, CallbackInfoReturnable<Boolean> cir) {
        Advancement advancement = advancementHolder.value();
        Optional<DisplayInfo> displayInfo = advancement.display();
        if (displayInfo.isEmpty()) {
            return;
        }

        DisplayInfo display = displayInfo.get();
        boolean vanillaWillBroadcast = display.shouldAnnounceChat() && this.player.level().getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS);
        if (vanillaWillBroadcast) {
            return;
        }

        if (this.player.getClass() != ServerPlayer.class && this.player.connection == null) {
            InteractiveAchievmentMessages.LOGGER.error("Skipping advancement message for fake player without connection: {}", this.player);
            return;
        }

        boolean showToastOnly = InteractiveAchievmentConfig.showAllInLocalChat() && advancement.parent().isPresent() && display.shouldShowToast();
        boolean showAnnounceWhenGameRuleBlocksBroadcast = display.shouldAnnounceChat();
        if (!showToastOnly && !showAnnounceWhenGameRuleBlocksBroadcast) {
            return;
        }

        MutableComponent chatComponent = display.getType().createAnnouncement(advancementHolder, this.player);
        if (chatComponent == null || chatComponent.getString().contains("recipe")) {
            return;
        }

        MutableComponent withDescription = chatComponent.copy();
        MutableComponent description = display.getDescription().copy().withStyle(ChatFormatting.WHITE);
        int length = withDescription.getString().length() + description.getString().length();
        withDescription.append(Component.literal(" ")).append(description);

        if (length > 120) {
            MutableComponent shortComponent = display.getType().createAnnouncement(advancementHolder, this.player);
            if (shortComponent == null || shortComponent.getString().length() > 120) {
                return;
            }
            this.player.displayClientMessage(shortComponent, false);
            return;
        }

        this.player.displayClientMessage(withDescription, false);
    }
}
