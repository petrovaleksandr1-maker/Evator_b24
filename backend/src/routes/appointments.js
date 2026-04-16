const express = require('express');
const router = express.Router();
const b24 = require('../bitrix24');

let appointments = [];
let nextId = 1;

// GET /api/appointments
router.get('/', (req, res) => {
    res.json(appointments);
});

// POST /api/appointments — создать запись + сделку в Б24
router.post('/', async (req, res, next) => {
    try {
        const { clientId, resourceId, serviceId, startTime, endTime, totalAmount, notes } = req.body;
        if (!clientId || !resourceId || !serviceId || !startTime)
            return res.status(400).json({ error: 'Обязательные поля: clientId, resourceId, serviceId, startTime' });

        let b24DealId = '';
        try {
            const dealId = await b24.createDeal({
                title: `Запись #${nextId}`,
                contactId: clientId,
                amount: totalAmount || 0,
                serviceId,
                startTime
            });
            b24DealId = String(dealId);
        } catch (e) {
            console.warn('Не удалось создать сделку в Б24:', e.message);
        }

        const appt = {
            id: nextId++,
            clientId, resourceId, serviceId,
            startTime, endTime,
            status: 'pending',
            paymentStatus: 'unpaid',
            totalAmount: totalAmount || 0,
            b24DealId,
            notes: notes || ''
        };
        appointments.push(appt);
        res.status(201).json(appt);
    } catch (err) {
        next(err);
    }
});

// PUT /api/appointments/:id — обновить запись
router.put('/:id', async (req, res, next) => {
    try {
        const id = parseInt(req.params.id);
        const idx = appointments.findIndex(a => a.id === id);
        if (idx < 0) return res.status(404).json({ error: 'Запись не найдена' });

        appointments[idx] = { ...appointments[idx], ...req.body };

        // Если оплачено — обновляем стадию сделки в Б24
        if (req.body.paymentStatus === 'paid' && appointments[idx].b24DealId) {
            await b24.updateDealStage(appointments[idx].b24DealId, 'WON').catch(e =>
                console.warn('Не удалось обновить сделку в Б24:', e.message)
            );
        }

        res.json(appointments[idx]);
    } catch (err) {
        next(err);
    }
});

// DELETE /api/appointments/:id
router.delete('/:id', async (req, res, next) => {
    try {
        const id = parseInt(req.params.id);
        const idx = appointments.findIndex(a => a.id === id);
        if (idx < 0) return res.status(404).json({ error: 'Запись не найдена' });

        const appt = appointments[idx];
        if (appt.b24DealId) {
            await b24.updateDealStage(appt.b24DealId, 'LOSE').catch(() => {});
        }
        appointments.splice(idx, 1);
        res.json({ success: true });
    } catch (err) {
        next(err);
    }
});

module.exports = router;
