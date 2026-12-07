# SMT Installer

**Central de instalação de módulos ERP \| Java 17 · JavaFX · CI/CD**

> Prova de conceito (PoC) --- versão 0.2.0. Windows x64 homologado funcionalmente em VM; nova identidade visual em validação. Uso interno sujeito à autorização da empresa.

## 1. Visão geral

O SMT Installer centraliza a instalação dos módulos do ERP SMT Systems. A proposta nasceu da necessidade de reduzir etapas manuais do suporte: localizar o servidor, identificar IP/DNS e porta, acessar URLs pelo navegador, instalar o Adobe AIR e baixar individualmente os arquivos `.air`.

A aplicação oferece uma interface única para selecionar módulos, verificar a presença do runtime, instalar a dependência quando necessário e acionar a instalação do módulo escolhido. O processo de compilação, testes e geração de instaladores é automatizado com GitHub Actions.

## 2. Objetivos e escopo

-   Padronizar a implantação dos módulos e reduzir intervenções manuais.
-   Centralizar as URLs em um manifesto de configuração, sem exigir que o operador informe IP e porta a cada download.
-   Distribuir um instalador nativo com runtime Java incorporado.
-   Validar a integridade do Adobe AIR antes de executá-lo.
-   Separar código, interface, configuração, scripts e pipelines.
-   Permitir evolução para gerenciamento de versões e rollback.

Não é uma reimplementação do ERP, não altera bancos de dados de clientes e não substitui a homologação oficial da empresa. A configuração centralizada não elimina a necessidade de conectividade com o servidor.

## 3. Módulos disponíveis

  Módulo        Arquivo
  ------------- -----------------------
  SMT           `smt.air`
  SMT Venda     `smt_venda.air`
  SMT Serviço   `smt_servico.air`
  SMT Caixa     `smt_caixa_venda.air`

## 4. Stack tecnológica

  Tecnologia             Responsabilidade
  ---------------------- --------------------------------
  Java 17                Aplicação e serviços
  JavaFX 17.0.12         Interface gráfica
  FXML e CSS             Layout e identidade visual
  Maven                  Build e dependências
  Jackson 2.18.12        Leitura do manifesto JSON
  JUnit Jupiter 5.11.4   Testes automatizados
  JPackage / JLink       Empacotamento e runtime Java
  WiX Toolset 3.x        Geração de instalador Windows
  PowerShell / Bash      Automação por plataforma
  GitHub Actions         CI e CD
  SHA-256                Verificação de integridade
  Adobe AIR              Runtime legado dos módulos ERP

## 5. Arquitetura da aplicação

``` mermaid
flowchart TD
    U[Operador] --> UI[JavaFX / FXML / CSS]
    UI --> C[InstallerController]
    C --> M[ManifestService]
    C --> P[PlatformService]
    C --> A[AdobeAirService]
    A --> I[IntegrityService]
    A --> S[InstallerService]
    C --> D[DownloadService]
    D --> R[Servidor autorizado de módulos]
    C --> S
    S --> E[Instalador Adobe AIR / módulo ERP]
```

  --------------------------------------------------------------------------------------------
  Componente                          Função
  ----------------------------------- --------------------------------------------------------
  `Launcher`                          Entrada do executável empacotado

  `InstallerApplication`              Inicialização da janela JavaFX

  `InstallerController`               Eventos, estados e tarefas em segundo plano

  `ManifestService`                   Carregamento da configuração JSON

  `PlatformService`                   Detecção de sistema operacional e arquitetura

  `AdobeAirService`                   Detecção, extração e garantia de instalação do runtime

  `IntegrityService`                  Cálculo e comparação SHA-256

  `DownloadService`                   Download HTTP dos módulos

  `InstallerService`                  Execução dos instaladores
  --------------------------------------------------------------------------------------------

### Fluxo operacional Windows

1.  Inicializar a aplicação e carregar o manifesto.
2.  Selecionar um dos quatro módulos.
3.  Verificar a existência dos arquivos do Adobe AIR em Program Files e Program Files (x86).
4.  Se ausente, extrair a dependência incorporada, validar SHA-256 e iniciar a instalação (com interação do usuário quando exigida).
5.  Revalidar a presença do runtime.
6.  Baixar o módulo e acionar seu instalador.
7.  Atualizar o estado da interface e liberar os botões.

As operações demoradas utilizam `Task` do JavaFX. O indicador atual é indeterminado; não representa uma porcentagem real de download. Acionar um instalador não equivale a comprovar automaticamente que o módulo foi instalado.

## 6. Estrutura do repositório

Estrutura de referência após a modularização e a atualização visual:

``` text
smt-installer/
├── .github/workflows/
│   ├── ci.yml
│   └── release.yml
├── scripts/
│   ├── windows/
│   │   ├── package-windows.ps1
│   │   └── modules/
│   │       ├── Architecture.psm1
│   │       ├── Build.psm1
│   │       ├── Configuration.psm1
│   │       ├── Dependencies.psm1
│   │       ├── Integrity.psm1
│   │       ├── Packaging.psm1
│   │       └── Validation.psm1
│   └── unix/
│       ├── package-linux.sh
│       ├── package-macos.sh
│       └── modules/
├── src/
│   ├── main/
│   │   ├── java/org/pdv/smt/
│   │   │   ├── controller/
│   │   │   ├── installer/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── images/
│   │       ├── styles/installer.css
│   │       ├── views/installer.fxml
│   │       ├── installers/windows/AdobeAIRInstaller.exe
│   │       └── manifest.json
│   └── test/
│       ├── java/
│       └── resources/manifest.json
├── .gitattributes
├── .gitignore
├── pom.xml
└── README.md
```

O manifesto real e o executável Adobe AIR são recursos locais ou preparados pelo CD, não arquivos que devem ser adicionados indiscriminadamente ao Git. `target/` e `dist/` são saídas geradas.

## 7. Desenvolvimento local

### Pré-requisitos

JDK 17, Maven 3.9.x, Git e ambiente gráfico para JavaFX. Para empacotamento Windows, também é necessário WiX 3.x com `candle.exe` e `light.exe` acessíveis no PATH. O usuário final não precisa instalar Maven, WiX ou Java separadamente.

``` powershell
java -version
mvn -version
jpackage --version
Get-Command candle.exe, light.exe
```

Prepare o manifesto local autorizado e, para testar a instalação do AIR em máquina sem runtime, obtenha a dependência autorizada em `src/main/resources/installers/windows/AdobeAIRInstaller.exe`.

``` powershell
mvn -B -ntp clean verify
mvn clean javafx:run
```

O JAR esperado é `target/smt-installer.jar`. O profile Maven `windows` foi discutido, mas uma execução registrou que ele não existia; não dependa de `-Pwindows` sem verificar o POM efetivo.

### Manifesto de exemplo (somente testes)

``` json
{
  "baseUrl": "https://example.invalid/instaladores/",
  "modulos": [
    {"nome": "SMT", "arquivo": "smt.air"},
    {"nome": "SMT Venda", "arquivo": "smt_venda.air"},
    {"nome": "SMT Serviço", "arquivo": "smt_servico.air"},
    {"nome": "SMT Caixa", "arquivo": "smt_caixa_venda.air"}
  ]
}
```

A URL é fictícia e não funciona para download. Mantenha um manifesto de teste em `src/test/resources/manifest.json`, compatível com o modelo Java, separado da configuração real. Caso o `.gitignore` ignore todos os arquivos `manifest.json`, inclua uma exceção específica para o manifesto de teste.

## 8. CI --- Integração contínua

Workflow: `.github/workflows/ci.yml`.

Executado em pushes e pull requests para `main`, além de acionamento manual conforme configuração do workflow.

``` mermaid
flowchart TD
    G[Push / Pull Request] --> J[Java: Maven build e JUnit]
    G --> P[PowerShell: sintaxe e PSScriptAnalyzer]
    G --> B[Bash: sintaxe e ShellCheck]
    J --> Q[CI Quality Gate]
    P --> Q
    B --> Q
```

-   Build Java em Ubuntu com JDK 17 e cache Maven.
-   Validação dos scripts PowerShell em Windows.
-   Validação dos scripts Bash em Ubuntu.
-   Quality Gate falha se algum job obrigatório não concluir com sucesso.

Foram observados seis testes aprovados: cinco de integridade e um de manifesto. O manifesto de teste evita dependência de dados corporativos no CI. A proteção de branch exigindo o Quality Gate é recomendada, mas sua ativação não foi confirmada.

## 9. CD --- Empacotamento e distribuição

Workflow: `.github/workflows/release.yml`. O fluxo foi configurado para acionamento manual (`workflow_dispatch`), separado do CI. A matriz de empacotamento utiliza runners nativos por sistema operacional.

### Etapa 1 — Preparação

```mermaid
flowchart TD
    A["Acionamento manual do CD"] --> B["Checkout e JDK 17"]
    B --> C["Preparar e validar<br/>manifesto"]
    C --> D["Obter dependência<br/>privada no Windows"]
    D --> E["Validar integridade<br/>e ferramentas"]
```

### Etapa 2 — Build e empacotamento

```mermaid
flowchart TD
    F["Maven clean verify"] --> G["Preparar JAR<br/>e dependências"]
    G --> H["JPackage"]
```

### Etapa 3 — Distribuição e homologação

```mermaid
flowchart TD
    I["SHA-256 e validação<br/>da distribuição"] --> J["Upload de artefatos"]
    J --> K["Release Quality Gate"]
    K --> L["Homologação manual"]
```

### Configuração privada

  --------------------------------------------------------------------------------------------------------------------
  Item                                Finalidade
  ----------------------------------- --------------------------------------------------------------------------------
  `SMT_MANIFEST_JSON`                 Conteúdo JSON completo do manifesto real, não seu caminho

  Token de dependências               Leitura do repositório privado de dependências; nome conforme workflow efetivo

  Release privada de Adobe AIR        Armazenamento versionado do binário autorizado
  --------------------------------------------------------------------------------------------------------------------

O token fine-grained deve ter acesso ao repositório de dependências e permissão `Contents: Read-only` para baixar releases. Não registrar tokens ou manifesto real nos logs. A release da dependência deve estar publicada, não apenas em rascunho, e a tag e o nome do asset devem corresponder ao workflow. A distribuição do Adobe AIR depende de autorização e licenciamento aplicáveis.

O CD prepara o manifesto real, valida sua sintaxe JSON, obtém a dependência Windows e gera o pacote. A validação de esquema e a inspeção do manifesto dentro do artefato são melhorias recomendadas.

### Formatos de distribuição

  --------------------------------------------------------------------------------------------------------
  Plataforma              Formato                 Situação
  ----------------------- ----------------------- --------------------------------------------------------
  Windows x64             `.exe`                  Fluxo funcional homologado em VM limpa

  Linux x64               `.deb`                  Pacote instalado; runtime AIR e módulos pendentes

  macOS arm64             `.dmg`                  Empacotamento previsto; homologação funcional pendente
  --------------------------------------------------------------------------------------------------------

Os scripts foram evoluídos de app-image compactada para instaladores nativos. A convenção de nomes inclui produto, versão, plataforma e arquitetura, acompanhados de `.sha256`. O download pela interface de Actions pode envolver um ZIP externo do artefato; publicação de assets diretos em GitHub Releases é uma evolução possível.

### Empacotamento local Windows

``` powershell
.\scripts\windows\package-windows.ps1
```

A execução local é útil para diagnóstico, mas a versão de demonstração deve ser obtida do CD, garantindo rastreabilidade do commit e do build.

### Instalação para homologação

1.  Confirmar CI aprovado e executar `Release - SMT Installer` na branch desejada.
2.  Confirmar o commit do run e o Release Quality Gate.
3.  Baixar o artefato Windows x64 e extrair o ZIP externo, quando presente.
4.  Conferir SHA-256 com `Get-FileHash -Algorithm SHA256 <caminho-do-exe>` e o arquivo de checksum.
5.  Restaurar uma VM limpa ou remover a versão anterior e reiniciar se solicitado.
6.  Instalar o EXE, abrir a aplicação e selecionar os módulos.
7.  Registrar o resultado da instalação do AIR e dos quatro módulos.

## 10. Interface e identidade visual

A interface foi migrada de layout programático para FXML, CSS e Controller. O visual utiliza o logo SMT, quatro botões em duas colunas, área de status, indicador de atividade e identificação da plataforma. A alteração preserva a lógica dos serviços.

A personalização do executável Windows utiliza `--icon` no JPackage com um arquivo ICO real, por exemplo `src/main/resources/images/icon-smt.ico`. O ícone da janela JavaFX é configurado separadamente em `stage.getIcons()`. A remoção de `--win-console` foi proposta após a homologação; mantenha logs úteis para diagnóstico. A interface foi testada localmente, mas o novo ícone e a versão visual final ainda precisam ser confirmados no artefato do CD.

## 11. Segurança e integridade

-   SHA-256 da dependência antes da execução e checksum dos artefatos de distribuição.
-   Manifesto real fora do controle de versão; configuração fictícia nos testes.
-   Repositório privado para dependências autorizadas e token de leitura com menor privilégio.
-   Não publicar dados de clientes, credenciais, URLs internas ou identidade visual sem autorização.
-   A assinatura Authenticode do binário AIR foi verificada durante o desenvolvimento; isso não garante ausência de vulnerabilidades nem licença de redistribuição.

**Limitações:** o manifesto incorporado ao JAR pode ser extraído; GitHub Secrets protegem a configuração durante o workflow, não tornam seu conteúdo secreto no instalador final. Arquivos `.air` baixados ainda precisam de uma política própria de integridade e autenticidade. Assinatura do SMT Installer, revisão de segurança do runtime legado, limpeza de temporários e validação de instalação por módulo permanecem pontos de evolução. Se dados sensíveis já foram commitados, removê-los do índice não apaga o histórico.

## 12. Histórico de desenvolvimento e diagnóstico

  --------------------------------------------------------------------------------------------------------------------------------------
  Problema observado                                 Tratamento / aprendizado
  -------------------------------------------------- -----------------------------------------------------------------------------------
  Classe Launcher com nome divergente                Corrigir nome e garantir commit da alteração

  Scripts extensos                                   Modularização em PowerShell e Bash

  WiX não encontrado                                 Instalar WiX 3 e configurar PATH no ambiente de build

  Versão macOS iniciando com zero                    Ajuste da versão interna do pacote; estratégia monotônica definitiva pendente

  Manifesto ausente no CI                            Separar fixture de teste da configuração real

  Release privada não encontrada                     Publicar release e corrigir acesso do token ao repositório de dependências

  Windows solicitando aplicativo para abrir `.air`   Incluir AIR no pacote e validar sua instalação antes do módulo

  `Failed to launch JVM`                             Habilitar diagnóstico e capturar exceção real

  `JsonParseException: Unrecognized token 'src'`     Corrigir conteúdo do Secret e validar JSON antes do empacotamento

  Crescimento de aproximadamente 58 para 69,2 MB     Compatível com inclusão do AIR e alterações de runtime; não comprovado como cache

  Status aparentemente parado                        Medir etapas e melhorar feedback visual; causa exata da demora não medida

  AIR legado no Linux                                Compatibilidade não resolvida; consultar procedimento oficial da empresa
  --------------------------------------------------------------------------------------------------------------------------------------

O Maven `clean` remove `target/`, não o cache de dependências. O cache Maven deve ser preservado para acelerar builds. Uma medição local identificou runtime de 128,69 MB e pasta app de 11,13 MB, mas não correspondia comprovadamente ao último artefato do CD. Não comparar tamanho instalado diretamente com ZIP comprimido.

## 13. Estado da PoC e critérios de aceite

-   [x] CI Java, PowerShell e Bash com Quality Gate.
-   [x] CD com geração de instalador Windows.
-   [x] Instalação e inicialização em VM Windows limpa.
-   [x] Detecção da ausência do AIR e validação de integridade.
-   [x] Instalação do AIR e dos quatro módulos, conforme teste manual relatado.
-   [x] Nova interface JavaFX testada localmente.
-   [ ] Confirmar ícone personalizado e interface final no CD.
-   [ ] Realizar último teste da versão de demonstração em VM limpa.
-   [ ] Apresentar ao gestor e obter feedback.
-   [ ] Homologar Linux e macOS funcionalmente.

## 14. Roadmap condicionado ao feedback

  ------------------------------------------------------------------------------------------------------------------------------------
  Fase                                Proposta
  ----------------------------------- ------------------------------------------------------------------------------------------------
  Demonstração                        Finalizar identidade visual e validar pacote Windows

  Confiabilidade                      Medir tempos, progresso real, logs, validação de instalação e tratamento de cancelamento

  Versionamento ERP                   Catálogo de versões, compatibilidade cliente-servidor, upgrade, downgrade e rollback seguro

  Distribuição                        Releases rastreáveis, assinatura de código, canais de teste/estável e eventual repositório APT

  Otimização                          JDeps/JLink, auditoria de tamanho e redução de runtime

  Multiplataforma                     Validar procedimento AIR em Linux/macOS; avaliar CLI para servidores
  ------------------------------------------------------------------------------------------------------------------------------------

As versões do instalador, do ERP e do Adobe AIR são independentes. Rollback e downgrade devem preservar configurações e não alterar bancos de dados sem um procedimento aprovado. Nenhuma das funcionalidades futuras é apresentada como concluída.

## 15. Benefícios esperados e apresentação

A PoC demonstra que é possível centralizar a instalação, distribuir um executável com dependências incorporadas e automatizar a geração de pacotes. A expectativa é reduzir etapas manuais, erros operacionais e tempo de implantação. Esses ganhos ainda não foram quantificados; recomenda-se medir o tempo do procedimento atual e do novo fluxo antes de afirmar uma redução percentual.

A próxima decisão é apresentar a demonstração Windows ao gestor e avaliar aderência ao processo da empresa. A continuidade, adoção em produção e divulgação externa (inclusive LinkedIn) dependem de autorização e revisão das informações que podem ser compartilhadas.

## 16. Licença e manutenção

Projeto experimental para avaliação interna. Nenhuma licença de distribuição foi presumida. Direitos sobre a marca, ERP e dependências de terceiros permanecem com seus respectivos titulares. Não utilizar em produção nem redistribuir sem aprovação aplicável.
