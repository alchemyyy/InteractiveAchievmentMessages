package none.alchemy.interactiveachievmentmessages.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class AdvancementClickHelper {
    public static final String COMMAND = "advopen ";

    private AdvancementClickHelper() {
    }

    public static MutableComponent makeClickable(MutableComponent component, AdvancementHolder advancement, ServerPlayer player) {
        return component.setStyle(
                component.getStyle().withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, COMMAND + advancement.id()))
        );
    }

    public static boolean isOpenCommand(String value) {
        return value != null && value.contains(COMMAND);
    }

    public static ResourceLocation parseAdvancementId(String value) {
        if (!isOpenCommand(value)) {
            return null;
        }
        return ResourceLocation.tryParse(value.replace(COMMAND, ""));
    }
}
