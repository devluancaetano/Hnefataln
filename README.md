# Hnefatafl

[![CI](https://github.com/devluancaetano/Hnefataln/actions/workflows/ci.yml/badge.svg)](https://github.com/devluancaetano/Hnefataln/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/java-21-orange)
![Swing](https://img.shields.io/badge/UI-Swing-blue)

**A desktop version of Hnefatafl, the Viking strategy board game, written in Java with Swing.**

![Board at the start of a game](docs/screenshot.png)

## The game

Hnefatafl is an asymmetric game on an 11×11 board:

- **Defense** (the king and 12 defenders) starts in the center. The king wins by reaching any of the four **corners**.
- **Attack** (24 attackers) starts on the edges and wins by **surrounding the king** on all four sides.
- Every piece moves like a rook in chess: any number of empty squares in a straight line.
- A piece is **captured** when it is sandwiched between two enemies along a row or column.
- Only the king may stop on the **throne** (center) or on the corners. Other pieces may pass over the throne but not stop on it.

## Design

The code follows **MVC**, with the rules kept behind an interface so variants can be swapped in:

```
model/        Tabuleiro, Celula, Peca, Posicao, EstadoJogo
              Regras (interface) → HnefataflRegras (implementation)
              SetupFactory (initial position)
controller/   ControladorJogo: validates turns and notifies the view through callbacks
view/         HnefataflApp (window and menus), PainelTabuleiro (board rendering and input)
```

## Running

Requires JDK 21. The Maven wrapper is included.

```bash
./mvnw compile exec:java -Dexec.mainClass=org.example.view.HnefataflApp
# or open the project in IntelliJ and run HnefataflApp
```

## Tests

```bash
./mvnw test
```

The JUnit 5 tests cover the setup, movement, restricted squares, captures, illegal moves and both victory conditions. They run in GitHub Actions on every push.

## License

[MIT](LICENSE) © Luan Caetano
