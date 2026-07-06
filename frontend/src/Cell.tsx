import React from 'react';
import { Cell } from './game';

interface Props {
  cell: Cell;
  isValidMove: boolean;
  isValidBuild: boolean;
  isSelected: boolean;
  onClick: () => void;
}

class GameCell extends React.Component<Props> {
  render(): React.ReactNode {
    const { cell, isValidMove, isValidBuild, isSelected, onClick } = this.props;
    
    // Determine CSS classes
    let cellClass = 'cell';
    if (isValidMove) cellClass += ' valid-move';
    if (isValidBuild) cellClass += ' valid-build';
    if (isSelected) cellClass += ' selected';
    
    // Worker display
    let workerDisplay = '';
    if (cell.worker) {
      workerDisplay = cell.worker.name;
    }
    
    return (
      <div className={cellClass} onClick={onClick}>
        <div className="tower-container">
          {/* Render tower blocks (levels 1-3) */}
          {cell.towerLevel > 0 && (
            <div className="tower-blocks">
              {Array.from({ length: cell.towerLevel }, (_, i) => (
                <div key={i} className="tower-block"></div>
              ))}
            </div>
          )}
          {/* Render dome on top of blocks if present */}
          {cell.hasDome && (
            <div className="tower-dome">🏛️</div>
          )}
        </div>
        {/* Worker on top of everything */}
        {workerDisplay && (
          <div className="worker">{workerDisplay}</div>
        )}
      </div>
    );
  }
}

export default GameCell;

