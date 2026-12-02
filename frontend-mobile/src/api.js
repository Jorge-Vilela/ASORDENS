
import { Capacitor } from '@capacitor/core'

const API_URL = Capacitor.isNativePlatform()
  ? (import.meta.env.VITE_MOBILE_API_URL || 'http://127.0.0.1:8081').replace(/\/+$/, '')
  : ''

export async function login(email, senha) {
  const resposta = await fetch(`${API_URL}/api/auth/login`, {
    method: 'POST',

    headers: {
      'Content-Type': 'application/json'
    },

    body: JSON.stringify({
      email,
      senha
    })
  })

  if (!resposta.ok) {
    throw new Error('Não foi possível realizar o login.')
  }

  const dados = await resposta.json()

  if (!dados.token) {
    throw new Error('A API não retornou um token.')
  }

  return dados
}

export async function criarChamado(dados) {
  const token = sessionStorage.getItem('token')

  if (!token) {
    throw new Error('Faça login novamente.')
  }

  const resposta = await fetch(`${API_URL}/api/chamados`, {
    method: 'POST',

    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },

    body: JSON.stringify(dados)
  })

  if (resposta.status === 401 || resposta.status === 403) {
    throw new Error('Sessão inválida ou acesso não autorizado.')
  }

  if (!resposta.ok) {
    throw new Error('Não foi possível abrir o chamado.')
  }

  return await resposta.json()
}

export async function listarChamados() {
  const token = sessionStorage.getItem('token')

  if (!token) {
    throw new Error('Faça login novamente.')
  }

  const resposta = await fetch(`${API_URL}/api/chamados`, {
    method: 'GET',

    headers: {
      'Authorization': `Bearer ${token}`
    }
  })

  if (resposta.status === 401 || resposta.status === 403) {
    throw new Error('Sessão inválida ou acesso não autorizado.')
  }

  if (!resposta.ok) {
    throw new Error('Não foi possível consultar os chamados.')
  }

  return await resposta.json()
}

// Enviar foto para um chamado existente
export async function enviarAnexo(chamadoId, arquivo) {
  const token = sessionStorage.getItem('token')

  if (!token) {
    throw new Error('Faça login novamente.')
  }

  const formData = new FormData()

  formData.append('arquivos', arquivo)

  const resposta = await fetch(
    `${API_URL}/api/chamados/${chamadoId}/anexos`,
    {
      method: 'POST',

      headers: {
        'Authorization': `Bearer ${token}`
      },

      body: formData
    }
  )

  if (resposta.status === 401 || resposta.status === 403) {
    throw new Error('Sessão inválida ou acesso não autorizado.')
  }

  if (resposta.status === 413) {
    throw new Error('A imagem excede o limite de upload do servidor.')
  }

  if (!resposta.ok) {
    throw new Error(`Falha ao enviar a foto (${resposta.status}).`)
  }

  return await resposta.json()
}


async function consultarApi(caminho) {
  const token = sessionStorage.getItem('token')

  if (!token) {
    throw new Error('Faça login novamente.')
  }

  const resposta = await fetch(`${API_URL}${caminho}`, {
    method: 'GET',

    headers: {
      'Authorization': `Bearer ${token}`
    }
  })

  if (resposta.status === 401 || resposta.status === 403) {
    throw new Error('Sessão inválida ou acesso não autorizado.')
  }

  if (!resposta.ok) {
    throw new Error(`Erro na consulta (${resposta.status}).`)
  }

  return resposta
}

// Listar anexos de um chamado
export async function listarAnexos(chamadoId) {
  const resposta = await consultarApi(
    `/api/chamados/${chamadoId}/anexos`
  )

  return await resposta.json()
}

// Recuperar uma imagem
export async function baixarAnexo(anexoId) {
  const resposta = await consultarApi(
    `/api/chamados/anexos/${anexoId}/download`
  )

  return await resposta.blob()
}

// Consultar histórico
export async function listarHistorico(chamadoId) {
  const resposta = await consultarApi(
    `/api/chamados/${chamadoId}/historico`
  )

  return await resposta.json()
}
