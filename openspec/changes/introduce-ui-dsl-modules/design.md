# Design

## Context

См. [proposal](proposal.md). По уточнению пользователя от 13 декабря 2026 года прежний пилот и `app` удаляются. Текущий этап создаёт только три библиотеки; будущий генератор будет использовать их как основу.

## Goals / Non-Goals

**Goals:** данные без зависимости от композиции, типизированные узлы, один рекурсивный рендер, обычные списки детей, отдельный Kotlin-файл для каждого типа и рендерера.

**Non-Goals:** приложение, каталог датасета, экспорт PNG/JSON, движок мутаций, автоматический вывод меток, перебор, сериализация UI-дерева и полное покрытие Compose API.

## Decisions

### Три библиотеки

- `core`: JVM, DTO датасета, Kotlinx Serialization, четыре типа элементов, три события, пять характеристик изменения.
- `domain` — Android-библиотека с UiScene, sealed UiElement, компонентами и графикой. После добавления мутатора обработчики в domain получают Change из core через mutator:annotations.
- `ui`: Android library, зависит от `domain`, содержит `Render` и отдельные рендереры Foundation/Material 3.

Пакеты начинаются с `dev.alexcawl.rift.dataset.<module>`. Для domain и ui Android namespace соответствует имени пакета. `app`, `atoms`, `screens` отсутствуют в Gradle settings. Удаляются их исходники, ресурсы, старые результаты и команды экспорта. `ExpectedFinding` как служебный оракул прежнего пилота больше не нужен.

### Типизированные значения

`UiText`, `UiIcon`, `UiImage`, `UiBox`, `UiRow`, `UiColumn`, `UiCard`, `UiButton`, `UiCheckbox`, `UiSwitch` реализуют `UiElement`. По уточнению пользователя `domain` использует стандартные Compose-типы значений: `Alignment`, `Arrangement.Horizontal/Vertical`, `Color`, `ContentScale`, `PaddingValues`, `Shape`, `Dp`, `TextUnit`, `FontWeight`. Собственные перечисления и конвертеры этих типов удаляются. Интервалы строки и колонки задаются через `Arrangement.spacedBy`.

У каждого UiElement есть style типа UiStyle. Размеры используют UiDimension (Wrap, Fill, Fixed), остальные поля используют PaddingValues, Dp, Float, Color и Shape. Рендер в ui применяет смещение, размеры, прозрачность, обрезку, фон и отступы в фиксированном порядке. Маркер ID сохраняется для измерения. Внутренние отступы кнопки остаются в contentPadding. Свойства компонентов задаются отдельно от оформления.

Модуль `domain` подключает Compose UI/Foundation для типов параметров. Composable-функций и Compose compiler plugin в нём нет. Сохраняются обычные `List` детей и проверки уникальных ID. Прямая зависимость Kotlinx immutable удаляется. Контейнеры, общие интерфейсы и сцена не помечаются `@Immutable`: read-only List не гарантирует неизменяемость backing collection. Новые варианты создаются через copy и новый список, например `children + element`. Узлы изменяемые: ID остаётся val, остальные параметры и children — var. Immutable-маркеры с узлов удаляются; обычные var предназначены для подготовки сцены, без автоматического наблюдения Compose за изменениями.

Сцена создаётся без композиции. `UiIcon` и `UiImage` хранят `@DrawableRes var asset: Int`. Ресурсы находятся в `domain/src/main/res/drawable`. В ui оба рендерера вызывают `painterResource(element.asset)`. Сообщения валидации пишутся на английском языке.

### Compose-рендер

Публичный `Render` делает исчерпывающий dispatch по sealed-дереву. Каждый рендерер находится в собственном файле и использует стандартный Foundation/Material 3 компонент. Рекурсия сохраняет порядок и `key(id)`. Модель задаёт значения флажка и переключателя; callbacks статического стенда пустые. Внешний MaterialTheme задаётся вызывающим кодом.

Каждый модельный узел получает `testTag(id)`. При видимом фоне тег охватывает и внутренний отступ. Без фона измеряется сам компонент внутри отступов. Проверки внутри `ui` используют необъединённую семантику и стандартный `boundsInWindow` одновременно со screenshot. Параметры Compose передаются напрямую; проверяются отступы, смещение, размеры и обрезка. Touch target не подменяет визуальную область. Проверочная сцена находится в `ui/src/debug` и отрисовывается командой `android preview render :ui --fqn=dev.alexcawl.rift.dataset.ui.ScenePreviewKt.ScenePreview`. Аннотация `@RiftPreview` задаёт обе плотности для ui и app.

### DSL

Функции box/row/column/card/button/text/icon/image/checkbox/switch принимают ID и блок конкретного Ui-типа и возвращают этот же узел через apply. Отдельных builder-классов нет. Поля с графикой имеют значения по умолчанию. Автор сцены может выбрать другой ресурс в блоке настройки.

UiContainer.child принимает `() -> UiElement` и добавляет ровно возвращённый элемент через новый обычный List. Вызов фабрики без child сам по себе ничего не добавляет. Функция scene принимает лямбду, возвращающую корневой элемент, и создаёт UiScene после полной настройки. Проверка maxLines перенесена в проверку итогового дерева. `@UiDsl` на UiElement ограничивает доступ к внешним receiver стандартным DslMarker.

### Рамки по границам

`core.Frame` хранит четыре Int: start, top, end, bottom. Start/end — физические левая/правая границы в пикселях PNG независимо от RTL. Top/bottom — верхняя/нижняя границы; end/bottom исключающие. Размеры следуют из разности границ и не хранятся. Frame — только DTO координат без валидации и геометрических методов.

Сохраняется компактный JSON-массив, но порядок теперь `[start, top, end, bottom]`. FrameSerializer читает четыре целых числа. Версия Sample повышается до 2; версия 1 отвергается явно. Старый пилот удалён, поэтому миграция готового датасета не требуется. Иллюстрации ADR переводятся по формулам end = x + width, bottom = y + height; их области сохраняются.

### Будущий мутатор (исходное предложение до реализации add-ui-scene-mutator)

Отдельная JVM-библиотека `mutator` будет зависеть от `domain`. Предлагаемый вход: сцена, `MutationPolicy` с допустимыми вариациями и seed; выход: изменённая сцена и сведения о затронутых узлах. Окончательные рамки и метки требуют проверки видимого результата после рендера. Модуль и его API сейчас не реализуются. Предложение `add-combinatorial-card-bench` отложено до отдельного согласования движка поверх нового дерева.

`core` не знает видов UI-узлов. Новые контейнеры не расширяют таксономию датасета. Правила устранения дублирования родителя/потомков остаются в действующих спецификациях; mapper этого этапа не касается.

## Risks / Trade-offs

- Набор параметров меньше Compose API: расширять типы по конкретным сценариям, не вводить универсальные `Any` и карты параметров.
- Material-компоненты объединяют semantics: проверять ID в необъединённом дереве.
- Удалённый пилот больше не генерирует пары: восстановление полноценного генератора является будущим этапом, а старые результаты в OpenSpec — историческими проверками.

## Validation

Проверено 13 декабря 2026 года на установленном Android SDK и JDK 21:

- `./gradlew :domain:test :core:build projects --write-locks`: успешно; три JVM-теста domain проверили неизменяемость вложенной копии, порядок обхода, отказ при пустых/повторных ID и допустимость clipping для Text. Gradle показывает только `core`, `domain`, `ui`.
- `./gradlew :core:build :domain:check :ui:assembleDebug :ui:lintDebug :ui:updateDebugScreenshotTestDefaultTestSuite --write-locks`: успешно; собран `ui-debug.aar`, lint не сообщил замечаний.
- `./gradlew :ui:testDebugScreenshotTestDefaultTestSuite`: успешно, две проверки Preview в mdpi и xhdpi без отдельного приложения. Проверены ID всех десяти видов узлов, рамки в координатах окна, вложенные отступы Card, Row/Column, центрирование Box, обрезка потомка, пустая карточка, состояния Checkbox/Switch и отличие touch target от визуальных границ маленькой кнопки.
- PNG просмотрен: все виджеты отображаются. Исправлена обработка необязательных цветов Switch через копию стандартных цветов Material 3.
- `openspec validate introduce-ui-dsl-modules --strict`: успешно.

На этом этапе проверки геометрии выполнялись в screenshot source set с локальными эталонами. 14 декабря 2026 года рендер перенесён в debug Preview. Текущий запуск описан в [дизайне генератора](../add-ui-scene-mutator/design.md#рендер-через-android-cli).

### Уточнение стандартных типов Compose

Прежние проверки выше относятся к исходному разделению библиотек. После замены типов выполнено:

- `./gradlew :domain:test :ui:assembleDebug :ui:lintDebug :ui:testDebugScreenshotTestDefaultTestSuite --write-locks`: успешно.
- Четыре JVM-теста прошли. Дополнительная проверка создаёт `Color`, `Alignment`, `Arrangement.spacedBy`, `PaddingValues`, `RoundedCornerShape` без композиции и читает их значения.
- Обе screenshot-проверки прошли с прежними reference PNG; команда update не запускалась. Рамки и изображение сохранились при прямой передаче параметров Compose.
- Lint не сообщил замечаний. Удалены семь дублирующих типов, `UiLayouts` и функции преобразования цвета, формы и отступов.
- На этом этапе domain ещё использовал Kotlin/JVM plugin. Переход на Android Library Plugin описан в [add-ui-scene-mutator](../add-ui-scene-mutator/design.md).

### Плоские параметры через UiStylable

- `./gradlew :domain:test :ui:assembleDebug :ui:lintDebug :ui:testDebugScreenshotTestDefaultTestSuite`: успешно.
- Четыре JVM-теста прошли; проверены `copy` плоских свойств, доступ через интерфейс `UiStylable`, неизменность исходного узла и проверка общих параметров при создании сцены.
- Обе screenshot-проверки прошли без обновления эталонов; PNG побайтово совпадают с прежними reference. Lint не сообщил замечаний.
- `UiStyle`, обращения к `element.style` и комментарии в Kotlin-исходниках отсутствуют.

### Графические значения и обычные списки

- `./gradlew :core:build :domain:test :ui:assembleDebug :ui:lintDebug :ui:testDebugScreenshotTestDefaultTestSuite --write-locks`: успешно.
- Четыре JVM-теста прошли. В тесте непосредственно строится ImageVector с path и используется в узлах без композиции. Подход соответствует [ImageVector.Builder](https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/vector/ImageVector.Builder).
- Обе screenshot-проверки прошли с настоящими VectorPainter/BitmapPainter, создаваемыми стандартными Icon/Image overloads, без собственного resolver. PNG побайтово совпадают с прежними reference.
- В модели используются `List`, `listOf`, `emptyList` и оператор `+`; Kotlinx immutable отсутствует в прямых зависимостях и lock-файлах domain/ui. Контейнеры и сцена больше не объявляют гарантию Immutable. [Strong skipping](https://developer.android.com/develop/ui/compose/performance/stability/strongskipping) допускает пропуск функций с нестабильными параметрами, но сам по себе не делает обычный List неизменяемым.
- Сообщения валидации и screenshot-проверок переведены на английский. Поиск не находит русских сообщений, старого resolver, persistent collections или комментариев в Kotlin-коде. Lint не сообщил замечаний.

### PainterResolver через тему (историческая проверка до перехода на R.drawable)

- По последующему уточнению `UiImage.bitmap` заменён на `asset: String`. Иконки сохраняют ImageVector. Ранее описанная проверка непосредственного bitmap относится к предыдущему этапу.
- `./gradlew :domain:test :ui:assembleDebug :ui:lintDebug :ui:testDebugScreenshotTestDefaultTestSuite`: успешно; четыре JVM-теста и две screenshot-проверки прошли, lint не сообщил замечаний.
- Resolver задаётся внешней RiftTheme. Screenshot использует вложенную RiftTheme без параметров и проверяет наследование того же resolver через LocalPainterResolver. Изображение в глубине карточки отрисовано корректно без прокидывания resolver по рендерерам. PNG побайтово совпадают с прежними reference.
- В domain нет resolver, CompositionLocal или ImageBitmap. Сохраняются обычные List, английские ошибки и отсутствие комментариев в Kotlin-коде.
- Использован стандартный подход [контекста темы Compose](https://developer.android.com/develop/ui/compose/designsystems/anatomy): CompositionLocalProvider внутри темы.

### Рамки start/top/end/bottom

- `./gradlew :core:build --write-locks`, затем финальный `./gradlew :core:build`: успешно; четыре новых core-теста прошли без предупреждений компилятора.
- Проверены абсолютные и исключающие границы, выход за снимок, нулевая/отрицательная площадь, расширение рамки без переполнения Int, строгие четыре целых числа, JSON round-trip находок и отказ от schemaVersion 1.
- ADR и example.json переведены на schemaVersion 2 с сохранением прежних областей. Основная спецификация таксономии ссылается на актуальный формат. Исторический пилот использовал прежние x/y/width/height.
- `openspec validate introduce-ui-dsl-modules --strict` и `git diff --check`: успешно. UI не менялся; screenshot повторно не запускался.

### DSL сборки сцен

- `./gradlew :domain:test :ui:assembleDebug :ui:lintDebug :ui:testDebugScreenshotTestDefaultTestSuite`: успешно, восемь JVM-тестов domain и две screenshot-проверки прошли без предупреждений компилятора. Lint не сообщил замечаний.
- Проверены конкретный receiver UiBox без промежуточного builder, создание всех десяти элементов по одному ID, присваивания свойств, однократное выполнение child, порядок и сохранение изменений списка внутри child-фабрики, валидация после DSL-настройки.
- Полная SceneFixture переписана на scene/box/child и остальные фабрики. Состав ID, геометрия и PNG совпадают с прежними эталонами; команда update не запускалась.
- Immutable-маркеры с изменяемых Ui-узлов удалены. Английские сообщения и отсутствие комментариев сохранены.
- Ограничение receiver реализовано стандартным [Kotlin DslMarker](https://kotlinlang.org/docs/type-safe-builders.html), без новых зависимостей.

После этих проверок UiDslTest и UiSceneTest удалены по запросу пользователя вместе с зависимостью JUnit в domain. Указанные результаты этих тестов относятся к запускам до удаления.

По последующему запросу пользователя FrameTest и методы Frame.valid/contains удалены вместе с зависимостью JUnit в core. Приведённые выше результаты core-тестов относятся к запускам до удаления.

### Переход на Modifier — 14 декабря 2026 года

По прямому запросу пользователя общие параметры перенесены в Modifier, UiStylable удалён. Generator не читает внутренние классы модификаторов: стандартные правила создают конечные нативные цепочки и присоединяют их к текущему modifier. Размерные ограничения, offset, alpha и clipping добавляются снаружи; padding и background — к цепочке. Совместные операции последовательно сохраняют предыдущие изменения. Это объявленное пространство преобразований цепочки, а не рефлексия и замена произвольного внутреннего аргумента Compose.

Копирование узла сохраняет стандартный неизменяемый Modifier; пользовательские mutable-элементы подчиняются прежнему контракту snapshot-функции. Служебное скрытие добавляет Modifier.alpha(0f) перед исходной цепочкой без изменения layout, чтобы скрывать также её фон. Геометрия и пиксельные проверки остаются источником окончательных меток. Автоматический Size не выводится из роста прозрачного контейнера по содержимому; прямые Size-операции проверяются отдельно. Исторические результаты генератора в соседнем change относятся к прежнему контракту. Свежие результаты после миграции приведены ниже.

Фактическая проверка после миграции:

- `./gradlew :generator:test :mutator:test :app:assembleDebug :app:lintDebug :ui:lintDebug :ui:testDebugScreenshotTestDefaultTestSuite`: успешно. 19 проверок генератора, 7 проверок мутаций и 2 screenshot-регрессии прошли. Новая алгоритмическая проверка сочетает размер, смещение и clip на прежней цепочке с фоном; контрфактическое состояние удаляет только выбранную группу, а служебный alpha стоит перед прежним фоном. Простые тесты DTO/DSL не возвращались.
- Screenshot-регрессии подтвердили прежние PNG без update, вложенные ID, размеры, смещения, clipping и отсутствие расширенного touch target вместо визуальных границ. Card content padding перенесён на Modifier существующего контента; Button.contentPadding остаётся отдельным компонентным параметром.
- `./generate-dataset`: версия плана 2, 120 пар деревьев, 10 батчей, 149,7 секунды. Опубликованы 224 положительных примера и 6 контролей; 8 дублей и 2 unverified исключены. Проверены тройки before.png/after.png/annotation.json, schemaVersion 2 и границы всех Frame в полном PNG. Ранее готовый output заменён только после успешного завершения.
- Поиск исходников не находит UiStylable, UiDimension, общих плоских полей или старого elementStyle. Новых Kotlin-комментариев нет. Публичный JSON-контракт core не менялся.

### Возврат UiStyle — 14 декабря 2026 года

Все десять узлов хранят заменяемый UiStyle с неизменяемыми полями. Это даёт выбор отдельных свойств по seed. При скрытии для проверки видимости меняется только alpha копии. В renderer прозрачность применяется до фона. Сборка APK, lint и две регрессии официальной screenshot suite прошли со старыми эталонами. Новые результаты экспорта приведены в [проверках генератора](../add-ui-scene-mutator/design.md#validation).
