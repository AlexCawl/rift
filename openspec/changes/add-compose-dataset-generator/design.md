# Design

> Исторический пилот. После его проверок пользователь согласовал удаление `app`, каталога и экспорта. Текущая архитектура — три библиотеки в [introduce-ui-dsl-modules](../introduce-ui-dsl-modules/proposal.md). Отмеченные проверки ниже относятся к прежней реализации.

## Context

Мотивация и контракт — в [proposal](proposal.md) и [spec delta](specs/compose-dataset-generation/spec.md). Самостоятельный Gradle-проект находится в `rift/dataset/`. Реализован технический пилот одного экрана: 40 пар, 48 находок. ML-метод остаётся отдельной исследовательской работой.

13 декабря пользователь уточнил структуру: разделить общие сущности, атомы, экраны и запуск; убрать собственную проверку SHA-256, добавленный шрифт с отдельным каталогом лицензий и `VALIDATION.md`. README содержит только назначение проекта и запуск.

## Goals / Non-Goals

**Goals:** разделить ответственность модулей, сохранить общий каталог для Preview и пакетного рендера, воспроизводимые PNG и JSON с измеренными рамками.

**Non-Goals:** KMP, универсальная мутация сторонних приложений, обучение модели и обязательные служебные файлы в датасете.

## Decisions

### Модули

- `core` — Kotlin/JVM: `ElementType`, `Change`, `Event`, рамки и находки. Не зависит от Android или UI.
- `atoms` — Android library: переиспользуемые Compose-функции текста, иконки, изображения, карточки и списка. Принимают стандартные `Modifier`, цвет, форму и прочие параметры Material 3. Зависит от `core`.
- `screens` — Android library: экраны из атомов, состояния, каталог случаев; Preview и provider находятся в debug source set. Зависит от `atoms` и `core`.
- `app` — Android application: Activity, JVM-тесты рендера, разметки и экспорта. Подключает три модуля; официальный screenshot engine запускается нативной AGP test suite из `src/screenshotTest`, экспорт и проверки JSON находятся в `src/test`. Roborazzi, Robolectric и scanner удалены.

Это обычные Gradle-модули без собственного convention framework. Wrapper, settings и каталог версий находятся в `dataset/`; корень `rift/` остаётся монорепозиторием. В Android Studio открывается `dataset/`, относительные пути CLI считаются от этой папки.

Основа — [модульность Android](https://developer.android.com/topic/modularization/patterns) и [dependency locking Gradle](https://docs.gradle.org/current/userguide/dependency_locking.html).

### Обновление версий

Текущая конфигурация после обновления и миграции: Gradle 9.9.4, AGP 9.5.3, Kotlin/Compose compiler 2.5.0, Compose BOM 2026.12.00, Activity 1.13.0, kotlinx.serialization 1.13.0, JUnit 4.13.2 и официальный screenshot engine 0.0.1-alpha17. Последний — согласованное исключение из требования стабильных версий. Roborazzi, Robolectric и scanner больше не используются. Compile SDK — стабильный Android 17 QPR2 (37.2), target SDK — 37; новый Compose требует compile SDK не ниже 37.1. Layoutlib и его runtime закреплены зависимостями официального engine в Gradle locks.

[AGP 9.5](https://developer.android.com/build/releases/agp-9-5-0-release-notes) требует Gradle не ниже 9.6.0 и поддерживает API 37. [Kotlin 2.5.0](https://kotlinlang.org/docs/gradle-configure-project.html) допускает последние Gradle/AGP; граница полной проверенной поддержки в его таблице — Gradle 9.8.1 и AGP 9.4.1. Выбранная более новая комбинация проверяется сборкой и пилотом проекта.

### UI и каталог

Общая аннотация `@RiftPreview` содержит device, размер 360×800, locale и fontScale по штатному [multipreview-подходу Compose](https://developer.android.com/develop/ui/compose/tooling/previews). Значения заданы непосредственно в аннотации; отдельного RenderProfile нет. Она используется и в `DatasetPreview`, и в `DatasetScreenshot`. Тема использует density/fontScale окружения, экран занимает область родителя. Фиксированный текст времени является содержимым экрана. Один Preview на экран принимает состояния общего каталога через `PreviewParameterProvider`. Каждый вариант строится от исходного состояния. Оболочка темы вызывается явно. Каталог сохраняет устойчивые ID независимо от текста и индексов списка; отдельный журнал операций не требуется.

Атомы предоставляют обычные Compose API. Расположение объектов, строки, вложенность и выбор конкретных атомов задаются экраном. Шрифт — штатный Android sans-serif; он определяется закреплённым Android runtime. Внешний файл шрифта и отдельный каталог лицензий не поставляются.

### Рендер и разметка

Официальный Compose Preview Screenshot Testing engine 0.0.1-alpha17 отрисовывает параметризованный `DatasetScreenshot` через Layoutlib в нативной AGP suite. Тестовая оболочка вызывает общий `DatasetPreview` из `screens`. `RecordGeometry` читает unmerged semantics и `boundsInWindow` после layout в том же рендере. PNG сохраняется целиком; при закреплённом профиле viewport занимает `[0, 0, 360, 800]`, рамки уже относятся к полному PNG. Округление: `floor(left/top)` и `ceil(right/bottom)`. Геометрический fixture отдельно проверяет ненулевое начало и рамку на полном PNG 400×1000.

Классы определяются по исходному и конечному состояниям, геометрия — по интерфейсу. При вставке/удалении карточки сохраняются Added/Removed и Layout сдвинувшихся соседей. Движение родителя не дублируется у неизменившихся потомков. Независимые изменения потомка размечаются отдельно. Невидимый clipping не создаёт Shape. Отмена отдельного свойства при остальных применённых изменениях помогает проверить его видимый эффект; diff не назначает классы.

### Kotlin API и JSON

Каждый публичный атом и тип находится в отдельном Kotlin-файле. Атомы имеют имена `RiftText`, `RiftIcon`, `RiftImage`, `RiftCard`, `RiftList`, тема — `RiftTheme`. JSON записывается и читается Kotlinx Serialization через `@Serializable`-модели. Единственный специальный формат — рамка PixelBox как массив четырёх целых чисел. `Finding` имеет закрытый конструктор и фабрики `added(type, afterBox)`, `removed(type, beforeBox)`, `modified(type, beforeBox, afterBox, change, vararg changes)`. Обязательная первая характеристика исключает пустой Modified, фабрика нормализует метки. `init`-валидации у Finding нет; [ConsistentCopyVisibility](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-consistent-copy-visibility/) закрывает также `copy`. Проверка недоверенных полей и сочетаний событий выполняется при чтении JSON в codec; NetworkNT/Jackson удалены. JSON Schema остаётся описанием внешнего формата.

### Официальный screenshot testing

[Compose Preview Screenshot Testing с AGP test suites](https://developer.android.com/studio/preview/compose-screenshot-testing-with-testsuites) доступен на используемом AGP 9.5.3, но помечен Google как experimental. Старый standalone plugin больше не поддерживается. Официальный инструмент рендерит Preview через Layoutlib и сравнивает golden images; таксономия Rift и JSON не создаются автоматически.

Roborazzi был выбран для доступа к PNG и стандартным semantics bounds в одном JVM-тесте. По запросу пользователя официальный путь проверен 13 декабря 2026 года в отдельной копии проекта: AGP 9.5.3, screenshot engine 0.0.1-alpha17, Compose 1.13.1. Roborazzi, Robolectric и ComposablePreviewScanner удалены из зависимостей этой копии. После проверки пользователь согласовал перенос в основной проект. Статус и результаты миграции фиксируются в разделе Validation.

Прототип использует `screenshotTests.create("screenshotTest")`, `@PreviewTest` и `@PreviewParameter`. При `onGloballyPositioned` тест читает `RootForTest.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false)`, `TestTag` и `boundsInWindow` того же Layoutlib-рендера. В первоначальном прототипе понадобился `device = "spec:width=360px,height=800px,dpi=160"`: Preview по умолчанию имел плотность 420 dpi, а использовавшаяся тогда принудительная LocalDensity оставляла содержимое 360×800 по центру PNG 945×2100. Принудительная LocalDensity впоследствии удалена; профиль Preview задаётся аннотацией.

Фактические задачи AGP 9.5.3 в прототипе — `:app:updateDebugScreenshotTestDefaultTestSuite` и `:app:testDebugScreenshotTestDefaultTestSuite`. Проверены 44 состояния, включая вспомогательные варианты для проверки видимости характеристик; прежние сборка разметки, проверки пикселей и JSON дали 40 пар и 48 находок. Повтор в независимом процессе с обратным порядком параметров дал побайтно одинаковые 44 PNG, одинаковые рамки и 120 файлов итогового набора. Прямое извлечение геометрии из официального renderer подтверждено; собственный код остаётся нужен для соответствий, классификации и экспорта тройки файлов.

Отдельно проверен [Android CLI Preview renderer](https://developer.android.com/tools/agents/android-cli/commands/preview_render): `android preview render :screens --fqn=dev.rift.dataset.screens.DatasetPreviewKt.DatasetPreview --component-tree`. Он экспортирует PNG и дерево с `testTag` и рамками без своего scanner. Два запуска при 160 dpi дали одинаковые 37 PNG каталога и равные разобранные деревья; порядок JSON-полей между процессами меняется. По итогам проверки пользователь выбрал нативные AGP test suites с небольшим сборщиком геометрии. Официальный engine пока имеет статус alpha, весь механизм — experimental; это согласованное исключение из прежнего выбора только стабильных зависимостей.

### Экспорт и повторяемость

Каждый пример содержит только `before.png`, `after.png`, `annotation.json`; формат v1 задаётся JSON Schema. Пример публикуется после готовности всех файлов. Устаревший PNG не подставляется при ошибке. Диагностические overlays остаются в игнорируемом build-каталоге.

Закреплены версии Gradle/JDK/AGP/Kotlin/Compose/renderer и Android API. Сохраняются Gradle dependency locks. Ресурсы входят в исходники; собственного SHA-256-манифеста и его проверки нет. Профиль рендера фиксирует viewport, density, fontScale, locale, timezone, направление, тему и clock. В пилоте нет sampling, сети и анимаций. Все варианты семейства принадлежат одному split.

## Risks / Trade-offs

- Штатный шрифт меняет исходные PNG относительно версии с Noto Sans; воспроизводимость повторно проверяется для нового окружения.
- Дерево и прямоугольная рамка не являются маской пикселей. Clipping, touch bounds и смещение capture проверяются тестами.
- Пилот отклоняет случайный выход целей за viewport. Lazy visibility, сложные перекрытия и тени требуют отдельного расширения.
- Один экран не подтверждает перенос на реальные приложения. Допустимое сглаживание и ML-качество остаются исследовательскими задачами.

## Migration Plan

Модули, сериализация и renderer перенесены. Официальная AGP suite сохраняет Gradle-команды и проверки геометрии; результаты полного пилота и независимого повтора приведены ниже. Файлы engine reference генерируются по стандартному пути `app/src/screenshotTestDefaultDebug/reference/` и исключены из Git. Экспорт читает свежий `resultsDir/rendered` задачи AGP, а не эти reference images. Метаданные сохраняются в отдельный output той же задачи; входы Gradle связывают рендер с экспортом. Change автоматически не архивируется.

Сохраняются задачи `generateDataset`, `verifyDataset`, `replayDatasetCase`, `listDatasetCases`, `compareDatasetRuns` в `:app` и параметры `-Pdataset.case`, `-Pdataset.output`, `-Pdataset.reference`, `-Pdataset.reverse=true`. Перечисление и сравнение готовых наборов не запускают renderer. Replay отрисовывает только нужные состояния выбранного случая и геометрические fixtures.

## Validation

После разделения собраны APK и три библиотеки, выполнены восемь проверок без ошибок; отдельный compare-тест запускается с путями двух наборов. Preview из debug source set `screens` найден и отрисован тестами `app`. `core` компилируется без Android/Compose-зависимостей.

Новый пилот со штатным Android-шрифтом содержит 40 пар и 48 находок: все 20 атомарных сочетаний характеристик, восемь Added/Removed, списки, reflow, parent/child и три контроля. Повтор в независимом JVM с обратным порядком дал одинаковые decoded pixels, рамки и JSON; экспорт дополнительно проверен свежим рендером. Прежние PNG с Noto Sans не объявляются идентичными новому набору.

Обновление стабильных версий проверено 13 декабря 2026 года: APK собирается с compile SDK 37.2; восемь проверок проходят, отдельное сравнение подтверждает все 40 пар и 48 находок. Независимый JVM-запуск с обратным порядком и свежий проверочный рендер дали одинаковые decoded pixels, рамки и JSON. Lock-файлы обновлены; alpha/beta/RC в разрешённых зависимостях не обнаружены. Compose-тесты переведены на `junit4.v2`. Lint: 0 ошибок, 2 предупреждения манифеста о backup/icon. Предупреждение SDK XML 3/4 в проверенных Gradle-запусках не воспроизвелось.

После разделения Kotlin-файлов и перехода на типизированную сериализацию повторно собран APK; восемь тестов и отдельный compare-тест проходят. Все 120 файлов пилота (80 PNG и 40 JSON) побайтно совпали с набором до рефакторинга. Чтение отклоняет неверные версии, ссылки, поля, события, повторные/пустые метки и некорректные рамки. Lock-файлы больше не содержат NetworkNT/Jackson. Последующая проверка официального renderer и его геометрии описана выше; первый прототип выполнен в отдельной копии, последующая миграция отслеживается задачами раздела 9.


Миграция основного проекта на AGP suite завершена 13 декабря 2026 года. Debug APK собирается; восемь unit tests и отдельный compare-тест проходят. Новый renderer экспортирует 40 пар, 48 находок и три идентичных контроля. Независимый запуск с обратным порядком дал одинаковые decoded pixels, рамки и JSON; все 120 файлов побайтно совпали. Набор также побайтно совпал с ранее проверенным официальным прототипом. Геометрические fixtures подтверждают координаты полного PNG при смещении, density 2, clipping и отсутствие touch padding в целевых рамках.

Проверены `listDatasetCases` без рендера, `replayDatasetCase` для `list-insert` (одна пара, четыре находки), свежий `verifyDataset` и `prepareKotlinBuildScriptModel`. Совместный запуск unit tests, генерации и верификации проходит с сохранением и повторным использованием configuration cache. Unit tests проверяют каталог без публикации датасета; команды экспорта и проверки упорядочены, диагностика разделена по действию. Сторонних renderer/scanner в исходниках и locks нет, reference images исключены из Git. Предупреждение SDK XML 3/4 и предупреждения Gradle о deprecated API в итоговых запусках не воспроизвелись; предупреждение об experimental test suites ожидаемо.


После введения `@RiftPreview` и фабрик `Finding` повторно собраны APK и тесты; AGP engine обнаруживает все 44 состояния через общую аннотацию. Восемь unit tests и свежий `verifyDataset` проходят, включая отклонение неверных событий, полей, меток и рамок. Все 120 файлов пилота побайтно совпали с набором до рефакторинга. Закрытая видимость конструктора и `copy` дополнительно подтверждена просмотром JVM-сигнатур.


После удаления RenderProfile повторно собран APK, прошли девять unit tests и свежий `verifyDataset`. Размер viewport сверяется с реальным PNG, рамки JSON проверяются по размерам соответствующих before/after изображений. Дополнительный тест подтверждает принятие рамки для PNG 400×1000 и её отклонение для PNG 360×800. Все 120 файлов пилота побайтно совпали с набором до удаления профиля.

## Open Questions

Содержание следующих экранов, размер исследовательской выборки и место хранения большого набора определяются после технического пилота.
