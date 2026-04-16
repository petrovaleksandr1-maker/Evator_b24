const express = require('express');
const router = express.Router();
const { exchangeCode, getAuthUrl, isAuthorized, getConnectionInfo } = require('../auth/b24oauth');

/**
 * GET /oauth/callback
 * Битрикс24 редиректит сюда после установки приложения.
 * Параметры: code, domain, member_id, state
 */
router.get('/callback', async (req, res) => {
    const { code, domain, error } = req.query;

    if (error) {
        return res.status(400).send(`
            <h2>Ошибка авторизации</h2>
            <p>${error}</p>
            <a href="/b24/settings">Попробовать снова</a>
        `);
    }

    if (!code) {
        // Нет кода — показываем ссылку для авторизации
        const authUrl = getAuthUrl();
        return res.redirect(authUrl);
    }

    try {
        const tokens = await exchangeCode(code);
        console.log(`[OAuth] Успешная авторизация для портала: ${tokens.domain}`);

        // Редирект на страницу настроек с сообщением об успехе
        res.redirect('/b24/settings?connected=1');
    } catch (err) {
        console.error('[OAuth] Ошибка обмена кода:', err.message);
        res.status(500).send(`
            <h2>Ошибка подключения к Битрикс24</h2>
            <p>${err.message}</p>
            <a href="/b24/settings">Назад</a>
        `);
    }
});

/**
 * GET /oauth/status
 * Возвращает статус подключения к Б24 (для Android приложения).
 */
router.get('/status', (req, res) => {
    const info = getConnectionInfo();
    res.json({
        authorized: isAuthorized(),
        connection: info
    });
});

module.exports = router;
