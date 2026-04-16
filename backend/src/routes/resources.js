const express = require('express');
const router = express.Router();
const b24 = require('../bitrix24');

let resources = [];

// GET /api/resources — загружает из Б24 при первом запросе
router.get('/', async (req, res, next) => {
    try {
        if (resources.length === 0) {
            const users = await b24.getUsers().catch(() => []);
            resources = users.map(u => ({
                id: u.ID,
                name: `${u.NAME} ${u.LAST_NAME}`.trim(),
                type: 'master',
                b24UserId: String(u.ID),
                isActive: true,
                workStart: '09:00',
                workEnd: '18:00'
            }));
        }
        res.json(resources);
    } catch (err) {
        next(err);
    }
});

// POST /api/resources — добавить кабинет вручную
router.post('/', (req, res) => {
    const { name, type, workStart, workEnd } = req.body;
    const resource = {
        id: Date.now(),
        name, type: type || 'cabinet',
        b24UserId: '',
        isActive: true,
        workStart: workStart || '09:00',
        workEnd: workEnd || '18:00'
    };
    resources.push(resource);
    res.status(201).json(resource);
});

module.exports = router;
