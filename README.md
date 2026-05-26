# Projeto Final DS

![Java](https://img.shields.io/badge/Java-8+-orange)
![Java%20EE](https://img.shields.io/badge/Java%20EE-7-blue)
![Spring%20MVC](https://img.shields.io/badge/Spring%20MVC-4.0.1-lightgrey)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue)
![Ant](https://img.shields.io/badge/Build-Ant-red)

Sistema Java Web para venda e gerenciamento de produtos de confeitaria/salgados. A aplicação possui área de cliente, carrinho, wishlist, checkout, histórico de pedidos e área administrativa para cadastro e acompanhamento de produtos, categorias e pedidos.

## Screenshot

> Adicione aqui um screenshot ou GIF da aplicação em execução.

`docs/screenshot.png`

## Tecnologias

- Java 8
- Java EE 7 / Servlet 3.1 / JSP / JSTL
- Spring MVC 4.0.1 em projeto Ant/NetBeans
- MySQL 8
- JDBC com `PreparedStatement`
- Bootstrap, jQuery e bibliotecas front-end vendorizadas em `web/`

## Estrutura de Pastas

```text
src/java/
  config/        Leitura de variaveis de ambiente e .env
  conexao/       Fabrica de conexao JDBC
  controller/    Servlets/controllers da aplicacao
  model/bean/    Entidades simples do dominio
  model/dao/     Acesso a dados via JDBC
  security/      Filtro de seguranca e hashing de senha
web/
  WEB-INF/jsp/   Views JSP
  css, styles/   Estilos da aplicacao
  js/            Scripts da aplicacao
  img/           Imagens usadas pela interface
lib/             Dependencias JAR do projeto NetBeans
schema.sql       Script limpo para recriar o banco
data.sql         Dados de demonstracao
```

## Pre-requisitos

- JDK 8 ou superior
- Apache Ant ou NetBeans com suporte a projetos Ant
- Servidor Java EE compatível com Servlet 3.1, como GlassFish 4/5 ou Payara 5
- MySQL 8.x

## Configuracao

1. Crie o banco de dados:

```sql
SOURCE schema.sql;
SOURCE data.sql;
```

2. Crie um arquivo `.env` na raiz do projeto usando `.env.example` como base:

```properties
DB_URL=jdbc:mysql://localhost:3306/projeto_final_db?useSSL=false&serverTimezone=America/Sao_Paulo
DB_USER=seu_usuario
DB_PASSWORD=sua_senha
DB_DRIVER=com.mysql.cj.jdbc.Driver
```

3. Abra o projeto no NetBeans ou compile via Ant:

```bash
ant clean
ant dist
```

4. Publique o WAR gerado em `dist/ProjetoFinalWeb.war` no servidor Java EE.

## Docker

O `Dockerfile` compila o projeto com Ant em Java 8, gera o `ProjetoFinalWeb.war` e publica a aplicacao como `ROOT.war` no Tomcat 9.

Crie o `.env` a partir do `.env.example` e ajuste o `DB_URL` para um MySQL acessivel pelo container. Para MySQL rodando na maquina host, em Docker Desktop normalmente use `host.docker.internal`:

```properties
DB_URL=jdbc:mysql://host.docker.internal:3306/projeto_final_db?useSSL=false&serverTimezone=America/Sao_Paulo
DB_USER=seu_usuario
DB_PASSWORD=sua_senha
DB_DRIVER=com.mysql.cj.jdbc.Driver
```

Build da imagem:

```bash
docker build -t projeto-final-web .
```

Execucao passando as variaveis do `.env` para o Docker:

```bash
docker run --rm --env-file .env -p 8080:8080 projeto-final-web
```

A aplicacao ficara disponivel em `http://localhost:8080/`.

## Acesso Demo

O `data.sql` cria usuários de demonstração com senha já hasheada:

- Administrador: `admin@demo.local` / `admin123`
- Cliente: `cliente@demo.local` / `cliente123`

Altere essas credenciais antes de qualquer uso fora de ambiente local.

## Como Testar

1. Configure o `.env` com `DB_URL`, `DB_USER`, `DB_PASSWORD` e `DB_DRIVER`.
2. Recrie o banco executando `schema.sql` e depois `data.sql`.
3. Publique o projeto no GlassFish/Payara pelo NetBeans ou pelo WAR gerado.
4. Acesse a aplicação no navegador e faça login com:

```text
Administrador
E-mail: admin@demo.local
Senha: admin123

Cliente
E-mail: cliente@demo.local
Senha: cliente123
```

5. Valide os fluxos principais: login, listagem de produtos, carrinho, wishlist, checkout e painel administrativo.

## Funcionalidades

- Cadastro e login de usuários
- Listagem, busca e filtro de produtos
- Carrinho de compras
- Wishlist
- Cadastro e seleção de endereços
- Checkout com forma de pagamento
- Histórico de pedidos do cliente
- Painel administrativo para produtos, categorias, pedidos e auditoria

## Segurança

- Credenciais do MySQL foram movidas para variáveis de ambiente ou `.env`.
- `.env` está ignorado no Git e `.env.example` documenta as chaves necessárias.
- Novas senhas são armazenadas com PBKDF2 (`PBKDF2WithHmacSHA256`).
- Senhas antigas em texto puro ainda autenticam uma vez e são migradas para hash automaticamente no login.
- DAOs usam `PreparedStatement` nas consultas revisadas, reduzindo risco de SQL Injection.
- Um filtro global configura UTF-8, headers básicos de segurança e sanitiza parâmetros textuais contra HTML malicioso.

## Diagnostico Tecnico

- Projeto legado Ant/NetBeans com dependências JAR em `lib/`.
- Java configurado como `javac.source=1.8` e `javac.target=1.8`.
- Web app usa Servlet 3.1, JSP/JSTL e Spring MVC antigo.
- Há bibliotecas legadas, principalmente Spring Framework 4.0.1, Apache HttpClient 4.5.13 e Commons IO 1.3.2.
- O estado de usuario autenticado foi migrado para sessao HTTP, evitando estado estatico compartilhado entre usuarios.
- Os DAOs revisados usam `try-with-resources` para fechamento garantido de conexoes e statements JDBC.

## Melhorias Futuras

- Migrar o build para Maven ou Gradle para controle real de versões e auditoria de vulnerabilidades.
- Migrar de Spring MVC 4/Servlet puro para Spring Boot 3, Spring Security e JPA/Hibernate.
- Evoluir o controle de sessao para Spring Security em uma futura migracao.
- Aplicar `c:out`/funções de escape nas JSPs para reforçar a camada de visualização contra XSS.
- Criar testes automatizados para DAOs e fluxos de autenticação/checkout.
- Remover `build/` e dumps SQL antigos do versionamento ao iniciar o repositório Git.
