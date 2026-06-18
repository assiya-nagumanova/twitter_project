import { useState, useEffect } from "react";

export default function App() {
  const [isLogin, setIsLogin] = useState(true);
  const [token, setToken] = useState(localStorage.getItem("token") || "");

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [email, setEmail] = useState("");

  const [content, setContent] = useState("");
  const [tweets, setTweets] = useState([]);

  const API = "http://localhost:8080";

  const getAuthHeaders = () => ({
    "Content-Type": "application/json",
    Authorization: `Bearer ${token}`,
  });

  const login = async () => {
    const res = await fetch(`${API}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password }),
    });

    const data = await res.json();
    console.log("LOGIN RESPONSE:", data);

    if (data.token) {
      setToken(data.token);
      localStorage.setItem("token", data.token);
    } else {
      alert("Login failed");
    }
  };

  const register = async () => {
    await fetch(`${API}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password, email }),
    });
    setIsLogin(true);
  };

  const fetchTweets = async () => {
    const res = await fetch(`${API}/tweets`, {
      headers: getAuthHeaders(),
    });

    if (!res.ok) {
      console.log("Fetch tweets failed", res.status);
      return;
    }

    const data = await res.json();
    setTweets(data);
  };

  const createTweet = async () => {
    await fetch(`${API}/tweets`, {
      method: "POST",
      headers: getAuthHeaders(),
      body: JSON.stringify({ content }),
    });
    setContent("");
    fetchTweets();
  };

  const deleteTweet = async (id) => {
    await fetch(`${API}/tweets/${id}`, {
      method: "DELETE",
      headers: getAuthHeaders(),
    });
    fetchTweets();
  };

  const likeTweet = async (id) => {
    await fetch(`${API}/tweets/${id}/like`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
    fetchTweets();
  };

  const dislikeTweet = async (id) => {
    await fetch(`${API}/tweets/${id}/dislike`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
    fetchTweets();
  };

  const retweet = async (id) => {
    await fetch(`${API}/tweets/${id}/retweet`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
    fetchTweets();
  };

  useEffect(() => {
    if (token) {
      fetchTweets();
    }
  }, [token]);

  if (!token) {
    return (
      <div style={{ padding: 20 }}>
        <h2>{isLogin ? "Login" : "Register"}</h2>

        {!isLogin && (
          <input
            placeholder="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
        )}

        <br />

        <input
          placeholder="username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
        />

        <br />

        <input
          type="password"
          placeholder="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />

        <br />

        {isLogin ? (
          <button onClick={login}>Login</button>
        ) : (
          <button onClick={register}>Register</button>
        )}

        <br />

        <button onClick={() => setIsLogin(!isLogin)}>
          {isLogin ? "Go to Register" : "Go to Login"}
        </button>
      </div>
    );
  }

  return (
    <div style={{ padding: 20 }}>
      <h2>Tweet App</h2>

      <button
        onClick={() => {
          setToken("");
          localStorage.removeItem("token");
        }}
      >
        Logout
      </button>

      <button onClick={fetchTweets}>
        Load Tweets
      </button>

      <div>
        <input
          placeholder="What's happening?"
          value={content}
          onChange={(e) => setContent(e.target.value)}
        />
        <button onClick={createTweet}>Tweet</button>
      </div>

      <ul>
        {tweets.map((t) => (
          <li key={t.id}>
            <b>{t.username}</b>: {t.content}
            <br />
            👍 {t.likes || 0} | 👎 {t.dislikes || 0} | 🔁 {t.retweets || 0}
            <br />
            <button onClick={() => likeTweet(t.id)}>Like</button>
            <button onClick={() => dislikeTweet(t.id)}>Dislike</button>
            <button onClick={() => retweet(t.id)}>Retweet</button>
            <button onClick={() => deleteTweet(t.id)}>Delete</button>
          </li>
        ))}
      </ul>
    </div>
  );
}