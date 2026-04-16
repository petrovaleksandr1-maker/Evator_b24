# Структура проекта

## Android приложение (Эватор)

```
evotor-b24-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/yourcompany/evotorb24/
│   │   │   ├── MainActivity.kt
│   │   │   ├── data/
│   │   │   │   ├── db/
│   │   │   │   │   ├── AppDatabase.kt          # Room DB
│   │   │   │   │   ├── dao/
│   │   │   │   │   │   ├── AppointmentDao.kt
│   │   │   │   │   │   ├── ClientDao.kt
│   │   │   │   │   │   ├── ResourceDao.kt
│   │   │   │   │   │   └── ServiceDao.kt
│   │   │   │   │   └── entities/
│   │   │   │   │       ├── AppointmentEntity.kt
│   │   │   │   │       ├── ClientEntity.kt
│   │   │   │   │       ├── ResourceEntity.kt
│   │   │   │   │       └── ServiceEntity.kt
│   │   │   │   ├── network/
│   │   │   │   │   ├── ApiService.kt           # Retrofit интерфейс
│   │   │   │   │   ├── SyncRepository.kt       # Синхронизация с backend
│   │   │   │   │   └── models/
│   │   │   │   │       ├── AppointmentDto.kt
│   │   │   │   │       ├── ClientDto.kt
│   │   │   │   │       └── ResourceDto.kt
│   │   │   │   └── repository/
│   │   │   │       ├── AppointmentRepository.kt
│   │   │   │       ├── ClientRepository.kt
│   │   │   │       └── ResourceRepository.kt
│   │   │   ├── ui/
│   │   │   │   ├── schedule/
│   │   │   │   │   ├── ScheduleFragment.kt     # Расписание ресурсов
│   │   │   │   │   └── ScheduleViewModel.kt
│   │   │   │   ├── appointment/
│   │   │   │   │   ├── NewAppointmentFragment.kt  # Создание записи
│   │   │   │   │   └── AppointmentViewModel.kt
│   │   │   │   ├── payment/
│   │   │   │   │   ├── PaymentFragment.kt      # Оплата через Эватор
│   │   │   │   │   └── PaymentViewModel.kt
│   │   │   │   ├── clients/
│   │   │   │   │   ├── ClientSearchFragment.kt
│   │   │   │   │   └── ClientViewModel.kt
│   │   │   │   └── settings/
│   │   │   │       └── SettingsFragment.kt     # Настройки Б24
│   │   │   ├── evotor/
│   │   │   │   ├── EvotorPaymentService.kt     # Интеграция с SDK
│   │   │   │   └── ReceiptBuilder.kt           # Формирование чека
│   │   │   └── sync/
│   │   │       ├── SyncWorker.kt               # WorkManager задача
│   │   │       └── SyncManager.kt
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── fragment_schedule.xml
│   │   │   │   ├── fragment_new_appointment.xml
│   │   │   │   ├── fragment_payment.xml
│   │   │   │   └── item_time_slot.xml
│   │   │   └── values/
│   │   │       ├── strings.xml
│   │   │       └── colors.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle

```

## Backend (Node.js)

```
backend/
├── src/
│   ├── index.js                    # Точка входа
│   ├── config/
│   │   └── config.js               # Конфигурация (Б24 токены, порт)
│   ├── routes/
│   │   ├── appointments.js         # CRUD записей
│   │   ├── clients.js              # CRUD клиентов
│   │   ├── resources.js            # CRUD ресурсов
│   │   ├── services.js             # CRUD услуг
│   │   └── sync.js                 # Ручная синхронизация
│   ├── services/
│   │   ├── bitrix24.js             # Обёртка над Б24 REST API
│   │   └── syncService.js          # Логика синхронизации
│   ├── models/
│   │   ├── appointment.js          # Mongoose/Sequelize модели
│   │   ├── client.js
│   │   ├── resource.js
│   │   └── service.js
│   └── webhooks/
│       └── bitrix24Webhook.js      # Обработка входящих вебхуков
├── package.json
└── .env.example
```
