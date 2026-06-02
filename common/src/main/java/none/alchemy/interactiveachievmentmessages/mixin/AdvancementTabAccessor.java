package none.alchemy.interactiveachievmentmessages.mixin;

import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AdvancementTab.class)
public interface AdvancementTabAccessor {
    @Accessor("minX")
    int interactiveachievmentmessages$getMinX();

    @Accessor("maxX")
    int interactiveachievmentmessages$getMaxX();

    @Accessor("minY")
    int interactiveachievmentmessages$getMinY();

    @Accessor("maxY")
    int interactiveachievmentmessages$getMaxY();
}
