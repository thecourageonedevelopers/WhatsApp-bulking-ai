import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Box, Typography, Card, Stack, Chip, Button, Dialog, DialogTitle,
  DialogContent, DialogActions, TextField, CircularProgress, IconButton,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import { knowledgeBaseApi } from '../api/knowledgeBase';
import dayjs from 'dayjs';

const statusColors = {
  processing: 'warning', ready: 'success', error: 'error',
};

export default function KnowledgeBasePage() {
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState({ title: '', content: '', tags: '' });
  const queryClient = useQueryClient();

  const { data, isLoading } = useQuery({
    queryKey: ['knowledge'],
    queryFn: () => knowledgeBaseApi.list({ size: 30 }),
  });

  const createMutation = useMutation({
    mutationFn: (doc) => knowledgeBaseApi.create(doc),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['knowledge'] });
      setOpen(false);
      setForm({ title: '', content: '', tags: '' });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: knowledgeBaseApi.delete,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['knowledge'] }),
  });

  return (
    <Box>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h5" fontWeight={700}>Knowledge Base</Typography>
        <Button variant="contained" startIcon={<AddIcon />} onClick={() => setOpen(true)}>
          Add Document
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
                  <TableCell>Title</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Chunks</TableCell>
                  <TableCell>Created</TableCell>
                  <TableCell />
                </TableRow>
              </TableHead>
              <TableBody>
                {data?.content.map((doc) => (
                  <TableRow key={doc.id} hover>
                    <TableCell>
                      <Typography variant="body2" fontWeight={500}>{doc.title}</Typography>
                      <Stack direction="row" gap={0.5} mt={0.5} flexWrap="wrap">
                        {doc.tags?.map((tag) => <Chip key={tag} label={tag} size="small" />)}
                      </Stack>
                    </TableCell>
                    <TableCell>
                      <Chip label={doc.status} size="small" color={statusColors[doc.status] || 'default'} />
                    </TableCell>
                    <TableCell>{doc.chunkCount}</TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary">
                        {dayjs(doc.createdAt).format('MMM D, YYYY')}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <IconButton size="small" color="error" onClick={() => deleteMutation.mutate(doc.id)}>
                        <DeleteIcon fontSize="small" />
                      </IconButton>
                    </TableCell>
                  </TableRow>
                ))}
                {!data?.content.length && (
                  <TableRow>
                    <TableCell colSpan={5} align="center" sx={{ py: 4 }}>
                      <Typography color="text.secondary">No documents yet. Upload knowledge to power your AI agents.</Typography>
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Card>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>Add Knowledge Document</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: '16px !important' }}>
          <TextField label="Title" required fullWidth value={form.title}
            onChange={(e) => setForm({ ...form, title: e.target.value })} />
          <TextField label="Content" required multiline rows={8} fullWidth
            placeholder="Paste your knowledge base content here..."
            value={form.content} onChange={(e) => setForm({ ...form, content: e.target.value })} />
          <TextField label="Tags (comma-separated)" fullWidth value={form.tags}
            onChange={(e) => setForm({ ...form, tags: e.target.value })}
            placeholder="faq, product, pricing" />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" disabled={!form.title || !form.content || createMutation.isPending}
            onClick={() => createMutation.mutate({
              title: form.title,
              content: form.content,
              tags: form.tags ? form.tags.split(',').map((t) => t.trim()).filter(Boolean) : undefined,
            })}>
            Add Document
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
