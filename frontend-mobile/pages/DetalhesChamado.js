
import {
  listarAnexos,
  baixarAnexo,
  listarHistorico,
  listarMensagens,
  enviarMensagem,
  consultarSituacao,
  avaliarChamado
} from '../src/api.js'

import './styles/DetalhesChamado.css'

export function renderDetalhesChamado(chamado, onVoltar) {

  const urlsFotos = []
  let telaAtiva = true

  document.querySelector('#app').innerHTML = `
    <main class="detalhes-page">

      <header class="detalhes-header">
        <button id="voltarDetalhes" type="button">←</button>
        <h1>ÀS ORDENS</h1>
      </header>

      <section class="detalhes-container">

        <h2>Detalhes do chamado</h2>

        <p class="detalhes-subtitulo">
          Acompanhe as informações da sua solicitação.
        </p>

        <article class="detalhes-card">

          <div class="detalhes-topo">
            <span id="detalhesCategoria"></span>
            <span id="detalhesStatus"></span>
          </div>

          <h3 id="detalhesTitulo"></h3>

          <div class="detalhes-informacoes">

            <div>
              <span>Prioridade</span>
              <strong id="detalhesPrioridade"></strong>
            </div>

            <div>
              <span>Data de abertura</span>
              <strong id="detalhesData"></strong>
            </div>

          </div>

          <h4>Descrição do problema</h4>

          <p id="detalhesDescricao"></p>

          <h4>Identificação do chamado</h4>

          <p id="detalhesId"></p>

        </article>

        <div id="chamadoFinalizado" class="chamado-finalizado" role="status" hidden>Chamado Finalizado!</div>

        <section id="avaliacaoChamado" class="detalhes-card chamado-avaliacao" aria-labelledby="tituloAvaliacao" hidden>
          <h3 id="tituloAvaliacao">Avaliar atendimento</h3>
          <form id="formAvaliacao">
            <label for="notaAvaliacao">Nota</label>
            <select id="notaAvaliacao">
              <option value="1">1 de 5</option>
              <option value="2">2 de 5</option>
              <option value="3">3 de 5</option>
              <option value="4">4 de 5</option>
              <option value="5" selected>5 de 5</option>
            </select>
            <label for="comentarioAvaliacao">Comentário (opcional)</label>
            <textarea id="comentarioAvaliacao" rows="3" maxlength="500"></textarea>
            <button type="submit">Enviar avaliação</button>
          </form>
          <p id="avisoAvaliacao" role="status"></p>
          <p id="avaliacaoRegistrada"></p>
        </section>

        <section class="detalhes-card chamado-chat" aria-labelledby="tituloChat">
          <h3 id="tituloChat">Chat com o suporte</h3>
          <div id="mensagensChat" class="chamado-chat-mensagens" role="log" aria-label="Mensagens do chamado"
            tabindex="0"></div>
          <p id="avisoChat" role="status">Carregando conversa…</p>
          <form id="formChat">
            <label for="textoChat">Sua mensagem</label>
            <textarea id="textoChat" rows="2" maxlength="2000" required></textarea>
            <button type="submit" disabled>Enviar mensagem</button>
          </form>
        </section>

        <article class="detalhes-card">

          <div class="detalhes-secao-topo">
            <h3>Fotos anexadas</h3>
            <span id="quantidadeFotos"></span>
          </div>

          <div id="detalhesFotos">
            Carregando fotos...
          </div>

        </article>

        <article class="detalhes-card">

          <h3>Histórico de atendimento</h3>

          <div id="detalhesHistorico">
            Carregando histórico...
          </div>

        </article>

        <button id="voltarLista" type="button">
          VOLTAR PARA MEUS CHAMADOS
        </button>

      </section>

      <dialog id="modalFoto" class="modal-foto">

        <button id="fecharFoto" type="button"
          aria-label="Fechar imagem">
          ×
        </button>

        <img id="fotoAmpliada" alt="Foto ampliada do chamado">

        <p id="nomeFotoAmpliada"></p>

      </dialog>

    </main>
  `

  const statusTexto = {
    ABERTO: 'Aberto',
    EM_ATENDIMENTO: 'Em atendimento',
    AGUARDANDO_USUARIO: 'Aguardando usuário',
    RESOLVIDO: 'Resolvido',
    FECHADO: 'Finalizado'
  }

  const prioridadeTexto = {
    BAIXA: 'Baixa',
    MEDIA: 'Média',
    ALTA: 'Alta',
    CRITICA: 'Crítica'
  }

  const fotosContainer =
    document.querySelector('#detalhesFotos')

  const historicoContainer =
    document.querySelector('#detalhesHistorico')

  const quantidadeFotos =
    document.querySelector('#quantidadeFotos')

  const modal = document.querySelector('#modalFoto')

  const fotoAmpliada =
    document.querySelector('#fotoAmpliada')

  const nomeFotoAmpliada =
    document.querySelector('#nomeFotoAmpliada')

  function preencher(id, valor) {
    document.querySelector(`#${id}`).textContent =
      valor || 'Não informado'
  }

  function formatarData(data, incluirHora = false) {

    if (!data) return 'Sem data'

    const dataConvertida = new Date(data)

    if (Number.isNaN(dataConvertida.getTime())) {
      return 'Data indisponível'
    }

    return incluirHora
      ? dataConvertida.toLocaleString('pt-BR')
      : dataConvertida.toLocaleDateString('pt-BR')
  }

  preencher('detalhesCategoria', chamado.categoria)
  preencher('detalhesTitulo', chamado.titulo)
  preencher('detalhesDescricao', chamado.descricao)
  preencher('detalhesId', chamado.id)

  preencher(
    'detalhesPrioridade',
    prioridadeTexto[chamado.prioridade] || chamado.prioridade
  )

  preencher(
    'detalhesData',
    formatarData(chamado.dataCriacao)
  )

  const status = document.querySelector('#detalhesStatus')
  const finalizado = document.querySelector('#chamadoFinalizado')
  const avaliacao = document.querySelector('#avaliacaoChamado')
  const formAvaliacao = document.querySelector('#formAvaliacao')
  const avisoAvaliacao = document.querySelector('#avisoAvaliacao')
  const avaliacaoRegistrada = document.querySelector('#avaliacaoRegistrada')
  const notaAvaliacao = document.querySelector('#notaAvaliacao')
  const comentarioAvaliacao = document.querySelector('#comentarioAvaliacao')
  const enviarAvaliacao = formAvaliacao.querySelector('button')
  let consultaSituacao = null
  let avaliando = false

  function exibirSituacao(situacao) {
    status.textContent = statusTexto[situacao.status] || situacao.status
    status.className = `status-chamado ${situacao.status.toLowerCase()}`
    finalizado.hidden = situacao.status !== 'FECHADO'
    const nota = situacao.avaliacao
    const podeAvaliar = situacao.sincronizado && situacao.status === 'RESOLVIDO' && !nota
    avaliacao.hidden = !podeAvaliar && !nota
    formAvaliacao.hidden = !podeAvaliar
    avaliacaoRegistrada.textContent = nota
      ? `Avaliação registrada: ${nota.nota} de 5${nota.comentario ? ` · ${nota.comentario}` : ''}`
      : ''
  }

  async function carregarSituacao() {
    if (consultaSituacao || avaliando || document.hidden) return
    const requisicao = consultarSituacao(chamado.id)
    consultaSituacao = requisicao
    try {
      const situacao = await requisicao
      if (telaAtiva && consultaSituacao === requisicao) exibirSituacao(situacao)
    } catch {
      // A próxima atualização tenta novamente.
    } finally {
      if (consultaSituacao === requisicao) consultaSituacao = null
    }
  }

  formAvaliacao.addEventListener('submit', async (evento) => {
    evento.preventDefault()
    if (avaliando || formAvaliacao.hidden) return
    avaliando = true
    consultaSituacao = null
    enviarAvaliacao.disabled = true
    avisoAvaliacao.textContent = ''
    try {
      const situacao = await avaliarChamado(chamado.id, Number(notaAvaliacao.value), comentarioAvaliacao.value.trim())
      if (telaAtiva) exibirSituacao(situacao)
    } catch (erro) {
      if (telaAtiva) {
        avisoAvaliacao.textContent = erro.status === 409
          ? 'A avaliação não está mais disponível.'
          : 'Não foi possível enviar a avaliação. Tente novamente.'
      }
    } finally {
      avaliando = false
      enviarAvaliacao.disabled = false
    }
  })

  exibirSituacao(chamado)

  const prioridade =
    document.querySelector('#detalhesPrioridade')

  prioridade.className = 'prioridade-chamado'

  if (prioridadeTexto[chamado.prioridade]) {
    prioridade.classList.add(
      chamado.prioridade.toLowerCase()
    )
  }

  // Ampliar uma foto
  function abrirFoto(url, nome) {
    fotoAmpliada.src = url
    nomeFotoAmpliada.textContent = nome
    modal.showModal()
  }

  document.querySelector('#fecharFoto')
    .addEventListener('click', () => {
      modal.close()
    })

  modal.addEventListener('click', (event) => {
    if (event.target === modal) {
      modal.close()
    }
  })

  // Carregar fotos do back-end
  async function carregarFotos() {

    try {

      const anexos = await listarAnexos(chamado.id)

      if (!telaAtiva) return

      quantidadeFotos.textContent =
        `${anexos.length} foto(s)`

      if (anexos.length === 0) {
        fotosContainer.textContent =
          'Nenhuma foto anexada a este chamado.'

        return
      }

      fotosContainer.innerHTML = ''
      fotosContainer.classList.add('fotos-grid')

      for (const anexo of anexos) {

        if (!telaAtiva) return

        const item = document.createElement('div')
        item.className = 'anexo-item'

        const nome = document.createElement('p')
        nome.className = 'anexo-nome'
        nome.textContent = anexo.nomeArquivo || 'Imagem'

        try {

          const arquivo = await baixarAnexo(anexo.id)

          if (!telaAtiva) return

          const url = URL.createObjectURL(arquivo)

          urlsFotos.push(url)

          const botao = document.createElement('button')
          botao.type = 'button'
          botao.className = 'anexo-botao'

          const imagem = document.createElement('img')

          imagem.src = url
          imagem.alt = anexo.nomeArquivo || 'Foto do chamado'

          botao.appendChild(imagem)

          botao.addEventListener('click', () => {
            abrirFoto(url, anexo.nomeArquivo || 'Imagem')
          })

          item.appendChild(botao)

        } catch (erro) {

          if (!telaAtiva) return

          const aviso = document.createElement('p')

          aviso.textContent = 'Foto indisponível'
          aviso.className = 'anexo-erro'

          item.appendChild(aviso)
        }

        item.appendChild(nome)
        fotosContainer.appendChild(item)
      }

    } catch (erro) {

      if (!telaAtiva) return

      fotosContainer.textContent =
        `Não foi possível carregar as fotos. ${erro.message}`
    }
  }

  // Carregar histórico do back-end
  async function carregarHistorico() {

    try {

      const historico = await listarHistorico(chamado.id)

      if (!telaAtiva) return

      if (historico.length === 0) {

        historicoContainer.textContent =
          'Nenhuma atualização registrada até o momento.'

        return
      }

      historico.sort((a, b) =>
        new Date(a.dataAlteracoes) -
        new Date(b.dataAlteracoes)
      )

      historicoContainer.innerHTML = ''

      historicoContainer.classList.add('historico-lista')

      historico.forEach(registro => {

        const item = document.createElement('article')
        item.className = 'historico-item'

        const titulo = document.createElement('strong')

        titulo.textContent =
          statusTexto[registro.novoStatus] ||
          registro.novoStatus ||
          'Atualização do chamado'

        const data = document.createElement('span')

        data.className = 'historico-data'

        data.textContent =
          formatarData(registro.dataAlteracoes, true)

        const descricao = document.createElement('p')

        descricao.textContent =
          registro.descricao || 'Atualização registrada.'

        item.append(titulo, data, descricao)

        if (registro.statusAnterior && registro.novoStatus) {

          const alteracao = document.createElement('span')

          alteracao.className = 'historico-alteracao'

          const anterior =
            statusTexto[registro.statusAnterior] ||
            registro.statusAnterior

          const atual =
            statusTexto[registro.novoStatus] ||
            registro.novoStatus

          alteracao.textContent = `${anterior} → ${atual}`

          item.appendChild(alteracao)
        }

        historicoContainer.appendChild(item)
      })

    } catch (erro) {

      if (!telaAtiva) return

      historicoContainer.textContent =
        `Não foi possível carregar o histórico. ${erro.message}`
    }
  }

  const mensagensChat = document.querySelector('#mensagensChat')
  const avisoChat = document.querySelector('#avisoChat')
  const formChat = document.querySelector('#formChat')
  const textoChat = document.querySelector('#textoChat')
  const enviarChat = formChat.querySelector('button')
  let ultimoId
  let consultando = false
  let enviando = false
  let chatDisponivel = false

  function atualizarBotaoChat() {
    enviarChat.disabled = !chatDisponivel || enviando
  }

  function adicionarMensagem(mensagem) {
    const item = document.createElement('article')
    item.className = mensagem.solicitante ? 'chamado-chat-enviada' : 'chamado-chat-recebida'
    const autor = document.createElement('strong')
    autor.textContent = mensagem.solicitante ? 'Você' : mensagem.autor
    const texto = document.createElement('p')
    texto.textContent = mensagem.texto
    const data = document.createElement('small')
    data.textContent = formatarData(mensagem.enviadoEm, true)
    item.append(autor, texto, data)
    mensagensChat.append(item)
    ultimoId = mensagem.id
  }

  async function carregarChat() {
    if (consultando || enviando || document.hidden) return
    consultando = true
    try {
      const mensagens = await listarMensagens(chamado.id)
      if (!telaAtiva || enviando) return
      const noFim = mensagensChat.scrollHeight - mensagensChat.scrollTop - mensagensChat.clientHeight < 40
      for (const mensagem of mensagens) {
        if (ultimoId === undefined || mensagem.id > ultimoId) adicionarMensagem(mensagem)
      }
      if (noFim) mensagensChat.scrollTop = mensagensChat.scrollHeight
      chatDisponivel = true
      avisoChat.textContent = ultimoId === undefined ? 'Nenhuma mensagem ainda.' : ''
    } catch (erro) {
      if (!telaAtiva || enviando) return
      chatDisponivel = false
      avisoChat.textContent = erro.status === 409
        ? 'O chat ficará disponível quando o chamado chegar ao painel web.'
        : 'Não foi possível carregar a conversa. Tentando novamente…'
    } finally {
      consultando = false
      atualizarBotaoChat()
    }
  }

  formChat.addEventListener('submit', async (evento) => {
    evento.preventDefault()
    const texto = textoChat.value.trim()
    if (!chatDisponivel || enviando || !texto) return
    enviando = true
    textoChat.readOnly = true
    atualizarBotaoChat()
    try {
      await enviarMensagem(chamado.id, texto)
      if (telaAtiva) textoChat.value = ''
    } catch {
      if (telaAtiva) avisoChat.textContent = 'Não foi possível confirmar o envio. Confira a conversa antes de tentar novamente.'
      return
    } finally {
      enviando = false
      textoChat.readOnly = false
      atualizarBotaoChat()
    }
    if (telaAtiva) await carregarChat()
  })

  const atualizacaoAtendimento = setInterval(() => {
    carregarChat()
    carregarSituacao()
  }, 3000)

  // Voltar e liberar as imagens da memória
  function sairDosDetalhes() {

    telaAtiva = false
    clearInterval(atualizacaoAtendimento)

    if (modal.open) {
      modal.close()
    }

    urlsFotos.forEach(url => {
      URL.revokeObjectURL(url)
    })

    onVoltar()
  }

  document.querySelector('#voltarDetalhes')
    .addEventListener('click', sairDosDetalhes)

  document.querySelector('#voltarLista')
    .addEventListener('click', sairDosDetalhes)

  carregarFotos()
  carregarHistorico()
  carregarChat()
  carregarSituacao()
}
