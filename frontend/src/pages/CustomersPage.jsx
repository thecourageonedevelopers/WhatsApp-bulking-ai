import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  Box, Typography, Card, TextField, InputAdornment, CircularProgress, Chip, Avatar, Stack,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
} from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import { customersApi } from '../api/customers';
import dayjs from 'dayjs';

export default function CustomersPage() {
  const [search, setSearch] = useState('');
  const [page] = useState(0);

  const { data, isLoading } = useQuery({
    queryKey: ['customers', search, page],
    queryFn: () => customersApi.list({ page, size: 30, search: search || undefined }),
  });

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h5" fontWeight={700}>Customers</Typography>
        <TextField
          size="small" placeholder="Search customers..."
          value={search} onChange={(e) => setSearch(e.target.value)}
          InputProps={{ startAdornment: <InputAdornment position="start"><SearchIcon /></InputAdornment> }}
          sx={{ width: 260 }}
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
                  <TableCell>Phone</TableCell>
                  <TableCell>Email</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Created</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data?.content.map((customer) => (
                  <TableRow key={customer.id} hover>
                    <TableCell>
                      <Stack direction="row" alignItems="center" gap={1.5}>
                        <Avatar sx={{ width: 36, height: 36, bgcolor: 'primary.light', color: 'primary.main', fontSize: 14 }}>
                          {(customer.name || customer.phoneNumber || 'C')[0].toUpperCase()}
                        </Avatar>
                        <Typography variant="body2" fontWeight={500}>
                          {customer.name || customer.whatsappId || 'Unknown'}
                        </Typography>
                      </Stack>
                    </TableCell>
                    <TableCell><Typography variant="body2">{customer.phoneNumber || '-'}</Typography></TableCell>
                    <TableCell><Typography variant="body2">{customer.email || '-'}</Typography></TableCell>
                    <TableCell>
                      <Chip label={customer.status} size="small"
                        color={customer.status === 'active' ? 'success' : 'default'} />
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary">
                        {dayjs(customer.createdAt).format('MMM D, YYYY')}
                      </Typography>
                    </TableCell>
                  </TableRow>
                ))}
                {!data?.content.length && (
                  <TableRow>
                    <TableCell colSpan={5} align="center" sx={{ py: 4 }}>
                      <Typography color="text.secondary">No customers found.</Typography>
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
