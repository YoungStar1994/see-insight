require('dotenv').config({ path: '../.env' });
const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');
const { bodyParser } = require('express');

const app = express();
const PORT = process.env.PORT || 3001;

// Trust proxy for rate limiting behind reverse proxy
app.set('trust proxy', 1);

const analyzeRoutes = require('./routes/analyze');
const dojoRoutes = require('./routes/dojo');
const { apiLimiter } = require('./middleware/rateLimiter');
const { errorHandler, notFoundHandler } = require('./middleware/errorHandler');
const { sendSuccess } = require('./utils/response');

// Check API Key on startup
if (!process.env.OPENROUTER_API_KEY) {
    console.warn('[Backend] WARNING: OPENROUTER_API_KEY is not set in .env file!');
}

// Middleware order: security -> parsing -> logging -> rate limiting -> routes
app.use(helmet());
app.use(cors());
app.use(bodyParser.json({ limit: '10kb' }));
app.use(morgan('dev'));

app.use('/api', apiLimiter);

app.use('/api/analyze', analyzeRoutes);
app.use('/api/dojo', dojoRoutes);

app.get('/health', (req, res) => {
    return sendSuccess(res, { status: 'ok', time: new Date().toISOString() });
});

app.use(notFoundHandler);
app.use(errorHandler);

app.listen(PORT, () => {
    console.log(`Backend server is running on http://localhost:${PORT}`);
});
