import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Box, Typography, Card, Stack, Chip, MenuItem, TextField, CircularProgress,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Button,
  Dialog, DialogTitle, DialogContent, DialogActions,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { ticketsApi } from '../api/tickets';
import dayjs from 'dayjs';

const priorityColors = {
  urgent: 'error', high: 'warning', medium: 'info', low: 'default',
};

export default function TicketsPage() {
  const [statusFilter, setStatusFilter] = useState('');
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', priority: 'medium' });
  const queryClient = useQueryClient();

  const { data, isLoading } = useQuery({
    queryKey: ['tickets', statusFilter],
    queryFn: () => ticketsApi.list({ size: 30, status: statusFilter || undefined }),
  });

  const createMutation = useMutation({
    mutationFn: ticketsApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['tickets'] });
      setOpen(false);
      setForm({ title: '', description: '', priority: 'medium' });
    },
  });

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h5" fontWeight={700}>Tickets</Typography>
        <Stack direction="row" gap={1}>
          <TextField select size="small" value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)} label="Status" sx={{ width: 140 }}>
            <MenuItem value="">All</MenuItem>
            <MenuItem value="open">Open</MenuItem>
            <MenuItem value="in_progress">In Progress</MenuItem>
            <MenuItem value="resolved">Resolved</MenuItem>
          </TextField>
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setOpen(true)}>
            New Ticket
          </Button>
        </Stack>
      </Stack>

      <Card>
        {isLoading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>
        ) : (
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Title</TableCell>
                  <TableCell>Priority</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Created</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data?.content.map((ticket) => (
                  <TableRow key={ticket.id} hover>
                    <TableCell>
                      <Typography variant="body2" fontWeight={500}>{ticket.title}</Typography>
                      {ticket.description && (
                        <Typography variant="caption" color="text.secondary">
                          {ticket.description.slice(0, 80)}…
                        </Typography>
                      )}
                    </TableCell>
                    <TableCell>
                      <Chip label={ticket.priority} size="small" color={priorityColors[ticket.priority] || 'default'} />
                    </TableCell>
                    <TableCell>
                      <Chip label={ticket.status.replace('_', ' ')} size="small"
                        color={ticket.status === 'resolved' ? 'success' : ticket.status === 'open' ? 'warning' : 'info'} />
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary">
                        {dayjs(ticket.createdAt).format('MMM D, YYYY')}
                      </Typography>
                    </TableCell>
                  </TableRow>
                ))}
                {!data?.content.length && (
                  <TableRow>
                    <TableCell colSpan={4} align="center" sx={{ py: 4 }}>
                      <Typography color="text.secondary">No tickets found.</Typography>
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Card>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Create Ticket</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: '16px !important' }}>
          <TextField label="Title" required fullWidth value={form.title}
            onChange={(e) => setForm({ ...form, title: e.target.value })} />
          <TextField label="Description" multiline rows={3} fullWidth value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <TextField select label="Priority" fullWidth value={form.priority}
            onChange={(e) => setForm({ ...form, priority: e.target.value })}>
            <MenuItem value="low">Low</MenuItem>
            <MenuItem value="medium">Medium</MenuItem>
            <MenuItem value="high">High</MenuItem>
            <MenuItem value="urgent">Urgent</MenuItem>
          </TextField>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => createMutation.mutate(form)}
            disabled={!form.title || createMutation.isPending}>
            Create
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
