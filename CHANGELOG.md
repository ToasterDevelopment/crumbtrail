# Changelog

## 1.2.0

- You now only "arrive" when you're at the right height too. Standing on a mountain above your spot keeps the arrow up and points you down.
- `/crumb save <name> <x> <y> <z>` saves coords without being there. They're saved in the dimension you're in.
- `/crumb go <x> <y> <z>` shows the arrow to coords without saving them.
- `/crumb share` sends your coords in chat, and `/crumb share <name>` sends a saved spot.
- Coords in chat get a clickable *[save | go]*: *save* keeps them under a name you type, *go* shows the arrow.

## 1.1.1

- Works with older Fabric Loader versions (0.16 and up), so it loads in modpacks like Fabulously Optimized.

## 1.1.0

- Death points are now named after the biome you died in (e.g. `death-plains`, `death-deep-dark`) and never get renamed.
- `/crumb go death` always takes you to your most recent death.
- Death points saved in 1.0.0 keep their current `death-N` name.

## 1.0.0

- First release: `/crumb save`, `/crumb go`, `/crumb stop`, `/crumb delete`, and `/crumb` to list.
- On-screen arrow with distance and height difference.
- Auto-saves your last 5 death points.
