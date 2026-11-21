package biblioteca.model;

/**
 * Exercicio individual da Aula 6: substitui o null de usuarios.get(...)
 * quando a matricula digitada nao existe no cadastro.
 */
public class UsuarioNaoEncontradoException extends Exception {

    private static final long serialVersionUID = 1L;

    public UsuarioNaoEncontradoException(String matricula) {
        super("Usuario nao encontrado: matricula " + matricula);
    }
}
