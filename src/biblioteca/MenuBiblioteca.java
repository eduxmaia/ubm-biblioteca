package biblioteca;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Menu de console: a primeira classe do projeto que CONVERSA com o usuario.
 * Le a opcao digitada, chama o acervo e trata cada falha no ponto certo:
 * o programa mostra a mensagem e continua de pe.
 * Aula 7: pergunta datas e, ao sair, grava o acervo pelo repositorio.
 */
public class MenuBiblioteca {

    private final Acervo acervo;
    private final Map<String, Usuario> usuarios;

    // Aula 7: o menu nao sabe COMO o acervo e gravado; so pede ao repositorio.
    private final RepositorioAcervo repositorio;
    private final RepositorioUsuarios repositorioUsuarios;

    // Um unico Scanner sobre System.in, usado pelo menu inteiro.
    // Nao o fechamos: fechar o Scanner fecharia o proprio System.in.
    private final Scanner entrada = new Scanner(System.in);

    public MenuBiblioteca(Acervo acervo, Map<String, Usuario> usuarios,
                          RepositorioAcervo repositorio,
                          RepositorioUsuarios repositorioUsuarios) {
        this.acervo = acervo;
        this.usuarios = usuarios;
        this.repositorio = repositorio;
        this.repositorioUsuarios = repositorioUsuarios;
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
                case 8 -> exibirAtrasados();
                case 0 -> salvarESair();
                default -> System.out.println("Opcao invalida: escolha de 0 a 8.");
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
        System.out.println("8 - Itens em atraso");
        System.out.println("0 - Salvar e sair");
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

    // Aula 7: le uma data no formato brasileiro. Enter vazio = hoje.
    // Texto que nao e data valida: Datas.ler lanca DateTimeParseException
    // (NAO verificada), tratada no try/catch de cada operacao.
    private LocalDate perguntarData(String rotulo) {
        String texto = perguntar(rotulo + " (dd/mm/aaaa, Enter = hoje): ");
        if (texto.isEmpty()) {
            return LocalDate.now();
        }
        return Datas.ler(texto);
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
            LocalDate data = perguntarData("Data do emprestimo");
            acervo.emprestar(titulo, usuario, data);
        } catch (ItemNaoEncontradoException | ItemIndisponivelException
                 | UsuarioNaoEncontradoException e) {
            // multi-catch: tres tipos de excecao, o mesmo tratamento.
            System.out.println("Erro: " + e.getMessage());
        } catch (DateTimeParseException e) {
            // getParsedString(): o texto que o usuario digitou.
            System.out.println("Erro: data invalida: " + e.getParsedString()
                    + " (use dd/mm/aaaa)");
        }
    }

    private void devolver() {
        String titulo = perguntar("Titulo: ");
        try {
            LocalDate data = perguntarData("Data da devolucao");
            acervo.devolver(titulo, data);
        } catch (ItemNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (DateTimeParseException e) {
            System.out.println("Erro: data invalida: " + e.getParsedString()
                    + " (use dd/mm/aaaa)");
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

    // desafio-07: os atrasados em uma data de referencia (Enter = hoje).
    private void exibirAtrasados() {
        try {
            LocalDate data = perguntarData("Data de referencia");
            List<ItemAcervo> atrasados = acervo.listarAtrasados(data);
            if (atrasados.isEmpty()) {
                System.out.println("Nenhum item em atraso em " + Datas.formatar(data));
            }
            for (ItemAcervo item : atrasados) {
                System.out.println("- " + item + ": " + item.diasDeAtraso(data)
                        + " dia(s) de atraso");
            }
        } catch (DateTimeParseException e) {
            System.out.println("Erro: data invalida: " + e.getParsedString()
                    + " (use dd/mm/aaaa)");
        }
    }

    // Aula 7: ao sair, os dados vao para o disco. IOException e VERIFICADA:
    // o compilador obriga a trata-la. Se a gravacao falhar, o usuario e avisado.
    // desafio-07: o acervo e os usuarios sao gravados juntos.
    private void salvarESair() {
        try {
            repositorio.salvar(acervo);
            System.out.println("Acervo salvo em " + repositorio.getArquivo().getFileName()
                    + " (" + acervo.tamanho() + " itens)");
            repositorioUsuarios.salvar(usuarios);
            System.out.println("Usuarios salvos em " + repositorioUsuarios.getArquivo().getFileName()
                    + " (" + usuarios.size() + " usuarios)");
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
        System.out.println("Ate logo!");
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
