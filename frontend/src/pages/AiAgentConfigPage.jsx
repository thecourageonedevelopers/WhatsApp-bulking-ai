import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Box, Typography, Grid, Card, CardContent, CardActions, Button, Chip,
  Dialog, DialogTitle, DialogContent, DialogActions, TextField, MenuItem,
  CircularProgress, Stack, Switch, FormControlLabel, IconButton,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import SmartToyIcon from '@mui/icons-material/SmartToy';
import { aiAgentsApi } from '../api/aiAgents';

const agentTypes = ['ROUTER', 'SALES', 'SUPPORT', 'BOOKING', 'HUMAN'];
const typeColors = {
  ROUTER: 'primary', SALES: 'success', SUPPORT: 'info', BOOKING: 'warning', HUMAN: 'error',
};

export default function AiAgentConfigPage() {
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ name: '', type: 'SUPPORT', systemPrompt: '', isActive: true });
  const queryClient = useQueryClient();

  const { data: agents, isLoading } = useQuery({ queryKey: ['ai-agents'], queryFn: aiAgentsApi.list });

  const createMutation = useMutation({
    mutationFn: aiAgentsApi.create,
    onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['ai-agents'] }); setOpen(false); },
  });

  const deleteMutation = useMutation({
    mutationFn: aiAgentsApi.delete,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['ai-agents'] }),
  });

  const toggleMutation = useMutation({
    mutationFn: ({ id, agent }) => aiAgentsApi.update(id, agent),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['ai-agents'] }),
  });

  if (isLoading) return <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}><CircularProgress /></Box>;

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h5" fontWeight={700}>AI Agent Configuration</Typography>
        <Button variant="contained" startIcon={<AddIcon />} onClick={() => setOpen(true)}>
          New Agent
        </Button>
      </Stack>

      <Grid container spacing={3}>
        {agents?.map((agent) => (
          <Grid item xs={12} sm={6} md={4} key={agent.id}>
            <Card sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
              <CardContent sx={{ flex: 1 }}>
                <Stack direction="row" alignItems="center" gap={1} mb={1}>
                  <SmartToyIcon color={typeColors[agent.type] || 'primary'} />
                  <Typography variant="h6" fontWeight={600}>{agent.name}</Typography>
                </Stack>
                <Chip label={agent.type} size="small" color={typeColors[agent.type] || 'default'} sx={{ mb: 1.5 }} />
                {agent.description && (
                  <Typography variant="body2" color="text.secondary" gutterBottom>{agent.description}</Typography>
                )}
                {agent.systemPrompt && (
                  <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mt: 1 }}>
                    {agent.systemPrompt.slice(0, 100)}…
                  </Typography>
                )}
              </CardContent>
              <CardActions sx={{ justifyContent: 'space-between', px: 2 }}>
                <FormControlLabel
                  control={
                    <Switch
                      size="small" checked={agent.isActive}
                      onChange={(e) => toggleMutation.mutate({ id: agent.id, agent: { isActive: e.target.checked } })}
                    />
                  }
                  label={<Typography variant="caption">{agent.isActive ? 'Active' : 'Inactive'}</Typography>}
                />
                <IconButton size="small" color="error" onClick={() => deleteMutation.mutate(agent.id)}>
                  <DeleteIcon fontSize="small" />
                </IconButton>
              </CardActions>
            </Card>
          </Grid>
        ))}
        {!agents?.length && (
          <Grid item xs={12}>
            <Card sx={{ p: 4, textAlign: 'center' }}>
              <Typography color="text.secondary">No AI agents configured. Create one to get started.</Typography>
            </Card>
          </Grid>
        )}
      </Grid>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>Create AI Agent</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: '16px !important' }}>
          <Stack direction="row" gap={2}>
            <TextField label="Agent Name" required fullWidth value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })} />
            <TextField select label="Type" fullWidth value={form.type}
              onChange={(e) => setForm({ ...form, type: e.target.value })}>
              {agentTypes.map((t) => <MenuItem key={t} value={t}>{t}</MenuItem>)}
            </TextField>
          </Stack>
          <TextField label="Description" fullWidth value={form.description || ''}
            onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <TextField label="System Prompt" multiline rows={6} fullWidth
            placeholder="You are a helpful support assistant..."
            value={form.systemPrompt || ''}
            onChange={(e) => setForm({ ...form, systemPrompt: e.target.value })} />
          <Stack direction="row" gap={2}>
            <TextField label="Model" fullWidth placeholder="claude-sonnet-4-6"
              value={form.model || ''} onChange={(e) => setForm({ ...form, model: e.target.value })} />
            <TextField label="Max Tokens" type="number" fullWidth
              value={form.maxTokens || 2048}
              onChange={(e) => setForm({ ...form, maxTokens: parseInt(e.target.value) })} />
            <TextField label="Temperature" type="number" fullWidth inputProps={{ min: 0, max: 2, step: 0.1 }}
              value={form.temperature || 0.7}
              onChange={(e) => setForm({ ...form, temperature: parseFloat(e.target.value) })} />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => createMutation.mutate(form)}
            disabled={!form.name || createMutation.isPending}>
            Create Agent
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
