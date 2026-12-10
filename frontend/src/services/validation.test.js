import { test } from 'node:test'
import assert from 'node:assert/strict'
import { validarCarro, montarCarro, validarFiltros, houveAlteracao } from './validation.js'

const valido = { modelo: ' Golf ', fabricante: 'VW', pais: 'Alemanha', cor: 'Preto', ano: '2020', cavalosDePotencia: '150' }

test('carro válido não gera erros.js', () => {
    assert.deepEqual(validarCarro(valido), {})
})

test('campos de texto vazios ou só com espaços são recusados', () => {
    const erros = validarCarro({ ...valido, modelo: '   ', cor: '' })
    assert.equal(erros.modelo, 'O modelo é obrigatório')
    assert.equal(erros.cor, 'A cor é obrigatória')
})

test('ano e potência fora da faixa ou não numéricos são recusados', () => {
    assert.ok(validarCarro({ ...valido, ano: '1800' }).ano)
    assert.ok(validarCarro({ ...valido, ano: '20x0' }).ano)
    assert.ok(validarCarro({ ...valido, cavalosDePotencia: '0' }).cavalosDePotencia)
    assert.ok(validarCarro({ ...valido, cavalosDePotencia: '3001' }).cavalosDePotencia)
})

test('montarCarro apara textos e converte números', () => {
    assert.deepEqual(montarCarro(valido), {
        modelo: 'Golf', fabricante: 'VW', pais: 'Alemanha', cor: 'Preto', ano: 2020, cavalosDePotencia: 150,
    })
})

test('houveAlteracao detecta edição e ignora tipos (número x texto)', () => {
    const original = { id: 1, modelo: 'Golf', fabricante: 'VW', pais: 'Alemanha', cor: 'Preto', ano: 2020, cavalosDePotencia: 150 }
    assert.equal(houveAlteracao(original, montarCarro(valido)), false)
    assert.equal(houveAlteracao(original, { ...montarCarro(valido), cor: 'Branco' }), true)
})

test('filtros: exige ao menos um preenchido', () => {
    assert.ok(validarFiltros({ modelo: '', fabricante: ' ', pais: '' }))
    assert.equal(validarFiltros({ modelo: 'golf', fabricante: '', pais: '' }), null)
})

import { validarLogin } from './validation.js'

test('login: exige e-mail válido e senha', () => {
    assert.deepEqual(validarLogin({ email: 'wile@acme.com', senha: 'x' }), {})
    assert.ok(validarLogin({ email: '', senha: 'x' }).email)
    assert.ok(validarLogin({ email: 'sem-arroba', senha: 'x' }).email)
    assert.ok(validarLogin({ email: 'a@b.com', senha: '' }).senha)
})
