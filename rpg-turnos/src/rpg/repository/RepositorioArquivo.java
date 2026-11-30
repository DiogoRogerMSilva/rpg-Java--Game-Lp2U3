package rpg.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import rpg.exception.PersistenciaException;
import rpg.exception.RpgException;

/** Persistência em arquivo texto: uma entidade por linha, campos separados por ';'. */
public abstract class RepositorioArquivo<T> {
    private final Path arquivo;

    protected RepositorioArquivo(String caminho) { this.arquivo = Paths.get(caminho); }

    public boolean existe() { return Files.exists(arquivo); }

    /** Linhas inválidas interrompem a carga com a indicação da linha (nada é descartado em silêncio). */
    public List<T> carregar() throws PersistenciaException {
        List<T> lidos = new ArrayList<>();
        if (!existe()) return lidos;
        try {
            List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            for (int i = 0; i < linhas.size(); i++) {
                String linha = linhas.get(i).trim();
                if (linha.isEmpty() || linha.startsWith("#")) continue;
                try {
                    T entidade = desserializar(linha.split(";", -1));
                    if (entidade != null) lidos.add(entidade);
                } catch (RpgException | RuntimeException e) {
                    throw new PersistenciaException("Arquivo " + arquivo + ", linha " + (i + 1) + " inválida: " + e.getMessage(), e);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível ler " + arquivo + ": " + e.getMessage(), e);
        }
        return lidos;
    }

    /** Grava em arquivo temporário e depois substitui, evitando arquivo pela metade em caso de falha. */
    public void salvar(Collection<T> entidades) throws PersistenciaException {
        List<String> linhas = new ArrayList<>();
        for (T t : entidades) linhas.add(serializar(t));
        try {
            Path pasta = arquivo.toAbsolutePath().getParent();
            if (pasta != null) Files.createDirectories(pasta);
            Path temp = Paths.get(arquivo.toString() + ".tmp");
            Files.write(temp, linhas, StandardCharsets.UTF_8);
            Files.move(temp, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar " + arquivo + ": " + e.getMessage(), e);
        }
    }

    protected abstract String serializar(T entidade);

    /** Pode devolver null para ignorar a linha (ex.: referência a entidade que não existe mais). */
    protected abstract T desserializar(String[] campos) throws RpgException;
}
