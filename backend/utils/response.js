const sendResponse = (res, statusCode, success, data, message = null, errorCode = null) => {
    const response = {
        success,
        timestamp: new Date().toISOString(),
        ...(success ? { data } : { error: { message, code: errorCode } })
    };
    return res.status(statusCode).json(response);
};

const sendSuccess = (res, data, message = null) => {
    return sendResponse(res, 200, true, data, message);
};

const sendError = (res, statusCode, message, errorCode = null) => {
    return sendResponse(res, statusCode, false, null, message, errorCode);
};

module.exports = { sendResponse, sendSuccess, sendError };
