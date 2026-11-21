package biblioteca.ui;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Aula 8: os imports sao o MAPA DAS DEPENDENCIAS. A ui conhece o servico,
// os tipos do modelo que exibe e as excecoes que trata -- e nenhum
// repositorio. Se um import de biblioteca.repository aparecer aqui, a
// arquitetura foi furada.
import biblioteca.model.ItemAcervo;
import biblioteca.model.ItemIndisponivelException;
import biblioteca.model.ItemNaoEmprestadoException;
import biblioteca.model.ItemNaoEncontradoException;
import biblioteca.model.StatusItem;
import biblioteca.model.Usuario;
import biblioteca.model.UsuarioNaoEncontradoException;
import biblioteca.service.BibliotecaService;
import biblioteca.util.Datas;

/**
 * Menu de console: a classe do projeto que CONVERSA com o usuario.
 * Le a opcao digitada, chama o servico e trata cada falha no ponto certo:
 * o programa mostra a mensagem e continua de pe.
 * Aula 7: pergunta datas e, ao sair, grava o acervo pelo repositorio.
 * Aula 8: camada UI. O menu so pergunta, chama o servico e mostra a
 * resposta. Nao guarda acervo, usuarios nem repositorios: so o servico.
 */
public class MenuBiblioteca {

    // Aula 8: das quatro pecas da Aula 7 (acervo, usuarios e dois
    // repositorios), sobrou UMA. O menu nao sabe onde os dados moram.
    private final BibliotecaService servico;

    // Um unico Scanner sobre System.in, usado pelo menu inteiro.
    // Nao o fechamos: fechar o Scanner fecharia o proprio System.in.
    private final Scanner entrada = new Scanner(System.in);

    public MenuBiblioteca(BibliotecaService servico) {
        this.servico = servico;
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
                case 1 -> listarAcervo();
                case 2 -> buscar();
                case 3 -> emprestar();
                case 4 -> devolver();
                case 5 -> registrarExtravio();
                case 6 -> darBaixaNosExtraviados();
                case 7 -> exibirSituacao();
                case 8 -> exibirAtrasados();
                case 9 -> cadastrarUsuario();
                case 10 -> listarUsuarios();
                case 0 -> salvarESair();
                default -> System.out.println("Opcao invalida: escolha de 0 a 10.");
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
        System.out.println("9 - Cadastrar usuario");
        System.out.println("10 - Listar usuarios");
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

    // Aula 8: era Acervo.exibirResumo(). Mostrar e trabalho da ui: o servico
    // entrega a lista, e o menu decide o formato de cada linha.
    private void listarAcervo() {
        for (ItemAcervo item : servico.listarItens()) {
            System.out.println(item + " | " + item.calcularPrazoDevolucao() + " dias");
        }
    }

    private void buscar() {
        String titulo = perguntar("Titulo: ");
        try {
            ItemAcervo item = servico.buscarPorTitulo(titulo);
            item.exibirFicha();             // so executa se a busca NAO lancou
        } catch (ItemNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void emprestar() {
        String titulo = perguntar("Titulo: ");
        String matricula = perguntar("Matricula: ");
        try {
            // Aula 8: buscarUsuario mudou-se para o servico. O menu continua
            // conferindo a matricula ANTES de pedir a data, como na Aula 7.
            Usuario usuario = servico.buscarUsuario(matricula);
            LocalDate data = perguntarData("Data do emprestimo");
            servico.emprestar(titulo, usuario, data);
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
            servico.devolver(titulo, data);
        } catch (ItemNaoEncontradoException | ItemNaoEmprestadoException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (DateTimeParseException e) {
            System.out.println("Erro: data invalida: " + e.getParsedString()
                    + " (use dd/mm/aaaa)");
        }
    }

    private void registrarExtravio() {
        String titulo = perguntar("Titulo: ");
        try {
            servico.registrarExtravio(titulo);
        } catch (ItemNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    // Sem try: darBaixaNosExtraviados() nao declara excecao verificada.
    private void darBaixaNosExtraviados() {
        int removidos = servico.darBaixaNosExtraviados();
        System.out.println("Baixa concluida: " + removidos + " item(ns) removido(s)");
        System.out.println("Itens no acervo: " + servico.tamanhoAcervo());
    }

    // desafio-06: a situacao do acervo, com os dois metodos do desafio-05.
    // A contagem percorre values(), e nao o keySet() do mapa: assim a ordem
    // e a da declaracao do enum, e nao a ordem arbitraria do HashMap.
    private void exibirSituacao() {
        Map<StatusItem, Integer> contagem = servico.contarPorStatus();
        for (StatusItem status : StatusItem.values()) {
            System.out.println(status.getDescricao() + ": " + contagem.get(status));
        }
        System.out.println("Itens disponiveis:");
        for (ItemAcervo item : servico.listarDisponiveis()) {
            System.out.println("- " + item);
        }
    }

    // desafio-07: os atrasados em uma data de referencia (Enter = hoje).
    private void exibirAtrasados() {
        try {
            LocalDate data = perguntarData("Data de referencia");
            List<ItemAcervo> atrasados = servico.listarAtrasados(data);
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

    // desafio-08: cadastro de usuario pelo menu.
    private void cadastrarUsuario() {
        String nome = perguntar("Nome: ");
        String matricula = perguntar("Matricula: ");
        String curso = perguntar("Curso: ");
        String email = perguntar("Email: ");
        try {
            Usuario usuario = servico.cadastrarUsuario(nome, matricula, curso, email);
            System.out.println("Usuario cadastrado: " + usuario);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    // desafio-08: listagem em ordem alfabetica, decidida pelo servico.
    private void listarUsuarios() {
        for (Usuario usuario : servico.listarUsuarios()) {
            System.out.println("- " + usuario + " - " + usuario.getCurso());
        }
    }

    // Aula 7: ao sair, os dados vao para o disco. IOException e VERIFICADA:
    // o compilador obriga a trata-la. Se a gravacao falhar, o usuario e avisado.
    // Aula 8: o menu nao chama repositorio nenhum: pede ao servico que salve.
    private void salvarESair() {
        try {
            servico.salvar();
            System.out.println("Acervo salvo em " + servico.getNomeArquivoAcervo()
                    + " (" + servico.tamanhoAcervo() + " itens)");
            System.out.println("Usuarios salvos em " + servico.getNomeArquivoUsuarios()
                    + " (" + servico.quantidadeUsuarios() + " usuarios)");
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
        System.out.println("Ate logo!");
    }
}
