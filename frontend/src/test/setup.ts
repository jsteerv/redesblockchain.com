import { cleanup } from '@testing-library/react'
import { afterEach, beforeEach, vi } from 'vitest'

// La cookie del token CSRF la pone el servidor; aqui basta con una de prueba.
beforeEach(() => {
  document.cookie = 'XSRF-TOKEN=token-de-prueba'
})

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
  vi.restoreAllMocks()
  document.cookie = 'XSRF-TOKEN=; max-age=0'
})
