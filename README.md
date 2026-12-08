# SAUMEC

O projeto **SAUMEC** consiste no desenvolvimento de um sistema web para centralizar e organizar os processos de solicitação de materiais, compras, projetos e controle de estoque da empresa. Atualmente, parte das solicitações é realizada de forma descentralizada, por meios como WhatsApp, telefone, comunicação presencial e papel, o que pode causar perda de informações, dificuldade de acompanhamento das demandas, retrabalho e compras duplicadas ou desnecessárias.

O objetivo do projeto é disponibilizar uma solução única para registrar e acompanhar essas informações, permitindo controlar o andamento das solicitações de compra, cotações, status dos materiais, projetos e estoque. A proposta busca facilitar o acompanhamento do processo desde a necessidade de um material até sua compra, recebimento, utilização e eventual sobra em estoque.

## Alunos integrantes da equipe

* Andre Fortini de Mello
* Ana Luiza Cavalcante
* Gabriel Eduardo de Oliveira
* Gustavo Fitipaldi Moreira
* Rafael de Oliveira Caldeira Lopes

## Professores responsáveis

* Rafael Henriques Nogueira Diniz
* Ian Guelman

## Aplicação em produção

O SAUMEC está disponível em <https://saumec.kloddh.buzz/>. O acesso é feito com os usuários cadastrados pelo Administrador.

## Vídeo e apresentação

* Vídeo da aplicação: [Divulgacao/Video](Divulgacao/Video/Demonstra%C3%A7%C3%A3o%20da%20aplica%C3%A7%C3%A3o%20-%20Vers%C3%A3o%201.mp4)
* Slides da apresentação final: [Divulgacao/Apresentacao](Divulgacao/Apresentacao)

## Instruções de utilização

### Requisitos de ambiente

* Java 17 (o Maven vem junto, pelo `mvnw`)
* Node.js 20 ou mais recente, com npm

### Executar localmente

Backend, na pasta `Codigo/backend`:

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw spring-boot:run`. A API sobe em <http://localhost:8080> com o perfil de desenvolvimento: banco H2 em memória, carregado a cada início com os usuários de teste e os dados de exemplo (`data.sql` e `dados-exemplo.sql`). Os usuários de teste estão em [Codigo/backend/README.md](Codigo/backend/README.md).

Frontend, na pasta `Codigo/frontend`:

```bash
npm install
npm run dev
```

O sistema abre em <http://localhost:5173>. O Vite repassa as chamadas de `/api` para o backend na porta 8080.

Para rodar os testes automatizados do backend: `./mvnw test`.

### Implantação em produção

1. Gere o pacote do backend, em `Codigo/backend`:

   ```bash
   ./mvnw clean package
   ```

2. No servidor, defina as variáveis de ambiente antes do primeiro início:

   * `SAUMEC_ADMIN_SENHA` (obrigatória, mínimo de 6 caracteres) e `SAUMEC_ADMIN_EMAIL`, usadas para criar o primeiro Administrador quando o banco está vazio;
   * opcionalmente `SAUMEC_DB_URL`, `SAUMEC_DB_USUARIO`, `SAUMEC_DB_SENHA` e `SAUMEC_BACKUP_PASTA`.

3. Inicie a API com o perfil de produção:

   ```bash
   java -jar target/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
   ```

   Nesse perfil o banco H2 fica em arquivo (`./dados`), nenhum dado de exemplo é carregado e um backup é gerado todo dia às 2h em `./backups`, com retenção de 30 dias.

4. Gere o frontend, em `Codigo/frontend`:

   ```bash
   npm ci
   npm run build
   ```

5. Publique a pasta `Codigo/frontend/dist` em um servidor web e encaminhe o caminho `/api` para a API na porta 8080. Exemplo com Nginx:

   ```nginx
   location / {
       root /var/www/saumec;
       try_files $uri /index.html;
   }

   location /api/ {
       proxy_pass http://127.0.0.1:8080;
       proxy_set_header Host $host;
       proxy_set_header X-Forwarded-Proto $scheme;
   }
   ```

Os detalhes da API, dos perfis e das permissões por grupo estão em [Codigo/backend/README.md](Codigo/backend/README.md).

## Como citar

Os metadados para citação estão em [CITATION.cff](CITATION.cff).
