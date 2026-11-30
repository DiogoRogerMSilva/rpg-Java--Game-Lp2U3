package rpg.repository;

import rpg.enums.Perfil;
import rpg.exception.PersistenciaException;
import rpg.exception.RpgException;
import rpg.model.Usuario;

public class UsuarioRepositorio extends RepositorioArquivo<Usuario> {
    public UsuarioRepositorio(String caminho) { super(caminho); }

    @Override
    protected String serializar(Usuario u) {
        return String.join(";", u.getLogin(), u.getSenhaHash(), u.getSalt(), u.getPerfil().name());
    }

    @Override
    protected Usuario desserializar(String[] c) throws RpgException {
        if (c.length != 4) throw new PersistenciaException("Número de campos inválido para usuário.");
        return Usuario.carregar(c[0], c[1], c[2], Perfil.valueOf(c[3]));
    }
}
