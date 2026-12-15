# DECISIONS

## 1. Все пороги и коэффициенты собраны в `BonusRules`
KPI 80, ставки, надбавки, порог стажа и максимум премии (вариант 6: 35 000) заданы только там.
`BonusCalculator` и тесты на лимит используют константы, поэтому смена значения затрагивает один класс.

## 2. Некорректные данные отклоняются, а не обнуляются
Исходный код возвращал 0 для отрицательной зарплаты и пропускал остальные ошибки. Теперь `validate` бросает
`IllegalArgumentException` для null, NaN, отрицательных значений и рейтинга больше 5. Граница KPI: 80.00 входит в повышенное правило (`>=`).

## Допущения
- 35 в варианте 6 понято как 35 000 (при процентном лимите 35 % он бы не срабатывал: максимальная ставка 22 %).
- Надбавка за стаж: строго больше 5 лет (стаж 5 — без надбавки, 6 — с надбавкой).
- Шкала рейтинга 0..5.

## Связь бизнес-правила и тестов

| Правило | Тестовый метод |
|---|---|
| Базовая ставка и ставка при KPI ≥ 80 | typicalHighKpi, boundaryAtEightyPercent, bonusByTable |
| Граница 79.99 / 80.00 | boundaryAtEightyPercent |
| Надбавка за рейтинг 5 | topRatingAddsFivePercent |
| Надбавка за стаж > 5 лет | seniorityBoundaryFiveAndSixYears |
| Надбавки суммируются | allExtrasAreSummed |
| Максимум премии 35 000 | maxBonusIsCapped, bonusExactlyAtCapIsNotReduced, bonusJustBelowCapIsUnchanged |
| Отрицательная зарплата отклоняется | negativeSalaryMustBeRejected |
| Отрицательные KPI, рейтинг, стаж отклоняются | negativeKpiMustBeRejected, negativeRatingMustBeRejected, negativeYearsMustBeRejected |
| Рейтинг выше 5, NaN, отсутствие данных | ratingAboveMaximumMustBeRejected, nanKpiMustBeRejected, missingDataMustBeRejected |
| Нулевая зарплата даёт 0 | zeroSalaryGivesZeroBonus |
