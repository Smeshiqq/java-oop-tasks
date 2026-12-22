# java-oop-tasks

Два учебных Java-проекта по задачам №17 из файлов «Задачи 1 атт.pdf»
и «Задачи 2 - 3 атт.pdf».

## 1. GarbageCollectorSimulator — эмуляция сборщика мусора

Задача №17 из файла «Задачи 1 атт.pdf».

Модель кучи с объектами, ссылками и корнями. Реализованы два алгоритма
сборки мусора:

- `MarkSweepGC` — mark-and-sweep, собирает в том числе недостижимые циклы;
- `ReferenceCountingGC` — подсчёт ссылок, цепочки собирает каскадом,
  но цикл из взаимных ссылок остаётся.

Алгоритм выбран через интерфейс `GCStrategy`; `GarbageCollector` хранит
стратегию и позволяет заменить её через `setStrategy()`.

```bat
cd GarbageCollectorSimulator
run.bat
run-tests.bat
```

Тестов: 13.

## 2. Kriegspiel — моделирование поля боя

Задача №17 из файла «Задачи 2 - 3 атт.pdf».

Пошаговая консольная симуляция боя на клеточном поле 8×6:

- юниты: пехота, кавалерия, артиллерия (наследники `Unit` со своими
  характеристиками);
- местность: равнина, лес, холм (бонус к защите);
- приказы: `MoveOrder`, `AttackOrder` (интерфейс `Order`);
- командиры: атакующий и осторожный (интерфейс `Commander`), бой идёт
  до уничтожения одной из сторон.

```bat
cd Kriegspiel
run.bat
run-tests.bat
```

Тестов: 19.

## Принципы ООП

| Принцип | Где используется |
|---|---|
| Инкапсуляция | все поля `private`, наружу — только методы; коллекции отдаются копиями |
| Абстракция | `GCStrategy`, `Unit`, `Order`, `Commander` |
| Наследование | `MarkSweepGC`/`ReferenceCountingGC` extends `AbstractGCStrategy`; `Infantry`/`Cavalry`/`Artillery` extends `Unit`; командиры extends `AbstractCommander` |
| Полиморфизм | сборщик вызывает `GCStrategy.collect()`; движок боя — `Commander.issueOrders()` и `Order.execute()` |
| Композиция | `Heap` содержит `HeapObject`; `BattleEngine` содержит `Battlefield` и командиров |

## Открытость для расширения / закрытость для изменения

- Новый алгоритм сборки мусора — ещё один класс с `GCStrategy`; `Heap`,
  `GarbageCollector` и существующие сборщики не меняются.
- Новый юнит — наследник `Unit`; `Battlefield` и `BattleEngine` не меняются.
- Новый приказ — класс с `Order`; движок вызывает его полиморфно.
- Новый командир — класс с `Commander`; выбор тактики в демонстрации — одна строка.

## Структура

```
java-oop-tasks/
├── GarbageCollectorSimulator/
│   ├── src/gc/            исходники
│   ├── test/gc/           тесты
│   ├── run.bat
│   ├── run-tests.bat
│   └── README.md
└── Kriegspiel/
    ├── src/kriegspiel/    исходники
    ├── test/kriegspiel/   тесты
    ├── run.bat
    ├── run-tests.bat
    └── README.md
```

## Требования

JDK 17 или новее; сторонних библиотек нет.
