import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Route } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import Login from '../pages/Login'
import { simularApi, type RespuestaSimulada, type Ruta } from './fetchSimulado'
import { renderApp, USUARIO } from './sesion'

const RUTAS = <Route path="/login" element={<Login />} />

describe('Login', () => {
  /** Rutas con una sesión que empieza cerrada y solo se abre si el login responde bien. */
  function rutasConLogin(estadoLogin: { abierta: boolean; respuesta: RespuestaSimulada }): Ruta[] {
    return [
      {
        metodo: 'GET',
        url: '/api/v1/auth/csrf',
        responder: { body: { headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'token-de-prueba' } },
      },
      {
        metodo: 'GET',
        url: '/api/v1/auth/me',
        responder: () =>
          estadoLogin.abierta
            ? { body: USUARIO }
            : { status: 401, body: { code: 'UNAUTHORIZED', detail: 'No autenticado' } },
      },
      {
        metodo: 'POST',
        url: '/api/v1/auth/login',
        responder: () => {
          estadoLogin.abierta = estadoLogin.respuesta.status === undefined
          return estadoLogin.respuesta
        },
      },
    ]
  }

  it('envía las credenciales como formulario y entra al panel', async () => {
    const estado = { abierta: false, respuesta: {} }
    const { llamadas } = simularApi(rutasConLogin(estado))
    const user = userEvent.setup()
    renderApp('/login', RUTAS)

    await user.clear(screen.getByLabelText('Correo'))
    await user.type(screen.getByLabelText('Correo'), 'editor@pruebas.local')
    await user.type(screen.getByLabelText('Contraseña'), 'secreta')
    await user.click(screen.getByRole('button', { name: 'Entrar' }))

    await screen.findByText('Panel de prueba')
    const login = llamadas.find((llamada) => llamada.metodo === 'POST')
    expect(login?.url).toBe('/api/v1/auth/login')
    expect(String(login?.cuerpo)).toBe('username=editor%40pruebas.local&password=secreta')
    expect(login?.cabeceras['content-type']).toContain('application/x-www-form-urlencoded')
    expect(login?.cabeceras['x-xsrf-token']).toBe('token-de-prueba')
  })

  it('muestra el error del servidor cuando las credenciales no valen', async () => {
    const estado = {
      abierta: false,
      respuesta: {
        status: 401,
        body: { code: 'CREDENCIALES_INVALIDAS', detail: 'El correo o la contraseña no son correctos.' },
      },
    }
    simularApi(rutasConLogin(estado))
    const user = userEvent.setup()
    renderApp('/login', RUTAS)

    await user.clear(screen.getByLabelText('Correo'))
    await user.type(screen.getByLabelText('Correo'), 'editor@pruebas.local')
    await user.type(screen.getByLabelText('Contraseña'), 'incorrecta')
    await user.click(screen.getByRole('button', { name: 'Entrar' }))

    expect((await screen.findByRole('alert')).textContent).toBe(
      'El correo o la contraseña no son correctos.',
    )
    // Sigue en el login: no ha navegado.
    expect(screen.getByRole('button', { name: 'Entrar' })).toBeTruthy()
  })

  it('avisa cuando se supera el límite de intentos', async () => {
    const estado = {
      abierta: false,
      respuesta: {
        status: 429,
        body: { code: 'RATE_LIMITED', detail: 'Se ha superado el limite de intentos de inicio de sesion.' },
      },
    }
    simularApi(rutasConLogin(estado))
    const user = userEvent.setup()
    renderApp('/login', RUTAS)

    await user.clear(screen.getByLabelText('Correo'))
    await user.type(screen.getByLabelText('Correo'), 'editor@pruebas.local')
    await user.type(screen.getByLabelText('Contraseña'), 'secreta')
    await user.click(screen.getByRole('button', { name: 'Entrar' }))

    expect((await screen.findByRole('alert')).textContent).toContain('limite de intentos')
  })

  it('rellena el correo del ADMIN por defecto', async () => {
    simularApi(rutasConLogin({ abierta: false, respuesta: {} }))
    renderApp('/login', RUTAS)
    await screen.findByRole('button', { name: 'Entrar' })

    expect((screen.getByLabelText('Correo') as HTMLInputElement).value).toBe('admin@redesblockchain.com')
    expect((screen.getByLabelText('Contraseña') as HTMLInputElement).value).toBe('')
  })

  it('no muestra el formulario si ya hay sesión', async () => {
    simularApi([
      {
        metodo: 'GET',
        url: '/api/v1/auth/csrf',
        responder: { body: { headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 't' } },
      },
      { metodo: 'GET', url: '/api/v1/auth/me', responder: { body: USUARIO } },
    ])
    renderApp('/login', RUTAS)

    await screen.findByText('Panel de prueba')
    expect(screen.queryByLabelText('Correo')).toBeNull()
  })
})
