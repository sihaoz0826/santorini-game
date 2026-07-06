export interface Worker {
  id: number;
  playerId: number;
  name: string;
  x: number;
  y: number;
  height: number;
}

export interface Cell {
  x: number;
  y: number;
  towerLevel: number;
  hasDome: boolean;
  worker: Worker | null;
}

export interface Player {
  id: number;
  name: string;
  workers: Worker[];
}

export interface GameState {
  board: Cell[];
  currentPlayer: Player | null;
  gamePhase: string;
  players: Player[];
  isGameOver: boolean;
  winner: Player | null;
  selectedWorkerId: number | null;
  validMoves: number[][];  // Each is [x, y, height]
  validBuilds: number[][]; // Each is [x, y]
  errorMessage: string | null;
}

