import { useState } from 'react';
import { useQuery, useMutation } from '@tanstack/react-query';
import {
  Box, Typography, Card, CardContent, TextField, Button, Stack, Divider,
  CircularProgress, Alert, Chip,
} from '@mui/material';
import { apiClient } from '../api/client';

export default function TenantSettingsPage() {
  const [waForm, setWaForm] = useState({ phoneNumberId: '', wabaId: '', phoneNumber: '', displayName: '', accessToken: '' });
  const [saved, setSaved] = useState(false);

  const { data: tenant, isLoading } = useQuery({
    queryKey: ['tenant'],
    queryFn: async () => {
      const { data } = await apiClient.get('/tenants/current');
      return data.data;
    },
  });

  const connectWaMutation = useMutation({
    mutationFn: async () => {
      await apiClient.post('/whatsapp/accounts', waForm);
    },
    onSuccess: () => {
      setSaved(true);
      setTimeout(() => setSaved(false), 3000);
    },
  });

  if (isLoading) return <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}><CircularProgress /></Box>;

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} mb={3}>Tenant Settings</Typography>

      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Typography variant="h6" fontWeight={600} gutterBottom>Account Information</Typography>
          <Stack spacing={1}>
            <Stack direction="row" gap={1} alignItems="center">
              <Typography variant="body2" color="text.secondary" sx={{ width: 120 }}>Company:</Typography>
              <Typography variant="body2" fontWeight={500}>{tenant?.name}</Typography>
            </Stack>
            <Stack direction="row" gap={1} alignItems="center">
              <Typography variant="body2" color="text.secondary" sx={{ width: 120 }}>Slug:</Typography>
              <Typography variant="body2">{tenant?.slug}</Typography>
            </Stack>
            <Stack direction="row" gap={1} alignItems="center">
              <Typography variant="body2" color="text.secondary" sx={{ width: 120 }}>Plan:</Typography>
              <Chip label={tenant?.plan} size="small" color="primary" />
            </Stack>
            <Stack direction="row" gap={1} alignItems="center">
              <Typography variant="body2" color="text.secondary" sx={{ width: 120 }}>Status:</Typography>
              <Chip label={tenant?.status} size="small" color={tenant?.status === 'active' ? 'success' : 'default'} />
            </Stack>
          </Stack>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <Typography variant="h6" fontWeight={600} gutterBottom>Connect WhatsApp Business</Typography>
          <Typography variant="body2" color="text.secondary" mb={3}>
            Connect your WhatsApp Business account using Meta Cloud API credentials.
          </Typography>

          {saved && <Alert severity="success" sx={{ mb: 2 }}>WhatsApp account connected successfully!</Alert>}

          <Stack spacing={2}>
            <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
              <TextField label="Phone Number ID" required fullWidth size="small"
                value={waForm.phoneNumberId} onChange={(e) => setWaForm({ ...waForm, phoneNumberId: e.target.value })}
                helperText="From Meta Developer Console" />
              <TextField label="WhatsApp Business Account ID (WABA)" required fullWidth size="small"
                value={waForm.wabaId} onChange={(e) => setWaForm({ ...waForm, wabaId: e.target.value })} />
            </Stack>
            <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
              <TextField label="Phone Number (E.164)" required fullWidth size="small"
                value={waForm.phoneNumber} onChange={(e) => setWaForm({ ...waForm, phoneNumber: e.target.value })}
                placeholder="+1234567890" />
              <TextField label="Display Name" fullWidth size="small"
                value={waForm.displayName} onChange={(e) => setWaForm({ ...waForm, displayName: e.target.value })} />
            </Stack>
            <TextField label="Access Token" required fullWidth size="small" type="password"
              value={waForm.accessToken} onChange={(e) => setWaForm({ ...waForm, accessToken: e.target.value })}
              helperText="Permanent or temporary system user access token from Meta" />

            <Divider />
            <Box>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                <strong>Webhook URL</strong> (configure in Meta Developer Console):
              </Typography>
              <code style={{ background: '#f5f5f5', padding: '8px 12px', borderRadius: 4, display: 'block', fontSize: 13 }}>
                {window.location.origin}/api/webhook/whatsapp
              </code>
            </Box>

            <Button
              variant="contained" color="success"
              disabled={!waForm.phoneNumberId || !waForm.wabaId || !waForm.accessToken || connectWaMutation.isPending}
              onClick={() => connectWaMutation.mutate()}
              sx={{ alignSelf: 'flex-start' }}
            >
              {connectWaMutation.isPending ? <CircularProgress size={22} /> : 'Connect WhatsApp Account'}
            </Button>
          </Stack>
        </CardContent>
      </Card>
    </Box>
  );
}
