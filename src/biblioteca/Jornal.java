package biblioteca;

import java.time.LocalDate;

/**
 * Um jornal E UM item do acervo. Acrescenta a data da edicao e a editoria.
 * Circula por um unico dia: prazo proprio de 1 dia.
 */
public class Jornal extends ItemAcervo {

    // Aula 7: a data deixa de ser texto ("28/08/2026") e vira LocalDate:
    // agora se compara, se soma e so existe se for uma data valida.
    private LocalDate dataEdicao;
    private String editoria;           // "Cidades", "Economia", "Esportes"...

    // Aula 7: o ano NAO e mais informado -- a data ja sabe o seu ano.
    // Antes era possivel criar um jornal de 2025 com edicao de 2026.
    public Jornal(String titulo, LocalDate dataEdicao, String editoria) {
        super(titulo, dataEdicao.getYear());
        this.dataEdicao = dataEdicao;
        this.editoria = editoria;
    }

    @Override
    public int calcularPrazoDevolucao() {
        return 1;
    }

    @Override
    public String getTipo() {
        return "Jornal";
    }

    // Aula 7: dataEdicao;editoria -- a data entra em ISO (2026-08-28),
    // pois a concatenacao chama o toString() do LocalDate.
    @Override
    public String camposDaLinha() {
        return dataEdicao + SEPARADOR + editoria;
    }

    @Override
    public void exibirFicha() {
        super.exibirFicha();
        System.out.println("Data    : " + Datas.formatar(dataEdicao));
        System.out.println("Editoria: " + editoria);
    }

    // Na TELA, o formato brasileiro: a saida continua "28/08/2026".
    @Override
    public String toString() {
        return super.toString() + " - " + Datas.formatar(dataEdicao) + ", " + editoria;
    }

    public LocalDate getDataEdicao() {
        return dataEdicao;
    }

    public String getEditoria() {
        return editoria;
    }
}
