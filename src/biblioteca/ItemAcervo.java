package biblioteca;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Superclasse ABSTRATA de todo item do acervo (livro, revista, midia, jornal).
 * Nao pode ser instanciada: "item generico" nao existe na biblioteca real.
 * Implementa Emprestavel: todo item do acervo sabe ser emprestado.
 * Implementa Comparable: todo item sabe dizer se vem antes ou depois de outro
 * (a ordem natural do acervo e por titulo, com desempate pelo ano).
 */
public abstract class ItemAcervo implements Emprestavel, Comparable<ItemAcervo> {
    // static final: constante da CLASSE. Nome em MAIUSCULAS, por convencao.
    public static final int PRAZO_PADRAO = 7;

    // Separador dos campos na linha do arquivo (Aula 7). Usado pelas
    // subclasses e pelo RepositorioAcervo: um lugar so para mudar.
    public static final String SEPARADOR = ";";

    // static: pertence a classe, nao ao objeto. Um contador para todos.
    private static int totalItens = 0;
    // Atributos comuns a todo item. Permanecem private mesmo para as
    // subclasses: elas acessam pelos getters (norma do projeto).
    // final: recebe valor no construtor e nunca mais muda. Titulo e identidade.
    private final String titulo;
    // O ano compoe a identidade (Aula 5). Com um unico construtor que
    // atribui (Aula 6), ele finalmente pode ser final, como o titulo.
    private final int anoPublicacao;
    private StatusItem status;

    // Aula 7: a data limite do emprestimo, um LocalDate de verdade.
    // REGRA (invariante): so tem valor enquanto o item esta EMPRESTADO;
    // em qualquer outro status vale null. Todo metodo que muda o status
    // cuida tambem desta data.
    private LocalDate dataDevolucaoPrevista;

    // Construtor minimo: delega ao completo com ano 0. A partir da Aula 6
    // o encadeamento se INVERTE: toda construcao passa pela validacao abaixo.
    public ItemAcervo(String titulo) {
        this(titulo, 0);
    }

    // Construtor completo: o UNICO que valida e atribui.
    public ItemAcervo(String titulo, int anoPublicacao) {
        // Dado invalido nao e situacao a tratar: e erro de quem constroi.
        // IllegalArgumentException e NAO verificada (filha de RuntimeException).
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Titulo obrigatorio");
        }
        if (anoPublicacao < 0) {
            throw new IllegalArgumentException("Ano invalido: " + anoPublicacao);
        }
        // So chega aqui o que passou na validacao: o objeto nasce valido
        // e o contador so conta itens que de fato existem.
        this.titulo = titulo;
        this.anoPublicacao = anoPublicacao;
        this.status = StatusItem.DISPONIVEL;
        totalItens++;                 // conta na classe, nao no objeto
    }

    // ----- METODOS ABSTRATOS: assinatura sem corpo, obrigatorios na subclasse
    // -----
    // Redeclarado aqui, sem corpo, para deixar explicito: quem estender
    // ItemAcervo E OBRIGADO a dizer qual e o seu prazo.
    public abstract int calcularPrazoDevolucao();

    // O nome do tipo, usado pela ficha logo abaixo.
    public abstract String getTipo();

    // Aula 7: os campos EXCLUSIVOS do tipo, ja unidos por SEPARADOR, para a
    // linha do arquivo. Abstrato: o compilador cobra de cada subclasse.
    public abstract String camposDaLinha();

    // ----- METODO CONCRETO QUE USA UM METODO ABSTRATO -----
    // A superclasse organiza a ficha; a subclasse fornece so a parte que varia.
    public void exibirFicha() {
        System.out.println("--- " + getTipo() + " ---");
        System.out.println("Titulo  : " + titulo);
        System.out.println("Ano     : " + anoPublicacao);
        System.out.println("Status  : " + status.getDescricao());
        if (dataDevolucaoPrevista != null) {
            System.out.println("Devolver: " + Datas.formatar(dataDevolucaoPrevista));
        }
    }

    // ----- CONTRATO Emprestavel, implementado uma unica vez para toda a familia
    // -----
    // O contrato de Emprestavel nao fala de datas: emprestar "hoje".
    // Sobrecarga (Aula 3): delega a versao que recebe a data.
    @Override
    public void emprestar(Usuario usuario) {
        emprestar(usuario, LocalDate.now());
    }

    // Aula 7: o emprestimo acontece EM UMA DATA, e o prazo vira uma data no
    // calendario -- plusDays soma dias e cuida sozinho de meses e anos.
    public void emprestar(Usuario usuario, LocalDate dataEmprestimo) {
        // A regra saiu daqui e foi para o enum: quem sabe se um estado
        // permite emprestimo e o proprio estado.
        if (!status.permiteEmprestimo()) {
            System.out.println(titulo + ": indisponivel (" + status.getDescricao() + ")");
            return;
        }
        status = StatusItem.EMPRESTADO;
        // calcularPrazoDevolucao() e abstrato aqui: quem responde e o objeto real.
        dataDevolucaoPrevista = dataEmprestimo.plusDays(calcularPrazoDevolucao());
        System.out.println(titulo + " emprestado a " + usuario.getNome()
                + " por " + calcularPrazoDevolucao() + " dias (devolver ate "
                + Datas.formatar(dataDevolucaoPrevista) + ")");
    }

    @Override
    public void devolver() {
        devolver(LocalDate.now());
    }

    // Aula 7: devolver EM UMA DATA. O atraso e calculado ANTES de limpar a
    // data prevista -- depois dela virar null, nao ha mais com o que comparar.
    // Atraso nao e excecao: a devolucao acontece normalmente, so que tarde.
    public void devolver(LocalDate dataDevolucao) {
        long atraso = diasDeAtraso(dataDevolucao);
        status = StatusItem.DISPONIVEL;
        dataDevolucaoPrevista = null;
        if (atraso > 0) {
            System.out.println(titulo + " devolvido com " + atraso + " dia(s) de atraso");
        } else {
            System.out.println(titulo + " devolvido");
        }
    }

    // Quantos dias a data informada passou da data prevista.
    // Zero se o item nao esta emprestado ou se ainda esta no prazo.
    // ChronoUnit.DAYS.between conta os dias de uma data ate a outra.
    public long diasDeAtraso(LocalDate data) {
        if (dataDevolucaoPrevista == null || !data.isAfter(dataDevolucaoPrevista)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dataDevolucaoPrevista, data);
    }

    // desafio-07: atraso = a data de referencia passou da data prevista.
    public boolean estaAtrasado(LocalDate data) {
        return diasDeAtraso(data) > 0;
    }

    // O extravio, plantado no enum desde a Aula 4, ganha um verbo.
    // Depois de extraviado, permiteEmprestimo() devolve false.
    public void registrarExtravio() {
        status = StatusItem.EXTRAVIADO;
        dataDevolucaoPrevista = null;      // a invariante: so EMPRESTADO tem data
        System.out.println(titulo + " registrado como extraviado");
    }

    // ----- PERSISTENCIA: o item vira uma linha de texto (Aula 7) -----
    // Mesma ideia de exibirFicha(): a superclasse monta a parte comum e pede
    // a subclasse so o que varia -- aqui, pelo metodo abstrato camposDaLinha().
    // Exemplo: Livro;Dom Casmurro;1899;EMPRESTADO;2026-10-30;Machado de Assis;0
    public String paraLinha() {
        // No ARQUIVO a data vai em ISO (2026-10-30), o formato que o
        // LocalDate.toString() produz e o LocalDate.parse() le de volta.
        String devolucao = (dataDevolucaoPrevista == null) ? "" : dataDevolucaoPrevista.toString();
        return getTipo() + SEPARADOR + titulo + SEPARADOR + anoPublicacao
                + SEPARADOR + status.name() + SEPARADOR + devolucao
                + SEPARADOR + camposDaLinha();
    }

    // Usado SO pelo RepositorioAcervo, ao recriar o item lido do arquivo:
    // devolve ao objeto a situacao que ele tinha quando foi salvo.
    // Sem modificador de acesso (package-private): visivel apenas dentro do
    // pacote biblioteca -- o Principal enxerga, mas um pacote externo nao.
    void restaurarSituacao(StatusItem status, LocalDate dataDevolucaoPrevista) {
        this.status = status;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }

    @Override
    public boolean estaDisponivel() {
        return status == StatusItem.DISPONIVEL; // enum se compara com ==
    }

    // Sobrescreve o toString() herdado de Object. A partir daqui,
    // System.out.println(item) e "..." + item usam esta representacao.
    @Override
    public String toString() {
        return titulo + " (" + anoPublicacao + ")";
    }

    // ----- IDENTIDADE: quando dois itens sao "o mesmo"? -----
    // Object.equals() compara ENDERECO: dois objetos so sao iguais se forem
    // o mesmo objeto. Para o acervo, dois itens sao o mesmo quando tem o
    // mesmo tipo, o mesmo titulo e o mesmo ano. A receita tem quatro passos.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) { // 1) mesmo objeto: igual
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false; // 2) nulo ou tipo diferente
        }
        ItemAcervo outro = (ItemAcervo) obj; // 3) agora o cast e seguro
        return titulo.equals(outro.titulo) // 4) compara os atributos
                && anoPublicacao == outro.anoPublicacao;
    }

    // REGRA: quem sobrescreve equals() sobrescreve hashCode() com os MESMOS
    // atributos. Objetos iguais devem ter o mesmo hash — HashMap depende disso.
    @Override
    public int hashCode() {
        return Objects.hash(titulo, anoPublicacao);
    }

    // ----- ORDEM NATURAL: Comparable -----
    // Devolve negativo se este item vem ANTES do outro, zero se empatam
    // e positivo se vem DEPOIS. E o que Collections.sort() consulta.
    @Override
    public int compareTo(ItemAcervo outro) {
        int porTitulo = titulo.compareTo(outro.titulo);
        if (porTitulo != 0) {
            return porTitulo; // titulos diferentes decidem
        }
        return Integer.compare(anoPublicacao, outro.anoPublicacao); // desempate
    }

    // Metodo static: chamado pela CLASSE -> ItemAcervo.getTotalItens()
    public static int getTotalItens() {
        return totalItens;
    }

    // Titulo e identidade do item: getter, sem setter (Aula 5), e final (Aula 6).
    public String getTitulo() {
        return titulo;
    }

    public int getAnoPublicacao() {
        return anoPublicacao;
    }

    public StatusItem getStatus() {
        return status;
    }

    // null quando o item nao esta emprestado (ver a invariante no atributo).
    public LocalDate getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }
}
