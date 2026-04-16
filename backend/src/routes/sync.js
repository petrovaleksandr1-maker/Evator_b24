const express = require('express');
const router = express.Router();
const b24 = require('../bitrix24');

/**
 * POST /api/sync
 * Принимает несинхронизированные данные с устройства,
 * синхронизирует с Б24 и возвращает актуальные данные.
 */
router.post('/', async (req, res, next) => {
    try {
        const { appointments = [], clients = [] } = req.body;

        // Синхронизируем клиентов
        const syncedClients = await Promise.all(clients.map(async (client) => {
            if (client.b24ContactId) return client;
            try {
                let contact = await b24.findContact(client.phone);
                if (!contact) {
                    const id = await b24.createContact(client);
                    return { ...client, b24ContactId: String(id) };
                }
                return { ...client, b24ContactId: String(contact.ID) };
            } catch {
                return client;
            }
        }));

        // Синхронизируем записи
        const syncedAppointments = await Promise.all(appointments.map(async (appt) => {
            if (appt.b24DealId) return appt;
            try {
                const dealId = await b24.createDeal({
                    title: `Запись клиента ${appt.clientId}`,
                    contactId: appt.clientId,
                    amount: appt.totalAmount || 0,
                    serviceId: appt.serviceId,
                    startTime: appt.startTime
                });
                return { ...appt, b24DealId: String(dealId) };
            } catch {
                return appt;
            }
        }));

        // Получаем актуальные ресурсы и услуги из Б24
        const [users, products] = await Promise.all([
            b24.getUsers().catch(() => []),
            b24.getProducts().catch(() => [])
        ]);

        const resources = users.map(u => ({
            id: u.ID,
            name: `${u.NAME} ${u.LAST_NAME}`.trim(),
            type: 'master',
            b24UserId: String(u.ID),
            isActive: true,
            workStart: '09:00',
            workEnd: '18:00'
        }));

        const services = products.map(p => ({
            id: p.ID,
            name: p.NAME,
            durationMinutes: 60,
            price: parseFloat(p.PRICE) || 0,
            b24ProductId: String(p.ID),
            isActive: true
        }));

        res.json({
            appointments: syncedAppointments,
            clients: syncedClients,
            resources,
            services
        });
    } catch (err) {
        next(err);
    }
});

module.exports = router;
