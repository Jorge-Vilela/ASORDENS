
import {
  listarAnexos,
  baixarAnexo,
  listarHistorico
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
    FECHADO: 'Fechado'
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
    'detalhesStatus',
    statusTexto[chamado.status] || chamado.status
  )

  preencher(
    'detalhesPrioridade',
    prioridadeTexto[chamado.prioridade] || chamado.prioridade
  )

  preencher(
    'detalhesData',
    formatarData(chamado.dataCriacao)
  )

  const status = document.querySelector('#detalhesStatus')

  status.className = 'status-chamado'

  if (statusTexto[chamado.status]) {
    status.classList.add(chamado.status.toLowerCase())
  }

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

  // Voltar e liberar as imagens da memória
  function sairDosDetalhes() {

    telaAtiva = false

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
}
