package biblioteca;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * O acervo da biblioteca: a colecao de todos os itens, encapsulada.
 * Substitui o vetor ItemAcervo[] do Principal — que tinha tamanho fixo
 * e nao sabia procurar, remover nem ordenar.
 * Quem usa o acervo nao toca na lista: pede pelos metodos desta classe.
 */
public class Acervo {
    // List e a INTERFACE (o contrato); ArrayList e a IMPLEMENTACAO.
    // Declarar pelo contrato e a mesma ideia de Emprestavel[] na Aula 4.
    // final: a referencia a lista nunca troca; o CONTEUDO dela muda.
    private final List<ItemAcervo> itens = new ArrayList<>();

    // ----- INSERIR E REMOVER: o que o vetor nunca soube fazer -----
    public void adicionar(ItemAcervo item) {
        if (contem(item)) {
            throw new IllegalArgumentException("Item ja existe no acervo: " + item);
        }
        itens.add(item); // a lista cresce sozinha
    }

    // remove(Object) procura com equals(): sem o equals de ItemAcervo,
    // so removeria se recebesse EXATAMENTE o mesmo objeto.
    public boolean remover(ItemAcervo item) {
        return itens.remove(item); // true se achou e removeu
    }

    // contains() tambem pergunta ao equals().
    public boolean contem(ItemAcervo item) {
        return itens.contains(item);
    }

    public int tamanho() {
        return itens.size(); // size(), nao length
    }

    // ----- BUSCA -----
    // Percorre a lista com for-each: "para cada item em itens".
    // Aula 6: quando nao encontra, em vez de devolver null, LANCA uma excecao.
    // O throws na assinatura avisa (e obriga) quem chama.
    public ItemAcervo buscarPorTitulo(String titulo) throws ItemNaoEncontradoException {
        for (ItemAcervo item : itens) {
            if (item.getTitulo().equalsIgnoreCase(titulo)) {
                return item;
            }
        }
        throw new ItemNaoEncontradoException(titulo);   // o metodo termina aqui
    }

    // emprestar NAO trata a excecao de buscarPorTitulo: apenas a declara.
    // Se o titulo nao existir, ela atravessa este metodo e sobe para quem
    // o chamou (propagacao). A segunda excecao nasce aqui mesmo.
    // Aula 7: o emprestimo e a devolucao recebem a DATA em que acontecem.
    public void emprestar(String titulo, Usuario usuario, LocalDate data)
            throws ItemNaoEncontradoException, ItemIndisponivelException {
        ItemAcervo item = buscarPorTitulo(titulo);      // pode lancar e sair daqui
        if (!item.estaDisponivel()) {
            throw new ItemIndisponivelException(item);  // emprestado, extraviado...
        }
        item.emprestar(usuario, data);
    }

    public void devolver(String titulo, LocalDate data) throws ItemNaoEncontradoException {
        buscarPorTitulo(titulo).devolver(data);
    }

    public void registrarExtravio(String titulo) throws ItemNaoEncontradoException {
        buscarPorTitulo(titulo).registrarExtravio();
    }

    // ----- BAIXA DOS EXTRAVIADOS: remocao segura com Iterator -----
    // Remover DENTRO de um for-each lanca ConcurrentModificationException:
    // o for-each usa um Iterator escondido, e a lista o avisa de que foi
    // alterada por fora. A solucao: usar o Iterator as claras e remover POR ELE.
    public int removerExtraviados() {
        int removidos = 0;
        Iterator<ItemAcervo> it = itens.iterator();
        while (it.hasNext()) {
            ItemAcervo item = it.next();
            if (item.getStatus() == StatusItem.EXTRAVIADO) {
                it.remove();              // remove pelo iterador, nao pela lista
                removidos++;
            }
        }
        return removidos;
    }

    // ----- ORDENACAO -----
    // Sem comparador: usa a ordem NATURAL, o compareTo() de ItemAcervo.
    public void ordenarPorTitulo() {
        Collections.sort(itens);
    }

    public void ordenarPorAno() {
        // Comparator define a regra usada para comparar e ordenar dois objetos.
        // A lambda recebe dois itens e compara seus anos de publicação.
        Comparator<ItemAcervo> porAno = (a, b) -> Integer.compare(a.getAnoPublicacao(), b.getAnoPublicacao());

        Collections.sort(itens, porAno);
    }

    // ----- CONTAGEM POR TIPO: o HashMap -----
    // Map associa CHAVE -> VALOR. Aqui: nome do tipo -> quantidade.
    // getOrDefault() devolve 0 na primeira vez que o tipo aparece.
    public Map<String, Integer> contarPorTipo() {
        Map<String, Integer> contagem = new HashMap<>();
        for (ItemAcervo item : itens) {
            String tipo = item.getTipo();
            contagem.put(tipo, contagem.getOrDefault(tipo, 0) + 1);
        }
        return contagem;
    }


    // ----- ITENS DISPONIVEIS -----
    public List<ItemAcervo> listarDisponiveis() {
        List<ItemAcervo> disponiveis = new ArrayList<>();

        for (ItemAcervo item : itens) {
            if (item.estaDisponivel()) {
                disponiveis.add(item);
            }
        }

        return disponiveis;
    }

    // desafio-07: mesma receita de listarDisponiveis(), com outra pergunta.
    public List<ItemAcervo> listarAtrasados(LocalDate data) {
        List<ItemAcervo> atrasados = new ArrayList<>();

        for (ItemAcervo item : itens) {
            if (item.estaAtrasado(data)) {
                atrasados.add(item);
            }
        }

        return atrasados;
    }

    // ----- CONTAGEM POR STATUS -----
    public Map<StatusItem, Integer> contarPorStatus() {
        Map<StatusItem, Integer> contagem = new HashMap<>();
        for (StatusItem status : StatusItem.values()) {
            contagem.put(status, 0);
        }

        for (ItemAcervo item : itens) {
            StatusItem status = item.getStatus();
            contagem.put(status, contagem.getOrDefault(status, 0) + 1);
        }

        return contagem;
    }

    // ----- ACESSO A LISTA -----
    // Copia defensiva: quem receber a lista pode mexer nela a vontade,
    // sem alterar o acervo. Devolver "itens" direto furaria o encapsulamento.
    public List<ItemAcervo> getItens() {
        return new ArrayList<>(itens);
    }

    // Uma linha por item, na ordem atual da lista.
    public void exibirResumo() {
        for (ItemAcervo item : itens) {
            System.out.println(item + " | " + item.calcularPrazoDevolucao() + " dias");
        }
    }
}