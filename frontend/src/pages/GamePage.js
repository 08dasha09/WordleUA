import React, { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';
import GameBoard from '../components/GameBoard';
import Keyboard from '../components/Keyboard';
import Header from '../components/Header';
import '../App.css';

const WORD_LENGTH = 5;
const MAX_ATTEMPTS = 6;

const GamePage = () => {
    const navigate = useNavigate();

    const [grid, setGrid] = useState(Array(MAX_ATTEMPTS).fill("").map(() => Array(WORD_LENGTH).fill("")));
    const [colors, setColors] = useState(Array(MAX_ATTEMPTS).fill("").map(() => Array(WORD_LENGTH).fill("")));
    const [currentRow, setCurrentRow] = useState(0);
    const [currentCol, setCurrentCol] = useState(0);
    const [gameStatus, setGameStatus] = useState('CONTINUE'); // CONTINUE, WIN, LOSE
    const [message, setMessage] = useState('');
    const [keyColors, setKeyColors] = useState({}); // The state of the keys on the on-screen keyboard


    // Function for showing/hiding messages
    const showMessage = (msg) => {
        setMessage(msg);
        setTimeout(() => setMessage(''), 4000);
    };

    // Launch/Restart the Game
    const startNewGame = async () => {
        try {
            const res = await api.post('/game/start');

            setGrid(Array(MAX_ATTEMPTS).fill("").map(() => Array(WORD_LENGTH).fill("")));
            setColors(Array(MAX_ATTEMPTS).fill("").map(() => Array(WORD_LENGTH).fill("")));
            setKeyColors({});
            setCurrentRow(0);
            setCurrentCol(0);
            setGameStatus('CONTINUE');
            showMessage('Починаємо нову гру!');
        } catch (e) {
            // Axios 401 /login
            console.error("Помилка старта гри:", e);
        }
    };

    useEffect(() => {
        startNewGame();
    }, []);

    const handleInput = useCallback((key) => {
        if (gameStatus !== 'CONTINUE') return;

        if (key === 'ENTER') {
            submitGuess();
        } else if (key === 'BACKSPACE') {
            if (currentCol > 0) {
                setGrid(prevGrid => {
                    const newGrid = [...prevGrid];
                    newGrid[currentRow][currentCol - 1] = "";
                    return newGrid;
                });
                setCurrentCol(currentCol - 1);
            }
        } else {
            if (currentCol < WORD_LENGTH && /^[а-яіїєґ]$/i.test(key)) {
                setGrid(prevGrid => {
                    const newGrid = [...prevGrid];
                    newGrid[currentRow][currentCol] = key.toLowerCase();
                    return newGrid;
                });
                setCurrentCol(currentCol + 1);
            }
        }
    }, [currentCol, currentRow, gameStatus]);

    useEffect(() => {
        const handleKeyDown = (e) => {
            let key = e.key.toUpperCase();
            if (key === 'ENTER') handleInput('ENTER');
            else if (key === 'BACKSPACE') handleInput('BACKSPACE');
            else if (key.length === 1) handleInput(key.toLowerCase());
        };
        window.addEventListener('keydown', handleKeyDown);
        return () => window.removeEventListener('keydown', handleKeyDown);
    }, [handleInput]);

    const submitGuess = async () => {
        const currentWord = grid[currentRow].join("");
        if (currentWord.length !== WORD_LENGTH) {
            showMessage("Слово має бути з 5 літер");
            return;
        }

        try {
            const res = await api.post(`/game/guess?word=${currentWord}`);
            const data = res.data;

            const newColors = [...colors];
            const rowColors = [];
            const newKeyColors = { ...keyColors };

            for (let i = 0; i < WORD_LENGTH; i++) {
                const letter = currentWord[i];
                const type = data.correctLetters.charAt(i); // G, Y, X
                let colorClass = 'absent';
                if (type === 'G') colorClass = 'correct';
                else if (type === 'Y') colorClass = 'present';

                rowColors[i] = colorClass;

                const currentKeyColor = newKeyColors[letter];
                if (colorClass === 'correct') {
                    newKeyColors[letter] = 'correct';
                } else if (colorClass === 'present' && currentKeyColor !== 'correct') {
                    newKeyColors[letter] = 'present';
                } else if (!currentKeyColor) {
                    newKeyColors[letter] = 'absent';
                }
            }

            newColors[currentRow] = rowColors;
            setColors(newColors);
            setKeyColors(newKeyColors);

            if (data.status === 'WIN') {
                setGameStatus('WIN');
                showMessage(`Вітаємо! Ви перемогли! ${data.pointsEarned ? `(+${data.pointsEarned} очков)` : ''}`);
            } else if (data.status === 'LOSE') {
                setGameStatus('LOSE');
                showMessage(`Ви програли. Загадане слово: ${data.targetWord}`);
            } else {
                setCurrentRow(currentRow + 1);
                setCurrentCol(0);
            }
        } catch (err) {
            showMessage(err.response?.data || "Помилка сервера. Спробуйте ще раз.");
        }
    };

    const getHint = async () => {
        if (gameStatus !== 'CONTINUE') return;

        try {
            const res = await api.post('/game/hint');
            const mask = res.data.revealedMask; // e.g., "с-о-а"

            setGrid(prevGrid => {
                const newGrid = [...prevGrid];
                for(let i=0; i<WORD_LENGTH; i++) {
                    if(mask[i] !== '-') {
                        newGrid[currentRow][i] = mask[i];
                    }
                }
                return newGrid;
            });

            showMessage(`Підказка використана (${res.data.hintsUsed} з 3).`);
        } catch (e) {
            showMessage(e.response?.data || "Помилка підказки.");
        }
    };


    return (
        <div className="game-container">
            <Header
                navigateToMenu={() => navigate('/')}
                getHint={getHint}
            />

            {message && <div className="message-popup">{message}</div>}

            <GameBoard
                grid={grid}
                colors={colors}
                currentRow={currentRow}
            />

            <Keyboard
                onKey={handleInput}
                keyColors={keyColors}
            />
        </div>
    );
};

export default GamePage;