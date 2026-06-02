package none.alchemy.interactiveachievmentmessages.neoforge;

import none.alchemy.interactiveachievmentmessages.InteractiveAchievmentMessages;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(InteractiveAchievmentMessages.MOD_ID)
public class InteractiveAchievmentMessagesNeoForge {
    public InteractiveAchievmentMessagesNeoForge(IEventBus eventBus) {
        InteractiveAchievmentMessages.init();
    }
}
