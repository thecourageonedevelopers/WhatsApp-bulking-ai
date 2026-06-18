import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Box, Typography, Card, Chip, Avatar, Stack, CircularProgress,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Button, Dialog, DialogTitle, DialogContent, DialogActions,
  TextField, MenuItem, Alert,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { apiClient } from '../api/client';
import dayjs from 'dayjs';

const ROLES = ['ADMIN', 'MANAGER', 'AGENT', 'VIEWER'];
const roleColors = { ADMIN: 'error', MANAGER: 'warning', AGENT: 'primary', VIEWER: 'default' };

export default function UserManagementPage() {
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '', roleName: 'AGENT' });
  const [formError, setFormError] = useState('');
  const queryClient = useQueryClient();

  const { data, isLoading } = useQuery({
    queryKey: ['users'],
    queryFn: async () => {
      const { data } = await apiClient.get('/users');
      return data.data;
    },
  });

  const createMutation = useMutation({
    mutationFn: async (payload) => {
      const { data } = await apiClient.post('/users/invite', payload);
      return data;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      setOpen(false);
      setForm({ firstName: '', lastName: '', email: '', password: '', roleName: 'AGENT' });
      setFormError('');
    },
    onError: (err) => {
      setFormError(err?.response?.data?.message || 'Failed to create user.');
    },
  });

  const handleCreate = () => {
    if (!form.firstName || !form.email || !form.password) {
      setFormError('First name, email, and password are required.');
      return;
    }
    setFormError('');
    createMutation.mutate(form);
  };

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h5" fontWeight={700}>User Management</Typography>
        <Button variant="contained" startIcon={<AddIcon />} onClick={() => setOpen(true)}>
          Invite User
        </Button>
      </Stack>

      <Card>
        {isLoading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}><CircularProgress /></Box>
        ) : (
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>User</TableCell>
                  <TableCell>Role</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Joined</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data?.content?.map((user) => (
                  <TableRow key={user.id} hover>
                    <TableCell>
                      <Stack direction="row" alignItems="center" gap={1.5}>
                        <Avatar sx={{ width: 36, height: 36, bgcolor: 'secondary.light', color: 'secondary.main', fontSize: 14 }}>
                          {(user.firstName || user.email)[0].toUpperCase()}
                        </Avatar>
                        <Box>
                          <Typography variant="body2" fontWeight={500}>
                            {[user.firstName, user.lastName].filter(Boolean).join(' ') || 'N/A'}
                          </Typography>
                          <Typography variant="caption" color="text.secondary">{user.email}</Typography>
                        </Box>
                      </Stack>
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={user.role || user.roleName || 'AGENT'} size="small"
                        color={roleColors[user.role || user.roleName] || 'default'}
                        variant="outlined"
                      />
                    </TableCell>
                    <TableCell>
                      <Chip label={user.status || 'active'} size="small"
                        color={user.status === 'active' || !user.status ? 'success' : 'default'} />
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary">
                        {user.createdAt ? dayjs(user.createdAt).format('MMM D, YYYY') : '—'}
                      </Typography>
                    </TableCell>
                  </TableRow>
                ))}
                {!data?.content?.length && (
                  <TableRow>
                    <TableCell colSpan={4} align="center" sx={{ py: 4 }}>
                      <Typography color="text.secondary">No users found.</Typography>
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Card>

      <Dialog open={open} onClose={() => { setOpen(false); setFormError(''); }} maxWidth="sm" fullWidth>
        <DialogTitle>Invite User</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: '16px !important' }}>
          {formError && <Alert severity="error">{formError}</Alert>}
          <Stack direction="row" gap={2}>
            <TextField label="First Name" required fullWidth value={form.firstName}
              onChange={(e) => setForm({ ...form, firstName: e.target.value })} />
            <TextField label="Last Name" fullWidth value={form.lastName}
              onChange={(e) => setForm({ ...form, lastName: e.target.value })} />
          </Stack>
          <TextField label="Email" type="email" required fullWidth value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <TextField label="Temporary Password" type="password" required fullWidth value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })} inputProps={{ minLength: 8 }} />
          <TextField select label="Role" fullWidth value={form.roleName}
            onChange={(e) => setForm({ ...form, roleName: e.target.value })}>
            {ROLES.map((r) => <MenuItem key={r} value={r}>{r}</MenuItem>)}
          </TextField>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => { setOpen(false); setFormError(''); }}>Cancel</Button>
          <Button variant="contained" onClick={handleCreate} disabled={createMutation.isPending}>
            {createMutation.isPending ? <CircularProgress size={22} /> : 'Create User'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
