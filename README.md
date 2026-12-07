# Web Runner

A 2D side-scrolling endless runner written in Java (Swing), built as an OOP course project.

A hero in a red/blue suit runs automatically across city rooftops at night.
Jump over flower tubs and small gaps, duck under antennas and drones, and use
your web to zip across wide gaps from lampposts. The game speeds up over time.
Your score is the distance you run.

## Controls

| Key   | Action                         |
|-------|--------------------------------|
| Space | Jump                           |
| Down  | Duck (hold)                    |
| W / Up | Web-zip (near a lamppost)     |

## How to run

From the `WebRunner` folder (PowerShell):

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out webrunner.Main
```

Run the game from the `WebRunner` folder (as above, or with `run.bat`), because the
sound files are loaded from `assets/sounds/`. If they can't be found, the game
still runs, just without sound.

## Project structure

```
src/webrunner/
  Main.java      entry point
  core/          window, game loop, game state, input, score
  entity/        player, web meter, lamppost, base classes and interfaces
  obstacle/      obstacles and the obstacle spawner
```

## Class diagram

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args)$ void
    }

    class JFrame {
        <<Swing>>
    }
    class JPanel {
        <<Swing>>
    }
    class KeyAdapter {
        <<AWT>>
    }
    class ActionListener {
        <<interface>>
        +actionPerformed(ActionEvent e) void
    }

    class GameFrame {
        +GameFrame()
    }

    class GamePanel {
        -ArrayList~Building~ buildings
        -ArrayList~Obstacle~ obstacles
        -ArrayList~LampPost~ lampPosts
        -Random random
        -SoundManager sounds
        -Player player
        -ScoreBoard scoreBoard
        -GameState state
        +GamePanel()
        -startGame() void
        +restart() void
        +isPlaying() boolean
        +actionPerformed(ActionEvent e) void
        -update() void
        -findLampPostInRange() LampPost
        -addBuildingIfNeeded() void
        -addObstacle(Building building) void
        -randomBetween(int min, int max) int
        #paintComponent(Graphics g) void
        -drawGameOver(Graphics2D g2) void
        -drawCentered(Graphics2D g2, String text, int y) void
    }

    class InputHandler {
        -Player player
        -GamePanel panel
        +InputHandler(Player player, GamePanel panel)
        +keyPressed(KeyEvent e) void
        +keyReleased(KeyEvent e) void
    }

    class ScoreBoard {
        -int distance
        -int best
        +reset() void
        +addDistance(int pixels) void
        +getScore() int
        +updateBest() void
        +draw(Graphics2D g) void
    }

    class SoundManager {
        -Clip jumpSound
        -Clip webSound
        -Clip duckSound
        -Clip backgroundMusic
        +playBackgroundMusic() void
        +playJump() void
        +playWeb() void
        +playDuck() void
        -play(Clip sound) void
        -loadSound(String fileName) Clip
    }

    class Constants {
        <<final>>
        +WIDTH$ int = 960
        +HEIGHT$ int = 540
        +FRAME_DELAY$ int = 16
        +SPEED$ int = 4
        +GRAVITY$ double = 0.8
        +JUMP_SPEED$ double = 16
        +WEB_GRAVITY$ double = 0.1
        +WEB_RANGE$ int = 220
        -Constants()
    }

    class GameState {
        <<enumeration>>
        PLAYING
        GAME_OVER
    }

    class PlayerState {
        <<enumeration>>
        RUNNING
        JUMPING
        DUCKING
        ZIPPING
    }

    class Drawable {
        <<interface>>
        +draw(Graphics2D g) void
    }

    class Updatable {
        <<interface>>
        +update() void
    }

    class GameObject {
        <<abstract>>
        -int x
        -int y
        -int width
        -int height
        +GameObject(int x, int y, int width, int height)
        +getBounds() Rectangle
        +getRight() int
        +getBottom() int
        +isOffScreen() boolean
        #scrollLeft() void
        +getX() int
        +setX(int x) void
        +getY() int
        +setY(int y) void
        +getWidth() int
        +getHeight() int
        +setHeight(int height) void
    }

    class Building {
        +Building(int x, int width, int height)
        +update() void
        +draw(Graphics2D g) void
    }

    class LampPost {
        -Building landingBuilding
        +LampPost(int centerX, Building landingBuilding)
        +update() void
        +getAnchorX() int
        +getAnchorY() int
        +getLandingBuilding() Building
        +draw(Graphics2D g) void
    }

    class Player {
        -double velocityY
        -PlayerState state
        -boolean crashed
        -int stepTimer
        -LampPost webTarget
        -LampPost zipLamp
        -SoundManager sounds
        +Player(SoundManager sounds)
        +reset(int groundY) void
        +setWebTarget(LampPost lampPost) void
        +jump() void
        -shootWeb() void
        +duck() void
        +standUp() void
        +update() void
        +checkBuildings(List~Building~ buildings) void
        +checkObstacles(List~Obstacle~ obstacles) void
        +isCrashed() boolean
        +draw(Graphics2D g) void
        -drawWeb(Graphics2D g) void
        -drawStanding(Graphics2D g) void
        -drawDucking(Graphics2D g) void
        -drawHead(Graphics2D g, int headX, int headY) void
        -drawLimb(Graphics2D g, int startX, int startY, double angle, int length) void
    }

    class Obstacle {
        <<abstract>>
        #Obstacle(int x, int y, int width, int height)
        +update() void
    }

    class FlowerTub {
        +FlowerTub(int x, int roofY)
        +draw(Graphics2D g) void
    }

    class Antenna {
        +Antenna(int x, int roofY)
        +draw(Graphics2D g) void
    }

    class Drone {
        +Drone(int x, int roofY)
        +draw(Graphics2D g) void
    }

    JFrame <|-- GameFrame
    JPanel <|-- GamePanel
    ActionListener <|.. GamePanel
    KeyAdapter <|-- InputHandler

    Drawable <|.. GameObject
    Updatable <|.. GameObject
    GameObject <|-- Building
    GameObject <|-- LampPost
    GameObject <|-- Player
    GameObject <|-- Obstacle
    Obstacle <|-- FlowerTub
    Obstacle <|-- Antenna
    Obstacle <|-- Drone

    Main ..> GameFrame : creates
    GameFrame *-- GamePanel
    GamePanel *-- "0..*" Building
    GamePanel *-- "0..*" Obstacle
    GamePanel *-- "0..*" LampPost
    GamePanel *-- "1" Player
    GamePanel *-- "1" ScoreBoard
    GamePanel *-- "1" SoundManager
    GamePanel --> GameState
    GamePanel ..> InputHandler : creates
    InputHandler --> Player
    InputHandler --> GamePanel
    Player --> PlayerState
    Player o-- SoundManager
    Player --> "0..2" LampPost : webTarget, zipLamp
    Player ..> Building : checkBuildings
    Player ..> Obstacle : checkObstacles
    LampPost --> Building : landingBuilding
    GameObject ..> Constants
```

How to read it:

- `<|--` inheritance (`extends`), `<|..` implementing an interface (`implements`)
- `*--` composition (the owner creates the object and keeps it), `o--` aggregation (the object is shared, passed in from outside)
- `-->` association (keeps a reference in a field), `..>` dependency (only uses it inside a method)
- `+` public, `-` private, `#` protected, `$` static
- `Obstacle.update()` is `final`: every obstacle scrolls the same way, so subclasses only write `draw()`.
- `Constants` only lists the main values; the full list is in `core/Constants.java`.

## Credits

Jump, web and duck sounds: "Oculus Audio Pack 01" by Oculus VR, LLC
(https://developers.meta.com/vr/downloads/package/oculus-audio-pack-1/), licensed under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Taken from the GitHub repository
[facebookincubator/Meta-open-sound](https://github.com/facebookincubator/Meta-open-sound).
Details in [assets/sounds/CREDITS.md](assets/sounds/CREDITS.md).

## Team

- Sadia Zohora Faiza
- Sadia Alamgir Ashra
