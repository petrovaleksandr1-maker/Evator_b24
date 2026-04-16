const express = require('express');
const router = express.Router();
const b24 = require('../bitrix24');

// In-memory хранилище (замените на БД в продакшене)
let clients = [];
let nextId = 1;

// GET /api/clients
router.get('/', (req, res) => {
    res.json(clients);
});

// POST /api/clients — создать клиента + синхронизировать с Б24
router.post('/', async (req, res, next) => {
    try {
        const { name, phone, email } = req.body;
        if (!name || !phone) return res.status(400).json({ error: 'name и phone обязательны' });

        // Ищем в Б24
        let b24Contact = await b24.findContact(phone).catch(() => null);
        let b24ContactId = '';

        if (b24Contact) {
            b24ContactId = String(b24Contact.ID);
        } else {
            const newId = await b24.createContact({ name, phone, email }).catch(() => null);
            if (newId) b24ContactId = String(newId);
        }

        const client = { id: nextId++, name, phone, email: email || '', b24ContactId };
        clients.push(client);
        res.status(201).json(client);
    } catch (err) {
        next(err);
    }
});

// PUT /api/clients/:id
router.put('/:id', (req, res) => {
    const id = parseInt(req.params.id);
    const idx = clients.findIndex(c => c.id === id);
    if (idx < 0) return res.status(404).json({ error: 'Клиент не найден' });
    clients[idx] = { ...clients[idx], ...req.body };
    res.json(clients[idx]);
});

module.exports = router;
