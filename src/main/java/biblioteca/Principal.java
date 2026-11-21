package biblioteca;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// Aula 8: o Principal e a UNICA classe que importa de todas as camadas.
// Ele nao tem regra nenhuma: so cria as pecas e as encaixa umas nas outras.
import biblioteca.model.Acervo;
import biblioteca.model.Jornal;
import biblioteca.model.Livro;
import biblioteca.model.Midia;
import biblioteca.model.Revista;
import biblioteca.model.Usuario;
import biblioteca.repository.RepositorioAcervo;
import biblioteca.repository.RepositorioUsuarios;
import biblioteca.service.BibliotecaService;
import biblioteca.ui.MenuBiblioteca;

/**
 * Ponto de entrada do sistema. Aula 8: o Principal e a MONTAGEM -- o lugar
 * onde as camadas sao criadas de baixo para cima e ligadas:
 * repositorios -> dados carregados -> servico -> menu.
 * Fica no pacote raiz (biblioteca) porque nao pertence a camada nenhuma.
 */
public class Principal {

    public static void main(String[] args) {

        // ----- 1) REPOSITORY: onde os dados moram -----
        // Aula 7: o acervo mora em um arquivo, relativo a pasta do projeto.
        // Path.of monta o caminho com o separador do sistema (\ ou /).
        RepositorioAcervo repositorioAcervo = new RepositorioAcervo(Path.of("dados",
                "acervo.csv"));
        // desafio-07: os usuarios ganham o seu proprio arquivo.
        RepositorioUsuarios repositorioUsuarios =
                new RepositorioUsuarios(Path.of("dados", "usuarios.csv"));

        // ----- 2) MODEL: os dados, lidos do disco ou criados na primeira vez -----
        Acervo acervo = carregarOuCriar(repositorioAcervo);
        Map<String, Usuario> usuarios = carregarOuCriarUsuarios(repositorioUsuarios);

        // ----- 3) SERVICE: recebe as pecas prontas (injecao pelo construtor) -----
        BibliotecaService servico = new BibliotecaService(acervo, usuarios,
                repositorioAcervo, repositorioUsuarios);

        // ----- 4) UI: o menu so conhece o servico. Daqui em diante, quem conduz e o
        // usuario -----
        MenuBiblioteca menu = new MenuBiblioteca(servico);
        menu.executar();
    }

    // Se ja existe arquivo, o sistema LEMBRA: carrega o que foi salvo.
    // Se nao existe (primeira execucao) ou nao pode ser lido, comeca do zero.
    private static Acervo carregarOuCriar(RepositorioAcervo repositorio) {
        if (repositorio.existe()) {
            try {
                Acervo acervo = repositorio.carregar();
                System.out.println("Acervo carregado de " + repositorio.getArquivo().getFileName()
                        + ": " + acervo.tamanho() + " itens");
                return acervo;
            } catch (IOException e) {
                // IOException e VERIFICADA: sem este catch, nao compila.
                System.out.println("Erro ao ler o arquivo: " + e.getMessage());
            }
        }
        Acervo acervo = criarAcervoInicial();
        System.out.println("Primeira execucao: acervo inicial com " + acervo.tamanho() + " itens");
        return acervo;
    }

    // desafio-07: se o arquivo existe, o cadastro volta do disco.
    private static Map<String, Usuario> carregarOuCriarUsuarios(
            RepositorioUsuarios repositorio) {
        if (repositorio.existe()) {
            try {
                Map<String, Usuario> usuarios = repositorio.carregar();
                System.out.println("Usuarios carregados de "
                        + repositorio.getArquivo().getFileName()
                        + ": " + usuarios.size() + " usuarios");
                return usuarios;
            } catch (IOException e) {
                System.out.println("Erro ao ler o arquivo: " + e.getMessage());
            }
        }
        Map<String, Usuario> usuarios = criarUsuarios();
        System.out.println("Primeira execucao: cadastro inicial com "
                + usuarios.size() + " usuarios");
        return usuarios;
    }

    // ----- O CENARIO: os mesmos itens das Aulas 5 e 6 -----
    private static Acervo criarAcervoInicial() {
        Livro l1 = new Livro("Dom Casmurro", "Machado de Assis", 1899);
        Livro l2 = new Livro("O Cortico", "Aluisio Azevedo", 1890);
        l2.setNumeroPaginas(304);
        Livro l3 = new Livro("Memorias Postumas de Bras Cubas",
                "Machado de Assis", 1881, 368);
        Revista r1 = new Revista("Revista UBM Ciencia", 2026, 12, "Semestral");
        Midia m1 = new Midia("Central do Brasil", 1998, "DVD", 113);
        // Aula 7: LocalDate.of(ano, mes, dia) -- e o ano 2026 sai da propria data.
        Jornal j1 = new Jornal("Jornal de Barra Mansa", LocalDate.of(2026, 8, 28), "Cidades");

        Acervo acervo = new Acervo();
        acervo.adicionar(l1);
        acervo.adicionar(l2);
        acervo.adicionar(l3);
        acervo.adicionar(r1);
        acervo.adicionar(m1);
        acervo.adicionar(j1);
        return acervo;
    }

    // Cadastro por matricula (Aula 5). Desde o desafio-07, so na primeira execucao.
    private static Map<String, Usuario> criarUsuarios() {
        Usuario u1 = new Usuario("Ana Souza", "2026101",
                "Engenharia de Software", "ana.souza@aluno.ubm.br");
        Usuario u2 = new Usuario("Bruno Lima", "2026102", "Sistemas de Informacao");
        u2.setEmail("bruno.lima@aluno.ubm.br");

        Map<String, Usuario> usuarios = new HashMap<>();
        usuarios.put(u1.getMatricula(), u1);
        usuarios.put(u2.getMatricula(), u2);
        return usuarios;
    }
}
