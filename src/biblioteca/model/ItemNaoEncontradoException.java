package biblioteca.model;

/**
 * Lancada quando uma busca no acervo nao encontra o titulo pedido.
 * Substitui o "return null" da Aula 5: quem busca agora e OBRIGADO,
 * pelo compilador, a decidir o que fazer quando o item nao existe.
 *
 * extends Exception -> excecao VERIFICADA (checked). Nao encontrar um
 * titulo digitado e uma situacao ESPERADA do dominio, e quem chama tem
 * como reagir a ela: avisar o usuario, pedir outro titulo.
 */
public class ItemNaoEncontradoException extends Exception {

    // Toda excecao e Serializable, e o VS Code avisa quando este campo
    // falta. Nao e assunto desta aula: basta declara-lo assim.
    private static final long serialVersionUID = 1L;

    // Recebe o dado do dominio e monta a mensagem em um lugar so.
    // super(...) entrega a mensagem a Exception, que a devolve em getMessage().
    public ItemNaoEncontradoException(String titulo) {
        super("Item nao encontrado: " + titulo);
    }
}
