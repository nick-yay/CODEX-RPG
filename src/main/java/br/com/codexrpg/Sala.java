package br.com.codexrpg;

import java.util.List;

public enum Sala {
    PORTAO("Costa sem estrelas", "Um chamado pulsa nas pedras de Salmoura.", false,
            "        .     *       .\n   ~~~~~~~\\___/~~~~~~~\n        __|  ?  |__\n       /  |_____|  \\", List.of("MARCA", "BRUMA")),
    MARCA("Praia das marcas", "O lodo escreve símbolos que continuam se movendo.", true,
            "      .  *  .\n   ______________\n  /  o  o  o   o  \\\n /____ondas________\\", List.of("OSSUARIO")),
    BRUMA("Vila da névoa", "As casas repetem a mesma janela, até no lado de dentro.", true,
            "       .----.\n   .--| [] [] |--.\n  /___|___[]___|___\\\n       /  ||  \\", List.of("CAPELA")),
    OSSUARIO("Fenda de sal", "O caminho desce por ossos maiores que navios.", true,
            "       ___\n   ___/   \\___\n  /  o  o  o   \\\n /____fenda______\\", List.of("ABRIGO")),
    CAPELA("Capela invertida", "Os bancos estão presos ao teto. Algo reza sob o piso.", true,
            "       /\\\n      /  \\\n   __/____\\__\n  |  altar  ?  |\n  |____________|", List.of("ABRIGO")),
    ABRIGO("Acampamento do faroleiro", "Uma luz fraca protege este abrigo por alguns minutos.", false,
            "       .----.\n      /      \\\n     |  [*]   |\n      \\______ /", List.of("DORMA", "ARQUIVO")),
    DORMA("Dormitório inundado", "As camas flutuam. As sombras continuam deitadas.", true,
            "   ~~~~~~~ ~~~~~~~\n   | [] |   | [] |\n   |____|   |____|\n       o      o", List.of("FAROL")),
    ARQUIVO("Arquivo submerso", "Páginas molhadas sussurram o nome de quem as lê.", true,
            "   [###]  [###]\n   [###]  [###]\n   ~~~~~~~~~~~~~\n      (texto)", List.of("FAROL")),
    FAROL("Farol apagado", "O facho alcança a cratera, embora a chama esteja apagada.", false,
            "         .\n        /|\\\n       / | \\\n      /__|__\\\n         |", List.of("CRATERA")),
    CRATERA("Cratera do céu", "A gravidade aponta para as estrelas.", true,
            "       *   .   *\n     .   \\ | /   .\n   ------( O )------\n      .  / | \\  .", List.of("VESTIBULO")),
    VESTIBULO("Vestíbulo impossível", "A distância até a porta muda quando você pisca.", true,
            "   +----------------+\n   |  +----------+  |\n   |  |    ?     |  |\n   +--+----------+--+", List.of("BOSS")),
    BOSS("Olho entre mundos", "A coisa que chamou do fundo abriu uma janela no céu.", true,
            "       .-========-.\n    .-'  .------.  '-.\n   /   .'  (O)   '.   \\\n  |   /   /|___|\\   \\   |\n   \\  |   \\___/   |  /\n    '-.\\  _____  /.-'\n       '========='", List.of());

    private final String nome;
    private final String descricao;
    private final boolean inimigo;
    private final String arte;
    private final List<String> destinos;

    Sala(String nome, String descricao, boolean inimigo, String arte, List<String> destinos) {
        this.nome = nome;
        this.descricao = descricao;
        this.inimigo = inimigo;
        this.arte = arte;
        this.destinos = destinos;
    }

    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public boolean temInimigo() { return inimigo; }
    public String getArte() { return arte; }
    public List<Sala> getProximas() { return destinos.stream().map(Sala::valueOf).toList(); }

    @Override
    public String toString() {
        return nome;
    }

    public static String mapaAscii(List<Sala> caminho) {
        StringBuilder mapa = new StringBuilder();
        mapa.append("                    ").append(marca(caminho, BOSS)).append("\n")
                .append("                           |\n")
                .append("                    ").append(marca(caminho, VESTIBULO)).append("\n")
                .append("                           |\n")
                .append("                     ").append(marca(caminho, CRATERA)).append("\n")
                .append("                           |\n")
                .append("                       ").append(marca(caminho, FAROL)).append("\n")
                .append("                   /                 \\\n")
                .append("          ").append(marca(caminho, DORMA)).append("          ").append(marca(caminho, ARQUIVO)).append("\n")
                .append("                   \\                 /\n")
                .append("                  ").append(marca(caminho, ABRIGO)).append("\n")
                .append("                 /                    \\\n")
                .append("       ").append(marca(caminho, OSSUARIO)).append("             ").append(marca(caminho, CAPELA)).append("\n")
                .append("          |                            |\n")
                .append("   ").append(marca(caminho, MARCA)).append("                  ").append(marca(caminho, BRUMA)).append("\n")
                .append("          \\                            /\n")
                .append("                    ").append(marca(caminho, PORTAO));
        return mapa.toString();
    }

    private static String marca(List<Sala> caminho, Sala sala) {
        char estado = caminho.getLast() == sala ? '@' : caminho.contains(sala) ? 'x' : '.';
        return "[" + estado + " " + sala.getNome() + "]";
    }
}
