import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Box, Typography, Card, Stack, Chip, Button, CircularProgress,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  TextField, MenuItem, Alert, Divider, IconButton, Tooltip,
} from '@mui/material';
import SaveIcon from '@mui/icons-material/Save';
import HistoryIcon from '@mui/icons-material/History';
import { aiAgentsApi } from '../api/aiAgents';
import { apiClient } from '../api/client';
import dayjs from 'dayjs';

const typeColors = { ROUTER: 'primary', SALES: 'success', SUPPORT: 'info', BOOKING: 'warning', HUMAN: 'error' };

export default function PromptManagementPage() {
  const [selected, setSelected] = useState(null);
  const [promptText, setPromptText] = useState('');
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState('');
  const queryClient = useQueryClient();

  const { data: agents, isLoading } = useQuery({
    queryKey: ['ai-agents'],
    queryFn: aiAgentsApi.list,
  });

  const saveMutation = useMutation({
    mutationFn: (payload) => aiAgentsApi.update(selected.id, payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['ai-agents'] });
      setSaved(true);
      setError('');
      setTimeout(() => setSaved(false), 2500);
    },
    onError: () => setError('Failed to save prompt.'),
  });

  const handleSelect = (agent) => {
    setSelected(agent);
    setPromptText(agent.systemPrompt || '');
    setSaved(false);
    setError('');
  };

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} mb={3}>Prompt Management</Typography>

      <Box sx={{ display: 'flex', gap: 3, alignItems: 'flex-start' }}>
        <Card sx={{ width: 320, flexShrink: 0 }}>
          <Box sx={{ p: 2, borderBottom: 1, borderColor: 'divider' }}>
            <Typography variant="subtitle2" fontWeight={600}>Agents</Typography>
          </Box>
          {isLoading ? (
            <Box sx={{ p: 3, display: 'flex', justifyContent: 'center' }}><CircularProgress size={28} /></Box>
          ) : (
            <TableContainer>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Agent</TableCell>
                    <TableCell>Type</TableCell>
                    <TableCell>Updated</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {agents?.map((agent) => (
                    <TableRow
                      key={agent.id} hover
                      selected={selected?.id === agent.id}
                      onClick={() => handleSelect(agent)}
                      sx={{ cursor: 'pointer' }}
                    >
                      <TableCell>
                        <Typography variant="body2" fontWeight={500}>{agent.name}</Typography>
                      </TableCell>
                      <TableCell>
                        <Chip label={agent.type} size="small" color={typeColors[agent.type] || 'default'} />
                      </TableCell>
                      <TableCell>
                        <Typography variant="caption" color="text.secondary">
                          {dayjs(agent.updatedAt || agent.createdAt).format('MMM D')}
                        </Typography>
                      </TableCell>
                    </TableRow>
                  ))}
                  {!agents?.length && (
                    <TableRow>
                      <TableCell colSpan={3} align="center" sx={{ py: 3 }}>
                        <Typography variant="body2" color="text.secondary">No agents configured.</Typography>
                      </TableCell>
                    </TableRow>
                  )}
                </TableBody>
              </Table>
            </TableContainer>
          )}
        </Card>

        <Box sx={{ flex: 1 }}>
          {!selected ? (
            <Card sx={{ p: 6, textAlign: 'center' }}>
              <Typography color="text.secondary">Select an agent to edit its system prompt</Typography>
            </Card>
          ) : (
            <Card>
              <Box sx={{ p: 2.5, borderBottom: 1, borderColor: 'divider' }}>
                <Stack direction="row" justifyContent="space-between" alignItems="center">
                  <Box>
                    <Typography variant="subtitle1" fontWeight={600}>{selected.name}</Typography>
                    <Stack direction="row" gap={1} mt={0.5}>
                      <Chip label={selected.type} size="small" color={typeColors[selected.type] || 'default'} />
                      <Chip label={selected.isActive ? 'Active' : 'Inactive'} size="small"
                        color={selected.isActive ? 'success' : 'default'} variant="outlined" />
                    </Stack>
                  </Box>
                  <Stack direction="row" gap={1}>
                    <Tooltip title="Version history (coming soon)">
                      <span>
                        <IconButton size="small" disabled><HistoryIcon fontSize="small" /></IconButton>
                      </span>
                    </Tooltip>
                    <Button
                      variant="contained" startIcon={<SaveIcon />} size="small"
                      onClick={() => saveMutation.mutate({ systemPrompt: promptText })}
                      disabled={saveMutation.isPending}
                    >
                      Save
                    </Button>
                  </Stack>
                </Stack>
              </Box>

              <Box sx={{ p: 2.5 }}>
                {saved && <Alert severity="success" sx={{ mb: 2 }}>Prompt saved successfully.</Alert>}
                {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

                <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 1 }}>
                  System Prompt — defines the agent's personality, scope, and behavior
                </Typography>
                <TextField
                  fullWidth multiline rows={18}
                  value={promptText}
                  onChange={(e) => setPromptText(e.target.value)}
                  placeholder={`You are a helpful ${selected.type?.toLowerCase()} assistant. Your role is to...`}
                  sx={{ '& .MuiInputBase-input': { fontFamily: 'monospace', fontSize: 13, lineHeight: 1.6 } }}
                />

                <Divider sx={{ my: 2 }} />

                <Stack direction="row" gap={3} sx={{ mt: 1 }}>
                  <Box>
                    <Typography variant="caption" color="text.secondary">Model</Typography>
                    <Typography variant="body2" fontWeight={500}>{selected.model || 'Default'}</Typography>
                  </Box>
                  <Box>
                    <Typography variant="caption" color="text.secondary">Temperature</Typography>
                    <Typography variant="body2" fontWeight={500}>{selected.temperature ?? 0.7}</Typography>
                  </Box>
                  <Box>
                    <Typography variant="caption" color="text.secondary">Max Tokens</Typography>
                    <Typography variant="body2" fontWeight={500}>{selected.maxTokens ?? 2048}</Typography>
                  </Box>
                  <Box>
                    <Typography variant="caption" color="text.secondary">Characters</Typography>
                    <Typography variant="body2" fontWeight={500}>{promptText.length.toLocaleString()}</Typography>
                  </Box>
                </Stack>
              </Box>
            </Card>
          )}
        </Box>
      </Box>
    </Box>
  );
}
