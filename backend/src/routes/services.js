const express = require('express');
const router = express.Router();
const b24 = require('../bitrix24');

let services = [];

// GET /api/services — загружает из Б24 при первом запросе
router.get('/', async (req, res, next) => {
    try {
        if (services.length === 0) {
            const products = await b24.getProducts().catch(() => []);
            services = products.map(p => ({
                id: p.ID,
                name: p.NAME,
                durationMinutes: 60,
                price: parseFloat(p.PRICE) || 0,
                b24ProductId: String(p.ID),
                isActive: true
            }));
        }
        res.json(services);
    } catch (err) {
        next(err);
    }
});

// POST /api/services — добавить услугу вручную
router.post('/', (req, res) => {
    const { name, durationMinutes, price } = req.body;
    const service = {
        id: Date.now(),
        name,
        durationMinutes: durationMinutes || 60,
        price: price || 0,
        b24ProductId: '',
        isActive: true
    };
    services.push(service);
    res.status(201).json(service);
});

module.exports = router;
