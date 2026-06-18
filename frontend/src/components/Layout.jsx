import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import {
  Box, Drawer, AppBar, Toolbar, List, ListItem, ListItemButton,
  ListItemIcon, ListItemText, Typography, IconButton, Avatar, Tooltip, Divider,
} from '@mui/material';
import DashboardIcon from '@mui/icons-material/Dashboard';
import ChatIcon from '@mui/icons-material/Chat';
import PeopleIcon from '@mui/icons-material/People';
import ConfirmationNumberIcon from '@mui/icons-material/ConfirmationNumber';
import BarChartIcon from '@mui/icons-material/BarChart';
import SmartToyIcon from '@mui/icons-material/SmartToy';
import MenuBookIcon from '@mui/icons-material/MenuBook';
import ManageAccountsIcon from '@mui/icons-material/ManageAccounts';
import SettingsIcon from '@mui/icons-material/Settings';
import LogoutIcon from '@mui/icons-material/Logout';
import QueueIcon from '@mui/icons-material/Queue';
import HistoryIcon from '@mui/icons-material/History';
import EditNoteIcon from '@mui/icons-material/EditNote';
import { useAuthStore } from '../store/authStore';
import { authApi } from '../api/auth';

const DRAWER_WIDTH = 240;

const navGroups = [
  {
    items: [
      { label: 'Dashboard', icon: <DashboardIcon />, path: '/dashboard' },
      { label: 'Conversations', icon: <ChatIcon />, path: '/conversations' },
      { label: 'Queue', icon: <QueueIcon />, path: '/queue' },
    ],
  },
  {
    label: 'CRM',
    items: [
      { label: 'Customers', icon: <PeopleIcon />, path: '/customers' },
      { label: 'Tickets', icon: <ConfirmationNumberIcon />, path: '/tickets' },
    ],
  },
  {
    label: 'AI',
    items: [
      { label: 'AI Agents', icon: <SmartToyIcon />, path: '/ai-agents' },
      { label: 'Prompts', icon: <EditNoteIcon />, path: '/prompts' },
      { label: 'Knowledge Base', icon: <MenuBookIcon />, path: '/knowledge-base' },
    ],
  },
  {
    label: 'Reports',
    items: [
      { label: 'Analytics', icon: <BarChartIcon />, path: '/analytics' },
      { label: 'Audit Logs', icon: <HistoryIcon />, path: '/audit-logs' },
    ],
  },
  {
    label: 'Admin',
    items: [
      { label: 'Users', icon: <ManageAccountsIcon />, path: '/users' },
      { label: 'Settings', icon: <SettingsIcon />, path: '/settings' },
    ],
  },
];

export default function Layout() {
  const navigate = useNavigate();
  const location = useLocation();
  const { fullName, email, logout } = useAuthStore();

  const handleLogout = async () => {
    try { await authApi.logout(); } finally {
      logout();
      navigate('/login');
    }
  };

  return (
    <Box sx={{ display: 'flex' }}>
      <AppBar position="fixed" sx={{ zIndex: (theme) => theme.zIndex.drawer + 1 }}>
        <Toolbar sx={{ justifyContent: 'space-between' }}>
          <Typography variant="h6" noWrap fontWeight={700}>
            WhatsApp AI Platform
          </Typography>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.85)' }}>
              {fullName || email}
            </Typography>
            <Avatar sx={{ width: 32, height: 32, bgcolor: 'secondary.main', fontSize: 14 }}>
              {(fullName || email || 'U')[0].toUpperCase()}
            </Avatar>
            <Tooltip title="Logout">
              <IconButton color="inherit" onClick={handleLogout} size="small">
                <LogoutIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          </Box>
        </Toolbar>
      </AppBar>

      <Drawer
        variant="permanent"
        sx={{
          width: DRAWER_WIDTH,
          flexShrink: 0,
          '& .MuiDrawer-paper': { width: DRAWER_WIDTH, boxSizing: 'border-box' },
        }}
      >
        <Toolbar />
        <Box sx={{ overflow: 'auto', flex: 1, py: 1 }}>
          {navGroups.map((group, gi) => (
            <Box key={gi}>
              {group.label && (
                <Typography
                  variant="caption"
                  color="text.disabled"
                  sx={{ px: 2.5, pt: gi > 0 ? 1.5 : 0.5, pb: 0.25, display: 'block', textTransform: 'uppercase', letterSpacing: 0.8, fontSize: 10, fontWeight: 600 }}
                >
                  {group.label}
                </Typography>
              )}
              <List dense disablePadding>
                {group.items.map((item) => (
                  <ListItem key={item.path} disablePadding>
                    <ListItemButton
                      selected={location.pathname.startsWith(item.path)}
                      onClick={() => navigate(item.path)}
                      sx={{ borderRadius: 1, mx: 1, my: 0.125, px: 1.5 }}
                    >
                      <ListItemIcon sx={{ minWidth: 36, color: location.pathname.startsWith(item.path) ? 'primary.main' : 'inherit' }}>
                        {item.icon}
                      </ListItemIcon>
                      <ListItemText primary={item.label} primaryTypographyProps={{ fontSize: 13.5 }} />
                    </ListItemButton>
                  </ListItem>
                ))}
              </List>
              {gi < navGroups.length - 1 && <Divider sx={{ mx: 2, mt: 1 }} />}
            </Box>
          ))}
        </Box>
      </Drawer>

      <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
        <Toolbar />
        <Outlet />
      </Box>
    </Box>
  );
}
