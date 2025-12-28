import React from 'react';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { 
  Box, 
  Drawer, 
  AppBar, 
  Toolbar, 
  List, 
  Typography, 
  Divider, 
  ListItem, 
  ListItemButton, 
  ListItemIcon, 
  ListItemText 
} from '@mui/material';
import { 
  LayoutDashboard, 
  AlertTriangle, 
  Search, 
  Settings, 
  ShieldAlert 
} from 'lucide-react';

const DRAWER_WIDTH = 240;

const MENU_ITEMS = [
  { text: 'Dashboard', icon: <LayoutDashboard size={20} />, path: '/' },
  { text: 'Alert Queue', icon: <AlertTriangle size={20} />, path: '/alerts' },
  { text: 'Investigation', icon: <Search size={20} />, path: '/investigation' },
  { text: 'Settings', icon: <Settings size={20} />, path: '/settings' },
];

export const MainLayout: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();

  return (
    <Box sx={{ display: 'flex' }}>
      <AppBar
        position="fixed"
        sx={{ 
          width: `calc(100% - ${DRAWER_WIDTH}px)`, 
          ml: `${DRAWER_WIDTH}px`,
          bgcolor: 'background.paper',
          color: 'text.primary',
          borderBottom: '1px solid',
          borderColor: 'divider',
          boxShadow: 'none'
        }}
      >
        <Toolbar variant="dense">
          <Typography variant="h6" noWrap component="div" sx={{ fontSize: '1rem', fontWeight: 600 }}>
            FRAML BRIDGE // {MENU_ITEMS.find(item => item.path === location.pathname)?.text.toUpperCase() || 'SYSTEM'}
          </Typography>
        </Toolbar>
      </AppBar>

      <Drawer
        sx={{
          width: DRAWER_WIDTH,
          flexShrink: 0,
          '& .MuiDrawer-paper': {
            width: DRAWER_WIDTH,
            boxSizing: 'border-box',
            bgcolor: '#000000',
            borderRight: '1px solid #333'
          },
        }}
        variant="permanent"
        anchor="left"
      >
        <Toolbar variant="dense" sx={{ px: 2, display: 'flex', alignItems: 'center' }}>
            <ShieldAlert size={24} color="#ffb800" style={{ marginRight: '12px' }} />
            <Typography variant="subtitle1" sx={{ fontWeight: 800, letterSpacing: '-0.02em', color: '#fff' }}>
                FRAML BRIDGE
            </Typography>
        </Toolbar>
        <Divider sx={{ borderColor: '#333' }} />
        <List>
          {MENU_ITEMS.map((item) => (
            <ListItem key={item.text} disablePadding>
              <ListItemButton 
                onClick={() => navigate(item.path)}
                selected={location.pathname === item.path}
                sx={{
                    '&.Mui-selected': {
                        bgcolor: 'rgba(255, 184, 0, 0.15)',
                        borderRight: '3px solid #ffb800',
                        '&:hover': {
                            bgcolor: 'rgba(255, 184, 0, 0.25)',
                        }
                    },
                    '&:hover': {
                        bgcolor: 'rgba(255, 255, 255, 0.05)',
                    }
                }}
              >
                <ListItemIcon sx={{ color: location.pathname === item.path ? '#ffb800' : 'text.secondary', minWidth: 40 }}>
                  {item.icon}
                </ListItemIcon>
                <ListItemText 
                    primary={item.text} 
                    primaryTypographyProps={{ 
                        fontSize: '0.9rem', 
                        fontWeight: location.pathname === item.path ? 600 : 400,
                        color: location.pathname === item.path ? '#ffb800' : 'text.secondary'
                    }} 
                />
              </ListItemButton>
            </ListItem>
          ))}
        </List>
      </Drawer>

      <Box
        component="main"
        sx={{ flexGrow: 1, bgcolor: 'background.default', p: 3, minHeight: '100vh' }}
      >
        <Toolbar variant="dense" /> {/* Spacer for AppBar */}
        <Outlet />
      </Box>
    </Box>
  );
};
