require('dotenv').config();
const express = require('express');
const cors = require('cors');
const morgan = require('morgan');
const path = require('path');

const appointmentsRouter = require('./routes/appointments');
const clientsRouter = require('./routes/clients');
const resourcesRouter = require('./routes/resources');
const servicesRouter = require('./routes/services');
const syncRouter = require('./routes/sync');
const webhookRouter = require('./routes/webhook');
const oauthRouter = require('./routes/oauth');
const b24settingsRouter = require('./routes/b24settings');

const app = express();
app.use(cors());
app.use(morgan('dev'));
app.use(express.json());

// Статические файлы (HTML страницы)
app.use(express.static(path.join(__dirname, 'views')));

app.use('/api/appointments', appointmentsRouter);
app.use('/api/clients', clientsRouter);
app.use('/api/resources', resourcesRouter);
app.use('/api/services', servicesRouter);
app.use('/api/sync', syncRouter);
app.use('/api/webhook/b24', webhookRouter);

// OAuth и страница настроек Б24
app.use('/oauth', oauthRouter);
app.use('/b24/settings', b24settingsRouter);

app.get('/health', (req, res) => res.json({ status: 'ok' }));

app.use((err, req, res, next) => {
    console.error(err);
    res.status(500).json({ error: err.message });
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => console.log(`Server running on port ${PORT}`));
