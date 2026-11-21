package biblioteca.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Aula 9: testes da colecao Acervo (Aula 5) e das suas excecoes (Aula 6).
 */
class AcervoTest {

    // O objeto testado fica num ATRIBUTO, para todos os testes o enxergarem.
    private Acervo acervo;

    // @BeforeEach roda ANTES DE CADA teste. Cada @Test recebe um acervo NOVO,
    // com os mesmos tres itens: o que um teste muda nao vaza para o outro.
    // Sem isso, o resultado dependeria da ordem em que os testes rodam.
    @BeforeEach
    void criarAcervoComTresItens() {
        acervo = new Acervo();
        acervo.adicionar(new Livro("Dom Casmurro", "Machado de Assis", 1899));
        acervo.adicionar(new Revista("Revista UBM Ciencia", 2026, 12, "Semestral"));
        acervo.adicionar(new Midia("Central do Brasil", 1998, "DVD", 113));
    }

    @Test
    void adicionarAumentaOTamanho() {
        acervo.adicionar(new Livro("O Cortico", "Aluisio Azevedo", 1890));

        assertEquals(4, acervo.tamanho());
    }

    @Test
    void cadaTesteRecebeUmAcervoNovo() {
        // Mesmo que adicionarAumentaOTamanho rode antes, aqui ainda sao 3:
        // o @BeforeEach criou outro acervo para este teste.
        assertEquals(3, acervo.tamanho());
    }

    @Test
    void adicionarItemRepetidoLancaExcecao() {
        // "O mesmo" e decidido pelo equals da Aula 5: tipo, titulo e ano.
        Livro repetido = new Livro("Dom Casmurro", "Machado de Assis", 1899);

        assertThrows(IllegalArgumentException.class, () -> acervo.adicionar(repetido));
        assertEquals(3, acervo.tamanho());   // e o acervo nao mudou
    }

    // buscarPorTitulo declara uma excecao VERIFICADA. O teste a repassa no
    // throws: se ela for lancada aqui, o JUnit marca o teste como falho.
    @Test
    void buscarPorTituloIgnoraMaiusculas() throws ItemNaoEncontradoException {
        ItemAcervo item = acervo.buscarPorTitulo("dom casmurro");

        assertEquals("Dom Casmurro", item.getTitulo());
    }

    @Test
    void buscarTituloInexistenteLancaExcecao() {
        ItemNaoEncontradoException erro = assertThrows(ItemNaoEncontradoException.class,
                () -> acervo.buscarPorTitulo("Iracema"));

        assertEquals("Item nao encontrado: Iracema", erro.getMessage());
    }
}
