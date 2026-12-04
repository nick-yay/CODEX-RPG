package br.com.codexrpg;

public final class Inimigo {
    private final String nome;
    private final String arte;
    private final int dano;
    private final int experiencia;
    private final int pontosSkill;
    private final int ouro;
    private final Item item;
    private int vida;

    private Inimigo(String nome, String arte, int vida, int dano, int experiencia,
                    int pontosSkill, int ouro, Item item) {
        this.nome = nome;
        this.arte = arte;
        this.vida = vida;
        this.dano = dano;
        this.experiencia = experiencia;
        this.pontosSkill = pontosSkill;
        this.ouro = ouro;
        this.item = item;
    }

    public static Inimigo daSala(Sala sala) {
        return switch (sala) {
            case MARCA -> new Inimigo("Cantora do Lodo", """
                    ~~~~~~  .  ~~~~~~
                       .-^-.
                   ___/ o o \\___
                  /  /|  ^  |\\  \\
                 ~~~  /|___|\\  ~~~
                    /_/   \\_\\
                    """, 48, 10, 230, 3, 12, Item.TONICO_FOCO);
            case BRUMA -> new Inimigo("Vigia de Sal", """
                      .------.
                  ___| .--. |___
                 /   |( oo )|   \\
                |    |  /\\  |    |
                |____|_/  \\_|____|
                     /____\\
                    """, 46, 10, 230, 3, 12, Item.TONICO_GUARDA);
            case OSSUARIO -> new Inimigo("Colosso de Marfim", """
                   .-=========-.
                .-'  o  ___  o  '-.
               /___ .-'   '-. ___\\
              |  __/  .---.  \\__  |
              | /  \\ ( 0 0 ) /  \\ |
               \\___/  '---'  \\___/
                 /  /|  |\\  \\
                /__/ |__| \\__\\
                    """, 78, 13, 260, 3, 18, Item.POCAO_MAIOR);
            case CAPELA -> new Inimigo("Coroinha sem Face", """
                    .-------.
                   /  _____  \\
                  |  /     \\  |
                  | |  ...  | |
                  | |  ___  | |
                  |  \\_____/  |
                  |___/| |\\___|
                     /_| |_\\
                    """, 62, 12, 260, 3, 18, Item.TONICO_FORCA);
            case DORMA -> new Inimigo("Vigília Afogada", """
                  ~~~~~~(o)~~~~~~
                     .-^-.
                    / x x \\
                   |   ~   |
                   |  ___  |
                    \\_/ \\_/
                  ~~~/|___|\\~~~
                    """, 72, 12, 250, 3, 16, Item.ELIXIR);
            case ARQUIVO -> new Inimigo("Escriba Abissal", """
                    .-''''-.
                   /  .--.  \\
                  |  / @@ \\  |
                  | |  /\\  | |
                  | | /__\\ | |
                   \\|  ||  |/
                    /__||__\\
                    """, 68, 13, 250, 3, 16, Item.TONICO_FOCO);
            case CRATERA -> new Inimigo("Fragmento Errante", """
                      .   *
                  *   .-^- .   .
                    .' o o '.
                 ---|  /\\  |---
                    | /__\\ |
                   .'  /  \\ '.
                  *      .      *
                    """, 86, 15, 300, 3, 22, Item.TONICO_FORCA);
            case VESTIBULO -> new Inimigo("Geômetra Cego", """
                  +---.      .---+
                  | . +------. . |
                  | |  [OO]  | | |
                  | . +---+--' . |
                  +---'   |    --+
                       __|__
                    """, 94, 16, 320, 3, 26, Item.PEITORAL);
            case BOSS -> new Inimigo("Olho Entre Mundos", """
                  .-=================-.
               .-'   .-----------.     '-.
             .'   .-'   .-----   '-.      '.
            /   .'     /  ( O )\\    '.      \\
           |   /      |  /|___|\\ |     \\   |
           |  |       |  \\_____/ |      |  |
           |   \\      \\   ----- /      /   |
            \\   '.      '-------'     .'   /
             '.   '-.             .-'   .'
               '-.   '---._____.---'  .-'
                  '---.___________.---'
                    """, 170, 19, 500, 4, 60, Item.ELIXIR);
            default -> throw new IllegalArgumentException("Esta sala não tem inimigos.");
        };
    }

    public String getNome() { return nome; }
    public String getArte() { return arte; }
    public int getVida() { return vida; }
    public int getDano() { return dano; }
    public int getExperiencia() { return experiencia; }
    public int getPontosSkill() { return pontosSkill; }
    public int getOuro() { return ouro; }
    public Item getItem() { return item; }
    public boolean estaVivo() { return vida > 0; }
    public void receberDano(int dano) { vida = Math.max(0, vida - dano); }
}
