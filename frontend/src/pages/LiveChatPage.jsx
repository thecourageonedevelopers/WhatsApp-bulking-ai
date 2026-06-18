import { useState, useRef, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Box, Typography, Card, TextField, IconButton, Stack, Chip, Divider,
  CircularProgress, Avatar, Paper, Button,
} from '@mui/material';
import SendIcon from '@mui/icons-material/Send';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import SmartToyIcon from '@mui/icons-material/SmartToy';
import PersonIcon from '@mui/icons-material/Person';
import { conversationsApi } from '../api/conversations';
import { apiClient } from '../api/client';
import dayjs from 'dayjs';

export default function LiveChatPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [newMessage, setNewMessage] = useState('');
  const [sending, setSending] = useState(false);
  const messagesEndRef = useRef(null);

  const { data: conversation } = useQuery({
    queryKey: ['conversation', id],
    queryFn: () => conversationsApi.get(id),
    enabled: !!id,
  });

  const { data: messagesPage, refetch: refetchMessages } = useQuery({
    queryKey: ['messages', id],
    queryFn: () => conversationsApi.getMessages(id, { size: 100 }),
    enabled: !!id,
    refetchInterval: 5000,
  });

  const messages = messagesPage?.content ?? [];

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSend = async () => {
    if (!newMessage.trim() || !id) return;
    setSending(true);
    try {
      await apiClient.post(`/conversations/${id}/messages`, { content: newMessage, messageType: 'text' });
      setNewMessage('');
      refetchMessages();
    } finally {
      setSending(false);
    }
  };

  const handleResolve = async () => {
    if (!id) return;
    await conversationsApi.resolve(id);
    navigate('/conversations');
  };

  return (
    <Box sx={{ height: 'calc(100vh - 128px)', display: 'flex', flexDirection: 'column' }}>
      <Stack direction="row" alignItems="center" mb={2} gap={1}>
        <IconButton onClick={() => navigate('/conversations')}><ArrowBackIcon /></IconButton>
        <Typography variant="h6" fontWeight={600} flex={1}>
          {conversation?.subject || `Conversation #${id?.slice(-6)}`}
        </Typography>
        {conversation?.aiMode && <Chip icon={<SmartToyIcon />} label="AI Mode" color="info" size="small" />}
        <Button variant="outlined" size="small" color="success" onClick={handleResolve}>
          Resolve
        </Button>
      </Stack>

      <Card sx={{ flex: 1, overflow: 'hidden', display: 'flex', flexDirection: 'column' }}>
        <Box sx={{ flex: 1, overflow: 'auto', p: 2 }}>
          {messages.slice().reverse().map((msg) => (
            <Box
              key={msg.id}
              sx={{
                display: 'flex',
                justifyContent: msg.senderType === 'customer' ? 'flex-start' : 'flex-end',
                mb: 1.5,
              }}
            >
              {msg.senderType === 'customer' && (
                <Avatar sx={{ mr: 1, width: 32, height: 32, bgcolor: 'grey.300' }}>
                  <PersonIcon fontSize="small" />
                </Avatar>
              )}
              <Paper
                elevation={0}
                sx={{
                  px: 2, py: 1.5, maxWidth: '70%', borderRadius: 2,
                  bgcolor: msg.senderType === 'customer' ? 'grey.100' : 'primary.main',
                  color: msg.senderType === 'customer' ? 'text.primary' : 'white',
                }}
              >
                <Typography variant="body2">{msg.content}</Typography>
                <Typography variant="caption" sx={{ opacity: 0.7, display: 'block', mt: 0.5 }}>
                  {dayjs(msg.createdAt).format('HH:mm')}
                </Typography>
              </Paper>
              {msg.senderType !== 'customer' && (
                <Avatar sx={{ ml: 1, width: 32, height: 32, bgcolor: 'primary.light' }}>
                  {msg.senderType === 'ai' ? <SmartToyIcon fontSize="small" /> : <PersonIcon fontSize="small" />}
                </Avatar>
              )}
            </Box>
          ))}
          <div ref={messagesEndRef} />
        </Box>

        <Divider />
        <Box sx={{ p: 2, display: 'flex', gap: 1 }}>
          <TextField
            fullWidth size="small" placeholder="Type a message..."
            value={newMessage}
            onChange={(e) => setNewMessage(e.target.value)}
            onKeyDown={(e) => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); handleSend(); } }}
            multiline maxRows={3}
          />
          <IconButton color="primary" onClick={handleSend} disabled={sending || !newMessage.trim()}>
            {sending ? <CircularProgress size={24} /> : <SendIcon />}
          </IconButton>
        </Box>
      </Card>
    </Box>
  );
}
