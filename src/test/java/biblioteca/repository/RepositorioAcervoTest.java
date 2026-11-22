package biblioteca.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import biblioteca.model.Acervo;
import biblioteca.model.ItemAcervo;
import biblioteca.model.ItemNaoEncontradoException;
import biblioteca.model.Livro;
import biblioteca.model.Midia;
import biblioteca.model.StatusItem;
import biblioteca.model.Usuario;

/**
 * desafio-09: os testes do repositorio, usando uma pasta temporaria para nao
 * tocar a pasta dados do projeto.
 */
class RepositorioAcervoTest {

    @TempDir
    Path pasta;

    @Test
    void salvarECarregarDevolveOMesmoAcervo()
            throws IOException, ItemNaoEncontradoException {
        Path arquivo = pasta.resolve("acervo.csv");
        RepositorioAcervo repositorio = new RepositorioAcervo(arquivo);

        Acervo acervo = new Acervo();
        acervo.adicionar(new Livro("Dom Casmurro", "Machado de Assis", 1899));
        acervo.adicionar(new Midia("Central do Brasil", 1998, "DVD", 113));
        Usuario ana = new Usuario("Ana Souza", "2026101");
        acervo.buscarPorTitulo("Dom Casmurro")
                .emprestar(ana, LocalDate.of(2026, 10, 16));

        repositorio.salvar(acervo);
        Acervo carregado = repositorio.carregar();

        assertEquals(2, carregado.tamanho());
        ItemAcervo livro = carregado.buscarPorTitulo("Dom Casmurro");
        assertEquals(StatusItem.EMPRESTADO, livro.getStatus());
        assertEquals(LocalDate.of(2026, 10, 30), livro.getDataDevolucaoPrevista());
    }

    @Test
    void linhaEmprestadaSemDataEIgnorada() throws IOException {
        Path arquivo = pasta.resolve("acervo.csv");
        RepositorioAcervo repositorio = new RepositorioAcervo(arquivo);

        Acervo acervo = new Acervo();
        acervo.adicionar(new Livro("Dom Casmurro", "Machado de Assis", 1899));
        repositorio.salvar(acervo);

        String linha = "Livro;Sem Data;2000;EMPRESTADO;;Autor;10";
        Files.writeString(arquivo, linha + "\n", StandardOpenOption.APPEND);

        Acervo carregado = repositorio.carregar();

        assertEquals(1, carregado.tamanho());
    }
}
