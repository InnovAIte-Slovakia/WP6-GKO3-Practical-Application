# Color Palette

## Color Palette UML Model

![Color Palette Class Diagram](colorPalette-class.svg)





## Color Palette Overview

**Base URL** : `common/color-palette`

**Database Table** : `common.color.palette`

### URL Permissions

Permissions required to call the REST endpoints of `common/color-palette`. They are independent of the workflow action permissions.

| Operation | Tokens                | Roles                 |
|:----------|:----------------------|:----------------------|
| read | enums#read | SS_PMO, ALL_MEMBER |




## Color Palette Model

**Description** :

Named set of color slots used to visually distinguish rows in GkoEnumEntity-based code tables. Each enum entry references a palette and selects one key from it.

| Field                 | Name              | Description     | Data type | Length        | Flags         |
|:----------------------|-------------------|-----------------|-----------|---------------|---------------|
| **borderColor** | Border Color | Border or outline color for badge and chip components that render with this palette slot. | String | 512 |  |
| **backgroundColor** | Background Color | Subtle background tint color distinct from the primary foreground color, used for row highlights or card backgrounds. | String | 512 |  |
| **code** | Entity Id | Unique entity identifier (primary key) | String | 512 | required, calculated, entityId |
| **darkColor** | Dark Color | Variant of the primary color optimized for dark mode. When the UI operates in dark mode this value overrides color. | String | 512 |  |
| **color** | Color | Primary foreground color in hex format (e.g. #D32F2F) or a CSS custom property reference (e.g. var(--gko-priority-critical)). | String | 512 | required, resolve |
| **colorId** | Color Id | Color logical id which is referenced in code tables | String | 512 | required |
| **icon** | Icon | Optional icon key associated with this color slot (e.g. warning, check, error). Maps to the icon set used by the UI framework. | String | 512 |  |
| **textColor** | Text Color | Foreground text color to use on top of the primary color background, pre-calculated for sufficient contrast ratio (WCAG AA). | String | 512 |  |
| **name** | Name | Display name of code table row | String | 512 | required, resolve, localized |
| **colorPalette** | Color Palette | Palette reference used in code tables. Colors can be organized optionally to groups named palettes. | String | 512 |  |
| **opacity** | Opacity | Opacity multiplier (0.0–1.0) applied to the color. Useful for disabled or de-emphasized states without needing a separate color value. | Decimal |  |  |




### Entity Rules

| Type                  | Rule Name         | Description            | Implemented In Class   |
|:----------------------|-------------------|------------------------|------------------------|
| init | generateId |  | com.gratex.bl.model.ColorPaletteModel |

---

<!-- Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash -->

*Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4-flash*
