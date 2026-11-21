package biblioteca;

import java.util.Objects;

public class Usuario {
    private String nome;
    private String matricula;
    private String curso;
    private String email;

    public Usuario(String nome, String matricula) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome obrigatorio");
        }
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("Matricula obrigatoria");
        }
        this.nome = nome;
        this.matricula = matricula;
    }

    public Usuario(String nome, String matricula, String curso) {
        this(nome, matricula);
        this.curso = curso;
    }

    public Usuario(String nome, String matricula, String curso, String email) {
        this(nome, matricula);
        this.curso = curso;
        this.email = email;
    }

    public void exibirFicha() {
        System.out.println("--- Usuario ---");
        System.out.println("Nome : " + nome);
        System.out.println("Matricula : " + matricula);
        System.out.println("Curso : " + curso);
        System.out.println("Email : " + email);
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // desafio-07: a linha do arquivo -> nome;matricula;curso;email
    public String paraLinha() {
        String sep = ItemAcervo.SEPARADOR;
        return nome + sep + matricula + sep + curso + sep + email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario)) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(matricula, usuario.matricula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricula);
    }

    @Override
    public String toString() {
        return nome + " (" + matricula + ")";
    }
}