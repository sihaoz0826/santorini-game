# Santorini Frontend

React TypeScript frontend for the Santorini game, following the lab11 reference pattern.

## Setup

1. Install dependencies:
   ```bash
   npm install
   ```

2. Make sure the backend API server is running on `http://localhost:8080`

3. Start the frontend development server:
   ```bash
   npm start
   ```

The application will open in your browser at `http://localhost:3000`.

## How to Play

1. **Setup Phase**: Click on empty cells to place your workers (4 workers total, 2 per player)
2. **Move Phase**: Click on one of your workers to select it, then click on a highlighted green cell to move
3. **Build Phase**: After moving, click on a highlighted blue cell to build a tower level
4. **Win Condition**: Reach level 3 on a tower or trap your opponent

## Project Structure

- `src/game.ts` - TypeScript interfaces for game state
- `src/App.tsx` - Main application component with game logic
- `src/Cell.tsx` - Individual cell component
- `src/App.css` - Styling
- `src/index.tsx` - Entry point

## API Endpoints Used

- `POST /api/game/new` - Start a new game
- `POST /api/game/place-worker` - Place a worker during setup
- `POST /api/game/select-worker` - Select a worker for move/build
- `POST /api/game/move` - Execute a move
- `POST /api/game/build` - Execute a build

All requests are proxied to `http://localhost:8080` via the `proxy` setting in `package.json`.

