import React from 'react';
import { useQuery } from '@tanstack/react-query';
import axios from 'axios';
import { 
  Box, 
  Card, 
  CardContent, 
  Typography, 
  Grid,
  CircularProgress,
  Alert,
  AlertTitle
} from '@mui/material';
import { 
  Activity, 
  Database, 
  Share2, 
  Cpu, 
  AlertTriangle 
} from 'lucide-react';
import type { HealthStatus } from '@framl/shared-types';

const fetchHealth = async (): Promise<HealthStatus> => {
  const { data } = await axios.get<HealthStatus>('/api/v1/health');
  return data;
};

const StatusIcon = ({ status }: { status: 'UP' | 'DOWN' | undefined }) => {
  const color = status === 'UP' ? 'success.main' : 'error.main';
  return (
    <Box
      sx={{
        width: 12,
        height: 12,
        borderRadius: '50%',
        bgcolor: color,
        boxShadow: status === 'UP' ? '0 0 8px #00ff00' : '0 0 8px #ff0000',
        mr: 1,
      }}
    />
  );
};

export const SystemHUD: React.FC = () => {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['health-status'],
    queryFn: fetchHealth,
    refetchInterval: 10000, // Poll every 10 seconds
  });
  if (isLoading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" height="200px">
        <CircularProgress color="primary" size={24} />
        <Typography variant="body2" sx={{ ml: 2 }}>INITIALIZING SYSTEM TELEMETRY...</Typography>
      </Box>
    );
  }

  if (isError) {
    return (
      <Alert severity="error" variant="outlined" icon={<AlertTriangle />}>
        <AlertTitle>API UNREACHABLE</AlertTitle>
        The management console cannot establish a connection to the Spring Boot API.
        Check infrastructure status or network connectivity.
      </Alert>
    );
  }

  const services = [
    { name: 'API GATEWAY', status: data?.status, icon: <Activity size={18} /> },
    { name: 'POSTGRESQL (SoR)', status: data?.services?.postgres, icon: <Database size={18} /> },
    { name: 'NEO4J (GRAPH)', status: data?.services?.neo4j, icon: <Share2 size={18} /> },
    { name: 'LLM ENGINE', status: data?.services?.llm || 'UP', icon: <Cpu size={18} /> },
  ];

  return (
    <Box sx={{ p: 2, border: '1px solid #333', bgcolor: '#050505' }}>
      <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center' }}>
        SYSTEM CONNECTIVITY HUD
      </Typography>
      
      <Grid container spacing={1}>
        {services.map((service) => (
          <Grid size={{ xs: 12, sm: 6, md: 3 }} key={service.name}>
            <Card variant="outlined">
              <CardContent sx={{ p: '12px !important' }}>
                <Box display="flex" justifyContent="space-between" alignItems="center">
                  <Box display="flex" alignItems="center">
                    <Box sx={{ mr: 1, color: 'primary.main' }}>{service.icon}</Box>
                    <Typography variant="caption" sx={{ fontWeight: 'bold' }}>
                      {service.name}
                    </Typography>
                  </Box>
                  <Box display="flex" alignItems="center">
                    <StatusIcon status={service.status} />
                    <Typography 
                      variant="body2" 
                      sx={{ 
                        color: service.status === 'UP' ? 'success.main' : 'error.main',
                        fontWeight: 'bold'
                      }}
                    >
                      {service.status || 'UNKNOWN'}
                    </Typography>
                  </Box>
                </Box>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
      
      <Box mt={2} display="flex" justifyContent="flex-end">
        <Typography variant="caption" color="text.secondary">
          POLLING INTERVAL: 10S | LAST UPDATED: {new Date().toLocaleTimeString()}
        </Typography>
      </Box>
    </Box>
  );
};
