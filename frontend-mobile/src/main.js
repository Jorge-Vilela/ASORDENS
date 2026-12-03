
import './style.css'
import { renderLogin } from '../pages/Login.js'
import { renderHomePage } from '../pages/HomePage.js'
import { renderAbrirChamado } from '../pages/AbrirChamado.js'
import { renderVerChamados } from '../pages/VerChamados.js'
import { renderDetalhesChamado } from '../pages/DetalhesChamado.js'
import { acompanharEntradas } from './notificacoes.js'

let pararNotificacoes

function iniciarApp() {
  const token = sessionStorage.getItem('token')
  const nome = sessionStorage.getItem('nome')
  const tipoUsuario = sessionStorage.getItem('tipoUsuario')

  if (token && nome) {
    abrirHome({ nome, tipoUsuario })
    pararNotificacoes = acompanharEntradas()
  } else {
    abrirLogin()
  }
}

function abrirLogin() {
  renderLogin((dados) => {
    sessionStorage.setItem('token', dados.token)
    sessionStorage.setItem('nome', dados.nome)
    sessionStorage.setItem('tipoUsuario', dados.tipoUsuario)

    abrirHome(dados)
    pararNotificacoes = acompanharEntradas()
  })
}

function abrirHome(usuario) {
  renderHomePage(
    usuario,
    sairDaConta,
    () => abrirTelaChamado(usuario),
    () => abrirTelaVerChamados(usuario)
  )
}

function abrirTelaChamado(usuario) {
  renderAbrirChamado(
    () => abrirHome(usuario),
    (chamado) => abrirTelaDetalhes(usuario, chamado)
  )
}

function abrirTelaVerChamados(usuario, filtro = '') {
  renderVerChamados(
    () => abrirHome(usuario),
    (chamado) => abrirTelaDetalhes(usuario, chamado, filtro),
    filtro
  )
}

function abrirTelaDetalhes(usuario, chamado, filtro = '') {
  renderDetalhesChamado(
    chamado,
    () => abrirTelaVerChamados(usuario, filtro)
  )
  window.scrollTo(0, 0)
}

function sairDaConta() {
  pararNotificacoes?.()
  pararNotificacoes = undefined
  sessionStorage.removeItem('token')
  sessionStorage.removeItem('nome')
  sessionStorage.removeItem('tipoUsuario')

  abrirLogin()
}

iniciarApp()
