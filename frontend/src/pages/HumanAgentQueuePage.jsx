import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Box, Typography, Card, Stack, Chip, Button, CircularProgress,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Avatar, IconButton, Tooltip, Dialog, DialogTitle, DialogContent,
  DialogActions, TextField, MenuItem,
} from '@mui/material';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import VisibilityIcon from '@mui/icons-material/Visibility';
import { conversationsApi } from '../api/conversations';
import { apiClient } from '../api/client';
import dayjs from 'dayjs';
import relativeTime from 'dayjs/plugin/relativeTime';
import { useNavigate } from 'react-router-dom';

dayjs.extend(relativeTime);

export default function HumanAgentQueuePage() {
  const [assignDialog, setAssignDialog] = useState({ open: false, convId: null });
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { data, isLoading, refetch } = useQuery({
    queryKey: ['queue'],
    queryFn: () => conversationsApi.list({ page: 0, size: 50, status: 'open', aiMode: false }),
    refetchInterval: 15_000,
  });

  const resolveMutation = useMutation({
    mutationFn: (id) => conversationsApi.resolve(id),
    onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['queue'] }); refetch(); },
  });

  const assignMutation = useMutation({
    mutationFn: ({ id, agentId }) => apiClient.patch(`/conversations/${id}/assign`, { agentId }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['queue'] });
      setAssignDialog({ open: false, convId: null });
    },
  });

  const conversations = data?.content ?? [];

  const waitingTime = (conv) => {
    if (!conv.lastMessageAt) return '—';
    const mins = dayjs().diff(dayjs(conv.lastMessageAt), 'minute');
    if (mins < 60) return `${mins}m`;
    return `${Math.floor(mins / 60)}h ${mins % 60}m`;
  };

  const priorityColor = (conv) => {
    const mins = dayjs().diff(dayjs(conv.lastMessageAt), 'minute');
    if (mins > 30) return 'error';
    if (mins > 10) return 'warning';
    return 'success';
  };

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
        <Box>
          <Typography variant="h5" fontWeight={700}>Human Agent Queue</Typography>
          <Typography variant="body2" color="text.secondary">
            Conversations escalated from AI — {conversations.length} waiting
          </Typography>
        </Box>
        <Chip
          label={`${conversations.length} in queue`}
          color={conversations.length > 5 ? 'error' : conversations.length > 0 ? 'warning' : 'success'}
          sx={{ fontWeight: 600 }}
        />
      </Stack>

      <Card>
        {isLoading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>
        ) : (
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Customer</TableCell>
                  <TableCell>Subject</TableCell>
                  <TableCell>Waiting</TableCell>
                  <TableCell>Priority</TableCell>
                  <TableCell>Assigned To</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {conversations.map((conv) => (
                  <TableRow key={conv.id} hover>
                    <TableCell>
                      <Stack direction="row" alignItems="center" gap={1.5}>
                        <Avatar sx={{ width: 32, height: 32, bgcolor: 'primary.light', color: 'primary.main', fontSize: 13 }}>
                          {(conv.customerId || 'C')[0]}
                        </Avatar>
                        <Typography variant="body2" fontWeight={500}>
                          {conv.subject || `#${conv.id.slice(-6)}`}
                        </Typography>
                      </Stack>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary" noWrap sx={{ maxWidth: 200 }}>
                        {conv.subject || `Conversation ${conv.id.slice(-8)}`}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" fontWeight={500}>{waitingTime(conv)}</Typography>
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={priorityColor(conv) === 'error' ? 'High' : priorityColor(conv) === 'warning' ? 'Medium' : 'Low'}
                        size="small" color={priorityColor(conv)}
                      />
                    </TableCell>
                    <TableCell>
                      {conv.assignedTo ? (
                        <Typography variant="body2">{conv.assignedTo}</Typography>
                      ) : (
                        <Typography variant="body2" color="text.disabled">Unassigned</Typography>
                      )}
                    </TableCell>
                    <TableCell align="right">
                      <Stack direction="row" gap={0.5} justifyContent="flex-end">
                        <Tooltip title="View conversation">
                          <IconButton size="small" onClick={() => navigate(`/conversations/${conv.id}`)}>
                            <VisibilityIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                        <Tooltip title="Assign to agent">
                          <IconButton size="small" color="primary"
                            onClick={() => setAssignDialog({ open: true, convId: conv.id })}>
                            <PersonAddIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                        <Tooltip title="Mark resolved">
                          <IconButton size="small" color="success"
                            onClick={() => resolveMutation.mutate(conv.id)}
                            disabled={resolveMutation.isPending}>
                            <CheckCircleIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      </Stack>
                    </TableCell>
                  </TableRow>
                ))}
                {!conversations.length && (
                  <TableRow>
                    <TableCell colSpan={6} align="center" sx={{ py: 6 }}>
                      <CheckCircleIcon sx={{ fontSize: 40, color: 'success.main', mb: 1, display: 'block', mx: 'auto' }} />
                      <Typography color="text.secondary">Queue is empty — all caught up!</Typography>
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Card>

      <Dialog open={assignDialog.open} onClose={() => setAssignDialog({ open: false, convId: null })} maxWidth="xs" fullWidth>
        <DialogTitle>Assign to Agent</DialogTitle>
        <DialogContent sx={{ pt: '16px !important' }}>
          <TextField label="Agent ID or Email" fullWidth
            id="assign-agent-input"
            helperText="Enter the user ID or email of the agent to assign"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setAssignDialog({ open: false, convId: null })}>Cancel</Button>
          <Button variant="contained"
            onClick={() => {
              const val = document.getElementById('assign-agent-input')?.value;
              if (val) assignMutation.mutate({ id: assignDialog.convId, agentId: val });
            }}
            disabled={assignMutation.isPending}
          >
            Assign
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
