package biblioteca;

import java.util.HashMap;
import java.util.Map;

public class Principal {

    public static void main(String[] args) {

        // ----- O CENARIO: os mesmos itens e usuarios da Aula 5 -----
        Livro l1 = new Livro("Dom Casmurro", "Machado de Assis", 1899);
        Livro l2 = new Livro("O Cortico", "Aluisio Azevedo", 1890);
        l2.setNumeroPaginas(304);
        Livro l3 = new Livro("Memorias Postumas de Bras Cubas",
                "Machado de Assis", 1881, 368);
        Revista r1 = new Revista("Revista UBM Ciencia", 2026, 12, "Semestral");
        Midia m1 = new Midia("Central do Brasil", 1998, "DVD", 113);
        Jornal j1 = new Jornal("Jornal de Barra Mansa", 2026, "28/08/2026", "Cidades");

        Usuario u1 = new Usuario("Ana Souza", "2026101",
                "Engenharia de Software", "ana.souza@aluno.ubm.br");
        Usuario u2 = new Usuario("Bruno Lima", "2026102", "Sistemas de Informacao");
        u2.setEmail("bruno.lima@aluno.ubm.br");

        Acervo acervo = new Acervo();
        acervo.adicionar(l1);
        acervo.adicionar(l2);
        acervo.adicionar(l3);
        acervo.adicionar(r1);
        acervo.adicionar(m1);
        acervo.adicionar(j1);

        // Cadastro por matricula (Aula 5): agora usado pelo menu.
        Map<String, Usuario> usuarios = new HashMap<>();
        usuarios.put(u1.getMatricula(), u1);
        usuarios.put(u2.getMatricula(), u2);

        // ----- VALIDACAO: o objeto invalido nao chega a nascer -----
        System.out.println("=== Validacao ===");
        try {
            new Livro("", "Autor desconhecido", 2020);      // titulo vazio
            System.out.println("Esta linha nunca e impressa");
        } catch (IllegalArgumentException e) {
            System.out.println("Cadastro recusado: " + e.getMessage());
        } finally {
            // finally executa SEMPRE, com ou sem excecao.
            // O contador continua em 6: o livro recusado nao foi contado.
            System.out.println("Itens criados: " + ItemAcervo.getTotalItens());
        }

        try {
            new Usuario("Usuario Sem Matricula", "", "Direito");
            System.out.println("Esta linha nunca e impressa");
        } catch (IllegalArgumentException e) {
            System.out.println("Cadastro recusado: " + e.getMessage());
        }

        try {
            acervo.adicionar(new Livro("Dom Casmurro", "Machado de Assis", 1899));
            System.out.println("Esta linha nunca e impressa");
        } catch (IllegalArgumentException e) {
            System.out.println("Cadastro recusado: " + e.getMessage());
        }

        // ----- EXCECOES PROPRIAS: o spoiler da Aula 5, agora de verdade -----
        System.out.println("=== Emprestimos pelo acervo ===");
        try {
            acervo.emprestar("Quincas Borba", u1);           // nao existe...
        } catch (ItemNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (ItemIndisponivelException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        try {
            acervo.emprestar("Dom Casmurro", u1);            // sai normalmente
            acervo.emprestar("Dom Casmurro", u2);            // ja emprestado: lanca
            System.out.println("Esta linha nunca e impressa");
        } catch (ItemNaoEncontradoException | ItemIndisponivelException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        l1.devolver();                                       // menu comeca com tudo disponivel

        // ----- O MENU: daqui em diante, quem conduz e o usuario -----
        MenuBiblioteca menu = new MenuBiblioteca(acervo, usuarios);
        menu.executar();
    }
}
