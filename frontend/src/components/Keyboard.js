import React from 'react';
import classNames from 'classnames';
import '../App.css';

const Keyboard = ({ onKey, keyColors }) => {
    const rows = [
        ['й','ц','у','к','е','н','г','ш','щ','з','х','ї'],
        ['ф','і','в','а','п','р','о','л','д','ж','є'],
        ['ENTER','я','ч','с','м','и','т','ь','б','ю','BACKSPACE']
    ];

    return (
        <div className="keyboard-container">
            {rows.map((row, i) => (
                <div key={i} className="keyboard-row">
                    {row.map(key => (
                        <button
                            key={key}
                            className={classNames('key', {
                                'large': key.length > 1,
                                [keyColors[key]]: keyColors[key]
                            })}
                            onClick={() => onKey(key)}
                        >
                            {key === 'BACKSPACE' ? '⌫' : key === 'ENTER' ? '⏎' : key}
                        </button>
                    ))}
                </div>
            ))}
        </div>
    );
};

export default Keyboard;