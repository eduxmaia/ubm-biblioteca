package biblioteca.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import biblioteca.model.Acervo;
import biblioteca.model.ItemAcervo;
import biblioteca.model.ItemIndisponivelException;
import biblioteca.model.ItemNaoEmprestadoException;
import biblioteca.model.ItemNaoEncontradoException;
import biblioteca.model.StatusItem;
import biblioteca.model.Usuario;
import biblioteca.model.UsuarioNaoEncontradoException;
import biblioteca.repository.RepositorioAcervo;
import biblioteca.repository.RepositorioUsuarios;

/**
 * Aula 8: a camada de SERVICO. E aqui que moram as REGRAS DE USO do sistema:
 * o que pode ser emprestado, a quem, em que data, e quando gravar.
 *
 * Quem chama o servico (o menu, hoje; um controller web, na fase Spring) so
 * pede "empreste", "devolva", "salve". Nao toca no acervo nem nos repositorios.
 *
 * Duas regras desta classe:
 * 1) NAO conversa com o usuario: nao le teclado e nao imprime nada. Responde
 *    devolvendo valores ou lancando excecoes -- quem fala com a pessoa e a ui.
 * 2) NAO sabe como os dados sao gravados: pede aos repositorios.
 */
public class BibliotecaService {

    // As quatro pecas que o menu da Aula 7 segurava sozinho agora ficam aqui.
    // final: o servico recebe as pecas prontas e nunca as troca.
    private final Acervo acervo;
    private final Map<String, Usuario> usuarios;
    private final RepositorioAcervo repositorioAcervo;
    private final RepositorioUsuarios repositorioUsuarios;

    // O servico NAO cria as suas dependencias: recebe-as prontas no construtor.
    // Quem monta as pecas e o Principal. Na Aula 12, o Spring fara essa montagem
    // sozinho -- e o nome disso e INJECAO DE DEPENDENCIAS.
    public BibliotecaService(Acervo acervo, Map<String, Usuario> usuarios,
                             RepositorioAcervo repositorioAcervo,
                             RepositorioUsuarios repositorioUsuarios) {
        this.acervo = acervo;
        this.usuarios = usuarios;
        this.repositorioAcervo = repositorioAcervo;
        this.repositorioUsuarios = repositorioUsuarios;
    }

    // ----- CONSULTAS: devolvem dados; quem decide como mostrar e a ui -----

    // Copia defensiva do acervo (Aula 5): quem recebe a lista nao altera o acervo.
    public List<ItemAcervo> listarItens() {
        return acervo.getItens();
    }

    public ItemAcervo buscarPorTitulo(String titulo) throws ItemNaoEncontradoException {
        return acervo.buscarPorTitulo(titulo);
    }

    // Veio do MenuBiblioteca (exercicio da Aula 6): procurar usuario por
    // matricula e regra de uso, nao conversa com a pessoa.
    public Usuario buscarUsuario(String matricula)
            throws UsuarioNaoEncontradoException {
        Usuario usuario = usuarios.get(matricula);
        if (usuario == null) {
            throw new UsuarioNaoEncontradoException(matricula);
        }
        return usuario;
    }

    public Map<StatusItem, Integer> contarPorStatus() {
        return acervo.contarPorStatus();
    }

    public List<ItemAcervo> listarDisponiveis() {
        return acervo.listarDisponiveis();
    }

    public List<ItemAcervo> listarAtrasados(LocalDate data) {
        return acervo.listarAtrasados(data);
    }

    public int tamanhoAcervo() {
        return acervo.tamanho();
    }

    public int quantidadeUsuarios() {
        return usuarios.size();
    }

    // desafio-08: lista nova, ordenada por nome, sem expor o mapa do cadastro.
    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>(usuarios.values());
        Comparator<Usuario> porNome = (a, b) -> a.getNome().compareTo(b.getNome());
        Collections.sort(lista, porNome);
        return lista;
    }

    // desafio-08: cadastrar usuario e regra de uso, por isso mora no servico.
    public Usuario cadastrarUsuario(String nome, String matricula,
                                    String curso, String email) {
        if (usuarios.containsKey(matricula)) {
            throw new IllegalArgumentException("Matricula ja cadastrada: " + matricula);
        }
        Usuario usuario = new Usuario(nome, matricula, curso, email);
        usuarios.put(usuario.getMatricula(), usuario);
        return usuario;
    }

    // ----- OPERACOES: as regras que antes estavam em Acervo -----

    // Veio de Acervo.emprestar (Aula 6/7). A regra e a mesma; mudou o endereco.
    // As excecoes NAO sao tratadas aqui: o servico so as declara, e elas
    // sobem ate quem conversa com o usuario (propagacao, Aula 6).
    public void emprestar(String titulo, Usuario usuario, LocalDate data)
            throws ItemNaoEncontradoException, ItemIndisponivelException {
        ItemAcervo item = acervo.buscarPorTitulo(titulo);   // pode lancar e sair daqui
        if (!item.estaDisponivel()) {
            throw new ItemIndisponivelException(item);      // emprestado, extraviado...
        }
        item.emprestar(usuario, data);
    }

    public void devolver(String titulo, LocalDate data)
            throws ItemNaoEncontradoException, ItemNaoEmprestadoException {
        ItemAcervo item = acervo.buscarPorTitulo(titulo);
        if (item.getStatus() != StatusItem.EMPRESTADO) {
            throw new ItemNaoEmprestadoException(item);
        }
        item.devolver(data);
    }

    public void registrarExtravio(String titulo) throws ItemNaoEncontradoException {
        acervo.buscarPorTitulo(titulo).registrarExtravio();
    }

    // Devolve QUANTOS foram removidos; a mensagem quem escreve e a ui.
    public int darBaixaNosExtraviados() {
        return acervo.removerExtraviados();
    }

    // ----- PERSISTENCIA: o servico decide QUANDO gravar; o repositorio, COMO -----

    // Grava os dois arquivos. A IOException (verificada) sobe para a ui,
    // que e quem sabe avisar o usuario.
    public void salvar() throws IOException {
        repositorioAcervo.salvar(acervo);
        repositorioUsuarios.salvar(usuarios);
    }

    // Nomes dos arquivos, para as mensagens do menu. Devolve so o NOME
    // ("acervo.csv"): a ui nao precisa conhecer o caminho nem o repositorio.
    public String getNomeArquivoAcervo() {
        return repositorioAcervo.getArquivo().getFileName().toString();
    }

    public String getNomeArquivoUsuarios() {
        return repositorioUsuarios.getArquivo().getFileName().toString();
    }
}
