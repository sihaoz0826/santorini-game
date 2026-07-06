# Santorini — Full-Stack Board Game

A two-player digital version of the board game **Santorini**, built with a clean separation between a
Java game engine (exposed over a REST API) and a React/TypeScript frontend. The focus was
object-oriented design: the game rules live entirely in the backend, and the UI knows nothing about
game logic.

## Gameplay

Players place workers on a 5×5 board, then alternate **moving** and **building**. You win by moving
a worker onto a level-3 tower — or by leaving your opponent with no legal move.

## Design

The engine is organized into focused service classes following GRASP principles, so responsibilities
are cleanly separated:

```
  React / TypeScript frontend
            │  REST / JSON
            ▼
      ApiServer (NanoHTTPD)  ──►  GameController  ──►  GameService
                                                          │
                          ┌───────────────┬───────────────┤
                          ▼               ▼               ▼
                     MoveService     BuildService    WinConditionService
                          └──────── Game / Player / Worker / Cell / Tower ───────┘
```

- **`GameService`** — orchestrates turn/phase flow (setup → move → build) and worker placement
- **`MoveService` / `BuildService`** — validate moves/builds using an 8-direction adjacency map
- **`WinConditionService`** — level-3 win and immobilization win detection
- **`ApiServer`** — REST endpoints (`/move`, `/build`, `/valid-moves`, `/gamestate`, …) returning
  JSON `GameState` DTOs
- The **frontend** is purely presentational: it renders state and sends actions, with zero game
  logic of its own

## Features

- Layered, decoupled architecture (core game logic fully independent of UI/transport)
- Phase-aware move/build validation with valid-move/valid-build highlighting
- Interactive CLI in addition to the web UI
- Extensive test suite (unit tests across model/services/API plus a large integration/CLI suite),
  with JaCoCo coverage and Checkstyle

## Tech Stack

Java · NanoHTTPD · React · TypeScript · Maven · JUnit · JaCoCo · Checkstyle

## Run

```bash
# Backend
mvn compile
mvn exec:java   # starts the API server

# Frontend
cd frontend
npm install
npm start
```
