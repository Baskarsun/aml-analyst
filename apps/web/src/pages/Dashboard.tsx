import React from 'react';
import { Box, Typography } from '@mui/material';
import Grid from '@mui/material/Grid';
import { useQuery } from '@tanstack/react-query';
import { Activity, AlertOctagon, Server } from 'lucide-react';
import { MetricCard } from '../components/MetricCard';
import { SystemHUD } from '../components/SystemHUD';
import { RecentTransactions } from '../components/RecentTransactions';

// Mock API Call
const fetchAnalytics = async () => {
  // Simulate network delay
  await new Promise(resolve => setTimeout(resolve, 500));
  return {
    totalProcessed: 12543,
    highRiskAlerts: 42,
    systemStatus: 'OPERATIONAL'
  };
};

export const Dashboard: React.FC = () => {
  const { data } = useQuery({
    queryKey: ['analytics-summary'],
    queryFn: fetchAnalytics,
    refetchInterval: 30000
  });

  return (
    <Box>
      <Box mb={4}>
        <Typography variant="h4" gutterBottom sx={{ fontWeight: 800, letterSpacing: '-0.02em' }}>
          COMMAND CENTER
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Overview of ingestion pipeline and risk detection.
        </Typography>
      </Box>

      <Grid container spacing={3} mb={4}>
        <Grid size={{ xs: 12, md: 4 }}>
          <MetricCard
            title="Total Processed (24h)"
            value={data?.totalProcessed?.toLocaleString() || '-'}
            subValue="+12% from yesterday"
            icon={<Activity />}
            color="#2196f3"
          />
        </Grid>
        <Grid size={{ xs: 12, md: 4 }}>
          <MetricCard
            title="High Risk Alerts"
            value={data?.highRiskAlerts || '-'}
            subValue="Requires immediate triage"
            icon={<AlertOctagon />}
            color="#f44336"
          />
        </Grid>
        <Grid size={{ xs: 12, md: 4 }}>
          <MetricCard
            title="System Status"
            value={data?.systemStatus || '-'}
            subValue="All services nominal"
            icon={<Server />}
            color="#00e676"
          />
        </Grid>
      </Grid>

      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 8 }}>
          <Typography variant="h6" gutterBottom sx={{ fontWeight: 700 }}>
            INFRASTRUCTURE TELEMETRY
          </Typography>
          <SystemHUD />
        </Grid>
        <Grid size={{ xs: 12, md: 4 }}>
           <RecentTransactions />
        </Grid>
      </Grid>
    </Box>
  );
};
