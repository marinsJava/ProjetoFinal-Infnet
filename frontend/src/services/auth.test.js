import { test } from 'node:test'
import assert from 'node:assert/strict'
import { lerExpiracao, tokenExpirado } from './auth.js'

function jwt(payload) {
    const b64 = (o) => Buffer.from(JSON.stringify(o)).toString('base64url')
    return `${b64({ alg: 'HS512' })}.${b64(payload)}.assinatura`
}

test('lerExpiracao devolve o exp em milissegundos', () => {
    assert.equal(lerExpiracao(jwt({ exp: 2000000000 })), 2000000000 * 1000)
})

test('lerExpiracao devolve null para token malformado ou sem exp', () => {
    assert.equal(lerExpiracao('isto-nao-e-um-jwt'), null)
    assert.equal(lerExpiracao(jwt({ sub: '1' })), null)
})

test('tokenExpirado: vencido, válido e ausente', () => {
    const agora = 1_700_000_000_000
    assert.equal(tokenExpirado(jwt({ exp: agora / 1000 - 10 }), agora), true)
    assert.equal(tokenExpirado(jwt({ exp: agora / 1000 + 3600 }), agora), false)
    assert.equal(tokenExpirado(null, agora), true)
    assert.equal(tokenExpirado('lixo', agora), true)
})

test('tokenExpirado usa folga de 5 segundos', () => {
    const agora = 1_700_000_000_000
    assert.equal(tokenExpirado(jwt({ exp: agora / 1000 + 3 }), agora), true)
})
