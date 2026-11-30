package rpg;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import rpg.controller.JogoController;
import rpg.exception.RpgException;
import rpg.model.Heroi;
import rpg.model.Inimigo;
import rpg.model.Item;
import rpg.model.RegistroBatalha;
import rpg.model.Usuario;
import rpg.repository.HeroiRepositorio;
import rpg.repository.HistoricoRepositorio;
import rpg.repository.InimigoRepositorio;
import rpg.repository.ItemRepositorio;
import rpg.repository.UsuarioRepositorio;
import rpg.service.AuthService;
import rpg.service.BatalhaService;
import rpg.service.CatalogoService;
import rpg.service.HeroiService;
import rpg.service.InimigoService;
import rpg.service.ItemService;
import rpg.service.LojaService;
import rpg.service.RelatorioService;
import rpg.service.SeedData;

public class Main {
    public static void main(String[] args) {
        String pasta = args.length > 0 ? args[0] : "dados";
        try {
            CatalogoService catalogo = new CatalogoService();

            UsuarioRepositorio usuarioRepo = new UsuarioRepositorio(pasta + "/usuarios.txt");
            List<Usuario> usuarios = usuarioRepo.carregar();
            AuthService auth = new AuthService(usuarioRepo, usuarios);
            auth.garantirAdminPadrao();

            ItemRepositorio itemRepo = new ItemRepositorio(pasta + "/itens.txt");
            boolean itensNovos = !itemRepo.existe();
            List<Item> itens = itensNovos ? SeedData.itensPadrao() : itemRepo.carregar();
            ItemService itemService = new ItemService(itemRepo, itens, auth);
            if (itensNovos) itemService.persistir();

            InimigoRepositorio inimigoRepo = new InimigoRepositorio(pasta + "/inimigos.txt");
            boolean inimigosNovos = !inimigoRepo.existe();
            List<Inimigo> inimigos = inimigosNovos ? SeedData.inimigosPadrao() : inimigoRepo.carregar();
            InimigoService inimigoService = new InimigoService(inimigoRepo, inimigos, auth);
            if (inimigosNovos) inimigoService.persistir();

            Map<String, Usuario> mapaUsuarios = new HashMap<>();
            for (Usuario u : usuarios) mapaUsuarios.put(u.getLogin(), u);
            Map<String, Item> mapaItens = new HashMap<>();
            for (Item i : itemService.listar()) mapaItens.put(i.getNome(), i);

            HeroiRepositorio heroiRepo = new HeroiRepositorio(pasta + "/herois.txt");
            heroiRepo.definirContexto(mapaUsuarios, mapaItens, catalogo);
            List<Heroi> herois = heroiRepo.carregar();
            HeroiService heroiService = new HeroiService(heroiRepo, herois, auth, catalogo);

            HistoricoRepositorio historicoRepo = new HistoricoRepositorio(pasta + "/historico.txt");
            List<RegistroBatalha> historico = historicoRepo.carregar();
            BatalhaService batalhaService = new BatalhaService(auth, heroiService, historicoRepo, historico);

            LojaService loja = new LojaService(auth, heroiService, itemService, catalogo);
            RelatorioService relatorios = new RelatorioService(auth, heroiService, batalhaService);

            new JogoController(auth, heroiService, itemService, inimigoService, loja, batalhaService,
                    relatorios, catalogo).iniciar();
        } catch (RpgException e) {
            System.err.println("Falha ao iniciar o jogo: " + e.getMessage());
            System.err.println("Verifique os arquivos da pasta '" + pasta + "' (ou restaure um backup).");
        }
    }
}
