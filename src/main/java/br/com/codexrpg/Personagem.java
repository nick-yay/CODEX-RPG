package br.com.codexrpg;

import java.util.ArrayList;
import java.util.List;

public final class Personagem {
    private final String nome;
    private final Classe classe;
    private int vida;
    private int nivel = 1;
    private int experiencia;
    private int ouro = 15;
    private int recurso;
    private int defesaTemporaria;
    private boolean primeiroAtaque = true;
    private final List<Item> inventario = new ArrayList<>();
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
    public int getDanoAtaque() { return classe.getDano() + (nivel - 1) * 2 + (armaEquipada == null ? 0 : armaEquipada.getBonusDano()); }
    public Item getArmaEquipada() { return armaEquipada; }
    public Item getArmaduraEquipada() { return armaduraEquipada; }
    public List<Item> getInventario() { return List.copyOf(inventario); }
    public List<Item> getArmas() { return inventario.stream().filter(item -> item.getTipo() == Item.Tipo.ARMA).toList(); }
    public List<Item> getEquipaveis() { return inventario.stream().filter(item -> item.getTipo() != Item.Tipo.CONSUMIVEL).toList(); }
    public boolean estaVivo() { return vida > 0; }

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
        int danoRecebido = Math.max(1, danoInimigo - defesaArmadura - defesaTemporaria);
        defesaTemporaria = 0;
        return danoRecebido;
    }

    public void ativarDefesa() { defesaTemporaria = 10; }
    public boolean usarRecurso() {
        if (recurso < 8) return false;
        recurso -= 8;
        return true;
    }

    public boolean usarPocao() {
        int indice = inventario.indexOf(Item.POCAO);
        if (indice < 0 || vida >= getVidaMaxima()) return false;
        inventario.remove(indice);
        vida = Math.min(getVidaMaxima(), vida + 35);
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
            vida = Math.min(getVidaMaxima(), vida + 20);
            recurso = getRecursoMaximo();
            System.out.printf("Nível aumentado! Você alcançou o nível %d.%n", nivel);
        }
    }

    public void adicionarOuro(int quantidade) { ouro += quantidade; }
    public void adicionarItem(Item item) { inventario.add(item); }

    public boolean equipar(Item item) {
        if (!inventario.contains(item)) return false;
        if (item.getTipo() == Item.Tipo.ARMA) armaEquipada = item;
        else if (item.getTipo() == Item.Tipo.ARMADURA) armaduraEquipada = item;
        else return false;
        return true;
    }

    private int bonusVida() { return armaduraEquipada == null ? 0 : armaduraEquipada.getBonusVida(); }

    public void restaurar(int vida, int nivel, int experiencia, int ouro, int recurso,
                          List<Item> itens, Item arma, Item armadura) {
        inventario.clear();
        inventario.addAll(itens);
        this.armaEquipada = arma;
        this.armaduraEquipada = armadura;
        this.nivel = nivel;
        this.experiencia = experiencia;
        this.ouro = ouro;
        this.recurso = Math.min(recurso, getRecursoMaximo());
        this.vida = Math.min(vida, getVidaMaxima());
    }
}
