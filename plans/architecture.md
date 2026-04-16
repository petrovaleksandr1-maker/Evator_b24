# Архитектура: Эватор 10 + Битрикс24

## Обзор системы

Приложение для кассы Эватор 10, которое позволяет:
- Записывать клиентов на услуги к мастерам/в кабинеты
- Отображать расписание загруженности ресурсов
- Принимать оплату через кассу Эватор
- Синхронизировать данные с Битрикс24 CRM (сделки, контакты)

---

## Стек технологий

| Слой | Технология | Обоснование |
|------|-----------|-------------|
| Мобильное приложение (Эватор) | Android (Java/Kotlin) | Эватор работает на Android 7+ |
| SDK Эватор | Evotor SDK 1.x | Официальный SDK для разработки приложений |
| Backend / Middleware | Node.js + Express | REST API для синхронизации |
| База данных (локальная) | SQLite (через Room) | Офлайн-работа на терминале |
| Интеграция Битрикс24 | REST API Битрикс24 | Webhooks + OAuth2 |
| Хостинг backend | VPS / облако | Промежуточный сервер синхронизации |

---

## Архитектура системы

```mermaid
graph TB
    subgraph Эватор_Терминал
        APP[Android App]
        SDK[Evotor SDK]
        DB[(SQLite Room)]
        APP --> SDK
        APP --> DB
    end

    subgraph Backend_Middleware
        API[Node.js REST API]
        SYNC[Sync Service]
        API --> SYNC
    end

    subgraph Битрикс24
        CRM[CRM Контакты]
        DEALS[Сделки]
        CAL[Календарь]
        CRM --- DEALS
        DEALS --- CAL
    end

    APP <-->|HTTP/REST| API
    SYNC <-->|REST API + Webhooks| Битрикс24
    SDK -->|Фискальный чек| FISCAL[ОФД]
```

---

## Модули приложения

### 1. Модуль расписания
- Отображение сетки расписания по ресурсам (мастера/кабинеты)
- Временные слоты (настраиваемый интервал: 15/30/60 мин)
- Цветовая индикация статусов: свободно / занято / оплачено

### 2. Модуль записи
- Создание новой записи: клиент + услуга + ресурс + время
- Поиск клиента по телефону/имени (из Битрикс24 контактов)
- Создание нового клиента с синхронизацией в Б24

### 3. Модуль оплаты
- Интеграция с кассой через Evotor SDK
- Формирование чека по услугам из записи
- Статусы оплаты: ожидает / оплачено / отменено

### 4. Модуль синхронизации с Битрикс24
- Контакты: двусторонняя синхронизация
- Сделки: создание сделки при записи, обновление при оплате
- Ресурсы: загрузка списка сотрудников/кабинетов

---

## Модели данных

### Appointment (Запись)
```
id, clientId, resourceId, serviceId,
startTime, endTime, status, b24DealId,
totalAmount, paymentStatus, createdAt
```

### Resource (Ресурс)
```
id, name, type (master/cabinet),
b24UserId, isActive, workingHours
```

### Client (Клиент)
```
id, name, phone, email,
b24ContactId, createdAt
```

### Service (Услуга)
```
id, name, duration, price,
b24ProductId, isActive
```

### Payment (Оплата)
```
id, appointmentId, amount, method,
evoторReceiptId, status, paidAt
```

---

## Интеграция с Битрикс24 REST API

### Используемые методы:
- `crm.contact.list` / `crm.contact.add` / `crm.contact.update`
- `crm.deal.add` / `crm.deal.update` / `crm.deal.get`
- `user.get` — список сотрудников как ресурсов
- `calendar.event.add` — создание события в календаре

### Webhook события из Б24:
- `ONCRMCONTACTADD` — новый контакт
- `ONCRMDEALUPDATE` — обновление сделки

---

## Интеграция с Evotor SDK

### Ключевые компоненты SDK:
- `ru.evotor.framework.receipt` — работа с чеками
- `ru.evotor.framework.payment` — проведение оплаты
- `ru.evotor.framework.inventory` — товары/услуги

### Процесс оплаты:
1. Формирование позиций чека из услуг записи
2. Вызов `PaymentApi.startPaymentActivity()`
3. Получение результата через `onActivityResult`
4. Обновление статуса записи и синхронизация с Б24
