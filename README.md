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

## Credits

Jump, web and duck sounds: "Oculus Audio Pack 01" by Oculus VR, LLC
(https://developers.meta.com/vr/downloads/package/oculus-audio-pack-1/), licensed under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Taken from the GitHub repository
[facebookincubator/Meta-open-sound](https://github.com/facebookincubator/Meta-open-sound).
Details in [assets/sounds/CREDITS.md](assets/sounds/CREDITS.md).

## Team

- Sadia Zohora Faiza
- Sadia Alamgir Ashra
