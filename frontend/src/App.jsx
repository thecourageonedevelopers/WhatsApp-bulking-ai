import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuthStore } from './store/authStore';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import ConversationsPage from './pages/ConversationsPage';
import LiveChatPage from './pages/LiveChatPage';
import CustomersPage from './pages/CustomersPage';
import TicketsPage from './pages/TicketsPage';
import AnalyticsPage from './pages/AnalyticsPage';
import AiAgentConfigPage from './pages/AiAgentConfigPage';
import KnowledgeBasePage from './pages/KnowledgeBasePage';
import UserManagementPage from './pages/UserManagementPage';
import TenantSettingsPage from './pages/TenantSettingsPage';
import PromptManagementPage from './pages/PromptManagementPage';
import HumanAgentQueuePage from './pages/HumanAgentQueuePage';
import AuditLogsPage from './pages/AuditLogsPage';

function PrivateRoute({ children }) {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  return isAuthenticated ? <>{children}</> : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        path="/"
        element={
          <PrivateRoute>
            <Layout />
          </PrivateRoute>
        }
      >
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="conversations" element={<ConversationsPage />} />
        <Route path="conversations/:id" element={<LiveChatPage />} />
        <Route path="customers" element={<CustomersPage />} />
        <Route path="tickets" element={<TicketsPage />} />
        <Route path="analytics" element={<AnalyticsPage />} />
        <Route path="ai-agents" element={<AiAgentConfigPage />} />
        <Route path="prompts" element={<PromptManagementPage />} />
        <Route path="knowledge-base" element={<KnowledgeBasePage />} />
        <Route path="queue" element={<HumanAgentQueuePage />} />
        <Route path="audit-logs" element={<AuditLogsPage />} />
        <Route path="users" element={<UserManagementPage />} />
        <Route path="settings" element={<TenantSettingsPage />} />
      </Route>
    </Routes>
  );
}
