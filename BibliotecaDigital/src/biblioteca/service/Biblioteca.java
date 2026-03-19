package biblioteca.service;

import biblioteca.exception.LivroIndisponivelException;
import biblioteca.model.EmprestimoRegistro;
import biblioteca.model.Livro;
import biblioteca.model.Usuario;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

public class Biblioteca {
    private static final String DIRETORIO_DADOS = "data";
    private static final String ARQUIVO_LIVROS = DIRETORIO_DADOS + "/livros.dat";
    private static final String ARQUIVO_USUARIOS = DIRETORIO_DADOS + "/usuarios.dat";
    private static final String ARQUIVO_HISTORICO = DIRETORIO_DADOS + "/historico.dat";

    private List<Livro> livros;
    private List<Usuario> usuarios;
    private List<EmprestimoRegistro> historicoEmprestimos;

    public Biblioteca() {
        this.livros = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.historicoEmprestimos = new ArrayList<>();
        carregarDados();
    }

    public void cadastrarLivro(String titulo, String autor, int anoPublicacao) {
        Livro livro = new Livro(titulo.trim(), autor.trim(), anoPublicacao);
        if (livros.contains(livro)) {
            throw new IllegalArgumentException("Livro já cadastrado.");
        }
        livros.add(livro);
    }

    public void cadastrarUsuario(String nome, String email) {
        Usuario usuario = new Usuario(nome.trim(), email.trim());
        if (usuarios.contains(usuario)) {
            throw new IllegalArgumentException("Usuário com esse e-mail já cadastrado.");
        }
        usuarios.add(usuario);
    }

    public List<Livro> listarLivros() {
        return new ArrayList<>(livros);
    }

    public List<Usuario> listarUsuarios() {
        return new ArrayList<>(usuarios);
    }

    public Optional<Livro> buscarLivroPorTitulo(String titulo) {
        return livros.stream()
                .filter(l -> l.getTitulo().equalsIgnoreCase(titulo.trim()))
                .findFirst();
    }

    public List<Livro> listarLivrosPorAutor(String autor) {
        return livros.stream()
                .filter(l -> l.getAutor().equalsIgnoreCase(autor.trim()))
                .toList();
    }

    public Optional<Usuario> buscarUsuarioPorEmail(String email) {
        return usuarios.stream()
                .map(usuario -> Map.entry(usuario.getEmail().toLowerCase(), usuario))
                .filter(entry -> entry.getKey().equals(email.trim().toLowerCase()))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    public List<Livro> listarLivrosOrdenadosPorTitulo() {
        return livros.stream().sorted().toList();
    }

    public List<Livro> listarLivrosOrdenadosPorAno() {
        return livros.stream()
                .sorted(Comparator.comparingInt(Livro::getAnoPublicacao)
                        .thenComparing(Livro::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Map<String, List<Livro>> agruparLivrosPorAutor() {
        return livros.stream()
                .collect(Collectors.groupingBy(Livro::getAutor));
    }

    public List<Livro> listarLivrosDisponiveis() {
        return livros.stream()
                .filter(livro -> !livro.isEmprestado())
                .toList();
    }

    public List<Livro> listarLivrosEmprestados() {
        return livros.stream()
                .filter(Livro::isEmprestado)
                .toList();
    }

    public List<EmprestimoRegistro> listarHistoricoEmprestimos() {
        return new ArrayList<>(historicoEmprestimos);
    }

    public void emprestarLivro(String titulo, String emailUsuario) throws LivroIndisponivelException {
        Livro livro = buscarLivroPorTitulo(titulo)
                .orElseThrow(() -> new NoSuchElementException("Livro não encontrado."));

        Usuario usuario = buscarUsuarioPorEmail(emailUsuario)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado."));

        if (livro.isEmprestado()) {
            throw new LivroIndisponivelException("O livro '" + livro.getTitulo() + "' já está emprestado.");
        }

        livro.setEmprestado(true);
        historicoEmprestimos.add(new EmprestimoRegistro(livro.getTitulo(), usuario.getEmail(), LocalDateTime.now()));
    }

    public void devolverLivro(String titulo) {
        Livro livro = buscarLivroPorTitulo(titulo)
                .orElseThrow(() -> new NoSuchElementException("Livro não encontrado."));

        if (!livro.isEmprestado()) {
            throw new IllegalStateException("O livro informado não está emprestado.");
        }

        livro.setEmprestado(false);

        historicoEmprestimos.stream()
                .filter(registro -> registro.getTituloLivro().equalsIgnoreCase(titulo) && registro.estaAberto())
                .reduce((primeiro, segundo) -> segundo)
                .ifPresent(registro -> registro.registrarDevolucao(LocalDateTime.now()));
    }

    public void salvarDados() {
        File diretorio = new File(DIRETORIO_DADOS);
        if (!diretorio.exists()) {
            diretorio.mkdirs();
        }

        salvarLista(ARQUIVO_LIVROS, livros);
        salvarLista(ARQUIVO_USUARIOS, usuarios);
        salvarLista(ARQUIVO_HISTORICO, historicoEmprestimos);
    }

    @SuppressWarnings("unchecked")
    public void carregarDados() {
        livros = (List<Livro>) carregarLista(ARQUIVO_LIVROS);
        usuarios = (List<Usuario>) carregarLista(ARQUIVO_USUARIOS);
        historicoEmprestimos = (List<EmprestimoRegistro>) carregarLista(ARQUIVO_HISTORICO);
    }

    private void salvarLista(String caminhoArquivo, Object dados) {
        ObjectOutputStream oos = null;
        try {
            oos = new ObjectOutputStream(new FileOutputStream(caminhoArquivo));
            oos.writeObject(dados);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar dados em '" + caminhoArquivo + "': " + e.getMessage(), e);
        } finally {
            if (oos != null) {
                try {
                    oos.close();
                } catch (IOException e) {
                    System.err.println("Falha ao fechar arquivo: " + caminhoArquivo);
                }
            }
        }
    }

    private Object carregarLista(String caminhoArquivo) {
        File arquivo = new File(caminhoArquivo);
        if (!arquivo.exists() || arquivo.length() == 0) {
            return new ArrayList<>();
        }

        ObjectInputStream ois = null;
        try {
            ois = new ObjectInputStream(new FileInputStream(arquivo));
            return ois.readObject();
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Aviso: não foi possível carregar '" + caminhoArquivo + "'. Novo arquivo será criado.");
            return new ArrayList<>();
        } finally {
            if (ois != null) {
                try {
                    ois.close();
                } catch (IOException e) {
                    System.err.println("Falha ao fechar leitura do arquivo: " + caminhoArquivo);
                }
            }
        }
    }
}
