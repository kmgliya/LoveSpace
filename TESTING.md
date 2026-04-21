# Чеклист тестирования Love

## Сборка

- **Проблема на машине:** если `.\gradlew assembleDebug` падает с `AccessDeniedException` на `manifest-merger-blame-debug-report.txt`, это права доступа к папке `app\build\`. Решение: закрыть Android Studio, удалить папку `app\build\`, снова открыть проект и собрать (Build → Rebuild Project) или запустить сборку из терминала с правами записи.
- **Линтер:** в коде ошибок нет (проверено по `com.example.love`).

---

## Маршруты и экраны

| Маршрут | Эран | Кнопки / действия |
|--------|------|---------------------|
| **SPLASH** | SplashScreen | Автоматически через ~2.5 с → POST_LOGIN или LOGIN |
| **LOGIN** | LoginScreen | Вход → POST_LOGIN; «Регистрация» → REGISTER |
| **REGISTER** | RegisterScreen | Регистрация → POST_LOGIN; «Назад» → popBackStack |
| **REGISTER_WITH_INVITE** | RegisterScreen | Регистрация + попытка join по коду; «Назад» → popBackStack |
| **POST_LOGIN** | Загрузка | Проверка пары → NO_COUPLE или MAIN; при ошибке «Выйти и попробовать снова» → LOGIN |
| **NO_COUPLE** | CreateOrJoinScreen | «Создать пару» / «Пройти тест один» → INVITE; «Ввести код» → ENTER_INVITE_CODE |
| **ENTER_INVITE_CODE** | JoinByCodeScreen | «Подключиться» → MAIN; при ошибке Toast |
| **INVITATION_LANDING** | InvitationLandingScreen | «Принять приглашение» → REGISTER_WITH_INVITE; «Позже» → REGISTER |
| **INVITE** | InviteScreen | «Начать тест» → TEST_INTRO; onShare (если есть) |
| **MAIN** | MainWithFooter (4 таба) | См. табы ниже |
| **WIDGET_DETAIL** | RomanticWidgetDetailScreen | «На главный экран» / «На экран блокировки» (обои); для Question — «Открыть вопрос дня» → DAILY; «Назад» → popBackStack |
| **NOTIFICATIONS** | NotificationsScreen | «← Назад» → popBackStack; переключатели (ритуал, вопрос дня, свидания, новости) — локальное состояние |
| **PARTNER_CODE** | PartnerCodeScreen | «← Назад» → popBackStack; «Отправь код» — Intent share; «Подключи» (код партнёра) → MAIN или Toast при ошибке |
| **PROGRESS** | ProgressScreen | «← Назад» → popBackStack |
| **DAILY** | DailyQuestionScreen | «← Назад» → popBackStack |
| **TEST_INTRO** | TestIntroScreen | «Начать тест» → TEST_QUESTIONS |
| **TEST_QUESTIONS** | TestQuestionsScreen | Ответы → TEST_RESULT или TEST_WAITING (если партнёр ещё не прошёл) |
| **TEST_WAITING** | WaitingPartnerScreen | Только ожидание; переход на TEST_RESULT по логике приложения (если есть) |
| **TEST_RESULT** | Загрузка + переход | Расчёт стадии, сохранение в Room, автоматический переход → MAIN |
| **PROGRAM_STAGE** | ProgramScreen | «Назад» → popBackStack |

---

## MAIN (главный контейнер с табами)

### Таб 0 — Главная (HomeScreen)

- **Шапка:** LoveSpace, «Ваше общее пространство», подзаголовок.
- **«Пригласи своего партнёра» (InvitePartnerCard)** → PARTNER_CODE.
- **Сегменты:** «для тебя» | ∞ | «для партнёра» — только переключение UI.
- **ВАШ ПУТЬ ПАРЫ:** карточка (стадия, шаги, прогресс-бар, точки).
- **ВАШЕ НАСТРОЕНИЕ:** 5 смайлов с подписями; выбор сохраняется в колбэк (TODO: бэкенд).
- **«Пройти тест» / «Продолжить программу»** → TEST_INTRO или PROGRAM (по стадии).
- **РОМАНТИЧНЫЕ ВИДЖЕТЫ:** 4 карточки:
  - Календарь → WIDGET_DETAIL (Calendar).
  - Банка нежности → WIDGET_DETAIL (Jar).
  - Общая цель → WIDGET_DETAIL (Goal).
  - Вопрос дня → WIDGET_DETAIL (Question).
- **СЕГОДНЯШНИЙ РИТУАЛ:** «Начать ритуал сейчас →» → PROGRAM (текущая стадия).
- **«Ваше общее сердце»**, **«МОМЕНТ ДНЯ»**, **нижний баннер** — только UI.

### Таб 1 — Чат

- ChatPlaceholder: текст «Чат с партнёром — скоро».

### Таб 2 — Программа

- Если есть стадия и не «Зрелое партнёрство»: ProgramScreen; **«Назад»** → переход на таб 0 (Главная).
- Иначе: «Сначала пройдите тест».

### Таб 3 — Профиль (ProfileScreen)

- **Статус входа:** текст (вошли / email).
- **Карточка пары**, **Уведомления**, **Личные настройки.**
- **«Открыть экран уведомлений»** → NOTIFICATIONS.
- **«Прогресс»** → PROGRESS.
- **«Повторный тест»** → TEST_INTRO.
- **«Покинуть пару»** → выход из пары, signOut, переход на LOGIN (при ошибке — Toast).

---

## Сценарии для ручной проверки

1. **Старт приложения**  
   Splash → (если не залогинен) LOGIN или (если залогинен) POST_LOGIN → MAIN или NO_COUPLE.

2. **Регистрация и создание пары**  
   LOGIN → Регистрация → POST_LOGIN → NO_COUPLE → Создать пару → INVITE → (можно поделиться кодом) → PARTNER_CODE по кнопке «Пригласи партнёра» с главной.

3. **Главная**  
   Все 4 виджета открывают WIDGET_DETAIL с нужным типом. Кнопка ритуала ведёт в программу. Кнопка «Пройти тест»/«Продолжить программу» — в тест или программу.

4. **Виджет «Вопрос дня»**  
   Главная → Вопрос дня → экран виджета → «Открыть вопрос дня» → DAILY; «Назад» — возврат.

5. **Обои**  
   Любой виджет → «На главный экран» / «На экран блокировки» — установка обоев и Toast.

6. **Профиль**  
   Профиль → Уведомления → «← Назад». Профиль → Прогресс / Повторный тест / Покинуть пару — соответствующие переходы или выход.

7. **Программа**  
   Таб «Программа» → «Назад» — возврат на таб «Главная».

8. **Назад**  
   PROGRESS, DAILY, NOTIFICATIONS, WIDGET_DETAIL, PARTNER_CODE, PROGRAM_STAGE — кнопка или иконка «Назад» выполняет popBackStack.

9. **Тест**  
   TEST_INTRO → TEST_QUESTIONS → (после ответов) TEST_RESULT или TEST_WAITING → затем автоматический переход на MAIN.

10. **Единичные тесты**  
    - `./gradlew test` — unit-тесты (ExampleUnitTest).  
    - Инструментальные: запуск ExampleInstrumentedTest на устройстве/эмуляторе.

---

## Зависимости колбэков (NavGraph)

- **HomeScreen:** onPrimaryAction, onOpenTodayTask, onOpenPartnerCode, onMoodSelected, onProgress, onOpenWidget, onDailyQuestion, onRetest, onLeaveCouple — все переданы из NavGraph.
- **ProfileScreen:** onOpenNotifications, onProgress, onRetest, onLeaveCouple — все переданы.
- **RomanticWidgetDetailScreen:** onBack, onOpenDailyQuestion — переданы.
- **NotificationsScreen:** onBack — передан.
- **ProgressScreen / DailyQuestionScreen:** onBack — передан (при необходимости).
- **ProgramScreen (в MAIN):** onBack = { selectedTab = 0 }; в PROGRAM_STAGE: onBack = popBackStack.
- **PartnerCodeScreen:** onBack, onSendCode (пустой), onConnect — переданы; шаринг кода реализован внутри экрана через Intent.
