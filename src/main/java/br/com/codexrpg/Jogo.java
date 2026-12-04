package br.com.codexrpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public final class Jogo {
    private static final Jogo INSTANCIA = new Jogo();
    private static final Path ARQUIVO_PARTIDA = Path.of("saves", "partida.txt");
    private final Scanner entrada = new Scanner(System.in);
    private boolean mostrarAscii = true;

    private Jogo() {
    }

    public static Jogo getInstancia() {
        return INSTANCIA;
    }

    public void iniciar() {
        mostrarAbertura();
        boolean executando = true;
        while (executando && entrada.hasNextLine()) {
            System.out.println("\n1. Nova aventura\n2. Carregar aventura\n3. Sair");
            switch (lerOpcao()) {
                case "1" -> jogar(criarPartida());
                case "2" -> carregarPartida();
                case "3" -> executando = false;
                default -> System.out.println("Escolha 1, 2 ou 3.");
            }
        }
        System.out.println("Até a próxima aventura!");
    }

    private void mostrarAbertura() {
        System.out.println("====================================");
        System.out.println("     CODEX RPG / HORROR CÓSMICO     ");
        System.out.println("====================================");
        System.out.println("          .      *       .          ");
        System.out.println("     ~~~~~~~~\\___/~~~~~~~~          ");
        System.out.println("          __|  O  |__                ");
        System.out.println("       .-'  |_____|  '-.             ");
        System.out.println("Um sinal atravessa a maré e o céu.");
    }

    private Partida criarPartida() {
        Classe[] classes = Classe.values();
        System.out.println("\nEscolha sua classe:");
        for (int i = 0; i < classes.length; i++) {
            Classe classe = classes[i];
            System.out.printf("%d. %s | Vida %d | Dano %d | %s%n",
                    i + 1, classe.getNome(), classe.getVidaMaxima(), classe.getDano(), classe.getHabilidade());
        }
        Classe classe = classes[lerNumero(1, classes.length) - 1];
        System.out.print("Nome do personagem: ");
        String nome = lerOpcao();
        if (nome.isBlank()) {
            nome = "Aventureiro";
        }
        Personagem personagem = new Personagem(nome, classe);
        System.out.printf("\n%s, %s, inicia a jornada com uma poção de cura.%n", nome, classe.getNome());
        return new Partida(personagem);
    }

    private void carregarPartida() {
        try {
            jogar(Partida.carregar(ARQUIVO_PARTIDA));
        } catch (IOException | IllegalArgumentException erro) {
            System.out.println("Não foi possível carregar a partida: " + erro.getMessage());
        }
    }

    private void jogar(Partida partida) {
        boolean continuar = true;
        while (continuar && entrada.hasNextLine()) {
            desenharMapa(partida);
            Sala sala = partida.getSala();
            if (mostrarAscii) System.out.println(sala.getArte());
            System.out.printf("\n%s — %s%n", sala.getNome(), sala.getDescricao());
            if (!partida.isSalaConcluida()) {
                if (sala.temInimigo()) {
                    if (!combater(partida, Inimigo.daSala(sala))) {
                        return;
                    }
                } else {
                    eventoDescanso(partida);
                }
                partida.concluirSala();
            }

            if (sala == Sala.BOSS) {
                System.out.println("\nVocê venceu a aventura e libertou a região!");
                apagarSalvamento();
                return;
            }

            System.out.println("\n1. Abrir menu  2. Ver mapa e escolher rota");
            switch (lerOpcao()) {
                case "1" -> {
                    if (menuAventura(partida)) continuar = false;
                }
                case "2" -> escolherProximaSala(partida);
                default -> System.out.println("Escolha 1 ou 2.");
            }
        }
    }

    private void desenharMapa(Partida partida) {
        System.out.println("\nMAPA DAS MISSÕES\n" + Sala.mapaAscii(partida.getCaminho()));
        System.out.println("\nROTA PERCORRIDA");
        System.out.println(partida.getCaminho().stream().map(Sala::getNome).collect(java.util.stream.Collectors.joining(" -> ")));
        System.out.println("Próximos destinos: " + partida.getProximasSalas().stream()
                .map(Sala::getNome).collect(java.util.stream.Collectors.joining(" | ")));
        Personagem jogador = partida.getPersonagem();
        System.out.printf("\n%s Nv.%d | Vida %d/%d | XP %d | Ouro %d%n",
                jogador.getNome(), jogador.getNivel(), jogador.getVida(), jogador.getVidaMaxima(),
                jogador.getExperiencia(), jogador.getOuro());
    }

    private boolean menuAventura(Partida partida) {
        boolean aberto = true;
        boolean salvou = false;
        while (aberto && entrada.hasNextLine()) {
            System.out.println("\nMENU DA AVENTURA\n1. Configurações\n2. Mapa\n3. Inventário\n4. Habilidades\n5. Salvar e voltar ao início\n0. Fechar menu");
            switch (lerOpcao()) {
                case "1" -> menuConfiguracoes();
                case "2" -> desenharMapa(partida);
                case "3" -> menuInventario(partida.getPersonagem());
                case "4" -> menuSkills(partida.getPersonagem());
                case "5" -> {
                    salvar(partida);
                    salvou = true;
                    aberto = false;
                }
                case "0" -> aberto = false;
                default -> System.out.println("Opção inválida.");
            }
        }
        return salvou;
    }

    private void menuConfiguracoes() {
        System.out.printf("Arte ASCII: %s%n1. Alternar arte ASCII\n0. Voltar\n", mostrarAscii ? "ativada" : "desativada");
        String escolha = lerOpcao();
        if ("1".equals(escolha)) mostrarAscii = !mostrarAscii;
    }

    private void escolherProximaSala(Partida partida) {
        List<Sala> destinos = partida.getProximasSalas();
        if (destinos.isEmpty()) return;
        if (destinos.size() == 1) {
            partida.avancar(destinos.getFirst());
            return;
        }
        System.out.println("Escolha a rota:");
        for (int i = 0; i < destinos.size(); i++) {
            System.out.printf("%d. %s — %s%n", i + 1, destinos.get(i).getNome(), destinos.get(i).getDescricao());
        }
        int escolha = lerNumero(1, destinos.size());
        partida.avancar(destinos.get(escolha - 1));
    }

    private boolean combater(Partida partida, Inimigo inimigo) {
        Personagem jogador = partida.getPersonagem();
        jogador.prepararCombate();
        if (mostrarAscii) System.out.println(inimigo.getArte());
        System.out.printf("%n%s aparece! Vida: %d%n", inimigo.getNome(), inimigo.getVida());
        while (jogador.estaVivo() && inimigo.estaVivo() && entrada.hasNextLine()) {
            System.out.printf("\nSua vida %d/%d | %s %d/%d | %s vida %d%n",
                    jogador.getVida(), jogador.getVidaMaxima(), jogador.getClasse().getNome(),
                    jogador.getRecurso(), jogador.getRecursoMaximo(), inimigo.getNome(), inimigo.getVida());
            System.out.println("1. Atacar  2. Habilidade da classe  3. Consumível  4. Ver equipamento  5. Skill desbloqueada");
            switch (lerOpcao()) {
                case "1" -> {
                    int dano = jogador.atacar();
                    inimigo.receberDano(dano);
                    System.out.printf("Você causa %d de dano.%n", dano);
                }
                case "2" -> {
                    if (!usarHabilidade(jogador, inimigo)) {
                        continue;
                    }
                }
                case "3" -> {
                    if (!menuConsumiveis(jogador)) continue;
                }
                case "4" -> mostrarEquipamento(jogador);
                case "5" -> {
                    if (!usarSkill(jogador, inimigo)) continue;
                }
                default -> {
                    System.out.println("Escolha uma ação válida.");
                    continue;
                }
            }
            if (inimigo.estaVivo()) {
                int dano = jogador.defender(inimigo.getDano());
                jogador.receberDano(dano);
                System.out.printf("%s causa %d de dano.%n", inimigo.getNome(), dano);
            }
        }
        if (inimigo.estaVivo() && jogador.estaVivo()) return false;
        if (!jogador.estaVivo()) {
            System.out.println("\nVocê foi derrotado. A aventura terminou.");
            apagarSalvamento();
            return false;
        }

        jogador.receberExperiencia(inimigo.getExperiencia());
        jogador.adicionarOuro(inimigo.getOuro());
        System.out.printf("\nVitória! +%d XP e +%d ouro.%n", inimigo.getExperiencia(), inimigo.getOuro());
        jogador.adicionarPontosSkill(inimigo.getPontosSkill());
        System.out.printf("+%d pontos de skill.%n", inimigo.getPontosSkill());
        if (inimigo.getItem() != null) {
            jogador.adicionarItem(inimigo.getItem());
            System.out.println("Encontrado: " + inimigo.getItem().getNome());
        }
        return true;
    }

    private boolean usarSkill(Personagem jogador, Inimigo inimigo) {
        List<SkillTree.Skill> skills = SkillTree.para(jogador.getClasse()).stream()
                .filter(skill -> jogador.temSkill(skill.id())).toList();
        if (skills.isEmpty()) {
            System.out.println("Você ainda não desbloqueou skills. Veja a árvore entre os encontros.");
            return false;
        }
        for (int i = 0; i < skills.size(); i++) {
            SkillTree.Skill skill = skills.get(i);
            System.out.printf("%d. %s — %s%n", i + 1, skill.nome(), skill.descricao());
        }
        System.out.println("0. Voltar");
        int escolha = lerNumero(0, skills.size());
        if (escolha == 0) return false;
        SkillTree.Skill skill = skills.get(escolha - 1);
        int resultado = jogador.ativarSkill(skill);
        if (resultado < 0) {
            System.out.println("Não há foco suficiente para esta skill.");
            return false;
        }
        mostrarEfeitoSkill(skill, resultado, inimigo);
        return true;
    }

    private void mostrarEfeitoSkill(SkillTree.Skill skill, int resultado, Inimigo inimigo) {
        switch (skill.efeito()) {
            case DANO -> {
                inimigo.receberDano(resultado);
                System.out.printf("%s causa %d de dano.%n", skill.nome(), resultado);
            }
            case DEFESA -> System.out.printf("%s reduz o próximo golpe em %d.%n", skill.nome(), resultado);
            case FOCO -> System.out.printf("%s recupera %d de foco.%n", skill.nome(), resultado);
            case CURA -> System.out.printf("%s recupera %d de vida.%n", skill.nome(), resultado);
        }
    }

    private void menuSkills(Personagem jogador) {
        List<SkillTree.Skill> skills = SkillTree.para(jogador.getClasse());
        System.out.printf("\nÁRVORE DE SKILLS — %s | pontos disponíveis: %d%n",
                jogador.getClasse().getNome(), jogador.getPontosSkill());
        for (int i = 0; i < skills.size(); i++) {
            SkillTree.Skill skill = skills.get(i);
            String estado = jogador.temSkill(skill.id()) ? "DESBLOQUEADA"
                    : jogador.getNivel() < skill.nivelMinimo() ? "nível " + skill.nivelMinimo()
                    : "bloqueada";
            System.out.printf("%2d. %-24s [%-14s] Nv.%d — %s%n",
                    i + 1, skill.nome(), estado, skill.nivelMinimo(), skill.descricao());
        }
        System.out.println("Digite o número de uma skill para desbloquear ou 0 para voltar.");
        int escolha = lerNumero(0, skills.size());
        if (escolha == 0) return;
        SkillTree.Skill skill = skills.get(escolha - 1);
        if (jogador.desbloquearSkill(skill)) {
            System.out.println("Desbloqueada: " + skill.nome() + ".");
        } else {
            System.out.println("Skill bloqueada. Confira nível, pré-requisito e pontos disponíveis.");
        }
    }

    private boolean usarHabilidade(Personagem jogador, Inimigo inimigo) {
        if (jogador.getClasse() == Classe.MONGE && jogador.getVida() == jogador.getVidaMaxima()) {
            System.out.println("Sua vida já está cheia. Meditação não é necessária agora.");
            return false;
        }
        if (!jogador.usarRecurso()) {
            System.out.println("Recurso insuficiente para usar " + jogador.getClasse().getHabilidade() + ".");
            return false;
        }
        switch (jogador.getClasse()) {
            case MAGO, ARQUEIRO -> {
                int dano = jogador.getClasse().getDanoHabilidade();
                inimigo.receberDano(dano);
                System.out.printf("%s! Você causa %d de dano.%n", jogador.getClasse().getHabilidade(), dano);
            }
            case GUERREIRO -> {
                jogador.ativarDefesa();
                System.out.println("Postura Defensiva reduz o próximo golpe recebido.");
            }
            case MONGE -> System.out.printf("Meditação recupera %d pontos de vida.%n", jogador.curar(30));
            case LADINO -> {
                int dano = jogador.getClasse().getDanoHabilidade() + jogador.getDanoAtaque() / 2;
                inimigo.receberDano(dano);
                System.out.printf("Ataque Furtivo causa %d de dano.%n", dano);
            }
        }
        return true;
    }

    private void eventoDescanso(Partida partida) {
        Personagem jogador = partida.getPersonagem();
        jogador.descansar();
        switch (partida.getSala()) {
            case PORTAO -> System.out.println("A maré recua. Você se prepara para seguir o sinal.");
            case ABRIGO -> System.out.println("O abrigo do faroleiro ainda guarda suprimentos.");
            case FAROL -> System.out.println("A chama reacendida afasta a névoa por alguns instantes.");
            default -> System.out.println("O local está quieto o bastante para recuperar forças.");
        }
        if (partida.getSala() == Sala.ABRIGO) {
            jogador.adicionarItem(Item.POCAO);
            System.out.println("Você encontra uma poção de cura.");
        }
        System.out.println("Vida e recurso recuperados.");
    }

    private void menuInventario(Personagem jogador) {
        boolean aberto = true;
        while (aberto) {
            System.out.println("\nINVENTÁRIO — ouro " + jogador.getOuro());
            List<Item> itens = jogador.getInventario();
            if (itens.isEmpty()) {
                System.out.println("(vazio)");
            }
            for (int i = 0; i < itens.size(); i++) {
                System.out.printf("%d. %s — %s%n", i + 1, itens.get(i).getNome(), itens.get(i).getDescricao());
            }
            System.out.println("E. Equipar item  U. Usar consumível  0. Voltar");
            String opcao = lerOpcao();
            if ("0".equals(opcao)) {
                aberto = false;
            } else if ("E".equalsIgnoreCase(opcao)) {
                mostrarEquipamento(jogador);
                System.out.println("Digite o número do equipamento para usar, ou 0 para voltar.");
                equiparItem(jogador);
            } else if ("U".equalsIgnoreCase(opcao)) {
                menuConsumiveis(jogador);
            } else {
                System.out.println("Opção inválida.");
            }
        }
    }

    private boolean menuConsumiveis(Personagem jogador) {
        List<Item> itens = jogador.getConsumiveis();
        if (itens.isEmpty()) {
            System.out.println("Você não carrega consumíveis.");
            return false;
        }
        for (int i = 0; i < itens.size(); i++) {
            System.out.printf("%d. %s — %s%n", i + 1, itens.get(i).getNome(), itens.get(i).getDescricao());
        }
        System.out.println("0. Voltar");
        int escolha = lerNumero(0, itens.size());
        if (escolha == 0) return false;
        Item item = itens.get(escolha - 1);
        if (!jogador.usarConsumivel(item)) {
            System.out.println("Esse consumível não pode ser usado agora.");
            return false;
        }
        System.out.println("Usado: " + item.getNome() + ".");
        return true;
    }

    private void equiparItem(Personagem jogador) {
        List<Item> equipamentos = jogador.getEquipaveis();
        for (int i = 0; i < equipamentos.size(); i++) {
            Item item = equipamentos.get(i);
            System.out.printf("%d. %s (+%d dano, +%d defesa, +%d vida)%n", i + 1,
                    item.getNome(), item.getBonusDano(), item.getBonusDefesa(), item.getBonusVida());
        }
        if (equipamentos.isEmpty()) {
            System.out.println("Você não tem equipamento para usar.");
            return;
        }
        int escolha = lerNumero(0, equipamentos.size());
        if (escolha > 0) {
            Item item = equipamentos.get(escolha - 1);
            jogador.equipar(item);
            System.out.println("Equipado: " + item.getNome());
        }
    }

    private void mostrarEquipamento(Personagem jogador) {
        Item arma = jogador.getArmaEquipada();
        Item armadura = jogador.getArmaduraEquipada();
        System.out.println("Arma: " + (arma == null ? "nenhuma" : arma.getNome()));
        System.out.println("Armadura: " + (armadura == null ? "nenhuma" : armadura.getNome()));
    }

    private void salvar(Partida partida) {
        try {
            Files.createDirectories(ARQUIVO_PARTIDA.getParent());
            partida.salvar(ARQUIVO_PARTIDA);
            System.out.println("Partida salva em " + ARQUIVO_PARTIDA + ".");
        } catch (IOException erro) {
            System.out.println("Não foi possível salvar: " + erro.getMessage());
        }
    }

    private void apagarSalvamento() {
        try {
            Files.deleteIfExists(ARQUIVO_PARTIDA);
        } catch (IOException erro) {
            System.out.println("Não foi possível remover o salvamento antigo: " + erro.getMessage());
        }
    }

    private String lerOpcao() {
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "3";
    }

    private int lerNumero(int minimo, int maximo) {
        while (entrada.hasNextLine()) {
            try {
                int numero = Integer.parseInt(lerOpcao());
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException ignored) {
                // A opção é repetida abaixo.
            }
            System.out.printf("Digite um número entre %d e %d.%n", minimo, maximo);
        }
        return minimo;
    }
}
