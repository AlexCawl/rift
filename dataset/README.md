# Dataset

Три библиотеки для будущего генератора датасета. В разработке.

- `core` — JVM-сущности разметки и Kotlinx Serialization; рамки `[start, top, end, bottom]`, версия схемы 2.
- `domain` — JVM-контракты UI: дерево с обычными List и плоскими параметрами Compose через `UiElement : UiStylable`.
- `ui` — Compose Foundation / Material 3 рендереры, функция `Render(UiScene)`.

DSL: `scene` собирает корень, фабрики `box`, `row`, `text` и остальные настраивают конкретный узел, `child { ... }` добавляет ребёнка. ID остаётся `val`, параметры — `var`. [Полная тестовая сцена](ui/src/screenshotTest/kotlin/dev/alexcawl/rift/dataset/ui/SceneFixture.kt).

Пакеты: `dev.alexcawl.rift.dataset.<module>`. Иконки содержат `ImageVector`, изображения — ключ ресурса. `RiftTheme(painterResolver = ...)` предоставляет UI-only resolver через `LocalPainterResolver`; `Render` и контейнеры его не принимают.

Открывать эту папку в Android Studio. Проверка библиотек:

```bash
./gradlew :core:assemble :domain:assemble :ui:assembleDebug
```

Проверочные сцены находятся в `ui/src/screenshotTest`, используют официальную AGP screenshot suite. `app`, прежний датасет и экспорт удалены; мутатор пока не реализован.
