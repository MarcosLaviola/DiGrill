# DiGrill

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Web%20%7C%20JPA%20%7C%20Thymeleaf-6DB33F)
![MySQL](https://img.shields.io/badge/MySQL-banco%20de%20dados-4479A1)
![H2](https://img.shields.io/badge/H2-modo%20r%C3%A1pido-1E1E1E)

Sistema web de **controle de estoque e registro de pedidos** para uma hamburgueria, desenvolvido em grupo como projeto da faculdade.

O DiGrill controla o estoque de insumos (marmitas, hambúrguer e espetos), registra os pedidos com baixa automática no estoque e mostra o resumo de vendas do dia.

## Funcionalidades

- **Estoque**
  - Cadastro de produtos com nome, quantidade inicial e categoria
  - Cards com total de produtos, itens em falta e quantidade em estoque
  - Ajuste rápido da quantidade com os botões **−** e **+**
  - Edição livre do valor pelo ícone de lápis
- **Registro de pedidos**
  - Baixa automática no estoque a cada pedido
  - Bloqueio do pedido quando a quantidade pedida é maior que a do estoque
- **Resumo de vendas**
  - Visão consolidada das vendas do dia

## Tecnologias

- Java 17+
- Spring Boot (Web, Data JPA, Thymeleaf e Validation)
- MySQL (banco principal) e H2 (modo rápido, em memória)
- Maven (wrapper incluído, não precisa instalar)
- HTML, CSS e JavaScript

## Arquitetura

O back-end segue o padrão em camadas:

```
Controller  →  Service  →  Repository  →  Entity
                  ↑
                 DTO
```

## Como executar

### Pré-requisitos

- Java 17 ou superior instalado
- MySQL instalado e em execução (apenas para a versão com MySQL)

### Opção 1: modo rápido com H2

Não precisa de banco instalado. Os dados ficam em memória e são recriados a cada execução.

1. Clone o repositório:

   ```bash
   git clone https://github.com/MarcosLaviola/DiGrill.git
   cd DiGrill
   ```

2. Dê dois cliques em `iniciar.bat` ou rode:

   ```bash
   ./mvnw spring-boot:run
   ```

   No Windows, fora do Git Bash:

   ```bash
   mvnw.cmd spring-boot:run
   ```

3. Acesse [http://localhost:8080](http://localhost:8080)

> Se a porta 8080 estiver ocupada, altere `server.port` em `src/main/resources/application.properties`.

### Opção 2: com MySQL

1. Com o MySQL em execução, rode o script `banco-mysql.sql` na raiz do projeto. Pelo terminal:

   ```bash
   mysql -u root -p < banco-mysql.sql
   ```

   Ou abra o arquivo no MySQL Workbench e execute.

2. Dê dois cliques em `iniciar-mysql.bat`.

3. Acesse [http://localhost:8080](http://localhost:8080)

## Estrutura do projeto

```
DiGrill
├── src/main            código-fonte e telas
├── banco-mysql.sql     script do banco de dados MySQL
├── iniciar.bat         inicia o sistema com H2
├── iniciar-mysql.bat   inicia o sistema com MySQL
├── mvnw / mvnw.cmd     Maven Wrapper
└── pom.xml             dependências do projeto
```

## Integrantes

- Marcos Laviola
- Caue Costa
- João Victor

## Contexto acadêmico

Projeto desenvolvido para a disciplina de **Projeto Integrador**, no curso de Sistemas de Informação do Senac.
