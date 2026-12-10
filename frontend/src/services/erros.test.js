import { test } from 'node:test'
import assert from 'node:assert/strict'
import { ehRegistroDesatualizado } from './erros.js'

test('404 e 409 indicam registro desatualizado', () => {
    assert.equal(ehRegistroDesatualizado({ status: 404 }), true)
    assert.equal(ehRegistroDesatualizado({ status: 409 }), true)
})

test('outros erros (400, 500, rede, nulo) não indicam', () => {
    assert.equal(ehRegistroDesatualizado({ status: 400 }), false)
    assert.equal(ehRegistroDesatualizado({ status: 500 }), false)
    assert.equal(ehRegistroDesatualizado({ status: 0 }), false)
    assert.equal(ehRegistroDesatualizado(null), false)
})
