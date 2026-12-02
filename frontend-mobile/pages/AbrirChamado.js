
import { criarChamado, enviarAnexo } from '../src/api.js'
import './styles/AbrirChamado.css'

export function renderAbrirChamado(onVoltar) {

  let fotos = []
  let chamadoId = null

  document.querySelector('#app').innerHTML = `
    <main class="chamado-page">

      <header class="chamado-header">
        <button id="voltar" type="button">←</button>
        <h1>ÀS ORDENS</h1>
      </header>

      <section class="chamado-container">

        <h2>Abrir chamado</h2>

        <p class="chamado-subtitulo">
          Informe os dados da sua solicitação.
        </p>

        <form id="formChamado">

          <label for="titulo">Título do chamado</label>

          <input
            id="titulo"
            type="text"
            maxlength="100"
            placeholder="Informe o problema"
            required
          />

          <label for="categoria">Categoria</label>

          <select id="categoria" required>
            <option value="">Selecione uma categoria</option>
            <option value="Informática">Informática</option>
            <option value="Manutenção">Manutenção</option>
            <option value="Infraestrutura">Infraestrutura</option>
            <option value="Outros">Outros</option>
          </select>

          <label for="prioridade">Prioridade</label>

          <select id="prioridade" required>
            <option value="">Selecione a prioridade</option>
            <option value="BAIXA">Baixa</option>
            <option value="MEDIA">Média</option>
            <option value="ALTA">Alta</option>
            <option value="CRITICA">Crítica</option>
          </select>

          <label for="descricao">Descrição</label>

          <textarea
            id="descricao"
            rows="6"
            placeholder="Descreva detalhadamente o problema..."
            required
          ></textarea>

          <section class="anexos-section">

            <div class="anexos-titulo">
              <strong>Anexar fotos</strong>
              <span>Opcional</span>
            </div>

            <div class="anexos-acoes">

              <button id="tirarFoto" type="button">
                <svg width="28" height="28" viewBox="0 0 24 24"
                  fill="none" stroke="currentColor"
                  stroke-width="1.7" stroke-linejoin="round">
                  <path d="M14 4H10L8 7H4a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-4z"/>
                  <circle cx="12" cy="13" r="4"/>
                </svg>
                Tirar foto
              </button>

              <button id="abrirGaleria" type="button">
                <svg width="28" height="28" viewBox="0 0 24 24"
                  fill="none" stroke="currentColor"
                  stroke-width="1.7" stroke-linejoin="round">
                  <rect x="3" y="3" width="18" height="18" rx="3"/>
                  <circle cx="8.5" cy="8.5" r="1.5"/>
                  <path d="m21 15-5-5L5 21"/>
                </svg>
                Galeria
              </button>

            </div>

            <input
              id="inputCamera"
              type="file"
              accept="image/*"
              capture="environment"
              hidden
            />

            <input
              id="inputGaleria"
              type="file"
              accept="image/jpeg,image/png,image/webp"
              multiple
              hidden
            />

            <div id="previewFotos" class="preview-fotos"></div>

            <p class="anexos-info">
              JPG, PNG ou WEBP. Até 5 MB por foto.
            </p>

          </section>

          <button id="enviarChamado" type="submit">
            ENVIAR CHAMADO
          </button>

          <p id="mensagemChamado" role="status"></p>

        </form>
      </section>
    </main>
  `

  const formulario = document.querySelector('#formChamado')
  const mensagem = document.querySelector('#mensagemChamado')
  const botao = document.querySelector('#enviarChamado')
  const voltar = document.querySelector('#voltar')

  const inputCamera = document.querySelector('#inputCamera')
  const inputGaleria = document.querySelector('#inputGaleria')
  const preview = document.querySelector('#previewFotos')

  const botaoCamera = document.querySelector('#tirarFoto')
  const botaoGaleria = document.querySelector('#abrirGaleria')

  const campos = [
    document.querySelector('#titulo'),
    document.querySelector('#categoria'),
    document.querySelector('#prioridade'),
    document.querySelector('#descricao')
  ]

  voltar.addEventListener('click', () => {
    limparFotos()
    onVoltar()
  })

  botaoCamera.addEventListener('click', () => {
    inputCamera.click()
  })

  botaoGaleria.addEventListener('click', () => {
    inputGaleria.click()
  })

  inputCamera.addEventListener('change', (event) => {
    adicionarFotos(event.target.files)
    inputCamera.value = ''
  })

  inputGaleria.addEventListener('change', (event) => {
    adicionarFotos(event.target.files)
    inputGaleria.value = ''
  })

  function adicionarFotos(arquivos) {

    const tiposPermitidos = [
      'image/jpeg',
      'image/png',
      'image/webp'
    ]

    mensagem.textContent = ''

    for (const arquivo of arquivos) {

      if (!tiposPermitidos.includes(arquivo.type)) {
        mensagem.textContent =
          'Selecione apenas imagens JPG, PNG ou WEBP.'

        mensagem.style.color = '#f87171'
        continue
      }

      if (arquivo.size === 0 || arquivo.size > 5 * 1024 * 1024) {
        mensagem.textContent =
          'A foto deve ter entre 1 byte e 5 MB.'

        mensagem.style.color = '#f87171'
        continue
      }

      const duplicada = fotos.some(foto =>
        foto.arquivo.name === arquivo.name &&
        foto.arquivo.size === arquivo.size &&
        foto.arquivo.lastModified === arquivo.lastModified
      )

      if (duplicada) continue

      fotos.push({
        arquivo,
        url: URL.createObjectURL(arquivo)
      })
    }

    atualizarPreview()
  }

  function atualizarPreview() {

    preview.innerHTML = ''

    if (fotos.length === 0) {
      preview.innerHTML = `
        <p class="sem-fotos">
          Nenhuma foto selecionada
        </p>
      `
      return
    }

    fotos.forEach((foto, index) => {

      const item = document.createElement('div')
      item.className = 'foto-item'

      const imagem = document.createElement('img')
      imagem.src = foto.url
      imagem.alt = `Foto ${index + 1} do chamado`

      const remover = document.createElement('button')
      remover.type = 'button'
      remover.className = 'remover-foto'
      remover.textContent = '×'

      remover.setAttribute(
        'aria-label',
        `Remover foto ${index + 1}`
      )

      remover.addEventListener('click', () => {
        URL.revokeObjectURL(foto.url)
        fotos.splice(index, 1)
        atualizarPreview()
      })

      item.append(imagem, remover)
      preview.appendChild(item)
    })
  }

  function limparFotos() {
    fotos.forEach(foto => {
      URL.revokeObjectURL(foto.url)
    })

    fotos = []
    atualizarPreview()
  }

  function bloquearEnvio(bloquear) {

    botao.disabled = bloquear
    voltar.disabled = bloquear
    botaoCamera.disabled = bloquear
    botaoGaleria.disabled = bloquear

    preview.querySelectorAll('button').forEach(elemento => {
      elemento.disabled = bloquear
    })

    campos.forEach(campo => {
      campo.disabled = bloquear || chamadoId !== null
    })
  }

  atualizarPreview()

  formulario.addEventListener('submit', async (event) => {

    event.preventDefault()

    const dados = {
      titulo: document.querySelector('#titulo').value.trim(),
      categoria: document.querySelector('#categoria').value,
      prioridade: document.querySelector('#prioridade').value,
      descricao: document.querySelector('#descricao').value.trim()
    }

    if (!chamadoId && (
      !dados.titulo ||
      !dados.categoria ||
      !dados.prioridade ||
      !dados.descricao
    )) {
      mensagem.textContent = 'Preencha todos os campos.'
      mensagem.style.color = '#f87171'
      return
    }

    bloquearEnvio(true)

    botao.textContent = 'ENVIANDO...'
    mensagem.textContent = ''

    try {

      // Cria o chamado apenas uma vez
      if (!chamadoId) {

        const chamado = await criarChamado(dados)

        if (!chamado.id) {
          botao.textContent = 'VERIFIQUE O CHAMADO'

          mensagem.textContent =
            'A API não retornou o ID. Volte e confira seus chamados.'

          mensagem.style.color = '#f87171'

          bloquearEnvio(false)
          botao.disabled = true
          return
        }

        chamadoId = chamado.id
      }

      // Envia as fotos individualmente
      const totalFotos = fotos.length
      let enviadas = 0

      while (fotos.length > 0) {

        botao.textContent =
          `ENVIANDO FOTO ${enviadas + 1}/${totalFotos}...`

        const foto = fotos[0]

        await enviarAnexo(chamadoId, foto.arquivo)

        URL.revokeObjectURL(foto.url)

        fotos.shift()
        enviadas++

        atualizarPreview()
        bloquearEnvio(true)
      }

      mensagem.textContent = 'Chamado aberto com sucesso!'
      mensagem.style.color = '#4ade80'

      formulario.reset()
      limparFotos()

      chamadoId = null

    } catch (erro) {

      if (chamadoId) {

        mensagem.textContent =
          'Chamado criado, mas existem fotos com envio não confirmado. ' +
          erro.message

      } else {

        mensagem.textContent = erro.message
      }

      mensagem.style.color = '#f87171'

    } finally {

      if (botao.textContent !== 'VERIFIQUE O CHAMADO') {

        bloquearEnvio(false)

        botao.textContent = chamadoId
          ? 'TENTAR ENVIAR FOTOS NOVAMENTE'
          : 'ENVIAR CHAMADO'
      }
    }
  })
}
