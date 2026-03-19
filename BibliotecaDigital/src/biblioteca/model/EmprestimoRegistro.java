package biblioteca.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EmprestimoRegistro implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String tituloLivro;
    private final String emailUsuario;
    private final LocalDateTime dataEmprestimo;
    private LocalDateTime dataDevolucao;

    public EmprestimoRegistro(String tituloLivro, String emailUsuario, LocalDateTime dataEmprestimo) {
        this.tituloLivro = tituloLivro;
        this.emailUsuario = emailUsuario;
        this.dataEmprestimo = dataEmprestimo;
    }

    public String getTituloLivro() {
        return tituloLivro;
    }

    public String getEmailUsuario() {
        return emailUsuario;
    }

    public LocalDateTime getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDateTime getDataDevolucao() {
        return dataDevolucao;
    }

    public void registrarDevolucao(LocalDateTime dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public boolean estaAberto() {
        return dataDevolucao == null;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return "EmprestimoRegistro{" +
                "tituloLivro='" + tituloLivro + '\'' +
                ", emailUsuario='" + emailUsuario + '\'' +
                ", dataEmprestimo=" + dataEmprestimo.format(formatter) +
                ", dataDevolucao=" + (dataDevolucao == null ? "PENDENTE" : dataDevolucao.format(formatter)) +
                '}';
    }
}
