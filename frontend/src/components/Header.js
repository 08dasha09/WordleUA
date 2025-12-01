import React from 'react';
import '../App.css';

const Header = ({ navigateToMenu, getHint }) => {
    return (
        <div className="header">
            <button onClick={navigateToMenu} className="btn-menu">
                В меню
            </button>

            <h1>Wordle Game UA</h1>

            <button onClick={getHint} className="btn-hint">
                ❓
            </button>
        </div>
    );
};

export default Header;