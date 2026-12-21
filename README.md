# Практическая работа №10 — Интерфейсы, полиморфизм и замена условной логики в Java

Вариант 29 (порядковый номер в группе), часть А и часть Б реализованы.

Освоить интерфейсы, полиморфные вызовы, паттерны Strategy и Factory, композицию и принцип открытости/закрытости на примере расчёта стоимости доставки по трём политикам.

## Запуск

JDK 21. Windows: из каталога проекта запустите run_selfcheck.bat. Unix: sh run_selfcheck.sh.
Параметр --interactive включает ручной ввод; в VS Code доступны обе задачи.

Пример ручного ввода:

```text
STANDARD;12;4.5;12000
STANDARD;5;0.09;100
min
exit
```

## Структура проекта

- src/ — исходники и SelfCheck.
- data/sample.csv — контрольные данные и ожидания. type;distanceKm;weightKg;orderAmount;expected. Ожидания OK:cost и SKIP соответствуют рассчитанной стоимости либо причине ограничения веса.
- diagrams/activity.dot и diagrams/activity.png — Activity-диаграмма.
- diagrams/class.dot и diagrams/class.png — диаграмма классов.
- [DECISIONS.md](DECISIONS.md) — индивидуальный вариант, ответы и анализ кода.
- REPORT.docx — отчёт в локальной папке проекта (с персональными данными).

SelfCheck: 25 unit, 11 data-driven, PASS=36 FAIL=0.

Репозиторий: https://github.com/vanyyaaw/pr10-marfin-ir
