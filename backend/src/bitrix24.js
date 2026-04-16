const axios = require('axios');
const { getAccessToken } = require('./auth/b24oauth');

/**
 * Универсальный вызов метода Битрикс24 REST API через OAuth токен.
 * Автоматически обновляет токен при истечении.
 */
async function callB24(method, params = {}) {
    const { accessToken, domain } = await getAccessToken();
    const url = `https://${domain}/rest/${method}.json`;
    const { data } = await axios.post(url, params, {
        headers: { Authorization: `Bearer ${accessToken}` }
    });
    if (data.error) throw new Error(`B24 error: ${data.error_description || data.error}`);
    return data.result;
}

// ─── Контакты ────────────────────────────────────────────────────────────────

async function findContact(phone) {
    const result = await callB24('crm.contact.list', {
        filter: { PHONE: phone },
        select: ['ID', 'NAME', 'LAST_NAME', 'PHONE', 'EMAIL']
    });
    return result[0] || null;
}

async function createContact({ name, phone, email }) {
    const [firstName, ...rest] = name.split(' ');
    return callB24('crm.contact.add', {
        fields: {
            NAME: firstName,
            LAST_NAME: rest.join(' '),
            PHONE: [{ VALUE: phone, VALUE_TYPE: 'WORK' }],
            EMAIL: email ? [{ VALUE: email, VALUE_TYPE: 'WORK' }] : []
        }
    });
}

// ─── Сделки ──────────────────────────────────────────────────────────────────

async function createDeal({ title, contactId, amount, serviceId, startTime }) {
    return callB24('crm.deal.add', {
        fields: {
            TITLE: title,
            CONTACT_ID: contactId,
            OPPORTUNITY: amount,
            CURRENCY_ID: 'RUB',
            STAGE_ID: 'NEW',
            UF_CRM_SERVICE_ID: serviceId,
            UF_CRM_START_TIME: new Date(startTime).toISOString()
        }
    });
}

async function updateDealStage(dealId, stageId) {
    return callB24('crm.deal.update', {
        id: dealId,
        fields: { STAGE_ID: stageId }
    });
}

// ─── Пользователи (ресурсы) ───────────────────────────────────────────────────

async function getUsers() {
    return callB24('user.get', { filter: { ACTIVE: true } });
}

// ─── Товары (услуги) ──────────────────────────────────────────────────────────

async function getProducts() {
    return callB24('crm.product.list', {
        select: ['ID', 'NAME', 'PRICE', 'DESCRIPTION']
    });
}

module.exports = {
    findContact,
    createContact,
    createDeal,
    updateDealStage,
    getUsers,
    getProducts
};
