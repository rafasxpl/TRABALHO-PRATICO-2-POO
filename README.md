<div align="center">
  <h1>Loja Virtual — Sistema Desktop em Java + Swing</h1>
  <p>Aplicação desktop completa de e-commerce desenvolvida em Java puro com interface gráfica Swing, arquitetura em camadas, persistência em arquivos e aplicação prática dos pilares de Programação Orientada a Objetos.</p>
</div>

<br/>

## Sobre o Projeto
Trabalho Prático 2 (TP2) desenvolvido para a disciplina de **Programação Orientada a Objetos (BCC 138)** na **Universidade Federal de Ouro Preto (UFOP)**, ministrada pelo **Prof. Guillermo Cámara-Chávez**. Data de entrega: **03 de dezembro de 2026**.

O sistema simula o fluxo operacional completo de uma **Loja Virtual**, contando com autenticação, persistência automática em arquivos `.txt`, validação de regras de negócio e interfaces gráficas distintas para **Clientes** e **Administradores**.

---

## Perfis de Usuário e Funcionalidades

### Cliente
* **Autenticação:** Cadastro de novos clientes (pela tela de login) e login no sistema.
* **Catálogo:** Consulta de produtos físicos e digitais com filtro por categoria.
* **Carrinho e Checkout:** Adição, remoção e alteração de quantidades com validação automática de estoque, cálculo dinâmico de frete e seleção da forma de pagamento (**Pix**, **Cartão de Crédito** ou **Boleto**).
* **Pedidos:** Resumo detalhado na finalização, acompanhamento de status e cancelamento de pedidos.

### Administrador
* **Gestão de Catálogo (CRUD):** Cadastro, consulta, alteração e remoção de produtos físicos (com peso e estoque limitado) e digitais (com tamanho do arquivo e estoque ilimitado).
* **Gestão de Pedidos:** Atualização da situação dos pedidos e confirmação manual de pagamentos via boleto.
* **Relatórios Gerenciais:** Consulta de faturamento total, pedidos agrupados por situação, produtos mais vendidos e alerta de estoque baixo.

---

## Regras de Negócio Implementadas

| Módulo | Regra / Comportamento |
| :--- | :--- |
| **Pix** | Concede **5% de desconto** sobre o total do pedido; o pedido já nasce com status `PAGO`. |
| **Cartão de Crédito** | Parcelamento de **1x a 6x**: sem juros até 3 parcelas; a partir da 4ª parcela, juros simples de **2% ao mês** sobre o total, ou seja, `valor × (1 + 0,02 × parcelas)` (ex.: 4x = 8% de acréscimo). O pedido nasce como `PAGO`. |
| **Boleto Bancário** | Sem descontos ou acréscimos; o pedido nasce como `AGUARDANDO_PAGAMENTO` até que o pagamento seja confirmado pelo administrador. |
| **Cálculo de Frete** | **Grátis** para compras com subtotal igual ou superior a `R$ 300,00` ou carrinhos contendo apenas produtos digitais. Demais casos: `R$ 5,00` por pedido + `R$ 2,00` por kg do peso total. |
| **Controle de Estoque** | O carrinho apenas valida a quantidade contra o estoque dos produtos físicos. A baixa acontece ao finalizar o pedido (inclusive no boleto, em que o produto fica reservado) e o estoque é devolvido em caso de cancelamento. Produtos digitais possuem estoque ilimitado. |
| **Cancelamento** | Permitido para pedidos `AGUARDANDO_PAGAMENTO` ou `PAGO`; um pedido já cancelado não pode ser cancelado novamente. |
| **Produtos** | Geração automática de código identificador; o tipo (`Físico` ou `Digital`) só pode ser escolhido no cadastro. |

---

## Arquitetura e Conceitos de POO Aplicados

O projeto segue uma divisão modular em pacotes (`modelo`, `repositorio`, `servico`, `visao`, `excecao`) sem uso de bibliotecas externas. O relatório em PDF indica com detalhes onde cada conceito aparece.

| Conceito | Onde aparece |
| :--- | :--- |
| **Herança** | `Produto`, `Usuario`, `FormaPagamento`, `LojaException`, `Repositorio` e `TelaBase` |
| **Classes Abstratas** | `Produto`, `Usuario`, `FormaPagamento`, `Repositorio` e `TelaBase` |
| **Polimorfismo** | Sobrescrita de `temEstoque()`, `calcularTotal()` e `paraLinha()` |
| **Coleções Genéricas** | `ArrayList` e `HashMap` |
| **Encapsulamento** | Atributos `private` protegidos por *getters* e *setters* que validam os valores |
| **Downcasting Seguro** | `DialogoProduto`, `ProdutoTableModel`, `PainelCatalogo`, `TelaLogin` e `TelaCheckout` |
| **Tratamento de Exceções** | Exceções próprias que herdam de `LojaException`, tratadas e exibidas amigavelmente nas telas |
| **Swing** | Pacote `loja.visao` |

### Estrutura de Diretórios
```text
projeto/
├── src/
│   └── loja/
│       ├── app/          # Main (ponto de entrada da aplicação)
│       ├── modelo/       # Entidades (Produto, Usuario, Pedido, Pagamento)
│       ├── excecao/      # Exceções de negócio (LojaException e subclasses)
│       ├── repositorio/  # Coleções em memória e leitura/gravação em .txt
│       ├── servico/      # Regras de negócio e validações
│       └── visao/        # Interfaces gráficas Swing (comum, cliente, admin)
├── dados/                # Arquivos de persistência (produtos.txt, usuarios.txt, pedidos.txt)
└── README.md
```

---

## Como Compilar e Executar

### Pré-requisitos
* **JDK 11 ou superior** (recomendado: 17), instalado e configurado no `PATH`. O projeto foi desenvolvido e testado com o JDK 19.0.2.
* Nenhuma biblioteca externa: apenas a biblioteca padrão do Java (inclui Swing).
* Ambiente desktop com suporte a interface gráfica (a aplicação abre janelas).

Para conferir a versão instalada:
```bash
java -version
javac -version
```

### 1. Compilação via Terminal
Abra o terminal na **pasta raiz do projeto** (a que contém `src` e `dados`) e execute o comando correspondente ao seu sistema. Eles criam a pasta `out` com os arquivos `.class`.

**Linux / macOS:**
```bash
mkdir -p out
find . -name "*.java" > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
export _JAVA_AWT_WM_NONREPARENTING=1
```

**Windows (Prompt de Comando / CMD):**
```cmd
mkdir out
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
```

**Windows (PowerShell):**
```powershell
mkdir out
Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName } | Out-File -Encoding ascii fontes.txt
javac -encoding UTF-8 -d out "@fontes.txt"
```

> A opção `-encoding UTF-8` é necessária porque o código contém acentos. Se a compilação terminar sem mensagens, deu certo.

### 2. Execução
Ainda na pasta raiz do projeto, inicie a aplicação:
```bash
java -cp out loja.app.Main
```

> **Importante:** execute a partir da pasta raiz. O programa lê e grava os arquivos da pasta `dados/` usando um caminho relativo ao local onde o comando foi executado.

> **Dados Iniciais e Persistência:** Na primeira execução, caso a pasta `dados/` ou os arquivos `.txt` não existam, o sistema os cria automaticamente com um administrador, um cliente, três produtos e um pedido de exemplo, permitindo testes imediatos. Para restaurar os dados originais, encerre o programa, apague os arquivos dentro de `dados/` e execute novamente.

### 3. Execução pela IDE (alternativa)
Eclipse / IntelliJ IDEA / NetBeans:

1. Importe o projeto (ou crie um projeto Java e copie a pasta `src`).
2. Defina o JDK 19.0.2 como JDK do projeto.
3. Confirme que a codificação dos arquivos é **UTF-8**.
4. Execute a classe `loja.app.Main`.
5. Se a IDE não encontrar a pasta `dados`, configure o diretório de trabalho (*working directory*) como a raiz do projeto.

---

## Usuários para Teste

Criados automaticamente pelo programa na primeira execução. Novos clientes também podem se cadastrar pela tela de login.

| Perfil | Login | Senha |
| :--- | :--- | :--- |
| Administrador | `admin` | `admin123` |
| Cliente | `cliente` | `123456` |

---

## Solução de Problemas Comuns

* **`javac` não é reconhecido:** o JDK não está instalado ou não está no `PATH`. Instale o **JDK** (e não apenas o JRE) e abra um novo terminal.
* **`Could not find or load main class loja.app.Main`:** execute o comando na pasta raiz do projeto e confirme que a compilação gerou a pasta `out/`.
* **Caracteres com acento corrompidos:** compile com a flag `-encoding UTF-8`.
* **Erro ao ler ou gravar arquivos:** confirme que a pasta `dados/` está na pasta de onde o comando foi executado e que há permissão de escrita.
* **`HeadlessException`:** o ambiente atual não possui suporte a janelas gráficas (ex.: terminal remoto sem interface); execute em um computador com tela.

---

## Equipe e Divisão de Tarefas

| Integrante | Módulo |
| :--- | :--- |
| **Rafael Ferreira Lopes** | Produtos e exceções |
| **Larissa Stefany Moura Silva** | Usuários, persistência e autenticação |
| **Maria Eduarda de Carvalho Silva** | Carrinho, pagamento e pedidos | 
| **Kennedy Gonçalves Serra** | Telas do cliente |
| **Stephany Fernandes Torres** | Telas do administrador e documentação |