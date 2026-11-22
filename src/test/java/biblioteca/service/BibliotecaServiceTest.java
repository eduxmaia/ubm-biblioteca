package biblioteca.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import biblioteca.model.Acervo;
import biblioteca.model.ItemAcervo;
import biblioteca.model.ItemIndisponivelException;
import biblioteca.model.ItemNaoEmprestadoException;
import biblioteca.model.ItemNaoEncontradoException;
import biblioteca.model.Livro;
import biblioteca.model.Midia;
import biblioteca.model.StatusItem;
import biblioteca.model.Usuario;
import biblioteca.model.UsuarioNaoEncontradoException;

/**
 * Aula 9: testes das REGRAS DE USO, que moram no servico desde a Aula 8.
 *
 * Aqui aparece o premio da injecao pelo construtor: como o servico RECEBE
 * as suas pecas, o teste pode entregar pecas montadas so para ele --
 * um acervo pequeno, um usuario, e nenhum arquivo em disco.
 */
class BibliotecaServiceTest {

    private BibliotecaService servico;
    private Usuario ana;

    @BeforeEach
    void montarServico() {
        Acervo acervo = new Acervo();
        acervo.adicionar(new Livro("Dom Casmurro", "Machado de Assis", 1899));
        acervo.adicionar(new Livro("O Cortico", "Aluisio Azevedo", 1890));
        acervo.adicionar(new Midia("Central do Brasil", 1998, "DVD", 113));

        ana = new Usuario("Ana Souza", "2026101");
        Map<String, Usuario> usuarios = new HashMap<>();
        usuarios.put(ana.getMatricula(), ana);

        // Os dois repositorios vao como null: nenhum destes testes chama
        // salvar(), e o servico so usa os repositorios ao salvar.
        // Testar a gravacao em arquivo e o desafio da semana.
        servico = new BibliotecaService(acervo, usuarios, null, null);
    }

    // Os metodos do servico declaram excecoes VERIFICADAS; o teste as repassa.
    @Test
    void emprestarMudaStatusEMarcaADevolucao()
            throws ItemNaoEncontradoException, ItemIndisponivelException {
        servico.emprestar("Dom Casmurro", ana, LocalDate.of(2026, 10, 16));

        ItemAcervo livro = servico.buscarPorTitulo("Dom Casmurro");
        assertEquals(StatusItem.EMPRESTADO, livro.getStatus());
        assertEquals(LocalDate.of(2026, 10, 30), livro.getDataDevolucaoPrevista());
    }

    @Test
    void emprestarItemJaEmprestadoLancaExcecao()
            throws ItemNaoEncontradoException, ItemIndisponivelException {
        servico.emprestar("Dom Casmurro", ana, LocalDate.of(2026, 10, 16));

        // A segunda tentativa precisa ser RECUSADA pela regra do servico.
        ItemIndisponivelException erro = assertThrows(ItemIndisponivelException.class,
                () -> servico.emprestar("Dom Casmurro", ana, LocalDate.of(2026, 10, 17)));

        assertEquals("Dom Casmurro esta indisponivel (Emprestado)", erro.getMessage());
    }

    @Test
    void buscarUsuarioInexistenteLancaExcecao() {
        UsuarioNaoEncontradoException erro = assertThrows(UsuarioNaoEncontradoException.class,
                () -> servico.buscarUsuario("2026999"));

        assertEquals("Usuario nao encontrado: matricula 2026999", erro.getMessage());
    }

    @Test
    void listarAtrasadosDevolveSoQuemPassouDoPrazo()
            throws ItemNaoEncontradoException, ItemIndisponivelException {
        LocalDate dia16 = LocalDate.of(2026, 10, 16);
        servico.emprestar("Dom Casmurro", ana, dia16);        // livro: ate 30/10
        servico.emprestar("Central do Brasil", ana, dia16);   // midia: ate 19/10

        List<ItemAcervo> atrasados = servico.listarAtrasados(LocalDate.of(2026, 10, 20));

        // Em 20/10 so a midia (3 dias de prazo) passou do prazo.
        assertEquals(1, atrasados.size());
        assertEquals("Central do Brasil", atrasados.get(0).getTitulo());
    }

    // ----- desafio-09: os testes do desafio-08 -----

    @Test
    void devolverItemNaoEmprestadoLancaExcecao() {
        ItemNaoEmprestadoException erro = assertThrows(ItemNaoEmprestadoException.class,
                () -> servico.devolver("O Cortico", LocalDate.of(2026, 10, 16)));

        assertEquals("O Cortico nao esta emprestado (Disponivel)", erro.getMessage());
    }

    @Test
    void cadastrarMatriculaDuplicadaLancaExcecao() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> servico.cadastrarUsuario("Outro Nome", "2026101",
                        "Direito", "x@y"));

        assertEquals("Matricula ja cadastrada: 2026101", erro.getMessage());
        assertEquals(1, servico.quantidadeUsuarios());
    }

    @Test
    void listarUsuariosDevolveEmOrdemAlfabetica() {
        servico.cadastrarUsuario("Bruno Lima", "2026102", "Sistemas de Informacao", "b@x");
        servico.cadastrarUsuario("Carla Mendes", "2026103", "Engenharia de Software", "c@x");

        List<Usuario> usuarios = servico.listarUsuarios();

        assertEquals("Ana Souza", usuarios.get(0).getNome());
        assertEquals("Bruno Lima", usuarios.get(1).getNome());
        assertEquals("Carla Mendes", usuarios.get(2).getNome());
    }
}
