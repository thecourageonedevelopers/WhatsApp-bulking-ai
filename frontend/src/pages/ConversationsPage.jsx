import { useState, useRef, useEffect } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import {
  Box, Typography, List, ListItem, ListItemButton, ListItemText,
  Chip, TextField, MenuItem, CircularProgress, Avatar, Stack, Divider,
  Paper, IconButton, Button, Tooltip,
} from '@mui/material';
import SendIcon from '@mui/icons-material/Send';
import SmartToyIcon from '@mui/icons-material/SmartToy';
import PersonIcon from '@mui/icons-material/Person';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import ChatBubbleOutlineIcon from '@mui/icons-material/ChatBubbleOutline';
import { conversationsApi } from '../api/conversations';
import { apiClient } from '../api/client';
import dayjs from 'dayjs';
import relativeTime from 'dayjs/plugin/relativeTime';

dayjs.extend(relativeTime);

const statusColors = { open: 'warning', resolved: 'success', pending: 'default' };
const PANEL_HEIGHT = 'calc(100vh - 140px)';

function ConvList({ selected, onSelect, status, onStatusChange }) {
  const { data, isLoading } = useQuery({
    queryKey: ['conversations', status],
    queryFn: () => conversationsApi.list({ page: 0, size: 40, status: status || undefined }),
    refetchInterval: 10_000,
  });

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', height: PANEL_HEIGHT, borderRight: 1, borderColor: 'divider' }}>
      <Box sx={{ p: 1.5, borderBottom: 1, borderColor: 'divider' }}>
        <TextField
          select size="small" fullWidth value={status}
          onChange={(e) => onStatusChange(e.target.value)} label="Filter"
        >
          <MenuItem value="">All</MenuItem>
          <MenuItem value="open">Open</MenuItem>
          <MenuItem value="resolved">Resolved</MenuItem>
        </TextField>
      </Box>
      <Box sx={{ overflow: 'auto', flex: 1 }}>
        {isLoading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', pt: 4 }}><CircularProgress size={28} /></Box>
        ) : (
          <List disablePadding>
            {data?.content?.map((conv, idx) => (
              <ListItem key={conv.id} disablePadding divider={idx < data.content.length - 1}>
                <ListItemButton
                  selected={selected === conv.id}
                  onClick={() => onSelect(conv)}
                  sx={{ py: 1.5, px: 2 }}
                >
                  <Avatar sx={{ mr: 1.5, width: 36, height: 36, bgcolor: 'primary.light', color: 'primary.main', fontSize: 13, flexShrink: 0 }}>
                    {(conv.customerId || 'C')[0]}
                  </Avatar>
                  <ListItemText
                    primary={
                      <Stack direction="row" alignItems="center" gap={0.75} flexWrap="wrap">
                        <Typography variant="body2" fontWeight={500} noWrap sx={{ maxWidth: 120 }}>
                          {conv.subject || `#${conv.id.slice(-6)}`}
                        </Typography>
                        {conv.aiMode && (
                          <Chip label="AI" size="small" color="info" variant="outlined" sx={{ height: 18, fontSize: 10 }} />
                        )}
                      </Stack>
                    }
                    secondary={
                      <Stack direction="row" justifyContent="space-between" component="span">
                        <Chip label={conv.status} size="small" color={statusColors[conv.status] || 'default'} sx={{ height: 16, fontSize: 10 }} />
                        <Typography variant="caption" color="text.disabled">
                          {conv.lastMessageAt ? dayjs(conv.lastMessageAt).fromNow() : '—'}
                        </Typography>
                      </Stack>
                    }
                    secondaryTypographyProps={{ component: 'div', mt: 0.5 }}
                  />
                </ListItemButton>
              </ListItem>
            ))}
            {!data?.content?.length && (
              <Box sx={{ p: 3, textAlign: 'center' }}>
                <Typography variant="body2" color="text.secondary">No conversations.</Typography>
              </Box>
            )}
          </List>
        )}
      </Box>
    </Box>
  );
}

function ChatPanel({ conversation }) {
  const [newMessage, setNewMessage] = useState('');
  const [sending, setSending] = useState(false);
  const messagesEndRef = useRef(null);
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { data: messagesPage, refetch } = useQuery({
    queryKey: ['messages', conversation?.id],
    queryFn: () => conversationsApi.getMessages(conversation.id, { size: 100 }),
    enabled: !!conversation?.id,
    refetchInterval: 5_000,
  });

  const messages = (messagesPage?.content ?? []).slice().reverse();

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length]);

  const handleSend = async () => {
    if (!newMessage.trim() || !conversation?.id) return;
    setSending(true);
    try {
      await apiClient.post(`/conversations/${conversation.id}/messages`, {
        content: newMessage, messageType: 'text',
      });
      setNewMessage('');
      refetch();
    } finally {
      setSending(false);
    }
  };

  const handleResolve = async () => {
    await conversationsApi.resolve(conversation.id);
    queryClient.invalidateQueries({ queryKey: ['conversations'] });
  };

  const handleTakeover = async () => {
    await apiClient.patch(`/conversations/${conversation.id}/toggle-ai`, { aiMode: false });
    queryClient.invalidateQueries({ queryKey: ['conversation', conversation.id] });
    queryClient.invalidateQueries({ queryKey: ['conversations'] });
  };

  if (!conversation) {
    return (
      <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', height: PANEL_HEIGHT }}>
        <Box sx={{ textAlign: 'center', color: 'text.disabled' }}>
          <ChatBubbleOutlineIcon sx={{ fontSize: 52, mb: 1.5 }} />
          <Typography variant="body1">Select a conversation to view messages</Typography>
        </Box>
      </Box>
    );
  }

  return (
    <Box sx={{ flex: 1, display: 'flex', flexDirection: 'column', height: PANEL_HEIGHT }}>
      <Box sx={{ px: 2, py: 1.5, borderBottom: 1, borderColor: 'divider', display: 'flex', alignItems: 'center', gap: 1 }}>
        <Box sx={{ flex: 1 }}>
          <Typography variant="subtitle1" fontWeight={600}>
            {conversation.subject || `Conversation #${conversation.id.slice(-6)}`}
          </Typography>
          <Stack direction="row" gap={0.75} alignItems="center">
            <Chip label={conversation.status} size="small" color={statusColors[conversation.status] || 'default'} />
            {conversation.aiMode && (
              <Chip icon={<SmartToyIcon sx={{ fontSize: '12px !important' }} />} label="AI Active" size="small" color="info" />
            )}
          </Stack>
        </Box>
        <Stack direction="row" gap={1}>
          {conversation.aiMode && (
            <Tooltip title="Take over from AI">
              <Button size="small" variant="outlined" startIcon={<PersonAddIcon />} onClick={handleTakeover}>
                Take Over
              </Button>
            </Tooltip>
          )}
          <Button size="small" variant="outlined" color="success" startIcon={<CheckCircleIcon />}
            onClick={handleResolve} disabled={conversation.status === 'resolved'}>
            Resolve
          </Button>
          <Button size="small" variant="text" onClick={() => navigate(`/conversations/${conversation.id}`)}>
            Full View
          </Button>
        </Stack>
      </Box>

      <Box sx={{ flex: 1, overflow: 'auto', p: 2 }}>
        {messages.map((msg) => (
          <Box
            key={msg.id}
            sx={{ display: 'flex', justifyContent: msg.senderType === 'customer' ? 'flex-start' : 'flex-end', mb: 1.5 }}
          >
            {msg.senderType === 'customer' && (
              <Avatar sx={{ mr: 1, width: 28, height: 28, bgcolor: 'grey.300', flexShrink: 0 }}>
                <PersonIcon sx={{ fontSize: 16 }} />
              </Avatar>
            )}
            <Paper elevation={0} sx={{
              px: 2, py: 1, maxWidth: '65%', borderRadius: 2,
              bgcolor: msg.senderType === 'customer' ? 'grey.100' : msg.senderType === 'ai' ? '#e8f5e9' : 'primary.main',
              color: msg.senderType === 'agent' ? 'white' : 'text.primary',
            }}>
              {msg.senderType === 'ai' && (
                <Typography variant="caption" color="success.main" sx={{ display: 'block', mb: 0.25, fontWeight: 600 }}>
                  AI Agent
                </Typography>
              )}
              <Typography variant="body2">{msg.content}</Typography>
              <Typography variant="caption" color="text.disabled" sx={{ display: 'block', mt: 0.25 }}>
                {dayjs(msg.createdAt || msg.sentAt).format('HH:mm')}
              </Typography>
            </Paper>
            {msg.senderType !== 'customer' && (
              <Avatar sx={{
                ml: 1, width: 28, height: 28, flexShrink: 0,
                bgcolor: msg.senderType === 'ai' ? 'success.light' : 'primary.light',
              }}>
                {msg.senderType === 'ai'
                  ? <SmartToyIcon sx={{ fontSize: 16 }} />
                  : <PersonIcon sx={{ fontSize: 16 }} />}
              </Avatar>
            )}
          </Box>
        ))}
        <div ref={messagesEndRef} />
      </Box>

      <Divider />
      <Box sx={{ p: 1.5, display: 'flex', gap: 1 }}>
        <TextField
          fullWidth size="small" placeholder="Type a message…"
          value={newMessage} onChange={(e) => setNewMessage(e.target.value)}
          onKeyDown={(e) => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); handleSend(); } }}
          multiline maxRows={3}
          disabled={conversation.status === 'resolved'}
        />
        <IconButton color="primary" onClick={handleSend}
          disabled={sending || !newMessage.trim() || conversation.status === 'resolved'}>
          {sending ? <CircularProgress size={22} /> : <SendIcon />}
        </IconButton>
      </Box>
    </Box>
  );
}

export default function ConversationsPage() {
  const [selectedConv, setSelectedConv] = useState(null);
  const [status, setStatus] = useState('');

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} mb={2}>Conversations</Typography>
      <Box sx={{
        display: 'flex', border: 1, borderColor: 'divider',
        borderRadius: 1, overflow: 'hidden', bgcolor: 'background.paper',
      }}>
        <Box sx={{ width: 300, flexShrink: 0 }}>
          <ConvList
            selected={selectedConv?.id}
            onSelect={setSelectedConv}
            status={status}
            onStatusChange={setStatus}
          />
        </Box>
        <ChatPanel conversation={selectedConv} />
      </Box>
    </Box>
  );
}
