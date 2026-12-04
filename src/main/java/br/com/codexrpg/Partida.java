package br.com.codexrpg;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public final class Partida {
    private final Personagem personagem;
    private final List<Sala> caminho = new ArrayList<>();
    private boolean salaConcluida;
    private Historia.DecisaoFarol decisaoFarol;

    public Partida(Personagem personagem) {
        this.personagem = personagem;
        caminho.add(Sala.PORTAO);
    }

    public Personagem getPersonagem() { return personagem; }
    public int getSalaAtual() { return caminho.getLast().ordinal(); }
    public Sala getSala() { return caminho.getLast(); }
    public List<Sala> getCaminho() { return List.copyOf(caminho); }
    public List<Sala> getProximasSalas() { return getSala().getProximas(); }
    public boolean isSalaConcluida() { return salaConcluida; }

    Historia.DecisaoFarol getDecisaoFarol() { return decisaoFarol; }

    boolean precisaResolverFarol() {
        return getSala() == Sala.FAROL && decisaoFarol == null;
    }

    boolean resolverFarol(Historia.DecisaoFarol decisao) {
        if (decisao == null || !salaConcluida || !precisaResolverFarol()) return false;
        decisaoFarol = decisao;
        return true;
    }

    public void concluirSala() { salaConcluida = true; }

    public void avancar() {
        List<Sala> proximas = getProximasSalas();
        if (proximas.isEmpty()) return;
        avancar(proximas.getFirst());
    }

    public boolean avancar(Sala proxima) {
        if (!salaConcluida || precisaResolverFarol() || !getProximasSalas().contains(proxima)) return false;
        caminho.add(proxima);
        salaConcluida = false;
        return true;
    }

    public void salvar(Path arquivo) throws IOException {
        Properties dados = new Properties();
        dados.setProperty("nome", personagem.getNome());
        dados.setProperty("classe", personagem.getClasse().name());
        dados.setProperty("vida", Integer.toString(personagem.getVida()));
        dados.setProperty("nivel", Integer.toString(personagem.getNivel()));
        dados.setProperty("experiencia", Integer.toString(personagem.getExperiencia()));
        dados.setProperty("ouro", Integer.toString(personagem.getOuro()));
        dados.setProperty("recurso", Integer.toString(personagem.getRecurso()));
        dados.setProperty("pontosSkill", Integer.toString(personagem.getPontosSkill()));
        dados.setProperty("skills", String.join(",", personagem.getSkillsDesbloqueadas()));
        dados.setProperty("bonusDano", Integer.toString(personagem.getBonusDanoTemporario()));
        dados.setProperty("turnosDano", Integer.toString(personagem.getTurnosBonusDano()));
        dados.setProperty("bonusDefesa", Integer.toString(personagem.getBonusDefesaTemporario()));
        dados.setProperty("turnosDefesa", Integer.toString(personagem.getTurnosBonusDefesa()));
        dados.setProperty("caminho", caminho.stream().map(Enum::name).collect(Collectors.joining(",")));
        dados.setProperty("salaConcluida", Boolean.toString(salaConcluida));
        if (decisaoFarol != null) dados.setProperty("decisaoFarol", decisaoFarol.name());
        dados.setProperty("itens", personagem.getInventario().stream()
                .map(Enum::name).collect(Collectors.joining(",")));
        dados.setProperty("arma", personagem.getArmaEquipada() == null ? "" : personagem.getArmaEquipada().name());
        dados.setProperty("armadura", personagem.getArmaduraEquipada() == null ? "" : personagem.getArmaduraEquipada().name());

        Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
        try (OutputStream saida = Files.newOutputStream(temporario)) {
            dados.store(saida, "CODEX-RPG save");
        }
        try {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException erro) {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static Partida carregar(Path arquivo) throws IOException {
        Properties dados = new Properties();
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            dados.load(entrada);
        }
        Classe classe = Classe.valueOf(dados.getProperty("classe", ""));
        Personagem personagem = new Personagem(dados.getProperty("nome", "Aventureiro"), classe);
        List<Item> itens = new ArrayList<>();
        String listaItens = dados.getProperty("itens", "");
        if (!listaItens.isBlank()) {
            Arrays.stream(listaItens.split(",")).map(Item::valueOf).forEach(itens::add);
        }
        Item arma = lerItem(dados.getProperty("arma", ""));
        Item armadura = lerItem(dados.getProperty("armadura", ""));
        int nivel = lerInteiro(dados, "nivel", 1, 1, 99);
        int experiencia = lerInteiro(dados, "experiencia", 0, 0, 100000);
        int ouro = lerInteiro(dados, "ouro", 0, 0, 100000);
        int recurso = lerInteiro(dados, "recurso", classe.getRecursoMaximo(), 0, 10000);
        int pontosSkill = lerInteiro(dados, "pontosSkill", 1, 0, 1000);
        int vida = lerInteiro(dados, "vida", classe.getVidaMaxima(), 0, 10000);
        var skills = dados.getProperty("skills", "").isBlank()
                ? java.util.Set.<String>of()
                : java.util.Set.of(dados.getProperty("skills").split(","));
        personagem.restaurar(vida, nivel, experiencia, ouro, recurso, pontosSkill, itens, arma, armadura, skills);
        personagem.restaurarBuffs(
                lerInteiro(dados, "bonusDano", 0, 0, 100),
                lerInteiro(dados, "turnosDano", 0, 0, 100),
                lerInteiro(dados, "bonusDefesa", 0, 0, 100),
                lerInteiro(dados, "turnosDefesa", 0, 0, 100));

        Partida partida = new Partida(personagem);
        String caminhoSalvo = dados.getProperty("caminho", "");
        if (!caminhoSalvo.isBlank()) {
            List<Sala> salas = Arrays.stream(caminhoSalvo.split(",")).map(Sala::valueOf).toList();
            partida.definirCaminho(salas);
        } else {
            partida.definirCaminho(caminhoAntigo(lerInteiro(dados, "sala", 0, 0, 4)));
        }
        partida.salaConcluida = Boolean.parseBoolean(dados.getProperty("salaConcluida", "false"));
        String decisao = dados.getProperty("decisaoFarol", "");
        if (!decisao.isBlank()) {
            int farol = partida.caminho.indexOf(Sala.FAROL);
            if (farol < 0 || (partida.getSala() == Sala.FAROL && !partida.salaConcluida)) {
                throw new IllegalArgumentException("A decisão do farol está fora da rota salva.");
            }
            partida.decisaoFarol = Historia.DecisaoFarol.valueOf(decisao);
        }
        return partida;
    }

    private void definirCaminho(List<Sala> salas) {
        if (salas.isEmpty() || salas.getFirst() != Sala.PORTAO) {
            throw new IllegalArgumentException("O caminho salvo não começa no portão.");
        }
        for (int i = 1; i < salas.size(); i++) {
            if (!salas.get(i - 1).getProximas().contains(salas.get(i))) {
                throw new IllegalArgumentException("O caminho salvo contém uma transição inválida.");
            }
        }
        caminho.clear();
        caminho.addAll(salas);
    }

    private static List<Sala> caminhoAntigo(int salaAntiga) {
        return switch (salaAntiga) {
            case 0 -> List.of(Sala.PORTAO);
            case 1 -> List.of(Sala.PORTAO, Sala.BRUMA, Sala.CAPELA, Sala.ABRIGO);
            case 2 -> List.of(Sala.PORTAO, Sala.MARCA, Sala.OSSUARIO);
            case 3 -> List.of(Sala.PORTAO, Sala.MARCA, Sala.OSSUARIO, Sala.ABRIGO, Sala.ARQUIVO);
            case 4 -> List.of(Sala.PORTAO, Sala.MARCA, Sala.OSSUARIO, Sala.ABRIGO,
                    Sala.ARQUIVO, Sala.FAROL, Sala.CRATERA, Sala.VESTIBULO, Sala.BOSS);
            default -> List.of(Sala.PORTAO);
        };
    }

    private static int lerInteiro(Properties dados, String chave, int padrao, int minimo, int maximo) {
        int valor = Integer.parseInt(dados.getProperty(chave, Integer.toString(padrao)));
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException("Valor inválido no campo " + chave + ".");
        }
        return valor;
    }

    private static Item lerItem(String nome) {
        return nome.isBlank() ? null : Item.valueOf(nome);
    }
}
