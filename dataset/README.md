# Dataset

Генератор размеченных пар Compose-экранов. В Android Studio открыть эту папку. Единственный эталон — [card](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/scenes/CardScene.kt).

- `core` — Sample, Finding, Frame и JSON версии 2.
- `domain` — модели сцены и компонентов, [ресурсы](domain/src/main/res/drawable), обработчики свойств и операции над сценой.
- `ui` — рендереры Foundation и Material 3.
- `mutator:annotations` — `Mutation`, `MutationTarget`, `Mutator<Value>`, `MutationScope`, `MutationCollector` и аннотации без зависимостей от core и Compose.
- `mutator:engine` — JVM-библиотека для выбора и применения изменений по seed. Зависит от `mutator:annotations` и стандартной библиотеки Kotlin.
- `mutator:processor` — проверка аннотаций и генерация кода через KSP и KotlinPoet при сборке `domain`.
- `generator` — эталонная карточка, подготовка пар, проверка разметки и экспорт.
- `app` — просмотр карточки, Preview и инструментальные тесты Compose.

Для нового варианта добавь файл в `domain/src/main/res/drawable` и укажи `R.drawable` в `ImageAssetMutator` или `IconAssetMutator`. В сцене ресурс задаётся напрямую, например `asset = R.drawable.rift_mountain`.

## Генерация на Android

Нужны JDK 21, Android SDK проекта, Python 3 и разблокированное устройство или эмулятор. Окно приложения должно вмещать холст 720 × 1600 пикселей. Для `adb` задай `ANDROID_HOME` или добавь Platform Tools в `PATH`. Если устройств несколько, выбери одно через `ANDROID_SERIAL`.

Запусти из каталога `dataset`.

```bash
./generate-dataset --seed 42 --structure --output build/card-42
```

Команда устанавливает debug APK и тестовый APK. [GenerateDatasetTest](app/src/androidTest/kotlin/dev/alexcawl/rift/dataset/app/GenerateDatasetTest.kt) запускает генерацию на устройстве. Для просмотра в Android Studio можно запустить тест отдельно. Результат на устройстве находится в `Android/data/dev.alexcawl.rift.dataset.app/files/rift-export`.

Каждая пара содержит `before.png`, `after.png`, визуальную разметку `annotation.json` версии 2 и журнал `mutation.json`. Профили mdpi и xhdpi используют 360 × 800 и 720 × 1600 пикселей. Рамки `[start, top, end, bottom]` отсчитываются от левого верхнего угла PNG. Команда заменяет каталог вывода после проверки выгрузки. Статусы примеров доступны в `app/build/reports/rift/results.json`.

Параметр `--seed` определяет выбор полей каждого узла и их новых значений. Для этого датасета `MutationPlan` явно передаёт `strength = 3` при добавлении и изменении узла. Генератор создаёт контроль и по одному варианту на узел. Флаг `--structure` добавляет вставку и удаление. `--batch-states` ограничивает число состояний вместе с проверочными кадрами обеих плотностей. Для повторяемости используй одинаковые версии ОС, библиотек и настройки эмулятора.

## Мутации и разметка

Сцену собирают конструкторами, например `UiScene(UiCard("card", children = listOf(UiText("title", text = "Rift"))))`. Свойства сцены, узлов и стиля объявлены через `val`. Для новой версии узла используй `copy()`. Дети доступны как `List<UiElement>`. Переданный список нельзя менять извне, поскольку разные версии сцены могут его разделять.

KSP генерирует в пакете класса публичный мутатор, фабрику и расширение `mutate(seed, strength)`. Например, в `UiTextMutations.kt` они используют общий `UiTextMutator`. Фабрика создаёт элемент с воспроизводимым ID. Расширение сохраняет тип, ID и список детей. Фабрика и мутация требуют контекст [MutationScope](mutator/annotations/src/main/kotlin/dev/alexcawl/rift/dataset/mutator/annotations/MutationScope.kt). Для вызова без журнала передай `MutationScope.Empty`. Обычным конструкторам контекст не нужен.

```kotlin
import dev.alexcawl.rift.dataset.domain.components.UiText
import dev.alexcawl.rift.dataset.domain.components.mutate
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope

val changed: UiText = context(MutationScope.Empty) {
    val title = UiText(seed = 42L, strength = 1)
    title.mutate(seed = 123L, strength = 2)
}
```

`@Mutatable` помечает класс для генерации кода. Фабрика и `mutate` требуют явно указать число правок `strength`. При нуле возвращается исходный объект, отрицательное значение вызывает ошибку. Если доступных полей меньше, меняются все доступные.

Простое поле с `@MutateWith` имеет ёмкость `capacity = 1`. При положительной силе его мутатор обязан вернуть новое значение. Для поля с типом, отмеченным `@Mutatable`, KSP подключает сгенерированный мутатор этого типа. Его ёмкость равна сумме ёмкостей полей.

`CompositeMutator` распределяет силу пропорционально оставшейся ёмкости. У `UiIcon` две простые характеристики и восемь полей стиля. Шанс первого выбора стиля равен 8 из 10. Если первый выбор пришёлся на стиль, следующий шанс равен 7 из 9. Каждый выбранный аксессор вызывается один раз с суммарной силой в том же `MutationScope`. Движок не повторяет попытки и не перераспределяет силу.

[SceneMutator](domain/src/main/kotlin/dev/alexcawl/rift/dataset/domain/SceneMutator.kt) принимает эталон, список целей, общий `seed` и силу мутации `strength` для каждой цели.

```kotlin
import dev.alexcawl.rift.dataset.domain.DefaultSceneMutator
import dev.alexcawl.rift.dataset.generator.scenes.cardScene
import dev.alexcawl.rift.dataset.mutator.annotations.Mutation
import dev.alexcawl.rift.dataset.mutator.annotations.MutationScope
import dev.alexcawl.rift.dataset.mutator.annotations.MutationTarget

val scenes = context(MutationScope.Empty) {
    DefaultSceneMutator().mutate(
        original = cardScene(),
        targets = listOf(
            MutationTarget("title", Mutation.Modify),
            MutationTarget("favorite", Mutation.Remove),
            MutationTarget("body", Mutation.Add),
        ),
        seed = 42L,
        strength = 3,
    )
}
```

Получаются три независимых варианта карточки в порядке целей. В первом меняется заголовок, во втором исчезает иконка, в третьем появляется новый элемент внутри контейнера `body`. Для `Add` мутатор сцены выбирает тип и позицию по seed и выделяет свободный ID. Для `Remove` удаляет поддерево, в том числе корень, независимо от `strength`. Пустой список целей даёт пустой список вариантов. При правке меняются только узел и предки на пути до корня. Остальные ветви переиспользуются. Для контрольной пары генератор дважды использует одну сцену.

## Журнал мутаций

В `mutation.json` массив `mutations` группирует правки по ID элемента. В `changes` попадают только изменённые простые поля, в том числе правки без видимого эффекта. У вложенного поля ключ содержит имя класса, где оно объявлено.

```json
{
  "mutations": [
    {
      "id": "title",
      "changes": [
        { "key": "UiText.fontSize", "before": "14.sp", "after": "20.sp" },
        { "key": "UiStyle.alpha", "before": 1.0, "after": 0.5 }
      ]
    }
  ]
}
```

Контроль содержит пустой массив `mutations`. При вставке запись содержит `operation: "Add"`, ID нового элемента и его правки относительно исходных значений фабрики. При удалении запись содержит `operation: "Remove"`, ID корня удалённого поддерева и пустой массив `changes`. Числа, логические значения и `null` сохраняют тип JSON. Размеры содержат единицы измерения, цвета записаны в формате `#AARRGGBB` или как `Color.Unspecified`.

[MutationPlan](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/MutationPlan.kt) создаёт [DatasetMutationCollector](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/DatasetMutationCollector.kt) на один вариант сцены и передаёт его через `MutationScope`. Контракт [MutationCollector](mutator/annotations/src/main/kotlin/dev/alexcawl/rift/dataset/mutator/annotations/MutationCollector.kt) определяет четыре пары событий.

| Кто вызывает | Начало | Завершение |
|---|---|---|
| Мутатор сцены | `startMutation(id)` | `endMutation()` |
| `CompositeMutator.mutate` | `startComposite()` | `endComposite()` |
| `MutationAccessor` | `startField(key)` | `endField()` |
| `Mutator.mutate` для простого значения | `startValue(original)` | `endValue(result)` |

Метод `mutate` вызывает `transform` между соответствующими событиями. Например, при изменении `UiBox.style.alpha` коллектор получает две вложенные пары `startComposite()` и `endComposite()` для `UiBox` и `UiStyle`. Только для `UiStyle.alpha` он получает исходное и итоговое значения.

При прямой мутации компонента с журналом используй `collectMutation(id) { … }` внутри `context(MutationScope(collector))`. Вложенные поля стиля остаются в группе исходного элемента. В журнал попадают только изменившиеся простые значения. При исключении генерация прерывается, незавершённый пример не публикуется.

[MutationProbes](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/MutationProbes.kt) строит проверочные сцены по исходному и изменённому объектам. Проверка видимости не создаёт записей в журнале. Побочные сдвиги соседей учитываются в `annotation.json`.

## Как устроен генератор

1. [MutationPlan](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/MutationPlan.kt) выбирает варианты сцены и объединяет их в батчи.
2. [SceneCapture](app/src/androidTest/kotlin/dev/alexcawl/rift/dataset/app/SceneCapture.kt) снимает PNG. [ComposeTree](app/src/androidTest/kotlin/dev/alexcawl/rift/dataset/app/ComposeTree.kt) считывает узлы, их родителей и свойства из той же композиции.
3. [TreeDiff](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/TreeDiff.kt) сопоставляет элементы по `testTag` и учитывает сдвиги соседей. [AnnotationAssembler](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/AnnotationAssembler.kt) проверяет видимость, скрывая узлы и поочерёдно отменяя правки.
4. [DatasetPipeline](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/DatasetPipeline.kt) исключает неподтверждённые пары, дубли и противоречия. [Команда запуска](generate-dataset) проверяет выгрузку и заменяет каталог результата.
