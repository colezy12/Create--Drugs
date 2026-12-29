# Crackhead sound templates

Replace these text placeholders with original or licensed Ogg Vorbis recordings.
The runtime files belong in
`src/main/resources/assets/create_drugs/sounds/crackhead/` and must use the exact
`.ogg` filenames listed below. Do not copy these `.ogg.template` files into the
runtime folder.

| Runtime file | Played when |
| --- | --- |
| `crackhead_detected.ogg` | A nearby crackhead is hidden from view; once per crackhead per world session |
| `crackhead_idle.ogg` | It is idle and a player is within 14 blocks |
| `crackhead_spotted.ogg` | It acquires a player as its target |
| `crackhead_aggro.ogg` | Repeatedly while it is pursuing a player |
| `crackhead_hurt.ogg` | It takes damage |
| `crackhead_death.ogg` | It dies |

Minecraft loads these as mono or stereo Ogg Vorbis (`.ogg`) files. Convert MP3
recordings to Ogg Vorbis before placing them in the runtime folder.
