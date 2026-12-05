# Architecture

This file explains the organisation of files within the project.

## Overview

The app is currently split into three main layers:

1. **UI layer** (`ui/screen`, `ui/component`)
2. **State orchestration layer** (`GameViewModel`)
3. **Game rules/domain layer** (`game`)

This keeps Compose rendering code separate from gameplay rules.

## File responsibilities

### App entry and navigation

- `app/src/main/java/com/example/buckshotandcrosses/MainActivity.kt`
    - App entry point.
    - Sets theme and navigation graph.
    - Routes:
        - `home` -> `HomeScreen`
        - `game` -> `GameScreen`

### Screens

- `app/src/main/java/com/example/buckshotandcrosses/ui/screen/HomeScreen.kt`
    - Home UI and "Start Game" action.
    - External link button to project URL.

- `app/src/main/java/com/example/buckshotandcrosses/ui/screen/GameScreen.kt`
    - Binds UI to `GameViewModel`.
    - The main screen for the game.

### Reusable UI components

- `app/src/main/java/com/example/buckshotandcrosses/ui/component/ShellLoader.kt`
    - Shows shell loading preview queue during chamber animation.

- `app/src/main/java/com/example/buckshotandcrosses/ui/component/Grid.kt`
    - Renders board cells and click targets.

### ViewModel / state orchestration

- `app/src/main/java/com/example/buckshotandcrosses/GameViewModel.kt`
    - Holds game state exposed to UI.
        - This helps keep game state outside composables.
        - Think of it like a middle ground between the UI and game logic.
        - Some stuff (i.e. animation timings) would be painful to work on if nested within UI
          composables.
    - Handles timing/orchestration concerns (Animation delays, etc.)
    - Handles user actions (`onCellClick`) by delegating rule evaluation to `game` logic.

### Domain / game rules

- `app/src/main/java/com/example/buckshotandcrosses/game/GameModels.kt`
    - Domain models: `ShellType`, `GameState`, `ShotResolution`.

- `app/src/main/java/com/example/buckshotandcrosses/game/GameLogic.kt`
    - Pure gameplay logic:
        - `generateShells`
        - `buildSortedShellPreview`
        - `resolveShot`
        - `checkWin`
    - No Compose or Android dependencies.

## Example Data flow

Firing a shot goes through the layers as follows:

1. UI captures interaction (cell tap) in `Grid`.
2. `Grid` forwards the index to `GameViewModel.onCellClick`.
3. `GameViewModel` calls `resolveShot` and updates `GameState` (both within `game` layer).
4. `GameScreen` recomposes with latest `state`, `showChamberPreview`, and `previewShellQueue`.
