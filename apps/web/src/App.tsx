import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { MainLayout } from './layout/MainLayout';
import { Dashboard } from './pages/Dashboard';
import { Alerts } from './pages/Alerts';
import { InvestigationView } from './pages/Investigation/InvestigationView';
import { Box, Typography } from '@mui/material';

// Placeholder components
const Placeholder = ({ title }: { title: string }) => (
  <Box>
    <Typography variant="h4" gutterBottom>{title}</Typography>
    <Typography color="text.secondary">Module under construction.</Typography>
  </Box>
);

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<MainLayout />}>
          <Route index element={<Dashboard />} />
          <Route path="alerts" element={<Alerts />} />
          <Route path="investigation" element={<Navigate to="/alerts" replace />} />
          <Route path="investigation/:id" element={<InvestigationView />} />
          <Route path="settings" element={<Placeholder title="System Settings" />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
