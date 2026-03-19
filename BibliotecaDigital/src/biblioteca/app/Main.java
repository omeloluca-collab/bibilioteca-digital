package biblioteca.app;

import biblioteca.exception.LivroIndisponivelException;
import biblioteca.model.EmprestimoRegistro;
import biblioteca.model.Livro;
import biblioteca.model.Usuario;
import biblioteca.service.Biblioteca;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        boolean executando = true;

        try {
            while (executando) {
                exibirMenu();
                int opcao = lerInteiro("Escolha uma opção: ");

                try {
                    switch (opcao) {
                        case 1 -> cadastrarLivro(biblioteca);
                        case 2 -> listarLivros(biblioteca.listarLivros());
                        case 3 -> buscarLivroPorTitulo(biblioteca);
                        case 4 -> listarLivros(biblioteca.listarLivrosOrdenadosPorTitulo());
                        case 5 -> listarLivros(biblioteca.listarLivrosOrdenadosPorAno());
                        case 6 -> cadastrarUsuario(biblioteca);
                        case 7 -> listarUsuarios(biblioteca.listarUsuarios());
                        case 8 -> emprestarLivro(biblioteca);
                        case 9 -> devolverLivro(biblioteca);
                        case 10 -> listarLivrosPorAutor(biblioteca);
                        case 11 -> buscarUsuarioPorEmail(biblioteca);
                        case 12 -> agruparLivrosPorAutor(biblioteca);
                        case 13 -> listarLivros(biblioteca.listarLivrosDisponiveis());
                        case 14 -> listarLivros(biblioteca.listarLivrosEmprestados());
                        case 15 -> listarHistorico(biblioteca);
                        case 0 -> {
                            executando = false;
                            System.out.println("Encerrando sistema...");
                        }
                        default -> System.out.println("Opção inválida.");
                    }
                } catch (LivroIndisponivelException | IllegalStateException | IllegalArgumentException e) {
                    System.out.println("Erro de negócio: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("Erro inesperado: " + e.getMessage());
                }
            }
        } finally {
            biblioteca.salvarDados();
            scanner.close();
            System.out.println("Dados salvos com sucesso.");
        }
    }

    private static void exibirMenu() {
        System.out.println("\n===== BIBLIOTECA DIGITAL =====");
        System.out.println("1. Cadastrar livro");
        System.out.println("2. Listar todos os livros");
        System.out.println("3. Buscar livro por título");
        System.out.println("4. Ordenar livros por título");
        System.out.println("5. Ordenar livros por ano");
        System.out.println("6. Cadastrar usuário");
        System.out.println("7. Listar usuários");
        System.out.println("8. Realizar empréstimo");
        System.out.println("9. Devolver livro");
        System.out.println("10. Listar livros por autor");
        System.out.println("11. Buscar usuário por e-mail");
        System.out.println("12. Agrupar livros por autor");
        System.out.println("13. Listar livros disponíveis");
        System.out.println("14. Listar livros emprestados");
        System.out.println("15. Exibir histórico de empréstimos");
        System.out.println("0. Sair");
    }

    private static void cadastrarLivro(Biblioteca biblioteca) {
        System.out.print("Título: ");
        String titulo = scanner.nextLine();
        System.out.print("Autor: ");
        String autor = scanner.nextLine();
        int ano = lerInteiro("Ano de publicação: ");

        biblioteca.cadastrarLivro(titulo, autor, ano);
        System.out.println("Livro cadastrado com sucesso.");
    }

    private static void listarLivros(List<Livro> livros) {
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }
        livros.forEach(System.out::println);
    }

    private static void buscarLivroPorTitulo(Biblioteca biblioteca) {
        System.out.print("Digite o título: ");
        String titulo = scanner.nextLine();
        biblioteca.buscarLivroPorTitulo(titulo)
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Livro não encontrado."));
    }

    private static void cadastrarUsuario(Biblioteca biblioteca) {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        biblioteca.cadastrarUsuario(nome, email);
        System.out.println("Usuário cadastrado com sucesso.");
    }

    private static void listarUsuarios(List<Usuario> usuarios) {
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário encontrado.");
            return;
        }
        usuarios.forEach(System.out::println);
    }

    private static void emprestarLivro(Biblioteca biblioteca) throws LivroIndisponivelException {
        System.out.print("Título do livro: ");
        String titulo = scanner.nextLine();
        System.out.print("E-mail do usuário: ");
        String email = scanner.nextLine();

        biblioteca.emprestarLivro(titulo, email);
        System.out.println("Empréstimo realizado com sucesso.");
    }

    private static void devolverLivro(Biblioteca biblioteca) {
        System.out.print("Título do livro para devolução: ");
        String titulo = scanner.nextLine();
        biblioteca.devolverLivro(titulo);
        System.out.println("Livro devolvido com sucesso.");
    }

    private static void listarLivrosPorAutor(Biblioteca biblioteca) {
        System.out.print("Autor: ");
        String autor = scanner.nextLine();
        listarLivros(biblioteca.listarLivrosPorAutor(autor));
    }

    private static void buscarUsuarioPorEmail(Biblioteca biblioteca) {
        System.out.print("E-mail: ");
        String email = scanner.nextLine();
        biblioteca.buscarUsuarioPorEmail(email)
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Usuário não encontrado."));
    }

    private static void agruparLivrosPorAutor(Biblioteca biblioteca) {
        Map<String, List<Livro>> grupos = biblioteca.agruparLivrosPorAutor();
        if (grupos.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }

        grupos.forEach((autor, livros) -> {
            System.out.println("\nAutor: " + autor);
            livros.forEach(System.out::println);
        });
    }

    private static void listarHistorico(Biblioteca biblioteca) {
        List<EmprestimoRegistro> historico = biblioteca.listarHistoricoEmprestimos();
        if (historico.isEmpty()) {
            System.out.println("Nenhum empréstimo registrado.");
            return;
        }
        historico.forEach(System.out::println);
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                int valor = Integer.parseInt(scanner.nextLine());
                return valor;
            } catch (NumberFormatException | InputMismatchException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }
}
