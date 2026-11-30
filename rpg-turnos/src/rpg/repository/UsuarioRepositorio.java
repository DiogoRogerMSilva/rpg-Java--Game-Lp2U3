package rpg.repository;

import rpg.enums.Perfil;
import rpg.model.Usuario;

public class UsuarioRepositorio extends RepositorioArquivo<Usuario> {
    public UsuarioRepositorio(String caminho) { super(caminho); }

    @Override
    protected String serializar(Usuario u) {
        return String.join(";", u.getLogin(), u.getSenhaHash(), u.getSalt(), u.getPerfil().name());
    }

    @Override
    protected Usuario desserializar(String[] c) {
        return Usuario.carregar(c[0], c[1], c[2], Perfil.valueOf(c[3]));
    }
}
