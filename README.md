# 📚 Bibliotecando

<div align="center">

[![Android Studio](https://img.shields.io/badge/Android%20Studio-3DDC84?style=for-the-badge&logo=android-studio&logoColor=white)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com)
[![Firestore](https://img.shields.io/badge/Cloud%20Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/products/firestore)
[![XML](https://img.shields.io/badge/XML-ef6c00?style=for-the-badge&logo=xml&logoColor=white)](https://www.w3.org/XML/)

[![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-blue?style=for-the-badge)](#)

*Aplicativo mobile Android desenvolvido para organização, gerenciamento e acompanhamento de livros em uma estante virtual pessoal.*

</div>

---

## 💡 Sobre o Projeto

O **Bibliotecando** é um aplicativo mobile desenvolvido com o objetivo de funcionar como uma estante de livros virtual, permitindo que os usuários organizem suas leituras e acompanhem o progresso de cada livro.

O sistema possibilita registrar informações principais dos livros, como título, autor, quantidade de páginas, capa e status de leitura. Dessa forma, o usuário consegue controlar quais livros estão em andamento, quais já foram concluídos, quais ainda não foram iniciados e quais fazem parte da sua lista de desejos.

Os dados dos livros são armazenados na nuvem utilizando o **Firebase Cloud Firestore**, permitindo cadastrar, consultar, atualizar e excluir os registros.

O projeto foi desenvolvido como atividade acadêmica da disciplina de Dispositivos Móveis.

### 👥 Integrantes do Projeto

- Marcos Souza de Freitas;
- Matheus Kevin dos Santos.

---

## 📱 Funcionalidades Principais

- **🔐 Tela de Apresentação e Login:** Exibição de uma Splash Screen e acesso ao aplicativo por meio de e-mail e senha.
- **📚 Minha Estante:** Tela principal para visualizar e organizar os livros cadastrados.
- **📂 Categorias de Leitura:** Organização dos livros em quatro categorias: Lendo, Lidos, Quero Ler e Minha Estante.
- **➕ Cadastro de Livros:** Inclusão de novos livros por meio do preenchimento de informações como título, autor, status e total de páginas.
- **🖼️ Seleção de Capas:** Possibilidade de selecionar uma imagem da galeria do dispositivo para representar o livro.
- **☁️ Armazenamento em Nuvem:** Cadastro e consulta dos livros utilizando o Firebase Cloud Firestore.
- **📖 Detalhes do Livro:** Visualização das informações individuais de cada livro cadastrado.
- **📊 Acompanhamento de Progresso:** Consulta e atualização da quantidade de páginas lidas e do status de leitura.
- **⭐ Avaliação de Livros:** Classificação dos livros por meio de uma avaliação de uma a cinco estrelas.
- **📝 Comentários:** Adição, visualização e remoção de comentários relacionados aos livros.
- **🗑️ Exclusão de Livros:** Remoção de livros cadastrados na estante.
- **🚪 Logout:** Encerramento da sessão e retorno à tela de login.

---

## 📋 Requisitos Funcionais

O sistema possui os seguintes requisitos funcionais definidos para o desenvolvimento:

| Código | Descrição |
|---|---|
| **RF01** | O sistema deve exibir uma tela de apresentação (Splash Screen) ao ser iniciado, redirecionando o usuário automaticamente para o Login. |
| **RF02** | O sistema deve permitir que o usuário realize login informando e-mail e senha. |
| **RF03** | O sistema deve permitir que o usuário encerre sua sessão atual (Logout) através de um botão dedicado na tela principal, retornando à tela de login. |
| **RF04** | O sistema deve exibir a tela principal dividida em quatro categorias de status de leitura: Em andamento, Concluídos, Não Iniciados e Lista de Desejos, permitindo a navegação por abas. |
| **RF05** | O sistema deve listar os livros cadastrados pelo usuário de forma organizada dentro de suas respectivas abas de status. |
| **RF06** | O sistema deve fornecer uma tela de inclusão de livros contendo campos de texto para preenchimento manual. |
| **RF07** | O sistema deve permitir que o usuário salve o novo livro, associando-o automaticamente ao status inicial selecionado e salvando o registro no banco de dados em nuvem. |
| **RF08** | O sistema deve exibir uma tela de detalhes ao clicar em qualquer item listado na estante do usuário. |
| **RF09** | O sistema deve permitir que o usuário visualize e atualize as informações do livro selecionado, como o progresso atual de páginas e alteração de status de leitura. |
| **RF10** | O sistema deve permitir que o usuário adicione, edite ou visualize comentários sobre o livro na tela de detalhes. |

---

## 🎨 Protótipo do Projeto

O protótipo apresenta o fluxo de navegação e as principais interfaces planejadas para o aplicativo Bibliotecando.

As telas representadas incluem:

1. Splash Screen;
2. Login;
3. Minha Estante;
4. Detalhes do Livro;
5. Novo Livro.

<div align="center">

![Protótipo do Bibliotecando](assets/prototipo-estante-virtual.png)

*Protótipo de baixa fidelidade — fluxo mobile completo.*

</div>

---

## 🛠️ Tecnologias Utilizadas

O projeto está sendo desenvolvido nativamente para o ecossistema Android, utilizando as seguintes tecnologias:

- **[Android Studio](https://developer.android.com/studio):** Ambiente de desenvolvimento integrado utilizado para criação, edição e execução do aplicativo.
- **[Kotlin](https://kotlinlang.org/):** Linguagem de programação utilizada para desenvolver a lógica do aplicativo e controlar as Activities.
- **[Android SDK](https://developer.android.com/):** Conjunto de ferramentas e APIs utilizadas no desenvolvimento de aplicações Android.
- **XML:** Utilizado para a criação e organização dos layouts e componentes visuais das telas.
- **[Firebase](https://firebase.google.com/):** Plataforma utilizada para integração dos serviços de banco de dados em nuvem.
- **[Cloud Firestore](https://firebase.google.com/products/firestore):** Banco de dados NoSQL utilizado para armazenar e gerenciar os registros dos livros, incluindo informações, progresso de leitura, avaliações e comentários.

---

## 🗄️ Estrutura do Banco de Dados

O aplicativo utiliza o **Firebase Cloud Firestore** para armazenar as informações dos livros cadastrados.

Os registros são organizados na coleção:

**Coleção: `livros`**

Cada documento representa um livro e possui os seguintes campos:

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | String | Identificador do livro. |
| `titulo` | String | Título do livro. |
| `autor` | String | Nome do autor. |
| `totalPaginas` | Number | Quantidade total de páginas. |
| `paginasLidas` | Number | Quantidade de páginas já lidas. |
| `status` | String | Categoria atual de leitura. |
| `nota` | Number | Avaliação do livro. |
| `comentario` | String | Comentário individual. |
| `comentarios` | Array | Lista de comentários do livro. |
| `capaUri` | String | Caminho local da imagem da capa. |

---

## 🚀 Como Executar o Projeto

Siga os passos abaixo para baixar e executar o projeto em sua máquina:

**1. Clone o repositório:**

```bash
git clone URL_DO_REPOSITORIO
```

**2. Abra o projeto:**

Abra o Android Studio e selecione a pasta do projeto clonado.

**3. Configure o Firebase:**

- Crie ou acesse um projeto no [Firebase Console](https://console.firebase.google.com/).
- Registre o aplicativo Android utilizando o identificador `com.example.bibliotecando`.
- Configure o Cloud Firestore.
- Adicione o arquivo `google-services.json` na pasta `app/` do projeto.

**4. Aguarde a sincronização:**

Aguarde o Gradle concluir a sincronização das dependências e dos serviços do Firebase.

**5. Execute o aplicativo:**

Selecione um dispositivo Android ou emulador e clique em Run (▶) para iniciar a aplicação.

---

## 📌 Status do Desenvolvimento

O projeto encontra-se em desenvolvimento, contando com as seguintes funcionalidades implementadas:

- Interface de apresentação e login;
- Navegação entre as telas principais;
- Cadastro e consulta de livros no Firebase Cloud Firestore;
- Organização dos livros por categorias de leitura;
- Visualização dos detalhes dos livros;
- Atualização do progresso e status de leitura;
- Avaliação por estrelas;
- Adição, visualização e remoção de comentários;
- Exclusão de livros cadastrados.

Novas funcionalidades e melhorias serão implementadas conforme o andamento do projeto.

---

<div align="center">

**📚 Bibliotecando — Organize suas leituras, acompanhe seu progresso!**

Desenvolvido como projeto acadêmico da disciplina de Dispositivos Móveis.

</div>
