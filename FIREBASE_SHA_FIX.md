# Исправление DEVELOPER_ERROR и "Unknown calling package name"

Ошибки в логе:
- `SecurityException: Unknown calling package name 'com.google.android.gms'`
- `ConnectionResult{statusCode=DEVELOPER_ERROR}`

**Причина:** В Firebase не добавлен SHA-1 отпечаток твоего ключа (debug или release). Без него Google Play Services не признаёт приложение.

## Что сделать (2 минуты)

### 1. Узнать SHA-1

В папке проекта выполни в терминале:

```bash
./gradlew signingReport
```

В выводе найди блок **Variant: debug** и скопируй **SHA1** (и при желании SHA-256).

Либо вручную (Windows, debug-ключ):

```bash
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android
```

Скопируй значение **SHA1**.

### 2. Добавить отпечаток в Firebase

1. Открой [Firebase Console](https://console.firebase.google.com/) → проект **love-f900d**.
2. Настройки проекта (шестерёнка) → **Настройки проекта**.
3. В блоке «Ваши приложения» выбери Android-приложение **com.example.love**.
4. Нажми **Добавить отпечаток** и вставь скопированный SHA-1 (и при желании SHA-256).
5. Сохрани.

### 3. Пересобрать приложение

- **Build → Clean Project**, затем **Build → Rebuild Project**.
- Удали приложение с эмулятора/телефона и установи заново (Run).

После этого ошибка DEVELOPER_ERROR и предупреждение от GoogleApiManager должны пропасть (или появляться реже на старых образах эмулятора).

---

**Дополнительно:** Сообщение «Skipped 49 frames» значит, что на главном потоке было много работы (например, первая отрисовка Compose). На эмуляторе это нормально, на реальном устройстве обычно лучше.
