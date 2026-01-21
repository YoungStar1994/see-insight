const { sendError } = require('../utils/response');

const errorHandler = (err, req, res, next) => {
    console.error('[Error]', {
        message: err.message,
        stack: process.env.NODE_ENV === 'development' ? err.stack : undefined,
        path: req.path,
        method: req.method
    });

    const statusCode = err.statusCode || 500;
    const message = process.env.NODE_ENV === 'production'
        ? '服务器内部错误，请稍后再试'
        : err.message;

    return sendError(res, statusCode, message, err.code || 'INTERNAL_ERROR');
};

const notFoundHandler = (req, res) => {
    return sendError(res, 404, '请求的资源不存在', 'NOT_FOUND');
};

const asyncHandler = (fn) => (req, res, next) => {
    Promise.resolve(fn(req, res, next)).catch(next);
};

module.exports = { errorHandler, notFoundHandler, asyncHandler };
