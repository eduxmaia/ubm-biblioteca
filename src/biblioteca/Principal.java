package biblioteca;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Principal {

    public static void main(String[] args) {

        // Aula 7: o acervo mora em um arquivo, relativo a pasta do projeto.
        // Path.of monta o caminho com o separador do sistema (\ ou /).
        RepositorioAcervo repositorio = new RepositorioAcervo(Path.of("dados", "acervo.csv"));
        // desafio-07: os usuarios ganham o seu proprio arquivo.
        RepositorioUsuarios repositorioUsuarios =
                new RepositorioUsuarios(Path.of("dados", "usuarios.csv"));

        Acervo acervo = carregarOuCriar(repositorio);
        Map<String, Usuario> usuarios = carregarOuCriarUsuarios(repositorioUsuarios);

        // ----- O MENU: daqui em diante, quem conduz e o usuario -----
        MenuBiblioteca menu = new MenuBiblioteca(acervo, usuarios, repositorio,
                repositorioUsuarios);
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
