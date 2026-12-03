# Parte A - Defeitos e correções

D1 - Acesso a entrega de outro atendente pelo id (item 1)
Onde: EntregaService (buscarPorId, alterar, remover) e EntregaController.alterarStatus.
Problema: nenhum método confere o dono. Logada como Ana, dá para ler, alterar, apagar e mudar o status das entregas do Bruno só trocando o id na URL.
Correção: criar no service um método buscarComPermissao, usado por todas as operações por id. Ele devolve 404 se a entrega não existe e 403 se o usuário não é o dono nem ADMIN.

D2 - Validações só no frontend (item 2)
Onde: model Entrega.
Problema: só a descrição era obrigatória. A API aceitava destino vazio, peso negativo ou acima de 30 kg e frete zero.
Correção: colocar Bean Validation na entidade: destino obrigatório, peso obrigatório entre 0 e 30, frete obrigatório e maior que zero. O @Valid do controller já devolve 400 com a mensagem.

D3 - Status aceito pelo corpo (item 2)
Onde: EntregaService.inserir e alterar.
Problema: dava para criar uma entrega já como ENTREGUE ou pular de PENDENTE para ENTREGUE pelo PUT.
Correção: no inserir, o status é sempre PENDENTE. No alterar, o status não é copiado; ele só muda pelo PATCH de status.

D4 - Entrega ENTREGUE pode ser alterada e excluída (item 2)
Onde: EntregaService.alterar e remover.
Problema: a tela esconde os botões, mas a API aceitava alterar e apagar uma entrega já finalizada.
Correção: um método validarNaoEntregue que lança erro 400 com mensagem, chamado no alterar e no remover.

D5 - Dono da entrega vindo do corpo (item 3)
Onde: EntregaService.inserir.
Problema: mandando usuario.id no corpo, a Ana criava uma entrega no nome do Bruno.
Correção: ignorar o usuario do corpo e usar sempre o usuário logado. O UsuarioRepository sai do service.

D6 - Id no corpo do POST sobrescreve outra entrega (item 3)
Onde: EntregaService.inserir.
Problema: mandando um id existente no POST, o save atualizava aquela entrega, mesmo de outro usuário.
Correção: zerar o id antes de salvar.

D7 - Rota /entrega/todas sem exigir ADMIN (item 4)
Onde: EntregaController.listarTodas.
Problema: qualquer atendente via as entregas de todos.
Correção: exigir o perfil ADMIN com @PreAuthorize("hasAuthority('ADMIN')") ou na configuração de segurança. Usar hasAuthority e não hasRole, porque a autoridade é gravada como ADMIN, sem o prefixo ROLE\_.

D8 - Rotas /usuario e /perfil abertas (item 4)
Onde: ConfiguracaoSeguranca.securityFilterChain.
Problema: estavam com permitAll. Sem login dava para listar usuários, apagar usuários e até criar um ADMIN.
Correção: exigir o perfil ADMIN para /usuario, /perfil e /entrega/todas. Sem token passa a dar 401 e com token de atendente, 403.

D9 - Regra de negócio no controller (item 5)
Onde: EntregaController.alterarStatus.
Problema: o controller usava o repository direto e fazia a validação do fluxo de status, devolvendo 400 sem mensagem e sem checar o dono.
Correção: mover a lógica para EntregaService.alterarStatus, com checagem de dono e mensagem de erro. O controller só chama o service, e o EntregaRepository sai do controller.

D10 - Segredo do JWT fraco e fixo no código (item 6)
Onde: application.properties e JwtService.
Problema: o segredo era um texto previsível dentro do projeto. Quem souber o segredo gera um token falso de ADMIN.
Correção: ler o segredo da variável de ambiente JWT_SECRET, com um valor aleatório em Base64 (openssl rand -base64 64), decodificado no JwtService.

D11 - Access token de 7 dias (item 6)
Onde: application.properties.
Problema: o access token não pode ser revogado. Se vazar, vale por uma semana.
Correção: reduzir para 15 minutos. O refresh continua com 7 dias e o front já renova sozinho.

D12 - Cookie do refresh token inseguro (item 6)
Onde: AutenticacaoController.adicionarCookieRefreshToken.
Problema: sem HttpOnly, qualquer JavaScript da página lê o refresh token. Sem Secure, ele trafega em conexão aberta.
Correção: HttpOnly true, Secure true e SameSite Strict. Funciona em localhost.

D13 - Códigos HTTP errados (item 7)
Onde: GlobalExceptionHandler.
Problema: toda RuntimeException virava 404. Senha errada, falta de permissão, enum inválido e JSON mal formado voltavam 404.
Correção: criar NaoEncontradoException (404) e RegraNegocioException (400), e um handler para cada caso: 404 para não encontrado, 400 para regra de negócio, parâmetro inválido e JSON mal formado, 401 para email ou senha errados e 403 para acesso negado. Remover o handler genérico de RuntimeException.

Backend, em backend/src/main/java/com/ifpr/backend/

controller/AutenticacaoController.java (A)
controller/EntregaController.java (A)
controller/OcorrenciaController.java (B, novo)
exception/GlobalExceptionHandler.java (A)
exception/NaoEncontradoException.java (A, novo)
exception/RegraNegocioException.java (A, novo)
model/Entrega.java (A e B)
model/Ocorrencia.java (B, novo)
model/TipoOcorrencia.java (B, novo)
repository/OcorrenciaRepository.java (B, novo)
security/ConfiguracaoSeguranca.java (A)
security/JwtService.java (A)
service/EntregaService.java (A e B)
service/OcorrenciaService.java (B, novo)
service/UsuarioService.java (A)

E também backend/src/main/resources/application.properties (A)

Frontend, em frontend/src/

components/DialogOcorrencias/DialogOcorrencias.jsx (B, novo)
components/DialogOcorrencias/DialogOcorrencias.css (B, novo)
pages/Entregas/Entregas.jsx (B)
services/OcorrenciaService.js (B, novo)
utils/formatadores.js (B)
