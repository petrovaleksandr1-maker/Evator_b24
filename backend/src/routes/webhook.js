const express = require('express');
const router = express.Router();

/**
 * Очередь изменений из Б24, ожидающих доставки на устройства.
 * Ключ — timestamp события, значение — объект изменения.
 * В продакшене заменить на Redis или БД.
 */
const changesQueue = [];
const MAX_QUEUE_SIZE = 500;

/**
 * POST /api/webhook/b24
 * Принимает исходящие вебхуки от Битрикс24.
 * Настройка в Б24: Приложения → Вебхуки → Исходящий вебхук
 * События: ONCRMDEALADD, ONCRMDEALUPDATE, ONCRMCONTACTADD, ONCRMCONTACTUPDATE
 */
router.post('/', (req, res) => {
    const event = req.body;

    if (!event || !event.event) {
        return res.status(400).json({ error: 'Неверный формат вебхука' });
    }

    const change = {
        id: Date.now(),
        timestamp: Date.now(),
        event: event.event,           // ONCRMDEALUPDATE, ONCRMCONTACTADD, etc.
        entityType: getEntityType(event.event),
        entityId: getEntityId(event),
        data: event.data || {}
    };

    changesQueue.push(change);

    // Ограничиваем размер очереди
    if (changesQueue.length > MAX_QUEUE_SIZE) {
        changesQueue.shift();
    }

    console.log(`[Webhook B24] ${change.event} id=${change.entityId}`);
    res.json({ status: 'ok' });
});

/**
 * GET /api/webhook/b24/changes?since=TIMESTAMP
 * Android устройство забирает изменения, произошедшие после указанного timestamp.
 * Вызывается SyncWorker каждые 5 минут.
 */
router.get('/changes', (req, res) => {
    const since = parseInt(req.query.since) || 0;
    const changes = changesQueue.filter(c => c.timestamp > since);
    res.json({
        changes,
        serverTime: Date.now()
    });
});

function getEntityType(event) {
    if (event.includes('DEAL')) return 'deal';
    if (event.includes('CONTACT')) return 'contact';
    if (event.includes('PRODUCT')) return 'product';
    return 'unknown';
}

function getEntityId(event) {
    const data = event.data || {};
    return data.FIELDS?.ID || data.ID || '';
}

module.exports = router;
module.exports.changesQueue = changesQueue;
