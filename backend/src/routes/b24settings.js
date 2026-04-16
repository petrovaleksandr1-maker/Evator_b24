const express = require('express');
const router = express.Router();
const path = require('path');
const { isAuthorized, getConnectionInfo, getAuthUrl } = require('../auth/b24oauth');

/**
 * GET /b24/settings
 * Страница настроек приложения, открывается как iframe внутри Битрикс24.
 * Регистрируется в маркетплейсе Б24 как "Страница настроек".
 */
router.get('/', (req, res) => {
    const authorized = isAuthorized();
    const info = getConnectionInfo();
    const authUrl = getAuthUrl();
    const connected = req.query.connected === '1';
    const backendUrl = process.env.BACKEND_URL || `${req.protocol}://${req.get('host')}`;

    res.sendFile(path.join(__dirname, '../views/b24settings.html'), {
        headers: {
            'Content-Type': 'text/html; charset=utf-8'
        }
    });
});

/**
 * GET /b24/settings/data
 * JSON данные для страницы настроек (вызывается из iframe через fetch).
 */
router.get('/data', (req, res) => {
    const authorized = isAuthorized();
    const info = getConnectionInfo();
    const backendUrl = process.env.BACKEND_URL || `${req.protocol}://${req.get('host')}`;

    res.json({
        authorized,
        connection: info,
        backendUrl,
        authUrl: getAuthUrl(),
        webhookUrl: `${backendUrl}/api/webhook/b24`,
        syncInterval: process.env.SYNC_INTERVAL_MINUTES || 5
    });
});

/**
 * POST /b24/settings/save
 * Сохраняет настройки синхронизации (интервал, фильтры и т.д.).
 */
router.post('/save', express.json(), (req, res) => {
    const { syncInterval } = req.body;
    // В продакшене сохранять в БД или конфиг-файл
    process.env.SYNC_INTERVAL_MINUTES = syncInterval || 5;
    res.json({ success: true });
});

module.exports = router;
