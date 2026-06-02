# Functional Spec

This implementation targets the observable advancement-message behavior of ClickAdv for Minecraft 1.21.1 without using Cupboard or copying its internal structure.

## Behavior

- Advancement announcements are given a `RUN_COMMAND` click event with value `advopen <advancement id>`.
- `advopen` is intercepted client-side from clicked chat components; it is not registered as a server command and is not sent to the server.
- Clicking a valid advancement opens the Advancements screen, selects the best matching root tab, scrolls to the clicked advancement, and flashes the entry for roughly 160 ticks.
- Invalid or unknown advancement ids are consumed without opening a screen, matching the original no-op behavior.
- Server-side advancement awards can send local-only clickable chat messages for toast-only advancements when `showAllInLocalChat` is enabled.
- If vanilla would already broadcast the advancement message under the `announceAdvancements` gamerule, the local-only message is skipped.

## Config

- Path: `config/interactiveachievmentmessages.json`
- `showAllInLocalChat`: default `true`
- The JSON shape mirrors the original nested Cupboard-style boolean entry, but the loader is standalone.

## Implementation Surface

- Common mixins target `AdvancementType#createAnnouncement`, `Screen#handleComponentClicked`, `PlayerAdvancements#award`, and `Minecraft#tick`.
- Narrow accessor mixins expose the private advancement screen tab, tab bounds, and client progress map needed for scrolling and flash restoration.
- Loader modules only initialize the common mod class.

## Deliberate Omissions

- Cupboard config UI, hot reload, and unrelated Cupboard mixins/utilities.
- A real `/advopen` command; the original behavior is a local click interception path.
