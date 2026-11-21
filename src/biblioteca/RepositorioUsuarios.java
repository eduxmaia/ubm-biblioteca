package biblioteca;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * desafio-07: o repositorio do cadastro de usuarios, por analogia com o
 * RepositorioAcervo. Grava e le dados/usuarios.csv.
 */
public class RepositorioUsuarios {

    private static final String CABECALHO = "# nome;matricula;curso;email";

    private final Path arquivo;

    public RepositorioUsuarios(Path arquivo) {
        this.arquivo = arquivo;
    }

    public Path getArquivo() {
        return arquivo;
    }

    public boolean existe() {
        return Files.exists(arquivo);
    }

    public void salvar(Map<String, Usuario> usuarios) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);
        for (Usuario usuario : usuarios.values()) {
            linhas.add(usuario.paraLinha());
        }
        Path pasta = arquivo.getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
        Files.write(arquivo, linhas);
    }

    public Map<String, Usuario> carregar() throws IOException {
        Map<String, Usuario> usuarios = new HashMap<>();
        for (String linha : Files.readAllLines(arquivo)) {
            if (linha.isBlank() || linha.startsWith("#")) {
                continue;
            }
            String[] campos = linha.split(ItemAcervo.SEPARADOR, -1);
            Usuario usuario = new Usuario(campos[0], campos[1], campos[2], campos[3]);
            usuarios.put(usuario.getMatricula(), usuario);
        }
        return usuarios;
    }
}
