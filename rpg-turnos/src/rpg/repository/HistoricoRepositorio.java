package rpg.repository;

import java.time.LocalDateTime;
import rpg.enums.EstadoBatalha;
import rpg.exception.PersistenciaException;
import rpg.exception.RpgException;
import rpg.model.RegistroBatalha;

public class HistoricoRepositorio extends RepositorioArquivo<RegistroBatalha> {
    public HistoricoRepositorio(String caminho) { super(caminho); }

    @Override
    protected String serializar(RegistroBatalha r) {
        return String.join(";", r.getData().toString(), r.getHeroi(), r.getInimigo(), r.getResultado().name(),
                String.valueOf(r.getTurnos()), String.valueOf(r.getDanoCausado()), String.valueOf(r.getDanoSofrido()),
                String.valueOf(r.getXpGanho()), String.valueOf(r.getOuroGanho()));
    }

    @Override
    protected RegistroBatalha desserializar(String[] c) throws RpgException {
        if (c.length != 9) throw new PersistenciaException("Número de campos inválido para histórico.");
        return new RegistroBatalha(LocalDateTime.parse(c[0]), c[1], c[2], EstadoBatalha.valueOf(c[3]),
                Integer.parseInt(c[4]), Integer.parseInt(c[5]), Integer.parseInt(c[6]),
                Integer.parseInt(c[7]), Integer.parseInt(c[8]));
    }
}
