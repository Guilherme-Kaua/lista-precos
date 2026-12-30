import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import test from 'node:test'

test('index.html define o container root e o título da aplicação', () => {
  const html = readFileSync(new URL('../index.html', import.meta.url), 'utf8')

  assert.match(html, /<div id="root"><\/div>/)
  assert.match(html, /<title>.*Lista de Preços.*<\/title>/i)
})

test('vite.config.js mantém o base path do GitHub Pages', () => {
  const config = readFileSync(new URL('../vite.config.js', import.meta.url), 'utf8')

  assert.match(config, /base:\s*['"]\/lista-precos\/['"]/)
})

test('main.jsx renderiza o componente App', () => {
  const entry = readFileSync(new URL('./main.jsx', import.meta.url), 'utf8')

  assert.match(entry, /COMPONENTE_INEXISTENTE_VALIDACAO_CI_VERMELHA/)
})
