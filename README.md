# Эватор 10 + Битрикс24: Система записи и оплаты

## Описание

Приложение для кассы **Эватор 10** с интеграцией **Битрикс24 CRM**:
- 📅 Расписание загруженности ресурсов (мастера/кабинеты)
- 📝 Запись клиентов на услуги
- 💳 Оплата через кассу Эватор (фискальный чек)
- 🔄 Синхронизация с Битрикс24 (контакты, сделки)

---

## Структура проекта

```
├── android/          # Android приложение для Эватор 10
├── backend/          # Node.js backend (middleware)
└── plans/            # Архитектура и документация
```

---

## Быстрый старт

### 1. Backend (Node.js)

```bash
cd backend
cp .env.example .env
# Заполните .env своим webhook URL от Битрикс24
npm install
npm start
```

Сервер запустится на `http://localhost:3000`

### 2. Android приложение

1. Откройте папку `android/` в **Android Studio**
2. В `SharedPreferences` укажите URL backend:
   - Ключ: `backend_url`
   - Значение: `http://YOUR_SERVER_IP:3000/`
3. Соберите APK: `Build → Generate Signed APK`
4. Установите на терминал Эватор 10 через ADB или USB

---

## Настройка Битрикс24

1. Перейдите в **Битрикс24 → Приложения → Вебхуки**
2. Создайте **Входящий вебхук** с правами:
   - `crm` — работа с CRM
   - `user` — список сотрудников
   - `catalog` — товары/услуги
3. Скопируйте URL вебхука в `backend/.env`:
   ```
   B24_WEBHOOK_URL=https://your.bitrix24.ru/rest/1/your_token/
   ```

---

## API Backend

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/api/resources` | Список ресурсов (из Б24) |
| GET | `/api/services` | Список услуг (из Б24) |
| GET | `/api/clients` | Список клиентов |
| POST | `/api/clients` | Создать клиента + контакт в Б24 |
| GET | `/api/appointments` | Список записей |
| POST | `/api/appointments` | Создать запись + сделку в Б24 |
| PUT | `/api/appointments/:id` | Обновить запись (оплата → WON в Б24) |
| POST | `/api/sync` | Синхронизация с Б24 |

---

## Архитектура

```
Эватор 10 (Android)
    ↕ REST API
Node.js Backend
    ↕ REST API + Webhooks
Битрикс24 CRM
```

### Поток оплаты:
1. Кассир открывает запись → нажимает "Оплатить"
2. Приложение вызывает **Evotor SDK** → открывается кассовый интерфейс
3. Клиент оплачивает (наличные/карта) → печатается фискальный чек
4. Приложение обновляет статус записи → синхронизирует с Б24 (сделка → WON)

---

## Технологии

- **Android**: Kotlin, Room, Retrofit, WorkManager, Navigation Component
- **Evotor SDK**: `ru.evotor.framework` — чеки и оплата
- **Backend**: Node.js, Express, Axios
- **Битрикс24**: REST API (webhooks)
