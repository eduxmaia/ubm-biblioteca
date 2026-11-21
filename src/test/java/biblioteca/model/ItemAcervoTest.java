package biblioteca.model;

// Aula 9: "import static" traz os METODOS estaticos de Assertions para dentro
// do arquivo. Sem ele, escreveriamos Assertions.assertEquals(...) toda vez.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Aula 9: os primeiros testes automatizados do projeto.
 *
 * O arquivo mora em src/test/java/biblioteca/model -- o MESMO pacote da
 * classe testada, em outra pasta. O Maven junta as duas arvores na hora
 * de testar, mas so a de src/main/java vai para o .jar.
 *
 * Cada metodo @Test e um teste independente, com tres tempos:
 *   ARRANJO  -> monta o cenario (cria os objetos);
 *   ACAO     -> executa o que esta sendo testado;
 *   VERIFICACAO -> compara o resultado com o esperado (assertEquals...).
 */
class ItemAcervoTest {

    // Um usuario qualquer: os emprestimos precisam de alguem.
    private final Usuario ana = new Usuario("Ana Souza", "2026101");

    // ----- POLIMORFISMO (Aula 3/4): cada tipo responde com o seu prazo -----

    @Test
    void cadaTipoTemOSeuPrazo() {
        // ARRANJO: as variaveis sao do tipo ItemAcervo; os objetos, nao.
        ItemAcervo livro = new Livro("Dom Casmurro", "Machado de Assis", 1899);
        ItemAcervo revista = new Revista("Revista UBM Ciencia", 2026, 12, "Semestral");
        ItemAcervo midia = new Midia("Central do Brasil", 1998, "DVD", 113);
        ItemAcervo jornal = new Jornal("Jornal de Barra Mansa",
                LocalDate.of(2026, 8, 28), "Cidades");

        // ACAO + VERIFICACAO: assertEquals(ESPERADO, OBTIDO) -- nessa ordem.
        // Se trocar a ordem, o teste continua funcionando, mas a mensagem de
        // falha fica invertida e engana quem le.
        assertEquals(14, livro.calcularPrazoDevolucao());
        assertEquals(7, revista.calcularPrazoDevolucao());
        assertEquals(3, midia.calcularPrazoDevolucao());
        assertEquals(1, jornal.calcularPrazoDevolucao());
    }

    // ----- DATAS (Aula 7): o prazo vira uma data no calendario -----

    @Test
    void emprestarCalculaADataDeDevolucao() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", 1899);

        livro.emprestar(ana, LocalDate.of(2026, 10, 16));   // imprime: e a divida da Aula 8

        assertEquals(StatusItem.EMPRESTADO, livro.getStatus());
        assertEquals(LocalDate.of(2026, 10, 30), livro.getDataDevolucaoPrevista());
    }

    @Test
    void prazoAtravessaAViradaDoMes() {
        Midia midia = new Midia("Central do Brasil", 1998, "DVD", 113);

        // 30/10 + 3 dias: plusDays sabe que outubro tem 31 dias.
        midia.emprestar(ana, LocalDate.of(2026, 10, 30));

        assertEquals(LocalDate.of(2026, 11, 2), midia.getDataDevolucaoPrevista());
    }

    @Test
    void atrasoSoComecaDepoisDoPrazo() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", 1899);
        livro.emprestar(ana, LocalDate.of(2026, 10, 16));   // devolver ate 30/10

        // A FRONTEIRA: no ultimo dia do prazo ainda nao ha atraso.
        // Erros de "um a mais, um a menos" moram exatamente aqui.
        assertEquals(0, livro.diasDeAtraso(LocalDate.of(2026, 10, 30)));
        assertEquals(4, livro.diasDeAtraso(LocalDate.of(2026, 11, 3)));
    }

    // ----- EXCECOES (Aula 6): o teste tambem verifica o que deve DAR ERRADO -----

    @Test
    void restaurarSituacaoRecusaEmprestadoSemData() {
        Livro livro = new Livro("Dom Casmurro", "Machado de Assis", 1899);

        // assertThrows(TIPO, ACAO): passa SE a acao lancar aquele tipo de excecao.
        // A acao vai numa lambda "() -> ..." porque o JUnit precisa executa-la
        // DENTRO dele, para capturar a excecao. Se nada for lancado, o teste falha.
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> livro.restaurarSituacao(StatusItem.EMPRESTADO, null));

        // assertThrows devolve a excecao capturada: da para conferir a mensagem.
        assertEquals("Item emprestado sem data de devolucao: Dom Casmurro", erro.getMessage());
    }
}
