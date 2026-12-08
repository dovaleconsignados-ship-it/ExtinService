# 🧯 ExtinService

Sistema desktop para gestão de inspeção, manutenção e recarga de extintores de incêndio.

![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![Java](https://img.shields.io/badge/Java-17-orange)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)

---

## 📌 Status do projeto

🚧 **Em desenvolvimento**: Projeto Integrador do curso, construído em etapas.

| Etapa | Entrega | Situação |
|-------|---------|----------|
| 1 | Documento do projeto, requisitos e diagrama UML | ✅ Concluída |
| 2 | Wireframes das telas | ✅ Concluída |
| 3 | Protótipo das telas em Java Swing | ✅ Concluída |
| 4 | Sistema integrado ao banco de dados MySQL | ✅ Concluída |
| 5 | Versionamento com Git e GitHub | 🔄 Em andamento |

---

## 🎯 Objetivo do software

O ExtinService serve para empresas que fazem inspeção, manutenção e recarga de extintores. Ele substitui planilhas e fichas de papel por um sistema único onde a empresa:

- cadastra seus clientes (residências, comércios, condomínios, escolas e indústrias) e os extintores de cada um;
- controla a validade dos extintores e é avisada dos vencidos e dos que vencem nos próximos 30 dias;
- registra cada serviço prestado em uma ordem de serviço, do pedido até a conclusão;
- emite o certificado do serviço com a nova validade do extintor;
- mantém o histórico de tudo, sem apagar registros importantes.

Com isso, a empresa reduz erros de registro, não perde prazos de revalidação e tem as informações organizadas para consulta.

---

## ⚙️ Funcionalidades do sistema (requisitos)

### Requisitos funcionais

| Código | Funcionalidade |
|--------|----------------|
| RF001 | **Cadastro de clientes**: incluir, editar, excluir e buscar clientes por nome ou CPF/CNPJ. |
| RF002 | **Cadastro de extintores**: tipo (PQS, CO2, Água, Espuma), capacidade, fabricante, validade e cliente dono do equipamento. O número de série é único. |
| RF004 | **Ordens de serviço (OS)**: abrir OS de recarga, manutenção, inspeção ou teste hidrostático; acompanhar o status (aberta, em andamento, concluída, cancelada) e filtrar por status. |
| RF005 | **Controle de vencimentos**: painel inicial com os extintores vencidos e os que vencem em até 30 dias, além da situação de cada extintor na listagem. |
| RF007 | **Emissão de certificado**: ao concluir a OS, o sistema gera o certificado e atualiza a validade do extintor (5 anos para teste hidrostático, 1 ano para os demais serviços). |
| RF010 | **Login com perfis de acesso**: Gerente, Financeiro, Técnico, Atendente e Estoquista, cada um vendo apenas as telas da sua função. |

### Regras de negócio

- Cada cliente pode ter vários extintores, e cada extintor pertence a um único cliente.
- Um extintor pode receber várias manutenções ao longo do tempo, e todas ficam registradas.
- O certificado só é emitido depois que o técnico **valida o teste** da OS.
- Apenas o técnico (ou o gerente) valida o teste e conclui a OS; o atendente abre a OS.
- Apenas o gerente pode excluir cadastros.

### Requisitos não funcionais

- Desenvolvido em **Java**, com interface **desktop**.
- Dados guardados de forma persistente em banco **MySQL**.
- Senhas guardadas com **hash SHA-256**, nunca em texto puro.
- **RNF006**: registros com histórico não são apagados; a OS é cancelada com justificativa.
- Desempenho adequado para uso em um computador individual ou em rede local.

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Uso no projeto |
|------------|----------------|
| **Java 17** | Linguagem de programação, com orientação a objetos |
| **Java Swing** | Interface gráfica desktop (telas, abas, formulários e tabelas) |
| **MySQL 8** | Banco de dados relacional |
| **MySQL Workbench** | Criação e administração do banco |
| **SQL** | Script de criação das tabelas e dados de teste |
| **JDBC** (MySQL Connector/J) | Conexão do Java com o banco, com DAOs (padrão de acesso a dados) |
| **Apache Maven** | Organização do projeto e das dependências |
| **NetBeans IDE** | Ambiente de desenvolvimento |
| **UML** | Diagrama de classes do sistema |
| **Git e GitHub** | Versionamento e compartilhamento do código |

---

## 📁 Estrutura do repositório

```
ExtinService/
├── docs/
│   ├── etapa1/            # documento do projeto e diagrama UML
│   └── etapa2/            # wireframes das telas
├── prototipo-etapa3/      # protótipo das telas (projeto NetBeans/Ant)
├── sql/
│   └── extinservice.sql   # script do banco de dados
├── src/main/java/br/com/extinservice/
│   ├── model/             # classes de domínio (Cliente, Extintor, OrdemServico, Usuario)
│   ├── dao/               # acesso ao banco via JDBC
│   ├── view/              # telas em Swing
│   ├── util/              # conexão, sessão, datas e mensagens
│   └── Main.java          # ponto de entrada
├── pom.xml
└── README.md
```

---

## ▶️ Como executar

1. Instale o **JDK 17**, o **MySQL 8** e o **NetBeans** (ou outra IDE com Maven).
2. No MySQL Workbench, abra e execute o arquivo `sql/extinservice.sql`.
3. Se a senha do seu MySQL não for `root`, altere a constante `SENHA` em `src/main/java/br/com/extinservice/util/Conexao.java`.
4. Abra a pasta do projeto no NetBeans (*File → Open Project*) e execute a classe `Main`.
5. Entre com um dos usuários de teste (senha de todos: `123456`):

| Usuário | Perfil |
|---------|--------|
| `admin` | Gerente |
| `financeiro` | Financeiro |
| `tecnico` | Técnico |
| `atendente` | Atendente |
| `estoque` | Estoquista |

---

## 👥 Time de desenvolvedores

| Nome | Função |
|------|--------|
| Mariéllen Ramos Teixeira | Desenvolvedora (análise, banco de dados, interface e código) |
| Curso | Técnico em Desenvolvimento de Sistemas |
---

## 📄 Licença

Projeto acadêmico desenvolvido para o Projeto Integrador do curso.
