import { useState, type FormEvent } from 'react';
import { clearApiCredentials, setApiCredentials } from '../api/client';
import { reportsApi } from '../api/stockguardApi';

interface LoginPageProps {
  onAuthenticated: () => void;
}

export function LoginPage({ onAuthenticated }: LoginPageProps) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    setLoading(true);
    setApiCredentials(username, password);
    try {
      await reportsApi.getStockSummary();
      onAuthenticated();
    } catch {
      clearApiCredentials();
      setError('Usuário ou senha inválidos, ou serviço indisponível.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="page-content">
      <section className="card" style={{ maxWidth: 420, margin: '10vh auto' }}>
        <div className="card-header">
          <div>
            <h1 className="card-title">Entrar no StockGuard</h1>
            <p className="card-subtitle">Informe suas credenciais de acesso à API.</p>
          </div>
        </div>
        <form className="form-stack" onSubmit={handleSubmit}>
          <div className="form-field">
            <label htmlFor="login-username">Usuário</label>
            <input id="login-username" autoComplete="username" required value={username}
              onChange={(event) => setUsername(event.target.value)} />
          </div>
          <div className="form-field">
            <label htmlFor="login-password">Senha</label>
            <input id="login-password" type="password" autoComplete="current-password" required
              value={password} onChange={(event) => setPassword(event.target.value)} />
          </div>
          {error && <div className="alert-error" role="alert">{error}</div>}
          <button className="btn btn-primary" type="submit" disabled={loading}>
            {loading ? 'Validando...' : 'Entrar'}
          </button>
        </form>
      </section>
    </main>
  );
}
