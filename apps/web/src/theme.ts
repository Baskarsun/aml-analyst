import { createTheme } from '@mui/material/styles';

export const theme = createTheme({
  palette: {
    mode: 'dark',
    primary: {
      main: '#ffb800', // Bloomberg-ish Yellow/Amber
    },
    background: {
      default: '#0a0a0a',
      paper: '#141414',
    },
    success: {
      main: '#00ff00',
    },
    error: {
      main: '#ff0000',
    },
    text: {
      primary: '#e0e0e0',
      secondary: '#a0a0a0',
    },
  },
  typography: {
    fontFamily: '"Inter", "Roboto", "Helvetica", "Arial", sans-serif',
    h6: {
      fontSize: '1rem',
      fontWeight: 600,
      textTransform: 'uppercase',
      letterSpacing: '0.05em',
    },
    body2: {
      fontFamily: '"JetBrains Mono", "Fira Code", monospace',
      fontSize: '0.875rem',
    },
  },
  components: {
    MuiCard: {
      styleOverrides: {
        root: {
          border: '1px solid #333',
          borderRadius: 0,
        },
      },
    },
  },
});
