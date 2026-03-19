# Sistema de Gerenciamento de Biblioteca Digital

Projeto em Java para cadastro de livros e usuários, empréstimos, devoluções e persistência com serialização em arquivos `.dat`.

## Funcionalidades

- Cadastro de livros
- Listagem de livros com status de disponibilidade
- Busca de livro por título com `Stream`
- Ordenação por título (`Comparable`) e por ano (`Comparator` + lambda)
- Cadastro e listagem de usuários
- Empréstimo e devolução de livros
- Exceção personalizada `LivroIndisponivelException`
- Persistência automática em arquivos `.dat`
- Filtros com programação funcional
- Agrupamento de livros por autor
- Extras:
  - listar disponíveis
  - listar emprestados
  - histórico de empréstimos

## Estrutura

```text
BibliotecaDigital/
├── data/
├── src/
│   └── biblioteca/
│       ├── app/
│       │   └── Main.java
│       ├── exception/
│       │   └── LivroIndisponivelException.java
│       ├── model/
│       │   ├── Livro.java
│       │   ├── Usuario.java
│       │   └── EmprestimoRegistro.java
│       └── service/
│           └── Biblioteca.java
└── README.md
```

## Como compilar

```bash
javac -d out $(find src -name "*.java")
```

## Como executar

```bash
java -cp out biblioteca.app.Main
```

## Como subir para o GitHub

```bash
git init
git add .
git commit -m "feat: sistema de gerenciamento de biblioteca digital"
git branch -M main
git remote add origin https://github.com/SEU-USUARIO/SEU-REPOSITORIO.git
git push -u origin main
```

## Observações

- Os arquivos `.dat` são criados automaticamente dentro da pasta `data/`.
- Ao encerrar o sistema, os dados são salvos automaticamente.
