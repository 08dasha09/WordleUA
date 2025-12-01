import React from 'react';
import '../App.css';

const WORD_LENGTH = 5;

const GameBoard = ({ grid, colors, currentRow }) => {
    return (
        <div className="grid-container">
            {grid.map((row, rIndex) => (
                <div key={rIndex} className="grid-row">
                    {row.map((letter, cIndex) => {
                        const isActiveRow = rIndex === currentRow;

                        return (
                            <div
                                key={cIndex}
                                className={`grid-cell ${colors[rIndex][cIndex] || ''} ${letter ? 'filled' : ''}`}
                            >
                                {letter}
                            </div>
                        );
                    })}
                </div>
            ))}
        </div>
    );
};

export default GameBoard;