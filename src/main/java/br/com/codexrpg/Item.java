package br.com.codexrpg;

public enum Item {
    POCAO("Poção de cura", "Recupera até 35 de vida.", Tipo.CONSUMIVEL, 0, 0, 0, 35, 0, 0, 0, 0),
    POCAO_MAIOR("Poção vital", "Recupera até 70 de vida.", Tipo.CONSUMIVEL, 0, 0, 0, 70, 0, 0, 0, 0),
    TONICO_FOCO("Tônico de foco", "Recupera até 18 de foco.", Tipo.CONSUMIVEL, 0, 0, 0, 0, 18, 0, 0, 0),
    ELIXIR("Elixir equilibrado", "Recupera até 30 de vida e 12 de foco.", Tipo.CONSUMIVEL, 0, 0, 0, 30, 12, 0, 0, 0),
    TONICO_FORCA("Tônico de força", "Aumenta o dano em 8 por três turnos.", Tipo.CONSUMIVEL, 0, 0, 0, 0, 0, 8, 0, 3),
    TONICO_GUARDA("Tônico de guarda", "Reduz o dano recebido em 6 por três turnos.", Tipo.CONSUMIVEL, 0, 0, 0, 0, 0, 0, 6, 3),
    ESPADA("Espada antiga", "Arma de uma mão. +5 dano.", Tipo.ARMA, 5, 0, 0, 0, 0, 0, 0, 0),
    ARCO("Arco reforçado", "Arma de longo alcance. +4 dano.", Tipo.ARMA, 4, 0, 0, 0, 0, 0, 0, 0),
    CAJADO("Cajado rúnico", "Canaliza magia. +4 dano.", Tipo.ARMA, 4, 0, 0, 0, 0, 0, 0, 0),
    MANTO("Manto de viagem", "Armadura leve. +15 vida máxima, +2 defesa.", Tipo.ARMADURA, 0, 15, 2, 0, 0, 0, 0, 0),
    PEITORAL("Peitoral de guarda", "Armadura pesada. +25 vida máxima, +3 defesa.", Tipo.ARMADURA, 0, 25, 3, 0, 0, 0, 0, 0);

    public enum Tipo { CONSUMIVEL, ARMA, ARMADURA }

    private final String nome;
    private final String descricao;
    private final Tipo tipo;
    private final int bonusDano;
    private final int bonusVida;
    private final int bonusDefesa;
    private final int restaurarVida;
    private final int restaurarRecurso;
    private final int bonusDanoTemporario;
    private final int bonusDefesaTemporario;
    private final int duracaoBuff;

    Item(String nome, String descricao, Tipo tipo, int bonusDano, int bonusVida, int bonusDefesa,
         int restaurarVida, int restaurarRecurso, int bonusDanoTemporario,
         int bonusDefesaTemporario, int duracaoBuff) {
        this.nome = nome;
        this.descricao = descricao;
        this.tipo = tipo;
        this.bonusDano = bonusDano;
        this.bonusVida = bonusVida;
        this.bonusDefesa = bonusDefesa;
        this.restaurarVida = restaurarVida;
        this.restaurarRecurso = restaurarRecurso;
        this.bonusDanoTemporario = bonusDanoTemporario;
        this.bonusDefesaTemporario = bonusDefesaTemporario;
        this.duracaoBuff = duracaoBuff;
    }

    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public Tipo getTipo() { return tipo; }
    public int getBonusDano() { return bonusDano; }
    public int getBonusVida() { return bonusVida; }
    public int getBonusDefesa() { return bonusDefesa; }
    public int getRestaurarVida() { return restaurarVida; }
    public int getRestaurarRecurso() { return restaurarRecurso; }
    public int getBonusDanoTemporario() { return bonusDanoTemporario; }
    public int getBonusDefesaTemporario() { return bonusDefesaTemporario; }
    public int getDuracaoBuff() { return duracaoBuff; }

    public boolean podeUsar(Personagem personagem) {
        if (tipo != Tipo.CONSUMIVEL) return false;
        if (bonusDanoTemporario > 0 || bonusDefesaTemporario > 0) return true;
        return (restaurarVida > 0 && personagem.getVida() < personagem.getVidaMaxima())
                || (restaurarRecurso > 0 && personagem.getRecurso() < personagem.getRecursoMaximo());
    }

    @Override
    public String toString() { return nome; }
}
