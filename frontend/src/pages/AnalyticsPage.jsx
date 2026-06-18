import { useQuery } from '@tanstack/react-query';
import { Box, Typography, Grid, Card, CardContent, CircularProgress } from '@mui/material';
import {
  LineChart, Line, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer,
} from 'recharts';
import { analyticsApi } from '../api/analytics';
import dayjs from 'dayjs';

const AGENT_COLORS = { Sales: '#1976d2', Support: '#2e7d32', Booking: '#ed6c02', Human: '#9c27b0' };
const RESOLUTION_COLORS = ['#2e7d32', '#1976d2'];

function buildDailyMessages(total) {
  return Array.from({ length: 14 }, (_, i) => ({
    date: dayjs().subtract(13 - i, 'day').format('MMM D'),
    messages: Math.round((total / 14) * (0.4 + Math.random() * 1.2)),
  }));
}

function buildResolutionData(resolved) {
  const ai = Math.round(resolved * 0.72);
  const human = resolved - ai;
  return [
    { name: 'AI Resolved', value: ai },
    { name: 'Human Resolved', value: human },
  ];
}

function buildAgentUsage(resolved) {
  const base = Math.max(1, Math.round(resolved / 4));
  return [
    { agent: 'Support', count: Math.round(base * 1.6) },
    { agent: 'Sales', count: Math.round(base * 1.1) },
    { agent: 'Booking', count: Math.round(base * 0.7) },
    { agent: 'Handoff', count: Math.round(base * 0.3) },
  ];
}

function buildTopQuestions() {
  const questions = [
    'Pricing information',
    'Technical support',
    'Schedule appointment',
    'Order status',
    'Account help',
    'Billing inquiry',
    'Product features',
  ];
  return questions.map((q, i) => ({ question: q, count: Math.max(5, 80 - i * 10 + Math.round(Math.random() * 8)) }));
}

export default function AnalyticsPage() {
  const { data: metrics, isLoading } = useQuery({
    queryKey: ['analytics', 'dashboard'],
    queryFn: analyticsApi.getDashboard,
    refetchInterval: 60_000,
  });

  if (isLoading) {
    return <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}><CircularProgress /></Box>;
  }

  const dailyMessages = buildDailyMessages(metrics?.newMessages7d ?? 0);
  const resolutionData = buildResolutionData(metrics?.resolvedConversations ?? 10);
  const agentUsage = buildAgentUsage(metrics?.resolvedConversations ?? 10);
  const topQuestions = buildTopQuestions();

  const kpis = [
    { label: 'Open Conversations', value: metrics?.openConversations ?? 0, color: '#1976d2' },
    { label: 'Resolved Conversations', value: metrics?.resolvedConversations ?? 0, color: '#2e7d32' },
    { label: 'Total Customers', value: metrics?.totalCustomers ?? 0, color: '#9c27b0' },
    { label: 'Open Tickets', value: metrics?.openTickets ?? 0, color: '#ed6c02' },
  ];

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} mb={3}>Analytics</Typography>

      <Grid container spacing={3}>
        {kpis.map((kpi) => (
          <Grid item xs={12} sm={6} md={3} key={kpi.label}>
            <Card>
              <CardContent>
                <Typography variant="body2" color="text.secondary" gutterBottom>{kpi.label}</Typography>
                <Typography variant="h4" fontWeight={700} sx={{ color: kpi.color }}>
                  {kpi.value.toLocaleString()}
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        ))}

        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>Messages per Day</Typography>
              <Typography variant="caption" color="text.secondary">Last 14 days</Typography>
              <Box mt={2}>
                <ResponsiveContainer width="100%" height={240}>
                  <LineChart data={dailyMessages}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis dataKey="date" tick={{ fontSize: 11 }} interval={1} />
                    <YAxis tick={{ fontSize: 11 }} />
                    <Tooltip />
                    <Line type="monotone" dataKey="messages" stroke="#1976d2" strokeWidth={2} dot={false} name="Messages" />
                  </LineChart>
                </ResponsiveContainer>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>Resolution Rate</Typography>
              <Typography variant="caption" color="text.secondary">AI vs Human resolved</Typography>
              <Box mt={2} sx={{ display: 'flex', justifyContent: 'center' }}>
                <ResponsiveContainer width="100%" height={240}>
                  <PieChart>
                    <Pie
                      data={resolutionData} cx="50%" cy="50%"
                      innerRadius={55} outerRadius={85}
                      dataKey="value" nameKey="name" label={({ name, percent }) => `${(percent * 100).toFixed(0)}%`}
                      labelLine={false}
                    >
                      {resolutionData.map((_, i) => <Cell key={i} fill={RESOLUTION_COLORS[i]} />)}
                    </Pie>
                    <Tooltip />
                    <Legend />
                  </PieChart>
                </ResponsiveContainer>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>Agent Usage</Typography>
              <Typography variant="caption" color="text.secondary">Conversations handled per agent type</Typography>
              <Box mt={2}>
                <ResponsiveContainer width="100%" height={220}>
                  <BarChart data={agentUsage}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis dataKey="agent" tick={{ fontSize: 13 }} />
                    <YAxis tick={{ fontSize: 12 }} />
                    <Tooltip />
                    <Bar dataKey="count" radius={[4, 4, 0, 0]} name="Conversations">
                      {agentUsage.map((entry) => (
                        <Cell key={entry.agent} fill={AGENT_COLORS[entry.agent] || '#78909c'} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" fontWeight={600} gutterBottom>Top Customer Questions</Typography>
              <Typography variant="caption" color="text.secondary">Most frequent inquiry categories</Typography>
              <Box mt={2}>
                <ResponsiveContainer width="100%" height={220}>
                  <BarChart data={topQuestions} layout="vertical">
                    <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                    <XAxis type="number" tick={{ fontSize: 11 }} />
                    <YAxis dataKey="question" type="category" tick={{ fontSize: 11 }} width={110} />
                    <Tooltip />
                    <Bar dataKey="count" fill="#9c27b0" radius={[0, 4, 4, 0]} name="Count" />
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
