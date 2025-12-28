import React, { useState } from 'react';
import { useParams } from 'react-router-dom';
import { Box, Typography, Container, Grid, Paper, Breadcrumbs, Link } from '@mui/material';
import { GraphWorkspace } from '../../features/investigation/GraphWorkspace';
import { EntityDetailSidebar } from '../../features/investigation/EntityDetailSidebar';
import { Link as RouterLink } from 'react-router-dom';

export const InvestigationView: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const [selectedEntity, setSelectedEntity] = useState<any | null>(null);

  if (!id) return <Typography>No case ID provided.</Typography>;

  return (
    <Container maxWidth="xl" sx={{ mt: 4, mb: 4 }}>
      <Grid container spacing={3}>
        <Grid size={{ xs: 12 }}>
          <Breadcrumbs aria-label="breadcrumb" sx={{ mb: 2 }}>
            <Link component={RouterLink} to="/alerts" underline="hover" color="inherit">
              Alerts
            </Link>
            <Typography color="text.primary">Case {id}</Typography>
          </Breadcrumbs>
          
          <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
            <Typography variant="h4" component="h1">
              Investigation Workspace
            </Typography>
          </Box>
        </Grid>
        
        <Grid size={{ xs: 12, lg: 8 }}>
          <GraphWorkspace 
            entityId={id} 
            onNodeSelect={(data) => setSelectedEntity(data)}
          />
        </Grid>
        
        <Grid size={{ xs: 12, lg: 4 }}>
          <Paper sx={{ p: 3, height: '70vh', overflowY: 'auto' }}>
            <EntityDetailSidebar entity={selectedEntity} caseId={id} />
          </Paper>
        </Grid>
      </Grid>
    </Container>
  );
};
