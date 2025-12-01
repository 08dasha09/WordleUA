import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api';
import '../App.css';

const HomePage = () => {
    const [leaderboard, setLeaderboard] = useState([]);
    const [user, setUser] = useState(null);

    useEffect(() => {
        api.get('/user/leaderboard').then(res => setLeaderboard(res.data));

        api.get('/user/me')
            .then(res => {
                if (res.data && res.data.username) {
                    setUser(res.data);
                } else {
                    setUser(null);
                }
            })
            .catch(error => {
                console.log("Користувач не авторизован:", error);
                setUser(null);
            });
    }, []);

    return (
        <div className="container">
            <h1>Wordle UA</h1>

            {user ? (
                <div className="welcome-section">
                    <p>Привіт, <b>{user.username}</b>! Твій рахунок: {user.score}</p>

                    <div className="profile-buttons-group">
                        <Link to="/game" className="start-button">Почати гру</Link>
                        <form action="/logout" method="post">
                            <button type="submit" className="logout-button">Вийти</button>
                        </form>
                    </div>
                </div>
            ) : (
                <div className="auth-buttons">
                    <a href="/login" className="login-button">Увійти</a>
                    <a href="/register" className="register-button">Реєстрація</a>
                </div>
            )}

            <div className="leaderboard-container">
                <h2>🏆 Рейтинг гравців</h2>
                <div className="leaderboard-list">
                    {leaderboard.length === 0 ? (
                        <p>Рейтинг пустий</p>
                    ) : (
                        leaderboard.map((u, index) => (
                            <div key={index} className="leaderboard-item">
                                <span className="rank">{index + 1}.</span>
                                <span className="username">{u.username}</span>
                                <span className="score">{u.score}</span>
                            </div>
                        ))
                    )}
                </div>
            </div>
        </div>
    );
};

export default HomePage;