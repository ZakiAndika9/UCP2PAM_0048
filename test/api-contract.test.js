const { test } = require('node:test');
const assert = require('node:assert/strict');
const express = require('express');
const jwt = require('jsonwebtoken');
const { once } = require('node:events');
const routes = require('../src/routes/v1');
const { db } = require('../src/models');

test('Postman contract: authentication, CRUD, validation and cleanup', async () => {
  const app = express();
  app.use(express.json());
  app.use('/api/v1', routes);
  const server = app.listen(0, '127.0.0.1');
  await once(server, 'listening');
  const base = `http://127.0.0.1:${server.address().port}/api/v1`;
  const suffix = `${Date.now()}`;
  const email = `audit${suffix}@example.com`;
  let animalId;
  let token;
  async function request(path, method = 'GET', body, auth = token) {
    const response = await fetch(base + path, {
      method, headers: { 'Content-Type': 'application/json', ...(auth ? { Authorization: `Bearer ${auth}` } : {}) },
      ...(body ? { body: JSON.stringify(body) } : {}),
    });
    return { status: response.status, body: await response.json() };
  }
  try {
    for (const [method, path] of [['GET', '/hewan/'], ['POST', '/hewan/'], ['GET', '/hewan/1'], ['PUT', '/hewan/1'], ['DELETE', '/hewan/1']]) {
      assert.equal((await request(path, method)).status, 401);
    }
    assert.equal((await request('/auth/register', 'POST', { username: `audit${suffix}`, email, password: 'Audit-test-123!' })).status, 201);
    assert.equal((await request('/auth/login', 'POST', { email, password: 'wrong' })).status, 401);
    const login = await request('/auth/login', 'POST', { email, password: 'Audit-test-123!' });
    assert.equal(login.status, 200);
    token = login.body.token;
    assert.ok(token);
    assert.equal((await request('/hewan/', 'GET', undefined, 'invalid')).status, 403);
    const expired = jwt.sign({ id: login.body.user.id }, process.env.JWT_SECRET, { expiresIn: -1 });
    assert.equal((await request('/hewan/', 'GET', undefined, expired)).status, 403);
    const animal = { nama: `Audit ${suffix}`, jenis: 'Kambing', tanggal_lahir: '2024-02-29', harga: 4500000, status: 'tersedia' };
    for (const invalid of [{ harga: -1 }, { harga: 2147483648 }, { nama: '' }, { tanggal_lahir: '2023-02-29' }, { status: 'invalid' }]) {
      assert.equal((await request('/hewan/', 'POST', { ...animal, ...invalid })).status, 400);
    }
    const created = await request('/hewan/', 'POST', animal);
    assert.equal(created.status, 201);
    animalId = created.body.data.id;
    assert.equal((await request(`/hewan/${animalId}`)).body.data.nama, animal.nama);
    assert.ok((await request('/hewan/')).body.data.some(item => item.id === animalId));
    const updated = await request(`/hewan/${animalId}`, 'PUT', { ...animal, nama: `Edited ${suffix}`, status: 'terjual' });
    assert.equal(updated.status, 200);
    assert.equal(updated.body.data.status, 'terjual');
    assert.equal((await request(`/hewan/${animalId}`, 'DELETE')).status, 200);
    assert.equal((await request(`/hewan/${animalId}`)).status, 404);
    assert.equal((await request(`/hewan/${animalId}`, 'PUT', animal)).status, 404);
    assert.equal((await request('/hewan/not-an-id')).status, 400);
  } finally {
    if (animalId) await db.Hewan.destroy({ where: { id: animalId } });
    await db.Account.destroy({ where: { email } });
    await new Promise(resolve => server.close(resolve));
    await db.sequelize.close();
  }
});
