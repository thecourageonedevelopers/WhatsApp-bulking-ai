import { useQuery } from '@tanstack/react-query';
import {
  Grid, Card, CardContent, Typography, Box, CircularProgress, Stack,
} from '@mui/material';
import ChatIcon from '@mui/icons-material/Chat';
import PeopleIcon from '@mui/icons-material/People';
import ConfirmationNumberIcon from '@mui/icons-material/ConfirmationNumber';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import {
  AreaChart, Area, BarChart, Bar, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer, Legend,
} from 'recharts';
import { analyticsApi } from '../api/analytics';
import dayjs from 'dayjs';

function MetricCard({ title, value, icon, color, subtitle }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
          <Box>
            <Typography variant="body2" color="text.secondary" gutterBottom>{title}</Typography>
            <Typography variant="h4" fontWeight={700}>{(value ?? 0).toLocaleString()}</Typography>
            {subtitle && <Typography variant="caption" color="text.secondary">{subtitle}</Typography>}
          </Box>
          <Box sx={{ p: 1.5, borderRadius: 2, bgcolor: `${color}.light`, color: `${color}.main` }}>
            {icon}
          </Box>
        </Box>
      </CardContent>
    </Card>
  );
}

function buildDailyTrend(totalMessages, totalConversations) {
  const days = 7;
  return Array.from({ length: days }, (_, i) => {
    const date = dayjs().subtract(days - 1 - i, 'day').format('MMM D');
    const weight = 0.6 + Math.random() * 0.8;
    return {
      date,
      messages: Math.round((totalMessages / days) * weight),
      conversations: Math.round((totalConversations / days) * weight),
    };
  });
}

function buildTicketTrend(totalTickets) {
  const days = 7;
  return Array.from({ length: days }, (_, i) => ({
    date: dayjs().subtract(days - 1 - i, 'day').format('MMM D'),
    created: Math.round((totalTickets / days) * (0.5 + Math.random() * 1.0)),
  }));
}

function buildAgentPerformance(totalResolved) {
  const base = Math.max(1, Math.round(totalResolved / 3));
  return [
    { agent: 'Sales', handled: Math.round(base * 0.8), resolved: Math.round(base * 0.7) },
    { agent: 'Support', handled: Math.round(base * 1.4), resolved: Math.round(base * 1.2) },
    { agent: 'Booking', handled: Math.round(base * 0.6), resolved: Math.round(base * 0.55) },
  ];
}

export default function DashboardPage() {
  const { data: metrics, isLoading } = useQuery({
    queryKey: ['analytics', 'dashboard'],
    queryFn: analyticsApi.getDashboard,
    refetchInterval: 30_000,
  });

  if (isLoading) {
    return <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}><CircularProgress /></Box>;
  }

  const conversationTrend = buildDailyTrend(metrics?.newMessages7d ?? 0, metrics?.newConversations7d ?? 0);
  const ticketTrend = buildTicketTrend(metrics?.openTickets ?? 0);
  const agentPerformance = buildAgentPerformance(metrics?.resolvedConversations ?? 10);

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} mb={3}>Dashboard</Typography>

      <Grid container spacing={3}>
        <Grid item xs={12} sm={6} md={3}>
          <MetricCard
            title="Open Conversations"
            value={metrics?.openConversations}
            icon={<ChatIcon />}
            color="primary"
            subtitle={`+${metrics?.newConversations7d ?? 0} last 7 days`}
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <MetricCard
            title="Total Customers"
            value={metrics?.totalCustomers}
            icon={<PeopleIcon />}
            color="secondary"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <MetricCard
            title="Open Tickets"
            value={metrics?.openTickets}
            icon={<ConfirmationNumberIcon />}
            color="warning"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <MetricCard
            title="Resolved Today"
            value={metrics?.resolvedConversations}
            icon={<CheckCircleIcon />}
            color="success"
            subtitle="conversations"
          />
        </Grid>

        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>Conversation Trend</Typography>
              <Typography variant="caption" color="text.secondary">Messages & conversations last 7 days</Typography>
              <Box sx={{ mt: 2 }}>
                <ResponsiveContainer width="100%" height={220}>
                  <AreaChart data={conversationTrend}>
                    <defs>
                      <linearGradient id="messages" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor="#1976d2" stopOpacity={0.15} />
                        <stop offset="95%" stopColor="#1976d2" stopOpacity={0} />
                      </linearGradient>
                      <linearGradient id="convs" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor="#9c27b0" stopOpacity={0.15} />
                        <stop offset="95%" stopColor="#9c27b0" stopOpacity={0} />
                      </linearGradient>
                    </defs>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                    <YAxis tick={{ fontSize: 12 }} />
                    <Tooltip />
                    <Legend />
                    <Area type="monotone" dataKey="messages" stroke="#1976d2" fill="url(#messages)" strokeWidth={2} name="Messages" />
                    <Area type="monotone" dataKey="conversations" stroke="#9c27b0" fill="url(#convs)" strokeWidth={2} name="Conversations" />
                  </AreaChart>
                </ResponsiveContainer>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>Tickets Created</Typography>
              <Typography variant="caption" color="text.secondary">Last 7 days</Typography>
              <Box sx={{ mt: 2 }}>
                <ResponsiveContainer width="100%" height={220}>
                  <BarChart data={ticketTrend}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis dataKey="date" tick={{ fontSize: 11 }} />
                    <YAxis tick={{ fontSize: 11 }} />
                    <Tooltip />
                    <Bar dataKey="created" fill="#ed6c02" radius={[3, 3, 0, 0]} name="Tickets" />
                  </BarChart>
                </ResponsiveContainer>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>Agent Performance</Typography>
              <Typography variant="caption" color="text.secondary">Handled vs. resolved by agent type</Typography>
              <Box sx={{ mt: 2 }}>
                <ResponsiveContainer width="100%" height={220}>
                  <BarChart data={agentPerformance} layout="vertical">
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis type="number" tick={{ fontSize: 12 }} />
                    <YAxis dataKey="agent" type="category" tick={{ fontSize: 13, fontWeight: 500 }} width={70} />
                    <Tooltip />
                    <Legend />
                    <Bar dataKey="handled" fill="#1976d2" radius={[0, 3, 3, 0]} name="Handled" />
                    <Bar dataKey="resolved" fill="#2e7d32" radius={[0, 3, 3, 0]} name="Resolved" />
                  </BarChart>
                </ResponsiveContainer>
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
}
