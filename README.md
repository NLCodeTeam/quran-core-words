# Quran Core Words

Офлайн-приложение на Kotlin Multiplatform для изучения арабских слов из Корана и 99 имён Аллаха. Работает на Android, Android TV, iOS и Windows без регистрации и сервера.

## Скачать

- [APK последней версии для Android и Android TV](https://github.com/NLCodeTeam/quran-core-words/releases/latest/download/QuranCoreWords.apk)
- [MSI-установщик для Windows](https://github.com/NLCodeTeam/quran-core-words/releases/latest/download/QuranCoreWords-Windows.msi)
- [Все релизы](https://github.com/NLCodeTeam/quran-core-words/releases)

APK предназначен для Android 8.0 и новее. Это debug-сборка для прямой установки: Android может запросить разрешение на установку приложений из неизвестных источников. На Android TV используется тот же APK.

## Скриншоты

| Главная | Словарь | Обучение |
|---|---|---|
| <img src="docs/screenshots/01-home.png" alt="Главная" width="280"> | <img src="docs/screenshots/02-catalog.png" alt="Словарь" width="280"> | <img src="docs/screenshots/03-study.png" alt="Обучение" width="280"> |

| Опрос | 99 имён Аллаха |
|---|---|
| <img src="docs/screenshots/04-quiz.png" alt="Опрос" width="280"> | <img src="docs/screenshots/05-names.png" alt="99 имён Аллаха" width="280"> |

## Возможности

### 500 слов из Корана

- Карточки с арабским текстом и русским переводом.
- Интервальное повторение с оценками «Снова», «Трудно», «Хорошо» и «Легко».
- Отдельный экран прогресса по каждой карточке: повторения, интервал, лёгкость и следующая дата.
- Переход стрелками к предыдущему и следующему слову в учебной сессии.
- Словарь с поиском, фильтрами и сохранением позиции списка.
- Аудио каждого слова и листание карточек.
- Список аятов с полным арабским текстом для найденных словоформ.
- Прогресс обучения и дневной лимит новых слов.

### 99 имён Аллаха

- Отдельная вкладка с карточками, полным списком и настраиваемым размером набора.
- Арабское написание, русская запись произношения и смысловое пояснение.
- Отметки «Выучил» и сохранение прогресса.

### Опросы

- 20 вопросов без таймера.
- Темы «500 слов», «99 имён» и «Аудио → слово».
- Выбор перевода или значения, выбор арабского слова и вопросы «верно/неверно».
- Мгновенная проверка ответа с подсветкой правильного варианта.
- Итоговый результат и разбор ошибок.

### Статистика, напоминания и резервные копии

- Текущая и лучшая серия дней, активность за неделю и прогноз повторений.
- Ежедневные напоминания с настраиваемым временем на Android и iOS.
- Android показывает актуальное число карточек к повторению.
- Экспорт и импорт прогресса в JSON с подтверждением перед восстановлением.

Приложение поддерживает светлую и тёмную темы, управление пультом Android TV и клавиатурой Windows.

## Технологии

- Kotlin Multiplatform и Compose Multiplatform
- Material 3
- Room Multiplatform
- Preferences DataStore
- Kotlin Coroutines и StateFlow
- kotlinx.serialization и kotlinx.datetime
- Compose Navigation

## Сборка

Требуется JDK 21.

### Android и Android TV

```bash
./gradlew :composeApp:assembleDebug
```

APK появится в `composeApp/build/outputs/apk/debug/composeApp-debug.apk`.

### Windows

```bash
./gradlew :composeApp:run
```

Установочный Windows-пакет собирается на Windows через задачи Compose Desktop `packageMsi` или `packageExe`. На GitHub MSI собирается workflow **Windows build**: вручную через Actions или автоматически при публикации тега `v*`.

### iOS

1. Установите Xcode и CocoaPods-зависимости, если они потребуются.
2. Откройте `iosApp/iosApp.xcodeproj`.
3. Соберите и запустите проект на симуляторе или устройстве.

## Источники контента

- Список слов: «500 слов, покрывающих 80% Корана.pdf», источник в документе — `https://t.me/jalal_abadi`.
- Текст аятов: [Tanzil Quran Text](https://tanzil.net/), Creative Commons Attribution 3.0.
- Часть аудио: записи word-by-word [Quran.com](https://quran.com/).
- Остальная озвучка: автоматический синтез речи Majed.
- Список 99 имён: [Aladhan API](https://api.aladhan.com/v1/asmaAlHusna), русские пояснения адаптированы для приложения.
- Шрифт: Noto Naskh Arabic, SIL Open Font License 1.1.

Синтезированная озвучка не заменяет проверку произношения преподавателем. Утверждение о покрытии 80% относится к частоте словоупотреблений по данным исходного документа, а не к гарантии понимания 80% текста Корана без знания грамматики.
