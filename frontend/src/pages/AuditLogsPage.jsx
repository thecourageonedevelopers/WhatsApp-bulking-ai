import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  Box, Typography, Card, Stack, Chip, CircularProgress,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  TextField, MenuItem, InputAdornment, Avatar,
} from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import { apiClient } from '../api/client';
import dayjs from 'dayjs';

const actionColors = {
  CREATE: 'success', UPDATE: 'info', DELETE: 'error', LOGIN: 'primary',
  LOGOUT: 'default', EXPORT: 'warning', ASSIGN: 'secondary',
};

const MODULES = ['', 'AUTH', 'CONVERSATION', 'CUSTOMER', 'TICKET', 'AI_AGENT', 'KNOWLEDGE', 'USER', 'SETTINGS'];

export default function AuditLogsPage() {
  const [module, setModule] = useState('');
  const [search, setSearch] = useState('');
  const [page] = useState(0);

  const { data, isLoading } = useQuery({
    queryKey: ['audit-logs', module, search, page],
    queryFn: async () => {
      try {
        const params = { page, size: 50 };
        if (module) params.module = module;
        if (search) params.search = search;
        const { data } = await apiClient.get('/audit-logs', { params });
        return data.data;
      } catch {
        return { content: [], totalElements: 0 };
      }
    },
  });

  const logs = data?.content ?? [];

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
        <Box>
          <Typography variant="h5" fontWeight={700}>Audit Logs</Typography>
          <Typography variant="body2" color="text.secondary">
            Track all actions performed in the platform
          </Typography>
        </Box>
        <Stack direction="row" gap={1.5}>
          <TextField
            size="small" placeholder="Search user or entity…" value={search}
            onChange={(e) => setSearch(e.target.value)}
            InputProps={{ startAdornment: <InputAdornment position="start"><SearchIcon fontSize="small" /></InputAdornment> }}
            sx={{ width: 220 }}
          />
          <TextField select size="small" value={module} onChange={(e) => setModule(e.target.value)}
            label="Module" sx={{ width: 160 }}>
            {MODULES.map((m) => <MenuItem key={m} value={m}>{m || 'All Modules'}</MenuItem>)}
          </TextField>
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
                  <TableCell>User</TableCell>
                  <TableCell>Action</TableCell>
                  <TableCell>Module</TableCell>
                  <TableCell>Entity</TableCell>
                  <TableCell>Date</TableCell>
                  <TableCell>IP</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {logs.map((log, idx) => (
                  <TableRow key={log.id || idx} hover>
                    <TableCell>
                      <Stack direction="row" alignItems="center" gap={1}>
                        <Avatar sx={{ width: 28, height: 28, bgcolor: 'primary.light', color: 'primary.main', fontSize: 12 }}>
                          {(log.userEmail || log.userId || 'S')[0].toUpperCase()}
                        </Avatar>
                        <Box>
                          <Typography variant="body2" fontWeight={500}>{log.userEmail || 'System'}</Typography>
                        </Box>
                      </Stack>
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={log.action || 'ACTION'} size="small"
                        color={actionColors[log.action] || 'default'}
                        variant="outlined"
                      />
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2">{log.module || '—'}</Typography>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary" noWrap sx={{ maxWidth: 200 }}>
                        {log.entityType && log.entityId ? `${log.entityType} / ${String(log.entityId).slice(-8)}` : (log.description || '—')}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary">
                        {log.createdAt ? dayjs(log.createdAt).format('MMM D, HH:mm') : '—'}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Typography variant="caption" color="text.disabled">{log.ipAddress || '—'}</Typography>
                    </TableCell>
                  </TableRow>
                ))}
                {!logs.length && (
                  <TableRow>
                    <TableCell colSpan={6} align="center" sx={{ py: 4 }}>
                      <Typography color="text.secondary">No audit logs found.</Typography>
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Card>
    </Box>
  );
}
