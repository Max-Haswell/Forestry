# Changelog

All notable changes to this fork are documented here.

The historical upstream changelog is preserved in
[`CHANGELOG-2.1.1.0.md`](CHANGELOG-2.1.1.0.md) (exported in 2021) and is
kept for reference only.

## [Unreleased]

## [v7] - 2026-12-30

Убраны ложные предупреждения Angelica про `getDescriptionPacket()` у пасеки и эскритуара.

### Fixed

- `TileForestry` и `TileBeeHousingBase` больше не переопределяют `getDescriptionPacket()` кастомным пакетом `PacketTileStream`: диагностика `AwaitingDescriptor` в Angelica отслеживает только ванильные S35-пакеты, поэтому пакеты Forestry она «не видела» и ложно предупреждала («declares getDescriptionPacket() but never sent one») при загрузке чанков с `TileApiary`/`TileEscritoire` — и всех остальных тайлов на `TileForestry`. Начальная синхронизация с клиентом сохранена другим путём: все стрим-поля также пишутся в NBT чанка и восстанавливаются на клиенте оттуда, а стрим-состояние и состояние пчёл дополнительно один раз отправляются на первом серверном тике после загрузки тайла (`validate()` → `sendNetworkUpdate()`, первый `updateServerSide` → `beeLogic.syncToClient()`), когда пакет данных чанка уже дошёл до игроков. Рантайм-обновления не изменились.

## [v6] - 2026-12-30

Порт фикса апстрима GTNewHorizons ForestryMC 4.12.7.

### Fixed

- Портирован [PR #153](https://github.com/GTNewHorizons/ForestryMC/pull/153) апстрима (коммит `44e570b2c5c1bd534901fb6efdee4aacb7850d92`) — единственное изменение между 4.12.6 и 4.12.7: `MultiblockRegistry.addDirtyController` бросал `IllegalArgumentException`, если контроллер становился «dirty» после снятия мира с регистрации (например, при выгрузке мира), что роняло сервер. Теперь пишется warning с dimensionId, а обновление отбрасывается. Файл форка был идентичен апстриму 4.12.6, поэтому порт применён один в один.

## [v5] - 2026-12-30

Четвёртый аудит кода: null-имена предметов, загрузка геномов из повреждённого NBT, пустые кадры локатора среды обитания.

### Fixed

- `ItemFruit.getUnlocalizedName` и `ItemOverlay.getUnlocalizedName` возвращали `null` при недопустимом damage (достижимо через `/give`): метод по контракту ваниллы не должен возвращать null, вызывающий код рендера тултипов на это не рассчитан. Теперь возвращается базовое имя предмета — как и в остальных ветках этих методов.
- `Genome.getChromosomes`: отсутствующие хромосомы заполнялись из шаблона вида только при наличии пригодной видовой хромосомы. Геном без неё (повреждённый или очень старый NBT) оставлял null-слоты, и любой вызов `getActiveAllele`/`getInactiveAllele` падал с NPE при каждом тике особи. Теперь в этом случае используется дефолтный шаблон корня видов — тот же ремонт, что делает опция `genetics.clear.invalid.chromosomes` для невалидных аллелей.
- `TextureHabitatLocator.updateCompass` вычислял индекс кадра по модулю `framesTextureData.size()` без проверки на пустоту: при отсутствующем ресурсе кадров список пуст, и `% 0` бросал `ArithmeticException` каждый тик клиента. Добавлена ранняя проверка на пустой список.

## [v4] - 2026-12-30

Третий аудит кода: метаданные блоков в рендере, пакет текста письма, права команд и границы генерации деревьев.

### Fixed

- `BlockAlveary.getIcon` и `BlockFarm.getOverlayTextureForBlock` индексировали `VALUES[metadata]` без проверки диапазона (6–8 типов при мете 0–15): блок с недопустимым damage (например, выданный через `/give`) ронял клиент при рендере. Добавлены фолбэки на базовые типы — в `createTileEntity` такая проверка уже была, иконки отстали.
- `ContainerLetter.handleSetText` разыменовывал письмо из слота без null-проверки и принимал текст произвольной длины из пакета, хотя GUI ограничивает поле ввода 128 символами. Теперь null-проверка и тот же лимит на стороне сервера.
- Команда `/forestry save` записывает файл статистики любого игрока по имени, но была доступна всем (`PermLevel.EVERYONE` по умолчанию) — в отличие от остальных изменяющих команд (`bee give`, `tree spawn`, `mode set`, `mail virtualize`), которые требуют ADMIN. Уровень поднят до ADMIN.
- Генераторы деревьев Ebony и Greenheart: `nextInt(height - girth)` и `nextInt(height - 10)` могли получить неположительную границу у нестандартных видов/модификаторов и бросали `IllegalArgumentException` при генерации мира. Границы теперь защищены `Math.max(1, …)` — как уже было сделано в `WorldGenKapok`.

## [v3] - 2026-12-30

Второй аудит всего кода: защита от крашей при битых данных (сеть, NBT, урон предметов, слоты пакетов).

### Added

- Регрессионные тесты на новые защиты от внедиапазонных ординалов: `EnumAccessTest`, `FarmDirectionTest`, `EnumBeeTypeTest`, `DataInputStreamForestryTest`.

### Fixed

- `DataInputStreamForestry.readEnum` индексировал enum-массив байтом/вар-интом из пакета без проверки — битый или злонамеренный пакет ронял получателя. Внедиапазонный ординал теперь заменяется первым значением enum.
- `EnumAccess.fromOrdinal`, `FarmDirection.fromOrdinal`, `EnumBeeType.fromOrdinal` индексировали `VALUES` без проверки (достижимо через NBT в `AccessHandler` и через сетевой слот в `CircuitFarmLogic`). Теперь фолбэки `SHARED`/`NORTH`/`NONE`.
- NBT-ординалы без проверки диапазона: ориентация `TileForestry`, тип древесины `TileWood` (NBT и сеть), статус `EscritoireGame` и состояние токенов `EscritoireGameToken`, тип в `ItemResearchNote` и `CircuitBoard`. Битый или отредактированный NBT ронял загрузку мира/предмета — теперь значения по умолчанию.
- `EscritoireGameBoard.getToken` проверял только верхнюю границу: отрицательный индекс из GUI-пакета (`-2`, `-3`, …) вызывал `IndexOutOfBoundsException`.
- Индексация по урону предмета (достижимо через `/give` с произвольным damage): иконка `ItemFruit.getIconFromDamage` и `ItemInventorySolderingIron.getErrorStates` (эта ветка ранее не проверялась, в отличие от `updateInventory`).
- Слоты из сетевых пакетов без проверки: `ContainerSocketedHelper` (клики чипсетом/паяльником) передавал произвольный слот в тайл; `TankManager.getTank` индексировал список танков без проверки, а `processTankUpdate` имел off-by-one (`>` вместо `>=`). Добавлены проверка на null танка в обработчике пипетки и проверка отрицательного `data` в `ItemBackpack`.
- `PluginHarvestCraft` сравнивал имена культур через `==` (работало только из-за интернирования строк) — заменено на `equals`.
- Генетика: `BeekeepingMode` падал на нулевой фертильности (`nextInt(0)`, возможна у аддон-специй), `AlleleEffectFertile`/`AlleleEffectFungification` — на нулевом или отрицательном радиусе области поиска.
- `TreeHelper.getMemberStack` индексировал `EnumGermlingType.VALUES[type]` без проверки — теперь валидируется и даёт ту же осмысленную ошибку, что и default-ветка switch.

## [v1.1] - 2026-12-30

Аудит всего кода и исправления найденных дефектов (PR #1).

### Added

- Fork-local CI workflow (`.github/workflows/ci-build.yml`): полная сборка с тестами и Spotless на pull request'ах — reusable-workflow GTNH `build-and-test` на этом форке падает со `startup_failure` ещё до запуска джобов.
- Включение JUnit Platform для тест-задачи (`useJUnitPlatform()` в `build.gradle`, как в StructureLib) — без этого тесты не обнаруживались и задача падала.
- Тесты на нефинитные входы `MathUtil`, отрицательный кламп `ColourUtil` и невалидный hex в `FontColour` — всего 28 тестов в 4 классах.

### Fixed

- Утечки файловых дескрипторов: `Config.CopyFileToFS` не закрывал входной и выходной потоки и падал с NPE при отсутствующем ресурсе; `Config.loadHints` не закрывал поток; `CommandSaveStats` закрывал писатель только при успехе. Везде try-with-resources.
- Сетевые пакеты индексировали массивы невалидированными байтами/шортами (`PacketHandler`, `PacketLetterInfoRequest`, `PacketFXSignal`, `PacketLetterInfoResponse`) — битый или злонамеренный пакет вызывал `ArrayIndexOutOfBoundsException` и стектрейс в лог. Теперь диапазон проверяется: warning и дроп пакета либо `IOException` в `readData`.
- `MathUtil.safeAdd/safeMultiply` падали с `NumberFormatException` на ±Infinity/NaN (`BigDecimal.valueOf`), достижимо через бесконечный `researchMutationBoostMultiplier` из конфига. Нефинитные входы теперь обрабатываются float-арифметикой с клампом в диапазон float.
- `ColourUtil` не клампил компоненты снизу — отрицательные значения врапались через `&0xff`. Теперь кламп `[0,255]` в обоих направлениях.
- `FontColour.get()` падал с `NumberFormatException` на битом hex в пользовательском `colour.properties` (рендер GUI). Теперь warning и дефолтный цвет.
- `ItemHoneycomb` и `ItemCircuitBoard` индексировали `VALUES[damage]` по NBT-damage стаков — вне диапазона роняли клиент. Теперь фолбэк на `HONEY`/`BASIC`.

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
