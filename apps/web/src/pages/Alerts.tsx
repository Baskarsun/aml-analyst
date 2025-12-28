import React from 'react';
import { Box, Typography, Paper, Chip } from '@mui/material';
import { DataGrid } from '@mui/x-data-grid';
import type { GridColDef, GridRenderCellParams } from '@mui/x-data-grid';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import type { Alert, AlertStatus } from '@framl/shared-types';

// Mock API Call
const fetchAlerts = async (): Promise<Alert[]> => {
  await new Promise(resolve => setTimeout(resolve, 800));
  
  const statuses: AlertStatus[] = ['OPEN', 'INVESTIGATING', 'SUPPRESSED', 'SAR_FILED'];
  const reasons = ['UNUSUAL_VOLUME', 'STRANGE_BENEFICIARY', 'RAPID_MOVEMENT', 'HIGH_RISK_GEO'];

  return Array.from({ length: 25 }).map((_, i) => ({
    id: `ALT-${1000 + i}`,
    subjectId: `ENT-${2000 + i}`,
    reasonCode: reasons[Math.floor(Math.random() * reasons.length)],
    riskScore: Math.floor(Math.random() * 40) + 60, // Scores 60-100
    status: statuses[Math.floor(Math.random() * 2)], // Mostly OPEN or INVESTIGATING
    createdAt: new Date(Date.now() - Math.random() * 86400000).toISOString(),
    suggestedNarrative: 'AI generated narrative placeholder...'
  }));
};

const getStatusColor = (status: AlertStatus) => {
  switch (status) {
    case 'OPEN': return 'error';
    case 'INVESTIGATING': return 'warning';
    case 'SUPPRESSED': return 'info';
    case 'SAR_FILED': return 'success';
    default: return 'default';
  }
};

export const Alerts: React.FC = () => {
  const navigate = useNavigate();
  const { data: alerts, isLoading } = useQuery({
    queryKey: ['alerts'],
    queryFn: fetchAlerts
  });

  const columns: GridColDef[] = [
    { field: 'id', headerName: 'ID', width: 120 },
    { field: 'subjectId', headerName: 'ENTITY ID', width: 150 },
    { 
        field: 'riskScore', 
        headerName: 'RISK SCORE', 
        width: 120,
        renderCell: (params: GridRenderCellParams) => (
            <Typography 
                fontWeight="bold" 
                color={params.value > 90 ? 'error.main' : 'text.primary'}
            >
                {params.value}
            </Typography>
        )
    },
    { field: 'reasonCode', headerName: 'REASON CODE', width: 200 },
    { 
        field: 'status', 
        headerName: 'STATUS', 
        width: 150,
        renderCell: (params: GridRenderCellParams) => (
            <Chip 
                label={params.value} 
                size="small" 
                color={getStatusColor(params.value as AlertStatus)} 
                variant="outlined"
            />
        )
    },
    { 
        field: 'createdAt', 
        headerName: 'DETECTED AT', 
        width: 200,
        valueGetter: (value: string) => new Date(value).toLocaleString()
    },
  ];

  return (
    <Box>
      <Box mb={4}>
        <Typography variant="h4" gutterBottom sx={{ fontWeight: 800, letterSpacing: '-0.02em' }}>
          ALERT QUEUE
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Prioritized cases requiring manual investigation.
        </Typography>
      </Box>

      <Paper variant="outlined" sx={{ height: 650, width: '100%', bgcolor: 'background.paper' }}>
        <DataGrid
          rows={alerts || []}
          columns={columns}
          loading={isLoading}
          pageSizeOptions={[10, 25, 50]}
          initialState={{
            pagination: { paginationModel: { pageSize: 25 } },
            sorting: { sortModel: [{ field: 'riskScore', sort: 'desc' }] }
          }}
          onRowClick={(params) => navigate(`/investigation/${params.id}`)}
          sx={{
            border: 'none',
            '& .MuiDataGrid-cell:focus': { outline: 'none' },
            '& .MuiDataGrid-row:hover': { cursor: 'pointer' },
            '& .high-risk-row': {
                bgcolor: 'rgba(244, 67, 54, 0.08)',
                '&:hover': {
                    bgcolor: 'rgba(244, 67, 54, 0.12)',
                }
            }
          }}
          getRowClassName={(params) => params.row.riskScore > 90 ? 'high-risk-row' : ''}
        />
      </Paper>
    </Box>
  );
};
