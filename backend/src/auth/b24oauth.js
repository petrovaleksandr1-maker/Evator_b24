const axios = require('axios');
const fs = require('fs');
const path = require('path');

const TOKEN_FILE = path.join(__dirname, '../../.b24tokens.json');

/**
 * Загружает сохранённые токены из файла.
 * В продакшене заменить на БД (PostgreSQL/Redis).
 */
function loadTokens() {
    try {
        if (fs.existsSync(TOKEN_FILE)) {
            return JSON.parse(fs.readFileSync(TOKEN_FILE, 'utf8'));
        }
    } catch (e) {
        console.error('[B24 OAuth] Ошибка чтения токенов:', e.message);
    }
    return null;
}

/**
 * Сохраняет токены в файл.
 */
function saveTokens(tokens) {
    try {
        fs.writeFileSync(TOKEN_FILE, JSON.stringify(tokens, null, 2), 'utf8');
    } catch (e) {
        console.error('[B24 OAuth] Ошибка сохранения токенов:', e.message);
    }
}

/**
 * Обменивает authorization code на access_token + refresh_token.
 * Вызывается один раз при установке приложения в Б24.
 *
 * @param {string} code - код из GET /oauth/callback?code=XXX
 * @returns {object} tokens { access_token, refresh_token, expires_in, domain }
 */
async function exchangeCode(code) {
    const { data } = await axios.get('https://oauth.bitrix.info/oauth/token/', {
        params: {
            grant_type: 'authorization_code',
            client_id: process.env.B24_CLIENT_ID,
            client_secret: process.env.B24_CLIENT_SECRET,
            redirect_uri: process.env.B24_REDIRECT_URI,
            code
        }
    });

    if (data.error) {
        throw new Error(`B24 OAuth error: ${data.error_description || data.error}`);
    }

    const tokens = {
        access_token: data.access_token,
        refresh_token: data.refresh_token,
        expires_at: Date.now() + (data.expires_in - 60) * 1000,
        domain: data.domain,
        member_id: data.member_id
    };

    saveTokens(tokens);
    console.log(`[B24 OAuth] Токены получены для портала: ${tokens.domain}`);
    return tokens;
}

/**
 * Обновляет access_token через refresh_token.
 */
async function refreshTokens(tokens) {
    const { data } = await axios.get('https://oauth.bitrix.info/oauth/token/', {
        params: {
            grant_type: 'refresh_token',
            client_id: process.env.B24_CLIENT_ID,
            client_secret: process.env.B24_CLIENT_SECRET,
            refresh_token: tokens.refresh_token
        }
    });

    if (data.error) {
        throw new Error(`B24 refresh error: ${data.error_description || data.error}`);
    }

    const updated = {
        ...tokens,
        access_token: data.access_token,
        refresh_token: data.refresh_token,
        expires_at: Date.now() + (data.expires_in - 60) * 1000
    };

    saveTokens(updated);
    return updated;
}

/**
 * Возвращает актуальный access_token, обновляя его при необходимости.
 */
async function getAccessToken() {
    let tokens = loadTokens();

    if (!tokens) {
        throw new Error('Приложение не авторизовано в Битрикс24. Установите приложение через маркетплейс Б24.');
    }

    if (Date.now() >= tokens.expires_at) {
        console.log('[B24 OAuth] Токен истёк, обновляем...');
        tokens = await refreshTokens(tokens);
    }

    return { accessToken: tokens.access_token, domain: tokens.domain };
}

/**
 * Возвращает URL для авторизации приложения в Б24.
 * Используется при первичной установке.
 */
function getAuthUrl(state = '') {
    const params = new URLSearchParams({
        response_type: 'code',
        client_id: process.env.B24_CLIENT_ID,
        redirect_uri: process.env.B24_REDIRECT_URI,
        state
    });
    return `https://oauth.bitrix.info/oauth/authorize/?${params}`;
}

/**
 * Проверяет, авторизовано ли приложение.
 */
function isAuthorized() {
    const tokens = loadTokens();
    return !!tokens;
}

/**
 * Возвращает информацию о текущем подключении.
 */
function getConnectionInfo() {
    const tokens = loadTokens();
    if (!tokens) return null;
    return {
        domain: tokens.domain,
        member_id: tokens.member_id,
        expires_at: tokens.expires_at,
        is_expired: Date.now() >= tokens.expires_at
    };
}

module.exports = { exchangeCode, getAccessToken, getAuthUrl, isAuthorized, getConnectionInfo };
