import assert from 'node:assert/strict'
import { existsSync, readFileSync } from 'node:fs'
import test from 'node:test'

test('index.html define o container root, título e não inclui Google Analytics nem logo.png quebrado', () => {
  const html = readFileSync(new URL('../index.html', import.meta.url), 'utf8')

  assert.match(html, /<div id="root"><\/div>/)
  assert.match(html, /<title>.*Lista de Preços.*<\/title>/i)
  assert.doesNotMatch(html, /googletagmanager|gtag|G-FMNMS43J87/i)
  assert.doesNotMatch(html, /logo\.png/i)
  assert.ok(existsSync(new URL('../public/favicon.ico', import.meta.url)))
})

test('vite.config.js mantém o base path do GitHub Pages', () => {
  const config = readFileSync(new URL('../vite.config.js', import.meta.url), 'utf8')

  assert.match(config, /base:\s*['"]\/lista-precos\/['"]/)
})

test('site.webmanifest define nome, tema escuro da loja e ícones existentes', () => {
  const manifest = JSON.parse(
    readFileSync(new URL('../public/site.webmanifest', import.meta.url), 'utf8')
  )

  assert.ok(manifest.name && manifest.name.trim().length > 0)
  assert.ok(manifest.short_name && manifest.short_name.trim().length > 0)
  assert.equal(manifest.theme_color, '#1a1209')
  assert.equal(manifest.background_color, '#1a1209')
  for (const icon of manifest.icons) {
    const fileName = icon.src.split('/').pop()
    assert.ok(existsSync(new URL(`../public/${fileName}`, import.meta.url)))
  }
})

test('App.jsx não expõe tabaco/cigarros, corrige título da categoria Todos e remove data fixa', () => {
  const app = readFileSync(new URL('./App.jsx', import.meta.url), 'utf8')

  assert.doesNotMatch(app, /cigarro|tabaco|rothmans|calton|lucky strike|derb azul|free do vermelho/i)
  assert.doesNotMatch(app, /08\/06\/2026/)
  assert.doesNotMatch(app, /Caixa¹/)
  assert.match(app, /selectedCategory\.categoria\s*\?\?\s*selectedCategory\.nome/)
})
