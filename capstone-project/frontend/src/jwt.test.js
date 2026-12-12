import { describe, expect, it } from 'vitest';
import { decodeJwt, isExpired, makeFakeJwt } from './utils/jwt.js';

describe('jwt utils', () => {
  it('可以解出 payload', () => {
    const t = makeFakeJwt({ sub: '1', role: 'ADMIN', exp: 9999999999 });
    expect(decodeJwt(t)).toMatchObject({ sub: '1', role: 'ADMIN' });
  });
  it('過期 token 判定為 expired，未過期則否', () => {
    expect(isExpired(makeFakeJwt({ exp: 1 }))).toBe(true);
    expect(isExpired(makeFakeJwt({ exp: Math.floor(Date.now() / 1000) + 600 }))).toBe(false);
  });
  it('亂寫的字串視為過期（不會丟例外）', () => {
    expect(decodeJwt('abc')).toBeNull();
    expect(isExpired('abc')).toBe(true);
  });
});
