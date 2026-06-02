package none.alchemy.interactiveachievmentmessages.advancement;

import none.alchemy.interactiveachievmentmessages.InteractiveAchievmentMessages;
import none.alchemy.interactiveachievmentmessages.mixin.AdvancementTabAccessor;
import none.alchemy.interactiveachievmentmessages.mixin.AdvancementsScreenAccessor;
import none.alchemy.interactiveachievmentmessages.mixin.ClientAdvancementsAccessor;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.resources.ResourceLocation;

public final class ClientAdvancementNavigator {
    private static final int BLINK_TIME_TICKS = 160;
    private static final AdvancementProgress DONE_PROGRESS = new AdvancementProgress() {
        @Override
        public boolean isDone() {
            return true;
        }

        @Override
        public float getPercent() {
            return 105.0F;
        }
    };
    private static final AdvancementProgress NO_PROGRESS = new AdvancementProgress();

    private static ClientAdvancements.Listener listener;
    private static AdvancementNode flashingEntry;
    private static AdvancementProgress originalProgress;
    private static int counter;

    private ClientAdvancementNavigator() {
    }

    public static boolean handleClickValue(String value) {
        if (!AdvancementClickHelper.isOpenCommand(value)) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.connection == null) {
            return false;
        }

        ClientAdvancements advancements = minecraft.player.connection.getAdvancements();
        ResourceLocation id = AdvancementClickHelper.parseAdvancementId(value);
        if (id == null) {
            return true;
        }

        AdvancementHolder advancementHolder = advancements.get(id);
        if (advancementHolder == null) {
            return true;
        }

        AdvancementNode node = advancements.getTree().get(advancementHolder.id());
        if (node == null) {
            return true;
        }

        AdvancementHolder tab = findTab(advancements, id, advancementHolder);
        AdvancementsScreen screen = new AdvancementsScreen(advancements);
        minecraft.setScreen(screen);
        advancements.setSelectedTab(tab, true);
        scrollToSelectedAdvancement(screen, node);
        startFlash(minecraft, advancements, advancementHolder, node);
        return true;
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (flashingEntry == null || minecraft.screen != listener) {
            return;
        }

        counter++;
        if (counter < 10) {
            return;
        }

        if (counter % 20 >= 10) {
            listener.onUpdateAdvancementProgress(flashingEntry, NO_PROGRESS);
            return;
        }

        listener.onUpdateAdvancementProgress(flashingEntry, DONE_PROGRESS);
        if (counter > BLINK_TIME_TICKS) {
            listener.onUpdateAdvancementProgress(flashingEntry, originalProgress == null ? NO_PROGRESS : originalProgress);
            flashingEntry = null;
            listener = null;
            originalProgress = null;
            counter = 0;
        }
    }

    private static AdvancementHolder findTab(ClientAdvancements advancements, ResourceLocation id, AdvancementHolder advancementHolder) {
        String path = id.getPath();
        String firstSegment = path.contains("/") ? path.substring(0, path.indexOf('/')) : path;
        AdvancementHolder tab = advancements.get(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), firstSegment + "/root"));
        if (tab != null) {
            return tab;
        }

        tab = advancements.get(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "root"));
        if (tab != null) {
            return tab;
        }

        Advancement current = advancementHolder.value();
        for (int i = 0; i < 20 && current.parent().isPresent(); i++) {
            AdvancementHolder parent = advancements.get(current.parent().get());
            if (parent == null) {
                break;
            }
            tab = parent;
            current = parent.value();
        }

        return tab == null ? advancementHolder : tab;
    }

    private static void scrollToSelectedAdvancement(AdvancementsScreen screen, AdvancementNode node) {
        AdvancementTab tab = ((AdvancementsScreenAccessor) screen).interactiveachievmentmessages$getSelectedTab();
        if (tab == null) {
            return;
        }

        AdvancementWidget widget = screen.getAdvancementWidget(node);
        if (widget == null) {
            return;
        }

        AdvancementTabAccessor bounds = (AdvancementTabAccessor) tab;
        int midX = (bounds.interactiveachievmentmessages$getMaxX() - bounds.interactiveachievmentmessages$getMinX()) / 2;
        int midY = (bounds.interactiveachievmentmessages$getMaxY() - bounds.interactiveachievmentmessages$getMinY()) / 2;
        tab.scroll(midX - widget.getX(), midY - widget.getY());
    }

    private static void startFlash(Minecraft minecraft, ClientAdvancements advancements, AdvancementHolder holder, AdvancementNode node) {
        if (!(minecraft.screen instanceof ClientAdvancements.Listener screenListener)) {
            return;
        }

        listener = screenListener;
        flashingEntry = node;
        counter = 0;
        originalProgress = ((ClientAdvancementsAccessor) advancements).interactiveachievmentmessages$getProgress().get(holder);
    }

    public static void clearFlash() {
        if (flashingEntry != null && listener != null && originalProgress != null) {
            try {
                listener.onUpdateAdvancementProgress(flashingEntry, originalProgress);
            } catch (RuntimeException exception) {
                InteractiveAchievmentMessages.LOGGER.debug("Could not restore advancement progress while clearing flash", exception);
            }
        }
        flashingEntry = null;
        listener = null;
        originalProgress = null;
        counter = 0;
    }
}
