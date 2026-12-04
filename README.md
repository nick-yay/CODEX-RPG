# CODEX-RPG — Horror Cósmico

RPG de horror cósmico em Java 21, com menus em Swing e modo alternativo de terminal. O controlador principal `Jogo` usa Singleton, e regras e estado da campanha ficam em classes próprias.

## Requisitos

- Java 21 ou superior
- Maven 3.9 ou superior

## Executar com interface gráfica

```bash
mvn package
java -jar target/codex-rpg-0.1.0-SNAPSHOT.jar
```

O jogo abre em uma janela Swing com tema de terminal, mapa e ilustrações ASCII. Para usar o modo de console:

```bash
java -jar target/codex-rpg-0.1.0-SNAPSHOT.jar --terminal
```

## Funcionalidades

- **A Maré sem Estrelas.** Uma carta da faroleira desaparecida leva você a Salmoura, onde as estrelas sumiram e o mar começou a responder aos moradores.
- O Diário da investigação reúne pistas das salas concluídas. A escolha de rota determina quais pistas você encontra. A decisão no farol altera o combate final e o epílogo.
- Cinco classes jogáveis com atributos, recursos e habilidades próprias.
- Mapa ASCII jogável e ramificado com costa sem estrelas, praia marcada, vila envolta em névoa, capela invertida, ossuário, abrigo, dormitório inundado, arquivo submerso, farol e cratera.
- Três missões ligadas ao sinal vindo do mar, à chama apagada do farol e à presença no céu. A rota inicial oferece caminhos alternativos que mudam cenários, inimigos e recompensas.
- Menu durante a aventura com mapa, missões, inventário, skills e configurações de fonte, contraste e arte ASCII no modo de terminal.
- Artes ASCII originais para cenários e criaturas do horror cósmico.
- Combate por turnos com ataque, habilidade, poções, defesa e equipamentos.
- Inventário, ouro, armas e armaduras encontrados durante a aventura.
- Consumíveis de cura e foco, elixires e tônicos que dão bônus temporários de dano ou defesa.
- Experiência e níveis, que aumentam atributos do personagem.
- Árvore de 20 skills originais para cada classe, divididas em quatro ramos com pré-requisitos, níveis mínimos e pontos de desbloqueio. As skills ativadas causam dano, curam, protegem ou recuperam foco.
- Salvamento e carregamento pelo menu. A gravação conserva a rota e a decisão do farol em `saves/partida.txt`. O último ponto salvo fica disponível após vitória ou derrota.
- Entrada inválida é rejeitada sem avançar o turno.

O jogo continua em campanha individual. A interface gráfica usa Swing e mantém a apresentação em texto e arte ASCII.

## Classes

| Classe | Vida inicial | Dano | Habilidade |
|---|---:|---:|---|
| Mago | 70 | 12 | Bola de Fogo |
| Arqueiro | 90 | 15 | Tiro Preciso e bônus no primeiro disparo de cada combate |
| Guerreiro | 130 | 14 | Postura Defensiva |
| Monge | 105 | 12 | Meditação |
| Ladino | 85 | 16 | Ataque Furtivo |
