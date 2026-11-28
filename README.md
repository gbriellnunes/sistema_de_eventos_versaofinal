# Role-ON — Sistema de Eventos

Projeto acadêmico A3 da unidade curricular Programação de Soluções Computacionais. O Roleon permite cadastrar usuários, consultar eventos, realizar inscrições e cancelar participações pelo console.

## Integrantes
- Anielly Roberta Gonçalves, RA: 112611663
- Rayca Almeida Andrade, RA: 112611666
- Gabriel Eduardo Nunes dos Santos, RA: 112611670

## Objetivo

Aplicar conceitos de Programação Orientada a Objetos em Java por meio de um sistema simples de gerenciamento de eventos em Pouso Alegre - MG.

## Tecnologias e execução

- Linguagem: Java
- Paradigma: Programação Orientada a Objetos
- Interface: console/terminal
- Dependências externas: nenhuma

Compile e execute a partir da pasta que contém `Main.java`:

```sh
javac *.java
java Main
```

O programa lê e grava os dados em `events.data` no diretório de trabalho atual. Se iniciado dentro da pasta das fontes e o arquivo não estiver ali, também procura `events.data` na pasta pai, preservando o arquivo que acompanha este projeto. O formato é texto delimitado por `|`, com campos de texto codificados em Base64 para evitar problemas com separadores e caracteres especiais. O programa também importa registros de eventos no formato anterior, que não possuía horário de término (nesse caso, considera duração de duas horas).

## Funcionalidades

- Cadastro de usuários com nome, email e telefone; valida campos, formato básico do email e emails duplicados.
- Cadastro de eventos presenciais e online, com categoria definida, descrição, endereço físico ou link, data/hora de início e término.
- Listagem de eventos, com futuros ordenados pelo início mais próximo e situação Futuro, Acontecendo ou Encerrado.
- Inscrição em eventos futuros, consulta das inscrições confirmadas e canceladas e cancelamento com possibilidade de nova inscrição.
- Persistência de usuários, eventos, inscrições e cancelamentos em `events.data`.

## Estrutura

- `Main.java`: menus, interação com o usuário, validações e persistência em arquivo.
- `Evento.java`: classe abstrata com dados comuns e regras de situação do evento.
- `EventoPresencial.java` e `EventoOnline.java`: subclasses que implementam os métodos abstratos de tipo.
- `Usuario.java`: dados e operações de apresentação do usuário.
- `Inscricao.java`: relacionamento entre usuário e evento e situação da inscrição.
- `events.data`: dados persistidos (criado no diretório de trabalho quando o sistema salva pela primeira vez).

Categorias disponíveis: Tecnologia, Educação, Música, Esporte, Cultura, Gastronomia e Outros.
