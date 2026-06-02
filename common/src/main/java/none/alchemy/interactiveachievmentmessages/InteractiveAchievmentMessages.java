package none.alchemy.interactiveachievmentmessages;

import none.alchemy.interactiveachievmentmessages.config.InteractiveAchievmentConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class InteractiveAchievmentMessages {
    public static final String MOD_ID = "interactiveachievmentmessages";
    public static final String MOD_NAME = "Interactive Achievement Messages";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private InteractiveAchievmentMessages() {
    }

    public static void init() {
        InteractiveAchievmentConfig.load();
        LOGGER.info("Loaded {}", MOD_NAME);
    }
}
