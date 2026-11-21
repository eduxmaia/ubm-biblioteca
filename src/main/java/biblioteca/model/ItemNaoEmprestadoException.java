package biblioteca.model;

/**
 * desafio-08: lancada quando alguem tenta devolver um item que nao esta
 * emprestado. Por analogia com ItemIndisponivelException.
 */
public class ItemNaoEmprestadoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ItemNaoEmprestadoException(ItemAcervo item) {
        super(item.getTitulo() + " nao esta emprestado ("
                + item.getStatus().getDescricao() + ")");
    }
}
