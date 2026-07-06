import React from 'react';
import './App.css';
import { GameState, Cell } from './game';
import GameCell from './Cell';

interface Props {}

class App extends React.Component<Props, GameState> {
  private initialized: boolean = false;

  constructor(props: Props) {
    super(props);
    this.state = {
      board: [],
      currentPlayer: null,
      gamePhase: '',
      players: [],
      isGameOver: false,
      winner: null,
      selectedWorkerId: null,
      validMoves: [],
      validBuilds: [],
      errorMessage: null
    };
  }

  // API Methods
  newGame = async () => {
    try {
      const response = await fetch('/api/game/new', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          player1Name: 'Player 1',
          player2Name: 'Player 2'
        })
      });
      const json = await response.json();
      this.updateGameState(json);
    } catch (error) {
      console.error('Error starting new game:', error);
    }
  }

  placeWorker = async (workerId: number, x: number, y: number) => {
    try {
      const response = await fetch('/api/game/place-worker', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ workerId, x, y })
      });
      const json = await response.json();
      this.updateGameState(json);
    } catch (error) {
      console.error('Error placing worker:', error);
    }
  }

  selectWorker = async (workerId: number) => {
    try {
      const response = await fetch('/api/game/select-worker', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ workerId })
      });
      const json = await response.json();
      this.updateGameState(json);
    } catch (error) {
      console.error('Error selecting worker:', error);
    }
  }

  executeMove = async (workerId: number, x: number, y: number, height: number) => {
    try {
      const response = await fetch('/api/game/move', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ workerId, x, y, height })
      });
      const json = await response.json();
      this.updateGameState(json);
    } catch (error) {
      console.error('Error executing move:', error);
    }
  }

  executeBuild = async (workerId: number, x: number, y: number) => {
    try {
      const response = await fetch('/api/game/build', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ workerId, x, y })
      });
      const json = await response.json();
      this.updateGameState(json);
    } catch (error) {
      console.error('Error executing build:', error);
    }
  }

  updateGameState = (json: any) => {
    this.setState({
      board: json.board || [],
      currentPlayer: json.currentPlayer,
      gamePhase: json.gamePhase || '',
      players: json.players || [],
      isGameOver: json.isGameOver || false,
      winner: json.winner,
      selectedWorkerId: json.selectedWorkerId,
      validMoves: json.validMoves || [],
      validBuilds: json.validBuilds || [],
      errorMessage: json.errorMessage
    });
  }

  // Helper: Check if cell is valid move
  isCellValidMove = (cell: Cell): boolean => {
    return this.state.validMoves.some(move => move[0] === cell.x && move[1] === cell.y);
  }

  // Helper: Check if cell is valid build
  isCellValidBuild = (cell: Cell): boolean => {
    return this.state.validBuilds.some(build => build[0] === cell.x && build[1] === cell.y);
  }

  // Helper: Get worker at cell
  getWorkerAtCell = (cell: Cell) => {
    return cell.worker;
  }

  // Handle cell click
  handleCellClick = (cell: Cell) => {
    if (this.state.isGameOver) return;

    const phase = this.state.gamePhase;

    if (phase === 'SETUP_PHASE') {
      // Find unplaced worker for current player
      const currentPlayer = this.state.currentPlayer;
      if (!currentPlayer) return;
      
      const unplacedWorker = currentPlayer.workers.find(w => w.x === -1 && w.y === -1);
      if (unplacedWorker && !cell.worker) {
        this.placeWorker(unplacedWorker.id, cell.x, cell.y);
      }
    } else if (phase === 'MOVE_PHASE') {
      const worker = this.getWorkerAtCell(cell);
      
      // If clicking on current player's worker, select it
      if (worker && worker.playerId === this.state.currentPlayer?.id) {
        this.selectWorker(worker.id);
      }
      // If worker is selected and clicking valid move location
      else if (this.state.selectedWorkerId && this.isCellValidMove(cell)) {
        const move = this.state.validMoves.find(m => m[0] === cell.x && m[1] === cell.y);
        if (move) {
          this.executeMove(this.state.selectedWorkerId, cell.x, cell.y, move[2]);
        }
      }
    } else if (phase === 'BUILD_PHASE') {
      // In build phase, click on valid build locations
      // The backend keeps the worker selected after a move, so selectedWorkerId should be set
      if (this.state.selectedWorkerId && this.isCellValidBuild(cell)) {
        this.executeBuild(this.state.selectedWorkerId, cell.x, cell.y);
      }
    }
  }

  // Convert flat board array to 2D grid for rendering
  getBoardGrid = (): Cell[][] => {
    const grid: Cell[][] = [];
    for (let y = 0; y < 5; y++) {
      const row: Cell[] = [];
      for (let x = 0; x < 5; x++) {
        const index = y * 5 + x;
        row.push(this.state.board[index] || { x, y, towerLevel: 0, hasDome: false, worker: null });
      }
      grid.push(row);
    }
    return grid;
  }

  componentDidMount(): void {
    if (!this.initialized) {
      this.newGame();
      this.initialized = true;
    }
  }

  render(): React.ReactNode {
    const grid = this.getBoardGrid();
    const { currentPlayer, gamePhase, isGameOver, winner, errorMessage } = this.state;

    return (
      <div className="App">
        <div id="status-bar">
          {errorMessage && <div className="error">{errorMessage}</div>}
          {isGameOver && winner && (
            <div className="winner">Winner: {winner.name}!</div>
          )}
          {!isGameOver && (
            <div>
              <div>Current Player: {currentPlayer?.name || 'None'}</div>
              <div>Phase: {gamePhase}</div>
            </div>
          )}
        </div>
        
        <div id="board">
          {grid.map((row, y) => 
            row.map((cell, x) => (
              <GameCell
                key={`${x}-${y}`}
                cell={cell}
                isValidMove={this.isCellValidMove(cell)}
                isValidBuild={this.isCellValidBuild(cell)}
                isSelected={cell.worker?.id === this.state.selectedWorkerId}
                onClick={() => this.handleCellClick(cell)}
              />
            ))
          )}
        </div>
        
        <div id="control-panel">
          <button onClick={this.newGame}>New Game</button>
        </div>
      </div>
    );
  }
}

export default App;

