# Design

## Context

См. [proposal](proposal.md). По уточнению пользователя от 13 декабря 2026 года прежний пилот и `app` удаляются. Текущий этап создаёт только три библиотеки; будущий генератор будет использовать их как основу.

## Goals / Non-Goals

**Goals:** независимые JVM-данные, типизированные узлы, один рекурсивный рендер, обычные списки детей, отдельный Kotlin-файл для каждого типа и рендерера.

**Non-Goals:** приложение, каталог датасета, экспорт PNG/JSON, движок мутаций, автоматический вывод меток, перебор, сериализация UI-дерева и полное покрытие Compose API.

## Decisions

### Три библиотеки

- `core`: JVM, DTO датасета, Kotlinx Serialization, четыре типа элементов, три события, пять характеристик изменения.
- `domain`: JVM, `UiScene`, sealed `UiElement`, конкретные узлы и общие параметры. Не зависит от `core` и Android.
- `ui`: Android library, зависит от `domain`, содержит `Render` и отдельные рендереры Foundation/Material 3.

Пакеты начинаются с `dev.alexcawl.rift.dataset.<module>`. Android namespace: `dev.alexcawl.rift.dataset.ui`. `app`, `atoms`, `screens` отсутствуют в Gradle settings. Удаляются их исходники, ресурсы, старые результаты и команды экспорта. `ExpectedFinding` как служебный оракул прежнего пилота больше не нужен.

### Типизированные значения

`UiText`, `UiIcon`, `UiImage`, `UiBox`, `UiRow`, `UiColumn`, `UiCard`, `UiButton`, `UiCheckbox`, `UiSwitch` реализуют `UiElement`. По уточнению пользователя `domain` использует стандартные Compose-типы значений: `Alignment`, `Arrangement.Horizontal/Vertical`, `Color`, `ContentScale`, `PaddingValues`, `Shape`, `Dp`, `TextUnit`, `FontWeight`. Собственные перечисления и конвертеры этих типов удаляются. Интервалы строки и колонки задаются через `Arrangement.spacedBy`.

`UiElement` наследует интерфейс `UiStylable`: размеры Wrap/Fill/Fixed, внутренние отступы, смещение, прозрачность, фон и clip shape объявлены непосредственно в конструкторах элементов. Объекта `style` и класса `UiStyle` нет. Общие параметры изменяются обычным `copy(width = ..., background = ...)`. Проверка конечных смещений и диапазона alpha выполняется при создании `UiScene` вместе с проверкой ID. `UiDimension` остаётся собственным типом для выбора политики размера; Fixed хранит `Dp`. Card и Button имеют цвет и форму; Checkbox/Switch — checked и enabled.

Модуль `domain` подключает Compose UI/Foundation как зависимости JVM-контрактов. Composable-функций и Compose compiler plugin в нём нет. Сохраняются обычные `List` детей и проверки уникальных ID. Прямая зависимость Kotlinx immutable удаляется. Контейнеры, общие интерфейсы и сцена не помечаются `@Immutable`: read-only List не гарантирует неизменяемость backing collection. Новые варианты создаются через copy и новый список, например `children + element`. Узлы изменяемые: ID остаётся val, остальные параметры и children — var. Immutable-маркеры с узлов удаляются; обычные var предназначены для подготовки сцены, без автоматического наблюдения Compose за изменениями.

Сцена и её стандартные параметры создаются без композиции. `UiIcon` хранит `ImageVector`, `UiImage` — строковый ключ изображения. Векторы строятся обычным `ImageVector.Builder`. `PainterResolver` существует только в ui как composable-функция `(String) -> Painter`; `LocalPainterResolver` предоставляет её через CompositionLocal. `RiftTheme` задаёт resolver через CompositionLocalProvider и оборачивает MaterialTheme. Вложенная тема без нового resolver наследует родительский. Только RenderImage читает local и вызывает resolver; контейнеры, Render и domain не зависят от него. `Icon(imageVector = ...)` получает вектор напрямую, `Image(painter = ...)` — результат разрешения ключа. Значение local по умолчанию выдаёт английскую ошибку с ключом при попытке отрисовать изображение без resolver. Callbacks, Android resource ID и рендер остаются вне модели. Сообщения валидации и тестовых проверок пишутся на английском языке.

### Compose-рендер

Публичный `Render` делает исчерпывающий dispatch по sealed-дереву. Каждый рендерер находится в собственном файле и использует стандартный Foundation/Material 3 компонент. Рекурсия сохраняет порядок и `key(id)`. Модель задаёт значения флажка и переключателя; callbacks статического стенда пустые. Внешний MaterialTheme задаётся вызывающим кодом.

Каждый модельный узел получает `testTag(id)`. Проверки внутри `ui` используют необъединённую семантику и стандартный `boundsInWindow` одновременно со screenshot. Параметры Compose передаются напрямую; проверяются отступы, смещение, размеры и обрезка. Touch target не подменяет визуальную область. Проверочные сцены находятся только в screenshot source set и не входят в API библиотеки.

### DSL

Функции box/row/column/card/button/text/icon/image/checkbox/switch принимают ID и блок конкретного Ui-типа и возвращают этот же узел через apply. Отдельных builder-классов нет. Text, image, checked и imageVector получают значения по умолчанию для создания по одному ID; пустой ImageVector имеет размер 24 dp и не содержит путей. Реальный ключ изображения и вектор задаются в блоке.

UiContainer.child принимает `() -> UiElement` и добавляет ровно возвращённый элемент через новый обычный List. Вызов фабрики без child сам по себе ничего не добавляет. Функция scene принимает лямбду, возвращающую корневой элемент, и создаёт UiScene после полной настройки. Проверка maxLines перенесена в проверку итогового дерева. `@UiDsl` на UiElement ограничивает доступ к внешним receiver стандартным DslMarker.

### Рамки по границам

`core.Frame` хранит четыре Int: start, top, end, bottom. Start/end — физические левая/правая границы в пикселях PNG независимо от RTL. Top/bottom — верхняя/нижняя границы; end/bottom исключающие. Размеры следуют из разности границ и не хранятся. Frame — только DTO координат без валидации и геометрических методов.

Сохраняется компактный JSON-массив, но порядок теперь `[start, top, end, bottom]`. FrameSerializer читает четыре целых числа. Версия Sample повышается до 2; версия 1 отвергается явно. Старый пилот удалён, поэтому миграция готового датасета не требуется. Иллюстрации ADR переводятся по формулам end = x + width, bottom = y + height; их области сохраняются.

### Будущий мутатор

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

Проверки геометрии выполняются непосредственно в screenshot source set. Локальные reference PNG создаёт команда update; они игнорируются Git. Для запуска сравнения в новом checkout сначала требуется update. UI-дерево пока не экспортируется в пары; мутатор, автоматическая разметка и качество ML не проверялись.

### Уточнение стандартных типов Compose

Прежние проверки выше относятся к исходному разделению библиотек. После замены типов выполнено:

- `./gradlew :domain:test :ui:assembleDebug :ui:lintDebug :ui:testDebugScreenshotTestDefaultTestSuite --write-locks`: успешно.
- Четыре JVM-теста прошли. Дополнительная проверка создаёт `Color`, `Alignment`, `Arrangement.spacedBy`, `PaddingValues`, `RoundedCornerShape` без композиции и читает их значения.
- Обе screenshot-проверки прошли с прежними reference PNG; команда update не запускалась. Рамки и изображение сохранились при прямой передаче параметров Compose.
- Lint не сообщил замечаний. Удалены семь дублирующих типов, `UiLayouts` и функции преобразования цвета, формы и отступов.
- `domain` сохраняет Kotlin/JVM plugin без Android и Compose compiler plugin. `ui` остаётся единственной Android-библиотекой.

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

### PainterResolver через тему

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
