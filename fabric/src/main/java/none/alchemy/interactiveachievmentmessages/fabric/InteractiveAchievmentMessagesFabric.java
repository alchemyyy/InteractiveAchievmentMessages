package none.alchemy.interactiveachievmentmessages.fabric;

import none.alchemy.interactiveachievmentmessages.InteractiveAchievmentMessages;
import net.fabricmc.api.ModInitializer;

public class InteractiveAchievmentMessagesFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        InteractiveAchievmentMessages.init();
    }
}
