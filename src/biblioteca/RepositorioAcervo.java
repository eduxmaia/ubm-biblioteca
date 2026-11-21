package biblioteca;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * O REPOSITORIO do acervo: a unica classe que sabe ONDE e COMO o acervo fica
 * guardado entre uma execucao e outra. Quem usa pede "salvar" e "carregar" e
 * nao precisa saber se por tras ha um arquivo, um banco de dados ou a nuvem.
 * Hoje (Aula 7): um arquivo de texto, uma linha por item.
 * Na fase Spring, o mesmo papel sera de um JpaRepository sobre o PostgreSQL.
 */
public class RepositorioAcervo {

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
            linhas.add(item.paraLinha());       // polimorfismo: cada tipo sabe o seu
        }
        Path pasta = arquivo.getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);     // cria "dados" se ainda nao existir
        }
        Files.write(arquivo, linhas);           // UTF-8, um elemento por linha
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
                // dela), valueOf invalido, tipo desconhecido e item duplicado.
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
        String[] campos = linha.split(ItemAcervo.SEPARADOR, -1);
        String titulo = campos[1];
        int ano = Integer.parseInt(campos[2]);

        // switch como EXPRESSAO: cada caso PRODUZ um valor, que vai para "item".
        // O campo 0 diz o tipo; os campos 5 em diante sao os do tipo.
        ItemAcervo item = switch (campos[0]) {
            case "Livro" -> new Livro(titulo, campos[5], ano, Integer.parseInt(campos[6]));
            case "Revista" -> new Revista(titulo, ano, Integer.parseInt(campos[5]), campos[6]);
            case "Midia" -> new Midia(titulo, ano, campos[5], Integer.parseInt(campos[6]));
            // O ano do jornal vem da propria data da edicao (campo 5).
            case "Jornal" -> new Jornal(titulo, LocalDate.parse(campos[5]), campos[6]);
            default -> throw new IllegalArgumentException("Tipo desconhecido: " + campos[0]);
        };

        // valueOf: o texto "EMPRESTADO" volta a ser a constante EMPRESTADO.
        StatusItem status = StatusItem.valueOf(campos[3]);
        // No arquivo a data esta em ISO (2026-10-30): LocalDate.parse le sem formatador.
        LocalDate devolucao = campos[4].isEmpty() ? null : LocalDate.parse(campos[4]);
        item.restaurarSituacao(status, devolucao);
        return item;
    }
}
