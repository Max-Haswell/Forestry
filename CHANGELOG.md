# Changelog

All notable changes to this fork are documented here.

The historical upstream changelog is preserved in
[`CHANGELOG-2.1.1.0.md`](CHANGELOG-2.1.1.0.md) (exported in 2021) and is
kept for reference only.

## [Unreleased]

## [v1] - 2026-12-30

Первый релиз этого форка. Версионирование форка ведётся независимо от апстрима GTNewHorizons/ForestryMC, начиная с `v1`.

### Added

- First unit tests (`MathUtilTest`, `ColourUtilTest`, `DayMonthTest`) for
  pure-logic utilities in `forestry.core.utils`, wired into the build with
  JUnit 5 (`./gradlew test` / `./gradlew build`).
- 208 missing keys in the Russian localization (`ru_RU.lang`), so Russian
  players no longer see English fallback text for block/item names, frame
  tooltips, beealyzer jubilance info, mail order messages and crated items.
- This changelog and a rewritten `README.md` with current GTNH/RetroFuturaGradle
  build instructions.

### Changed

- Replaced all `printStackTrace()` calls with the mod's own `Log.logThrowable`
  (with context messages) in config loading, packet handling/serialization,
  CraftGuide integration, font colour loading, stats saving, reflective
  BartWorks/GregTech lookups, and village beehouse registration (which
  previously swallowed the stack trace).
- Removed leftover commented-out `System.out.println` debug lines.

### Fixed

- Russian localization: translated previously untranslated English strings in
  `ru_RU.lang` — all `for.errors.*` machine/hive error messages, multiblock
  validation errors, and the full `for.config.*` configuration GUI (130 keys).
  The only remaining values identical to English are language-invariant ones
  (proper names such as "Forestry", format templates, single-letter symbols,
  and Latin genus/epithet names).
