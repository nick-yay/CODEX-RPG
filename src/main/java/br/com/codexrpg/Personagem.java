package br.com.codexrpg;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Personagem {
    private final String nome;
    private final Classe classe;
    private int vida;
    private int nivel = 1;
    private int experiencia;
    private int ouro = 15;
    private int recurso;
    private int defesaTemporaria;
    private int pontosSkill = 1;
    private int bonusDanoTemporario;
    private int turnosBonusDano;
    private int bonusDefesaItem;
    private int turnosBonusDefesa;
    private boolean primeiroAtaque = true;
    private final List<Item> inventario = new ArrayList<>();
    private final Set<String> skillsDesbloqueadas = new HashSet<>();
    private Item armaEquipada;
    private Item armaduraEquipada;

    public Personagem(String nome, Classe classe) {
        this.nome = nome;
        this.classe = classe;
        this.vida = classe.getVidaMaxima();
        this.recurso = classe.getRecursoMaximo();
        inventario.add(Item.POCAO);
        inventario.add(armaInicial(classe));
        armaEquipada = armaInicial(classe);
    }

    private static Item armaInicial(Classe classe) {
        return switch (classe) {
            case MAGO -> Item.CAJADO;
            case ARQUEIRO -> Item.ARCO;
            default -> Item.ESPADA;
        };
    }

    public String getNome() { return nome; }
    public Classe getClasse() { return classe; }
    public int getVida() { return vida; }
    public int getVidaMaxima() { return classe.getVidaMaxima() + (nivel - 1) * 20 + bonusVida(); }
    public int getNivel() { return nivel; }
    public int getExperiencia() { return experiencia; }
    public int getOuro() { return ouro; }
    public int getRecurso() { return recurso; }
    public int getRecursoMaximo() { return classe.getRecursoMaximo() + (nivel - 1) * 3; }
    public int getPontosSkill() { return pontosSkill; }
    public int getBonusDanoTemporario() { return bonusDanoTemporario; }
    public int getTurnosBonusDano() { return turnosBonusDano; }
    public int getBonusDefesaTemporario() { return bonusDefesaItem; }
    public int getTurnosBonusDefesa() { return turnosBonusDefesa; }
    public Set<String> getSkillsDesbloqueadas() { return Set.copyOf(skillsDesbloqueadas); }
    public int getDanoAtaque() {
        int bonusArma = armaEquipada == null ? 0 : armaEquipada.getBonusDano();
        int bonusBuff = turnosBonusDano > 0 ? bonusDanoTemporario : 0;
        return classe.getDano() + (nivel - 1) * 2 + bonusArma + bonusBuff;
    }
    public Item getArmaEquipada() { return armaEquipada; }
    public Item getArmaduraEquipada() { return armaduraEquipada; }
    public List<Item> getInventario() { return List.copyOf(inventario); }
    public List<Item> getArmas() { return inventario.stream().filter(item -> item.getTipo() == Item.Tipo.ARMA).toList(); }
    public List<Item> getEquipaveis() { return inventario.stream().filter(item -> item.getTipo() != Item.Tipo.CONSUMIVEL).toList(); }
    public boolean estaVivo() { return vida > 0; }

    public boolean desbloquearSkill(SkillTree.Skill skill) {
        if (skillsDesbloqueadas.contains(skill.id()) || pontosSkill < 1 || nivel < skill.nivelMinimo()) return false;
        if (!skill.prerequisito().isBlank() && !skillsDesbloqueadas.contains(skill.prerequisito())) return false;
        pontosSkill--;
        skillsDesbloqueadas.add(skill.id());
        return true;
    }

    public boolean temSkill(String id) { return skillsDesbloqueadas.contains(id); }

    public int ativarSkill(SkillTree.Skill skill) {
        if (!temSkill(skill.id()) || !usarRecurso(skill.custo())) return -1;
        return switch (skill.efeito()) {
            case DANO -> atacar() + skill.poder();
            case DEFESA -> {
                defesaTemporaria = skill.poder();
                yield skill.poder();
            }
            case FOCO -> {
                recuperarFoco(skill.poder());
                yield skill.poder();
            }
            case CURA -> curar(skill.poder());
        };
    }

    public List<Item> getConsumiveis() {
        return inventario.stream().filter(item -> item.getTipo() == Item.Tipo.CONSUMIVEL).toList();
    }

    public void receberDano(int dano) {
        vida = Math.max(0, vida - dano);
    }

    public int atacar() {
        int dano = getDanoAtaque();
        if (classe == Classe.ARQUEIRO && primeiroAtaque) {
            dano += 8;
            primeiroAtaque = false;
        }
        recurso = Math.min(getRecursoMaximo(), recurso + 3);
        return dano;
    }

    public void prepararCombate() { primeiroAtaque = true; }

    public int defender(int danoInimigo) {
        int defesaArmadura = armaduraEquipada == null ? 0 : armaduraEquipada.getBonusDefesa();
        int defesaBuff = turnosBonusDefesa > 0 ? bonusDefesaItem : 0;
        int danoRecebido = Math.max(1, danoInimigo - defesaArmadura - defesaTemporaria - defesaBuff);
        defesaTemporaria = 0;
        reduzirDuracaoBuffs();
        return danoRecebido;
    }

    public void ativarDefesa() { defesaTemporaria = 10; }
    public boolean usarRecurso() {
        return usarRecurso(8);
    }

    public boolean usarRecurso(int custo) {
        if (recurso < custo) return false;
        recurso -= custo;
        return true;
    }

    public boolean usarPocao() {
        return usarConsumivel(Item.POCAO);
    }

    public boolean usarConsumivel(Item item) {
        int indice = inventario.indexOf(item);
        if (indice < 0 || item.getTipo() != Item.Tipo.CONSUMIVEL || !item.podeUsar(this)) return false;
        inventario.remove(indice);
        vida = Math.min(getVidaMaxima(), vida + item.getRestaurarVida());
        recurso = Math.min(getRecursoMaximo(), recurso + item.getRestaurarRecurso());
        if (item.getBonusDanoTemporario() > 0) {
            bonusDanoTemporario = item.getBonusDanoTemporario();
            turnosBonusDano = item.getDuracaoBuff();
        }
        if (item.getBonusDefesaTemporario() > 0) {
            bonusDefesaItem = item.getBonusDefesaTemporario();
            turnosBonusDefesa = item.getDuracaoBuff();
        }
        return true;
    }

    public void descansar() {
        vida = getVidaMaxima();
        recurso = getRecursoMaximo();
    }

    public int curar(int quantidade) {
        int recuperado = Math.min(quantidade, getVidaMaxima() - vida);
        vida += recuperado;
        return recuperado;
    }

    public void receberExperiencia(int quantidade) {
        experiencia += quantidade;
        while (experiencia >= nivel * 100) {
            experiencia -= nivel * 100;
            nivel++;
            pontosSkill++;
            vida = Math.min(getVidaMaxima(), vida + 20);
            recurso = getRecursoMaximo();
            System.out.printf("Nível aumentado! Você alcançou o nível %d.%n", nivel);
        }
    }

    public void adicionarOuro(int quantidade) { ouro += quantidade; }
    public void adicionarPontosSkill(int quantidade) { pontosSkill += quantidade; }
    public void adicionarItem(Item item) { inventario.add(item); }

    public boolean equipar(Item item) {
        if (!inventario.contains(item)) return false;
        if (item.getTipo() == Item.Tipo.ARMA) armaEquipada = item;
        else if (item.getTipo() == Item.Tipo.ARMADURA) {
            armaduraEquipada = item;
            vida = Math.min(vida, getVidaMaxima());
        }
        else return false;
        return true;
    }

    public void recuperarFoco(int quantidade) {
        recurso = Math.min(getRecursoMaximo(), recurso + quantidade);
    }

    public void restaurarBuffs(int bonusDano, int turnosDano, int bonusDefesa, int turnosDefesa) {
        bonusDanoTemporario = bonusDano;
        turnosBonusDano = turnosDano;
        bonusDefesaItem = bonusDefesa;
        turnosBonusDefesa = turnosDefesa;
    }

    private void reduzirDuracaoBuffs() {
        if (turnosBonusDano > 0 && --turnosBonusDano == 0) bonusDanoTemporario = 0;
        if (turnosBonusDefesa > 0 && --turnosBonusDefesa == 0) bonusDefesaItem = 0;
    }

    private int bonusVida() { return armaduraEquipada == null ? 0 : armaduraEquipada.getBonusVida(); }

    public void restaurar(int vida, int nivel, int experiencia, int ouro, int recurso, int pontosSkill,
                          List<Item> itens, Item arma, Item armadura, Set<String> skills) {
        inventario.clear();
        inventario.addAll(itens);
        this.armaEquipada = arma;
        this.armaduraEquipada = armadura;
        this.nivel = nivel;
        this.experiencia = experiencia;
        this.ouro = ouro;
        this.pontosSkill = pontosSkill;
        this.recurso = Math.min(recurso, getRecursoMaximo());
        this.vida = Math.min(vida, getVidaMaxima());
        this.skillsDesbloqueadas.clear();
        this.skillsDesbloqueadas.addAll(skills);
    }
}
