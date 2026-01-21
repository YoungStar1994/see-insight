const request = require('supertest');
const express = require('express');

describe('Backend API Tests', () => {
  let app;
  
  beforeAll(() => {
    app = express();
    app.use(express.json());
    app.get('/health', (req, res) => {
      res.json({ status: 'ok', time: new Date().toISOString() });
    });
  });

  describe('GET /health', () => {
    it('returns health status', async () => {
      const response = await request(app)
        .get('/health')
        .expect(200);
      
      expect(response.body).toHaveProperty('status', 'ok');
      expect(response.body).toHaveProperty('time');
    });
  });

  describe('Response Format', () => {
    it('returns JSON with correct structure', async () => {
      const response = await request(app)
        .get('/health')
        .expect(200);
      
      expect(typeof response.body.status).toBe('string');
      expect(typeof response.body.time).toBe('string');
    });
  });
});
