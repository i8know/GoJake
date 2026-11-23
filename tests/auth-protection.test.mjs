import test, { after, before } from 'node:test';
import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {
  isPublicApiPath,
  isPublicWebPath,
  sanitizeRedirectPath,
} from '../src/lib/supabase/config.ts';

const AUTH_TEST_PORT = 3201;
const BASE_URL = `http://127.0.0.1:${AUTH_TEST_PORT}`;
const TMP_DB_PATH = path.join(os.tmpdir(), `gojek-clone-auth-${Date.now()}.db`);

let serverProc = null;

async function waitForServer(url, timeoutMs = 25000) {
  const start = Date.now();
  while (Date.now() - start < timeoutMs) {
    try {
      const res = await fetch(url, { redirect: 'manual' });
      if (res.status >= 200 && res.status < 500) return;
    } catch {
      // starting up
    }
    await new Promise((r) => setTimeout(r, 350));
  }
  throw new Error(`Auth test server did not become ready at ${url}`);
}

before(async () => {
  const nextBin = path.join(process.cwd(), 'node_modules', 'next', 'dist', 'bin', 'next');
  serverProc = spawn(
    process.execPath,
    [nextBin, 'start', '-p', String(AUTH_TEST_PORT), '-H', '127.0.0.1'],
    {
      cwd: process.cwd(),
      env: {
        ...process.env,
        GOJEK_DB_PATH: TMP_DB_PATH,
        // Enable Supabase Auth middleware enforcement with test config
        NEXT_PUBLIC_SUPABASE_URL: 'https://demo-auth-check.supabase.co',
        NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY: 'sb_publishable_demo_enforcement_check_123456',
      },
      stdio: 'pipe',
    }
  );

  await waitForServer(`${BASE_URL}/login`);
});

after(() => {
  if (serverProc && !serverProc.killed) {
    serverProc.kill('SIGTERM');
  }
  for (const suffix of ['', '-wal', '-shm']) {
    const f = `${TMP_DB_PATH}${suffix}`;
    if (fs.existsSync(f)) {
      try {
        fs.unlinkSync(f);
      } catch {
        // ignore Windows cleanup race
      }
    }
  }
});

test('Supabase Auth route classifiers & open-redirect sanitizer', () => {
  assert.equal(isPublicWebPath('/login'), true);
  assert.equal(isPublicWebPath('/auth/callback'), true);
  assert.equal(isPublicWebPath('/guardian/token-123'), true);
  assert.equal(isPublicWebPath('/offline-mode'), true);
  assert.equal(isPublicWebPath('/'), false);
  assert.equal(isPublicWebPath('/commute'), false);
  assert.equal(isPublicWebPath('/gogreen'), false);
  assert.equal(isPublicWebPath('/profile'), false);

  assert.equal(isPublicApiPath('/api/v2/safety/guardian/abc'), true);
  assert.equal(isPublicApiPath('/api/v2/orders/offline-sync'), true);
  assert.equal(isPublicApiPath('/api/v2/eco/wallet'), false);
  assert.equal(isPublicApiPath('/v2/commute/subscriptions'), false);

  assert.equal(sanitizeRedirectPath('/commute?tab=1'), '/commute?tab=1');
  assert.equal(sanitizeRedirectPath('//evil.com/phish'), '/');
  assert.equal(sanitizeRedirectPath('/\\evil.com'), '/');
  assert.equal(sanitizeRedirectPath('https://evil.com'), '/');
  assert.equal(sanitizeRedirectPath('/login'), '/');
});

test('Middleware protects private web routes & APIs while allowing public emergency routes when Supabase Auth is configured', async () => {
  // 1. Protected root route redirects unauthenticated user to /login
  const homeRes = await fetch(`${BASE_URL}/`, { redirect: 'manual' });
  assert.equal(homeRes.status, 307);
  assert.ok(homeRes.headers.get('location')?.endsWith('/login'));

  // 2. Protected feature route preserves ?next=/commute
  const commuteRes = await fetch(`${BASE_URL}/commute`, { redirect: 'manual' });
  assert.equal(commuteRes.status, 307);
  assert.ok(commuteRes.headers.get('location')?.includes('/login?next=%2Fcommute'));

  // 3. Protected API route returns 401 Unauthorized JSON
  const walletRes = await fetch(`${BASE_URL}/api/v2/eco/wallet`, { redirect: 'manual' });
  assert.equal(walletRes.status, 401);

  // 4. Public auth & emergency routes remain accessible (HTTP 200)
  for (const pubRoute of [
    '/login',
    '/offline-mode',
    '/guardian/guardian-siska-live-2026',
    '/api/v2/safety/guardian/guardian-siska-live-2026',
  ]) {
    const res = await fetch(`${BASE_URL}${pubRoute}`, { redirect: 'manual' });
    assert.equal(res.status, 200, `Expected 200 for public route ${pubRoute}, got ${res.status}`);
  }
});
