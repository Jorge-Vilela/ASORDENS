import { listarChamados } from './api.js'

export function acompanharEntradas() {
  const avisos = document.createElement('aside')
  avisos.className = 'avisos-atendimento'
  avisos.setAttribute('aria-label', 'Notificações de atendimento')
  avisos.setAttribute('aria-live', 'polite')
  document.body.append(avisos)

  let consultando = false

  function mostrarAviso(chamado, entrada) {
    const chave = `entrada-atendente:${chamado.id}`
    if (localStorage.getItem(chave) === entrada.data) return
    localStorage.setItem(chave, entrada.data)

    const aviso = document.createElement('article')
    aviso.className = 'aviso-atendimento'
    const titulo = document.createElement('strong')
    titulo.textContent = 'Atendente entrou no chamado'
    const texto = document.createElement('p')
    texto.textContent = `${entrada.nome} entrou em “${chamado.titulo}”.`
    const fechar = document.createElement('button')
    fechar.type = 'button'
    fechar.textContent = 'Dispensar'
    fechar.addEventListener('click', () => aviso.remove())
    aviso.append(titulo, texto, fechar)
    avisos.prepend(aviso)
  }

  async function consultar() {
    if (consultando || document.hidden) return
    consultando = true
    try {
      const chamados = await listarChamados()
      if (!avisos.isConnected) return
      for (const chamado of chamados) {
        if (chamado.entradaAtendente) mostrarAviso(chamado, chamado.entradaAtendente)
      }
    } catch {
      // A próxima consulta tenta novamente.
    } finally {
      consultando = false
    }
  }

  const timer = setInterval(consultar, 5000)
  consultar()
  return () => {
    clearInterval(timer)
    avisos.remove()
  }
}
