# Às Ordens — aplicativo mobile

Aplicativo de chamados feito com HTML, CSS, JavaScript, Vite e Capacitor. Pode ser testado no navegador ou instalado em um emulador Android.

## Preparar as APIs e a conta

Na raiz do projeto, configure a chave de integração e siga a seção [Preparar a demonstração](../README.md#preparar-a-demonstração). Suba os serviços com `docker compose up -d --build`.

Entre no app com uma conta web do perfil **Usuário**. As contas de demonstração **Administrador** e **Agente** são usadas no painel para atender os chamados. Consulte o [guia da API mobile](../backend-mobile/README.md) para o cadastro local e para a configuração de banco e JWT.

## Rodar no Android Studio

Use Node.js com npm e o Android Studio com o SDK 36. A configuração Android declara suporte a partir do Android 7 (API 24). Para testar no emulador, crie um dispositivo com a API 36.

No PowerShell, a partir da raiz:

```powershell
cd frontend-mobile
npm ci
$env:VITE_MOBILE_API_URL = "http://10.0.2.2:8081"
npm run build
npx cap sync android
npx cap open android
```

1. No Android Studio, aguarde o Gradle Sync.
2. Em **Tools → Device Manager**, crie ou inicie um emulador.
3. Selecione o dispositivo e clique em **Run**.

O endereço `10.0.2.2` faz o emulador acessar a API publicada no computador. Se `npx cap open android` falhar, abra a pasta `frontend-mobile/android` no Android Studio.

A URL da API é aplicada durante o build. Sempre que alterar o app ou a URL, rode `npm run build` e `npx cap sync android` antes de executar no Android Studio. Em um celular físico na mesma rede Wi-Fi, use o IP do computador no lugar de `10.0.2.2`, por exemplo `http://192.168.1.10:8081`.

## Rodar no navegador

Na pasta `frontend-mobile`, execute:

```bash
npm ci
npm run dev -- --port 5174
```

Abra `http://localhost:5174`. Nesse modo, o Vite encaminha `/api` para `http://127.0.0.1:8081`. Para alterar o destino, defina `MOBILE_API_PROXY_TARGET` em `frontend-mobile/.env.local`. No Android, a variável usada é `VITE_MOBILE_API_URL`.

## Fluxo no app

- Em **Abrir chamado**, selecione uma categoria do painel e, se quiser, uma equipe ativa. Após enviar o chamado e as fotos, o app abre os detalhes.
- Em **Meus chamados**, a lista agrupa os chamados em **Em andamento**, **Aberto**, **Resolvido** e **Finalizado**, nessa ordem. Os mais recentes ficam primeiro dentro de cada grupo.
- Nos detalhes, o chat fica disponível depois que o chamado chega ao painel. Quando um atendente entra, o solicitante recebe um aviso dentro do app enquanto ele está aberto.
- Quando o atendente marca o chamado como resolvido no web, o app exibe a avaliação com nota de 1 a 5 e comentário opcional. Quando o web fecha o chamado, o app exibe **Chamado Finalizado!**.

O [roteiro integrado](../README.md#testar-o-atendimento) mostra como conferir essas ações entre o app e o painel.
