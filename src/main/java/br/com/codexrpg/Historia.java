package br.com.codexrpg;

final class Historia {
    static final String TITULO = "A Maré sem Estrelas";
    static final String PROLOGO = """
            Há treze noites, as estrelas de Salmoura sumiram uma por uma. Nesta manhã,
            o mar devolveu uma carta seca da faroleira Lídia, desaparecida há três dias.

            “Se ouvir meu nome no sinal, siga a luz. Se ouvir o seu, não responda.”

            Você chega na última hora da vazante. O farol pisca sem fogo e a água repete
            a batida que você acabou de dar à porta de uma casa vazia.
            """.strip();

    enum DecisaoFarol {
        INVERTER("Inverter a lente", "A luz em contrafase enfraquece cada golpe do Olho em 5.",
                "Você gira a lente. Entre duas batidas, a voz de Lídia enfim consegue dizer: “Agora.”"),
        PARTIR("Partir a lente", "O Olho perde 35 pontos de vida antes do confronto.",
                "Você parte o vidro. A luz se apaga e o céu perde um pedaço da abertura. A voz de Lídia se cala.");

        final String acao;
        final String efeito;
        final String relato;

        DecisaoFarol(String acao, String efeito, String relato) {
            this.acao = acao;
            this.efeito = efeito;
            this.relato = relato;
        }

        @Override
        public String toString() {
            return acao + " — " + efeito;
        }
    }

    record Cena(String chegada, String objetivo, String pista, String descoberta) {}

    private Historia() {
    }

    static Cena cena(Sala sala) {
        return switch (sala) {
            case PORTAO -> new Cena(
                    "A praia e a vila devolvem o mesmo sinal. Na areia, ele segue a cadência da maré. Entre as casas, move as cortinas uma a uma, sem vento.",
                    "Escolha onde investigar o sinal: na praia ou na vila.",
                    "A carta seca", "A assinatura de Lídia aparece no verso de uma carta que a água se recusa a molhar.");
            case MARCA -> new Cena(
                    "A Cantora do Lodo sopra por uma concha de cobre. A cada nota, um novo nome aparece na areia. O último começa com a sua letra.",
                    "Derrote a Cantora do Lodo e examine a concha.",
                    "O coro dos sumidos", "A concha guarda as últimas palavras dos desaparecidos. A Cantora as repetia para que o Olho pudesse encontrá-los pelo som.");
            case BRUMA -> new Cena(
                    "Sob o casaco do Vigia de Sal você reconhece o broche do antigo guarda. Ele bate de porta em porta, perguntando por moradores que já estão dentro.",
                    "Enfrente o Vigia de Sal e descubra quem ele procura.",
                    "As portas assinaladas", "A ronda do Vigia marcava as casas de quem respondeu ao sinal. A lista termina na capela, onde os sinos tocavam durante a primeira noite sem estrelas.");
            case OSSUARIO -> new Cena(
                    "O Colosso de Marfim se ergue em torno de um esqueleto de baleia. Entre as costelas, uma placa do farol vibra no mesmo ritmo da concha.",
                    "Derrube o Colosso de Marfim e recupere a placa.",
                    "A primeira lente", "A placa diz que a lente foi polida com vidro retirado da cratera. O Colosso mantinha seus fragmentos juntos, atraído pelo pulso do farol.");
            case CAPELA -> new Cena(
                    "O Coroinha sem Face puxa uma corda que atravessa o piso. O sino soa acima da sua cabeça. Onde deveria haver um rosto, você vê a chama do farol.",
                    "Interrompa o Coroinha e siga a última anotação da faroleira.",
                    "A nota na sacristia", "Lídia anotou que o vidro da cratera mantinha uma abertura no céu enquanto o sino e a lente pulsavam juntos. Seu último traço aponta para o acampamento.");
            case ABRIGO -> new Cena(
                    "O café de Lídia ainda está morno. No mapa dela, dois caminhos contornam o alagamento. Ela mandou os últimos vigias ao dormitório e deixou cópias de suas medições no arquivo.",
                    "Siga os vigias pelo dormitório ou procure os cadernos no arquivo.",
                    "O mapa de Lídia", "Um bilhete marca o horário da próxima vazante. Depois dela, o facho do farol ficará alinhado à fenda, e a abertura poderá se fixar.");
            case DORMA -> new Cena(
                    "Os vigias afogados respiram juntos sob as camas. Quando a Vigília Afogada vira as cabeças na sua direção, uma delas ainda tenta apontar para a engrenagem do farol.",
                    "Dissolva a Vigília Afogada e leia as instruções no armário.",
                    "A engrenagem batida", "Os vigias gravaram dois procedimentos no armário: girar a lente para contrariar o pulso ou quebrar o vidro para tirar parte da força da abertura.");
            case ARQUIVO -> new Cena(
                    "O Escriba Abissal preenche a mesma página com finais diferentes. Em todos, alguém atende quando o farol chama. Na sua página, a tinta ainda está fresca.",
                    "Detenha o Escriba e recupere as medições de Lídia.",
                    "As medições da vazante", "Os cadernos mostram que a abertura perde matéria se a lente quebrar. Inverter o vidro conserva o canal, mas faz o pulso voltar contra quem o emitiu.");
            case FAROL -> new Cena(
                    "Você encontra o facho apontado para a cratera. Da lente, Lídia pede que você gire a manivela. Do andar abaixo, a mesma voz pede que você quebre o vidro.",
                    "Decida o destino da lente antes de seguir para a cratera.",
                    "O recado na lanterna", "Atrás do vidro, Lídia deixou uma última linha: “Se duas vozes pedirem coisas diferentes, a decisão já é sua.”");
            case CRATERA -> new Cena(
                    "O Fragmento Errante cai para cima. Dentro dele, um reflexo de Lídia segura a corda que ela usou para descer. A corda continua em terra firme.",
                    "Derrube o Fragmento e encontre a entrada da fenda.",
                    "A origem do vidro", "O fragmento encaixa nas falhas da lente. Aquilo que caiu em Salmoura era parte de uma abertura. O farol ensinou ao resto do Olho onde procurar.");
            case VESTIBULO -> new Cena(
                    "O Geômetra Cego mede o espaço com uma régua de marfim. A cada marca, uma casa da vila ocupa um lugar no teto. Ele já sabe as medidas da sua porta.",
                    "Derrote o Geômetra e atravesse antes que ele fixe a passagem.",
                    "A margem do mapa", "O mapa do Geômetra termina na sua marca de chegada. Se a abertura ficar de pé até a maré virar, Salmoura passará inteira pelo outro lado.");
            case BOSS -> new Cena(
                    "O Olho pisca no ritmo do farol. Por trás da pupila há uma costa idêntica à de Salmoura, onde a maré nunca baixou. Duas batidas precedem cada pulso mais forte.",
                    "Derrote o Olho antes que a abertura se fixe.",
                    "O silêncio depois do pulso", "A abertura se fechou antes da virada da maré. Por um instante, o som do mar veio de um lugar sem água.");
        };
    }

    static String objetivo(Partida partida) {
        if (!partida.getPersonagem().estaVivo()) return "A expedição terminou.";
        Sala sala = partida.getSala();
        if (!partida.isSalaConcluida() || partida.precisaResolverFarol()) {
            return cena(sala).objetivo();
        }
        return sala == Sala.BOSS ? "A abertura foi fechada." : "Escolha o próximo destino no mapa.";
    }

    static String capitulo(Partida partida) {
        if (partida.getCaminho().contains(Sala.CRATERA) || partida.getDecisaoFarol() != null) {
            return "III · O olho acima";
        }
        if (partida.getCaminho().contains(Sala.ABRIGO)) {
            return "II · A chama ausente";
        }
        return "I · Sinal sob a maré";
    }

    static String diario(Partida partida) {
        StringBuilder texto = new StringBuilder(TITULO)
                .append("\n\n").append(PROLOGO)
                .append("\n\nMissão ").append(capitulo(partida))
                .append("\n").append(objetivo(partida))
                .append("\n\nPistas reunidas");
        boolean encontrouPista = false;
        for (Sala sala : partida.getCaminho()) {
            if (sala != partida.getSala() || partida.isSalaConcluida()) {
                Cena cena = cena(sala);
                texto.append("\n\n").append(cena.pista()).append("  /  ").append(sala.getNome())
                        .append("\n").append(cena.descoberta());
                encontrouPista = true;
            }
        }
        if (!encontrouPista) texto.append("\nAs descobertas da investigação aparecerão aqui.");
        DecisaoFarol decisao = partida.getDecisaoFarol();
        if (decisao != null) {
            texto.append("\n\nDecisão no farol\n").append(decisao.acao).append(". ").append(decisao.efeito);
        }
        boolean venceu = partida.getSala() == Sala.BOSS && partida.isSalaConcluida();
        if (venceu || !partida.getPersonagem().estaVivo()) {
            texto.append("\n\n").append(venceu ? "Epílogo" : "Derrota")
                    .append("\n").append(desfecho(partida, venceu));
        }
        return texto.toString();
    }

    static String desfecho(Partida partida, boolean venceu) {
        if (!venceu) {
            return "A maré vira em Salmoura. No próximo chamado vindo do farol, os moradores ouvem sua voz.";
        }
        DecisaoFarol decisao = partida.getDecisaoFarol();
        if (decisao == DecisaoFarol.INVERTER) {
            return "As estrelas voltam e Lídia sai do farol antes do amanhecer. "
                    + "Dali em diante, vocês se revezam junto à lente invertida. "
                    + "Toda vazante, alguém do outro lado pede que a girem de volta.";
        }
        if (decisao == DecisaoFarol.PARTIR) {
            return "As estrelas voltam sobre uma torre sem luz. A vila procura Lídia por dias. "
                    + "Quando o último grupo desiste, você encontra uma carta seca entre os cacos. "
                    + "O verso, onde deveria estar a assinatura, está em branco.";
        }
        return "As estrelas voltam sobre Salmoura. Você deixa a carta de Lídia no farol. "
                + "Na manhã seguinte, alguém respondeu no verso com a sua caligrafia.";
    }
}
