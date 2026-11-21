package biblioteca.model;

/**
 * Lancada quando o item existe, mas o seu status nao permite o emprestimo:
 * emprestado, reservado, em manutencao ou EXTRAVIADO.
 * E assim que o extravio, plantado no enum desde a Aula 4, ganha tratamento.
 *
 * Tambem e VERIFICADA: item indisponivel e situacao normal da biblioteca,
 * e quem pede o emprestimo precisa saber reagir a ela.
 */
public class ItemIndisponivelException extends Exception {

    private static final long serialVersionUID = 1L;

    // Recebe o proprio item: a mensagem sai com o titulo E o motivo.
    public ItemIndisponivelException(ItemAcervo item) {
        super(item.getTitulo() + " esta indisponivel ("
                + item.getStatus().getDescricao() + ")");
    }
}
