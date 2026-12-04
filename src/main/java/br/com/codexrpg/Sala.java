package br.com.codexrpg;

public enum Sala {
    PORTAO("Portão partido", "Um saqueador bloqueia a entrada.", true),
    ABRIGO("Abrigo esquecido", "Uma fonte antiga ainda guarda energia.", false),
    CATACUMBA("Catacumba", "O esqueleto de um cavaleiro se ergue.", true),
    ARSENAL("Arsenal", "Um canto seguro entre armas abandonadas.", false),
    BOSS("Santuário", "A criatura que corrompeu a região espera por você.", true);

    private final String nome;
    private final String descricao;
    private final boolean inimigo;

    Sala(String nome, String descricao, boolean inimigo) {
        this.nome = nome;
        this.descricao = descricao;
        this.inimigo = inimigo;
    }

    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public boolean temInimigo() { return inimigo; }
}
