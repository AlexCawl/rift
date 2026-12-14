# Dataset

Генератор размеченных пар Compose-экранов. В Android Studio открыть эту папку. Единственный эталон — [card](generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/scenes/CardScene.kt).

- `core` — Sample, Finding, Frame и JSON версии 2.
- `domain` — Android-библиотека с UI DSL, [ресурсами](domain/src/main/res/drawable) и обработчиками свойств.
- `ui` — рендереры Foundation и Material 3.
- `mutator:annotations` — аннотации и интерфейс `Mutator<T>` без Compose.
- `mutator:engine` — выбор свойств по seed, копирование и изменение сцены.
- `mutator:processor` — генерация кода через KSP и KotlinPoet при сборке движка.
- `generator` — эталонная карточка, подготовка пар, проверка разметки и экспорт.
- `app` — просмотр карточки и Preview для генерации.

Для нового варианта добавь файл в `domain/src/main/res/drawable` и укажи `R.drawable` в `ImageAssetMutator` или `IconAssetMutator`. В сцене ресурс задаётся напрямую, например `asset = R.drawable.rift_mountain`.

```bash
./generate-dataset --seed 42 --count 3 --structure --output build/card-42
```

Нужны JDK 21, Android SDK проекта, Python 3 и [Android CLI](https://developer.android.com/tools/agents/android-cli/commands/preview_render) с командой `android preview render` в PATH. Проверено на CLI 1.1.17123800. Для воспроизводимости используй ту же версию.

Preview отрисовывается без эмулятора. Временные файлы лежат в `app/build/dataset`. Проверку геометрии компонентов можно запустить отдельно через `android preview render :ui --fqn=dev.alexcawl.rift.dataset.ui.ScenePreviewKt.ScenePreview`.

Завершённый запуск заменяет каталог вывода. Каждый пример содержит `before.png`, `after.png` и `annotation.json`. Рамки `[start, top, end, bottom]` заданы в пикселях полного PNG.

Генератор создаёт контроль и по одному варианту на узел. Параметр `--count` задаёт число разных полей одного узла. Флаг `--structure` добавляет одну вставку и одно удаление. Экспорт исключает невидимые изменения и пары с неполным покрытием различий.

`Mutation` преобразует один `UiElement?` в `UiElement?`. Движок сцены отвечает за адресацию и возвращает копию дерева.

```kotlin
val original = cardScene()
val inserted = original.mutate("body", AddElement(text("note") { text = "New" }), index = 1)
val removed = original.mutate("favorite", RemoveElement)
val modified = original.mutate("title", modifyElement<UiText> { text = "Updated" })
val random = original.mutate(targetId = "title", seed = 42L, count = 3)
```

Обработчик свойства в `domain` задаёт допустимые значения и предварительный `Change`. Рендер подтверждает видимые метки. Выбранные правки доступны в `random.mutations`, изменённая сцена — в `random.value`.
