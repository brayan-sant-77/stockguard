import { useCallback, useState } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { clearApiCredentials } from './api/client';
import { Layout } from './components/Layout';
import { ToastContainer, type ToastMessage } from './components/Toast';
import { CategoriesPage } from './pages/CategoriesPage';
import { DashboardPage } from './pages/DashboardPage';
import { ProductsPage } from './pages/ProductsPage';
import { StockPage } from './pages/StockPage';
import { SuppliersPage } from './pages/SuppliersPage';
import { LoginPage } from './pages/LoginPage';

export function App() {
  const [toasts, setToasts] = useState<ToastMessage[]>([]);
  const [authenticated, setAuthenticated] = useState(false);

  const dismissToast = useCallback((id: number) => {
    setToasts((prev) => prev.filter((item) => item.id !== id));
  }, []);

  const notify = useCallback((type: 'success' | 'error', text: string) => {
    const id = Date.now() + Math.floor(Math.random() * 1000);
    setToasts((prev) => [...prev, { id, type, text }]);
    window.setTimeout(() => {
      setToasts((prev) => prev.filter((item) => item.id !== id));
    }, 4500);
  }, []);

  return (
    <BrowserRouter>
      {authenticated ? (
        <>
          <Layout onLogout={() => {
            clearApiCredentials();
            setAuthenticated(false);
          }}>
            <Routes>
              <Route path="/" element={<DashboardPage onNotify={notify} />} />
              <Route path="/products" element={<ProductsPage onNotify={notify} />} />
              <Route path="/stock" element={<StockPage onNotify={notify} />} />
              <Route path="/categories" element={<CategoriesPage onNotify={notify} />} />
              <Route path="/suppliers" element={<SuppliersPage onNotify={notify} />} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </Layout>
          <ToastContainer toasts={toasts} onDismiss={dismissToast} />
        </>
      ) : (
        <LoginPage onAuthenticated={() => setAuthenticated(true)} />
      )}
    </BrowserRouter>
  );
}

export default App;
