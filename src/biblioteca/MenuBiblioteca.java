package biblioteca;

import java.util.Map;
import java.util.Scanner;

/**
 * Menu de console: a primeira classe do projeto que CONVERSA com o usuario.
 * Le a opcao digitada, chama o acervo e trata cada falha no ponto certo:
 * o programa mostra a mensagem e continua de pe.
 */
public class MenuBiblioteca {

    private final Acervo acervo;
    private final Map<String, Usuario> usuarios;

    // Um unico Scanner sobre System.in, usado pelo menu inteiro.
    // Nao o fechamos: fechar o Scanner fecharia o proprio System.in.
    private final Scanner entrada = new Scanner(System.in);

    public MenuBiblioteca(Acervo acervo, Map<String, Usuario> usuarios) {
        this.acervo = acervo;
        this.usuarios = usuarios;
    }

    // O laco do menu: do-while, porque o menu aparece pelo menos uma vez.
    public void executar() {
        int opcao;
        do {
            exibirOpcoes();
            opcao = lerOpcao();
            // switch com seta (Java 14+): cada caso executa so a sua linha,
            // sem break e sem "cair" no caso seguinte.
            switch (opcao) {
                case 1 -> acervo.exibirResumo();
                case 2 -> buscar();
                case 3 -> emprestar();
                case 4 -> devolver();
                case 5 -> registrarExtravio();
                case 6 -> darBaixaNosExtraviados();
                case 7 -> exibirSituacao();
                case 0 -> System.out.println("Ate logo!");
                default -> System.out.println("Opcao invalida: escolha de 0 a 7.");
            }
        } while (opcao != 0);
    }

    private void exibirOpcoes() {
        System.out.println();
        System.out.println("===== UBM Biblioteca =====");
        System.out.println("1 - Listar acervo");
        System.out.println("2 - Buscar item por titulo");
        System.out.println("3 - Emprestar item");
        System.out.println("4 - Devolver item");
        System.out.println("5 - Registrar extravio");
        System.out.println("6 - Dar baixa nos extraviados");
        System.out.println("7 - Situacao do acervo");
        System.out.println("0 - Sair");
        System.out.print("Opcao: ");
    }

    // nextLine() le a linha inteira; parseInt converte o texto em int.
    // Letra no lugar de numero lanca NumberFormatException (NAO verificada):
    // tratada aqui, vira -1, e o switch cai no default. O menu nao cai.
    private int lerOpcao() {
        String linha = entrada.nextLine();
        try {
            return Integer.parseInt(linha.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Mostra a pergunta e devolve a resposta, sem espacos nas pontas.
    private String perguntar(String rotulo) {
        System.out.print(rotulo);
        return entrada.nextLine().trim();
    }

    // ----- UMA OPERACAO, UM try/catch: o erro de uma nao derruba o menu -----

    private void buscar() {
        String titulo = perguntar("Titulo: ");
        try {
            ItemAcervo item = acervo.buscarPorTitulo(titulo);
            item.exibirFicha();             // so executa se a busca NAO lancou
        } catch (ItemNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void emprestar() {
        String titulo = perguntar("Titulo: ");
        String matricula = perguntar("Matricula: ");
        try {
            Usuario usuario = buscarUsuario(matricula);
            acervo.emprestar(titulo, usuario);
        } catch (ItemNaoEncontradoException | ItemIndisponivelException
                 | UsuarioNaoEncontradoException e) {
            // multi-catch: tres tipos de excecao, o mesmo tratamento.
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void devolver() {
        String titulo = perguntar("Titulo: ");
        try {
            acervo.devolver(titulo);
        } catch (ItemNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void registrarExtravio() {
        String titulo = perguntar("Titulo: ");
        try {
            acervo.registrarExtravio(titulo);
        } catch (ItemNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    // Sem try: removerExtraviados() nao declara excecao verificada.
    private void darBaixaNosExtraviados() {
        int removidos = acervo.removerExtraviados();
        System.out.println("Baixa concluida: " + removidos + " item(ns) removido(s)");
        System.out.println("Itens no acervo: " + acervo.tamanho());
    }

    // desafio-06: a situacao do acervo, com os dois metodos do desafio-05.
    private void exibirSituacao() {
        Map<StatusItem, Integer> contagem = acervo.contarPorStatus();
        for (StatusItem status : StatusItem.values()) {
            System.out.println(status.getDescricao() + ": " + contagem.get(status));
        }
        System.out.println("Itens disponiveis:");
        for (ItemAcervo item : acervo.listarDisponiveis()) {
            System.out.println("- " + item);
        }
    }

    // EXERCICIO INDIVIDUAL (Aula 6): o segundo null da Aula 5 vira excecao.
    // Este metodo substitui o usuarios.get(...) que devolvia null.
    private Usuario buscarUsuario(String matricula) throws UsuarioNaoEncontradoException {
        Usuario usuario = usuarios.get(matricula);
        if (usuario == null) {
            throw new UsuarioNaoEncontradoException(matricula);
        }
        return usuario;
    }
}
