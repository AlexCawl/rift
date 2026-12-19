# Rift — видение и спецификации

Rift помогает разработчикам и дизайнерам находить визуальные несоответствия в мобильных интерфейсах. Пользователь сравнивает два изображения одного состояния экрана. Эталоном служит экспорт макета или ранее одобренный скриншот. Второе изображение — скриншот проверяемой реализации.

Rift должен показать, **где и что изменилось**. Для двух одинаковых изображений ожидается пустой список несоответствий. Команда решает, требует ли найденное отличие исправления.

## Статус

Основные спецификации фиксируют согласованные требования из начального видения и ADR-0001, принятого 12 декабря и уточнённого 13 декабря 2026 года. Реализация ML-метода и измеренное качество требуют отдельного подтверждения. Архитектура модели остаётся открытой.

В [dataset/](../dataset/README.md) одна эталонная [сцена card](../dataset/generator/src/main/kotlin/dev/alexcawl/rift/dataset/generator/scenes/CardScene.kt). Обработчики `@MutateWith` возвращают по одному значению. В `domain` KSP генерирует фабрику, расширение `mutate(seed, strength)` и публичный мутатор. Фабрики и мутаторы используют `MutationScope` с коллектором событий. JVM-библиотека `mutator:engine` распределяет силу мутации пропорционально оставшейся ёмкости полей. Для этого датасета `MutationPlan` явно передаёт `strength = 3`. Модели создаются конструкторами, все их свойства объявлены через `val`. В `domain` класс `DefaultSceneMutator` строит вариант для каждой цели и переиспользует неизменённые ветви. Флаг `--structure` добавляет вставку и удаление.

[Инструментальный тест](../dataset/app/src/androidTest/kotlin/dev/alexcawl/rift/dataset/app/GenerateDatasetTest.kt) получает PNG и дерево Compose на Android. Генератор сопоставляет все узлы по testTag, определяет изменения по отрисованным свойствам и проверяет видимость по пикселям. В каждой паре [журнал мутаций](../dataset/README.md#журнал-мутаций) `mutation.json` хранит ID и правки модели, а `annotation.json` содержит подтверждённые визуальные изменения. Preview служит для просмотра. [Дизайн и проверка](changes/generate-from-compose-tree/design.md).

14 декабря 2026 года полный перебор удалён. Сохранены генерация по seed, [проверки воспроизводимости](changes/add-ui-scene-mutator/design.md#validation) и [контракт UI](changes/introduce-ui-dsl-modules/design.md#validation). Результаты рендера не измеряют качество будущей модели.

Прежний пилот из 40 пар удалён; его исторические проверки сохранены в `add-compose-dataset-generator`. Новое приложение не восстанавливает ручные пары пилота. Основа трёх библиотек описана в [introduce-ui-dsl-modules](changes/introduce-ui-dsl-modules/proposal.md), типизированные мутации — в [add-ui-scene-mutator](changes/add-ui-scene-mutator/proposal.md). Изменения ещё не архивированы и не синхронизированы с основными specs.

`Shape` допускается для всех четырёх типов, включая видимое изменение области отображения `Text`. При синтетической вставке/удалении карточки сохраняем известное соответствие и размечаем также фактические сдвиги оставшихся карточек. Служебные ID не подаются будущей модели: её вход — только два изображения.

Исследовательское изменение `evaluate-visual-change-method` содержит перенесённое предложение экспериментов. Его задачи ожидают выполнения, IoU 0,50 и выбор методов имеют статус предложения. Координаты и поля JSON в ADR служат иллюстрацией представления данных.

Отложенное предложение [add-combinatorial-card-bench](changes/add-combinatorial-card-bench/proposal.md) сохраняет прежний замысел автоматического стенда. Текущая реализация описана в `add-ui-scene-mutator` и `generate-from-compose-tree`. Старые задачи не входят в текущий план.

## Навигация

| Материал | Где читать |
| --- | --- |
| Входные изображения и ожидаемый результат | [Спецификация сравнения](specs/visual-comparison/spec.md) |
| Типы, события, характеристики и правила разметки | [Спецификация классификации](specs/visual-change-taxonomy/spec.md) |
| Принятое решение, обоснование и иллюстрации | [ADR-0001](references/adr/0001-element-changes.md) |
| Модели сцены и рендер | [Proposal](changes/introduce-ui-dsl-modules/proposal.md), [design](changes/introduce-ui-dsl-modules/design.md), [spec](changes/introduce-ui-dsl-modules/specs/ui-scene-rendering/spec.md), [tasks](changes/introduce-ui-dsl-modules/tasks.md) |
| Генерация на Android и сравнение деревьев | [Proposal](changes/generate-from-compose-tree/proposal.md), [design](changes/generate-from-compose-tree/design.md), [spec](changes/generate-from-compose-tree/specs/compose-tree-annotation/spec.md), [tasks](changes/generate-from-compose-tree/tasks.md) |
| Фабрики компонентов и мутации по seed | [Proposal](changes/add-ui-scene-mutator/proposal.md), [design](changes/add-ui-scene-mutator/design.md), [spec](changes/add-ui-scene-mutator/specs/ui-scene-mutation/spec.md), [tasks](changes/add-ui-scene-mutator/tasks.md) |
| Отложенный автоматический стенд одной карточки | [Proposal](changes/add-combinatorial-card-bench/proposal.md), [design](changes/add-combinatorial-card-bench/design.md), [spec](changes/add-combinatorial-card-bench/specs/combinatorial-scenario-generation/spec.md), [tasks](changes/add-combinatorial-card-bench/tasks.md) |
| Формат рамок и версия JSON | [Спецификация](changes/introduce-ui-dsl-modules/specs/dataset-annotation-format/spec.md) |
| Пример представления разметки | [JSON](references/adr/0001/example.json) |
| Предложенный исследовательский план | [Proposal](changes/evaluate-visual-change-method/proposal.md), [design](changes/evaluate-visual-change-method/design.md), [tasks](changes/evaluate-visual-change-method/tasks.md) |
| Исторический план удалённого пилота | [Proposal](changes/add-compose-dataset-generator/proposal.md), [требования](changes/add-compose-dataset-generator/specs/compose-dataset-generation/spec.md), [design](changes/add-compose-dataset-generator/design.md), [tasks](changes/add-compose-dataset-generator/tasks.md) |
| Обзор пяти подходов и результаты авторов | [Сравнительный обзор](references/related-work.md) |
| Введение и первая глава ВКР | [DOCX](references/reports/literature-review.docx), [PDF](references/reports/literature-review.pdf) |

Учебный отчёт сохранён как самостоятельный документ своего периода. Даты проверки источников и опубликованные числа сохранены в обзоре. Актуальная классификация описана в спецификации и ADR-0001.

## Как описываем изменения

На каждую пару изображений Rift возвращает список затронутых элементов. Для каждого элемента указываем рамки на тех снимках, где он виден, и отвечаем на три вопроса.

1. **Что за элемент?** Текст (`Text`), иконка (`Icon`), изображение (`Image`) или виджет (`Widget`).
2. **Что с ним произошло?** Он появился (`Added`), исчез (`Removed`) или изменился (`Modified`).
3. **Что изменилось у сохранившегося элемента?** Выбираем одну или несколько характеристик — цвет (`Color`), размер (`Size`), форму (`Shape`), содержимое (`Content`) или компоновку (`Layout`).

Если кнопка сместилась вправо и сменила цвет, получаем одну запись `Widget / Modified` с метками `Layout` и `Color`. Если рядом появилась иконка, добавляем запись `Icon / Added` без меток характеристик.

[ADR-0001. Правила разметки и примеры «до» и «после»](references/adr/0001-element-changes.md) · [Пример разметки в JSON](references/adr/0001/example.json)

## Исследовательская задача

Цель — разработать метод обнаружения, локализации и классификации визуальных несоответствий с применением машинного обучения.

Сможет ли модель, обученная на управляемых изменениях Compose-экранов, распознавать такие же изменения на реальных парах изображений? Например, заметит ли она сдвиг надписи, если эталон и реализация немного различаются сглаживанием шрифта?

Выбор модели остаётся открытым. Качество метода на реальных экранах предстоит оценить отдельно. [Обзор аналогов](references/related-work.md) и [предложенный план проверки](changes/evaluate-visual-change-method/design.md#план-проверки-для-rift).

## Устройство монорепозитория

Разделение ответственности компонентов описано ниже. Android-генератор реализован; Python-исследование остаётся следующим этапом.

- **Android / Kotlin / Jetpack Compose / Material 3** предназначен для генерации размеченных пар изображений. Генератор должен отрисовывать исходный экран и варианты с одной или несколькими операциями, сохранять два полных PNG и JSON с находками. Рамки задаются в пикселях соответствующего PNG и измеряются стандартными API отрисованного интерфейса. Preview и пакетный запуск используют одну фабрику эталона. Дерево и служебные сведения нужны при подготовке разметки; готовая модель получает только два изображения.
- **Python** отвечает за исследование метода. Здесь готовим выборки, обучаем модели и проверяем, насколько точно они находят область изменения и определяют его тип.
- **`openspec/`** — база требований, изменений и исследовательских материалов проекта. Принятые требования находятся в `specs/`, предложения и задачи — в `changes/`, обоснования и источники — в `references/`.

## Работа с OpenSpec

Перед изменением поведения прочитать относящиеся к задаче основные спецификации и проверить активные изменения через `openspec list`. Для обсуждения и подготовки изменения использовать skill `$openspec`. Дальнейшие шаги определяются задачей пользователя и выбранным workflow.

Требования описывают наблюдаемое поведение со сценариями. Обоснования сохраняются в ADR и design. Результаты экспериментов должны сопровождать решения об изменении предложенных методов и критериев.

## Перенос из rift-docs

| Прежнее расположение | Текущее расположение |
| --- | --- |
| `rift-docs/README.md` | Этот документ и основные спецификации |
| `rift-docs/adr/` | [Решения и примеры](references/adr/0001-element-changes.md) в `references/adr/` |
| `rift-docs/plans/related-work.md` | [Обзор](references/related-work.md) и [план экспериментов](changes/evaluate-visual-change-method/design.md#план-проверки-для-rift) |
| `rift-docs/plans/related-work/` | Карточки работ в `references/related-work/` |
| `rift-docs/reports/` | Учебные отчёты в `references/reports/` |
