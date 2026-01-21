module.exports = {
  testEnvironment: 'node',
  testMatch: ['**/*.test.js'],
  collectCoverageFrom: ['**/*.js', '!**/node_modules/**', '!**/dist/**'],
  coverageDirectory: 'coverage',
  verbose: true
};
