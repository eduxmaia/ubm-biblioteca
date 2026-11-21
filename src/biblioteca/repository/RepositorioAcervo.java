package biblioteca.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Aula 8: o repositorio CONHECE o modelo (precisa criar e ler os objetos),
// mas o modelo nao conhece o repositorio. A seta aponta para um lado so.
import biblioteca.model.Acervo;
import biblioteca.model.ItemAcervo;
import biblioteca.model.Jornal;
import biblioteca.model.Livro;
import biblioteca.model.Midia;
import biblioteca.model.Revista;
import biblioteca.model.StatusItem;

/**
 * O REPOSITORIO do acervo: a unica classe que sabe ONDE e COMO o acervo fica
 * guardado entre uma execucao e outra. Quem usa pede "salvar" e "carregar" e
 * nao precisa saber se por tras ha um arquivo, um banco de dados ou a nuvem.
 * Hoje: um arquivo de texto, uma linha por item.
 * Aula 8: camada REPOSITORY. O formato da linha, que na Aula 7 estava
 * espalhado pelo modelo (paraLinha e camposDaLinha), mora agora inteiro aqui:
 * quem GRAVA e quem LE o formato estao no mesmo arquivo, lado a lado.
 * Na fase Spring, o mesmo papel sera de um JpaRepository sobre o PostgreSQL.
 */
public class RepositorioAcervo {

    // Separador dos campos na linha do arquivo. Veio de ItemAcervo (Aula 7):
    // o separador e um detalhe do ARQUIVO, nao do item da biblioteca.
    public static final String SEPARADOR = ";";

    // Primeira linha do arquivo: documenta o formato para quem o abrir.
    // Linhas que comecam com # sao ignoradas na leitura.
    private static final String CABECALHO = "# tipo;titulo;ano;status;devolucao;campos do tipo";

    // Path: o CAMINHO do arquivo, independente do sistema operacional
    // (Windows usa \, Linux usa / -- Path.of resolve isso sozinho).
    private final Path arquivo;

    public RepositorioAcervo(Path arquivo) {
        this.arquivo = arquivo;
    }

    public Path getArquivo() {
        return arquivo;
    }

    // Na primeira execucao o arquivo ainda nao existe.
    public boolean existe() {
        return Files.exists(arquivo);
    }

    // ----- GRAVAR: objetos -> linhas de texto -> disco -----
    // IOException e VERIFICADA: disco cheio, pasta sem permissao... O compilador
    // obriga quem chama a decidir o que fazer -- e o JDK aplicando o mesmo
    // criterio que adotamos para as nossas excecoes na Aula 6.
    public void salvar(Acervo acervo) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);
        for (ItemAcervo item : acervo.getItens()) {
            linhas.add(paraLinha(item));        // Aula 8: o repositorio monta a linha
        }
        Path pasta = arquivo.getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);     // cria "dados" se ainda nao existir
        }
        Files.write(arquivo, linhas);           // UTF-8, um elemento por linha
    }

    // Aula 8: o antigo ItemAcervo.paraLinha(), agora do lado de quem grava.
    // A parte COMUM vem dos getters da superclasse; a parte do TIPO, de camposDoTipo.
    // Exemplo: Livro;Dom Casmurro;1899;EMPRESTADO;2026-10-30;Machado de Assis;0
    private String paraLinha(ItemAcervo item) {
        // No ARQUIVO a data vai em ISO (2026-10-30), o formato que o
        // LocalDate.toString() produz e o LocalDate.parse() le de volta.
        LocalDate prevista = item.getDataDevolucaoPrevista();
        String devolucao = (prevista == null) ? "" : prevista.toString();
        return item.getTipo() + SEPARADOR + item.getTitulo() + SEPARADOR +
                item.getAnoPublicacao()
                + SEPARADOR + item.getStatus().name() + SEPARADOR + devolucao
                + SEPARADOR + camposDoTipo(item);
    }

    // Aula 8: o antigo camposDaLinha() das quatro subclasses, reunido em um lugar.
    // switch com PADROES DE TIPO (Java 21): "case Livro l" testa se o item e um
    // Livro e, se for, ja o entrega na variavel l, com os metodos de Livro.
    // SEM default: ItemAcervo e sealed, e o compilador sabe que so existem estes
    // quatro tipos. Se um quinto entrar no permits, este switch deixa de compilar
    // -- a mesma cobranca que o metodo abstrato camposDaLinha() fazia na Aula 7.
    private String camposDoTipo(ItemAcervo item) {
        return switch (item) {
            case Livro l -> l.getAutor() + SEPARADOR + l.getNumeroPaginas();
            case Revista r -> r.getEdicao() + SEPARADOR + r.getPeriodicidade();
            case Midia m -> m.getFormato() + SEPARADOR + m.getDuracaoMinutos();
            // A data da edicao entra em ISO (2026-08-28): concatenar chama toString().
            case Jornal j -> j.getDataEdicao() + SEPARADOR + j.getEditoria();
        };
    }

    // ----- LER: disco -> linhas de texto -> objetos -----
    // desafio-07: carga TOLERANTE. Uma linha estragada (editada a mao, por
    // exemplo) e ignorada com aviso -- e as outras continuam sendo lidas.
    public Acervo carregar() throws IOException {
        Acervo acervo = new Acervo();
        List<String> linhas = Files.readAllLines(arquivo);
        for (int i = 0; i < linhas.size(); i++) {      // indice: queremos o NUMERO da linha
            String linha = linhas.get(i);
            if (linha.isBlank() || linha.startsWith("#")) {
                continue;                        // pula comentario e linha vazia
            }
            try {
                acervo.adicionar(criarItem(linha));
            } catch (IllegalArgumentException | IndexOutOfBoundsException
                     | DateTimeException e) {
                // IllegalArgumentException cobre NumberFormatException (filha
                // dela), valueOf invalido, tipo desconhecido, item duplicado e,
                // desde a Aula 8, a situacao incoerente recusada por restaurarSituacao.
                // IndexOutOfBounds: linha com campos a menos.
                // DateTimeException: data invalida (mae da DateTimeParseException).
                System.out.println("Linha " + (i + 1) + " ignorada: " + e.getMessage());
            }
        }
        return acervo;
    }

    // Uma linha de texto vira UM objeto do tipo certo.
    private ItemAcervo criarItem(String linha) {
        // split corta a linha no separador. O -1 preserva campos vazios
        // no FIM da linha (sem ele, "a;b;;" teria 2 campos, e nao 4).
        String[] campos = linha.split(SEPARADOR, -1);
        String titulo = campos[1];
        int ano = Integer.parseInt(campos[2]);

        // switch como EXPRESSAO: cada caso PRODUZ um valor, que vai para "item".
        // O campo 0 diz o tipo; os campos 5 em diante sao os do tipo.
        // Aqui o default continua: o switch e sobre uma String, e String nao e sealed.
        ItemAcervo item = switch (campos[0]) {
            case "Livro" -> new Livro(titulo, campos[5], ano, Integer.parseInt(campos[6]));
            case "Revista" -> new Revista(titulo, ano, Integer.parseInt(campos[5]),
                    campos[6]);
            case "Midia" -> new Midia(titulo, ano, campos[5], Integer.parseInt(campos[6]));
            // O ano do jornal vem da propria data da edicao (campo 5).
            case "Jornal" -> new Jornal(titulo, LocalDate.parse(campos[5]), campos[6]);
            default -> throw new IllegalArgumentException("Tipo desconhecido: " +
                    campos[0]);
        };

        // valueOf: o texto "EMPRESTADO" volta a ser a constante EMPRESTADO.
        StatusItem status = StatusItem.valueOf(campos[3]);
        // No arquivo a data esta em ISO (2026-10-30): LocalDate.parse le sem formatador.
        LocalDate devolucao = campos[4].isEmpty() ? null : LocalDate.parse(campos[4]);
        // Aula 8: metodo PUBLIC do modelo, que recusa status e data incoerentes.
        item.restaurarSituacao(status, devolucao);
        return item;
    }
}
