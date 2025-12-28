import React, { useState } from 'react';
import { 
  Box, 
  Typography, 
  Divider, 
  Chip, 
  List, 
  ListItem, 
  ListItemText, 
  Alert,
  Button,
  Stack,
  TextField
} from '@mui/material';
import { ShieldAlert, User, Building, CheckCircle, FileText } from 'lucide-react';
import { apiClient } from '../../api/client';
import { NarrativeDialog } from '../narrative/NarrativeDialog';

interface EntityDetailSidebarProps {
  entity: any | null;
  caseId: string;
}

export const EntityDetailSidebar: React.FC<EntityDetailSidebarProps> = ({ entity, caseId }) => {
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);
  const [sarOpen, setSarOpen] = useState(false);

  if (!entity) {
    return (
      <Box display="flex" flexDirection="column" alignItems="center" justifyContent="center" height="100%" color="text.secondary">
        <Typography variant="body2">Select an entity in the graph</Typography>
        <Typography variant="caption">to view detailed risk profile</Typography>
      </Box>
    );
  }

  const handleTriage = async (status: string) => {
    setLoading(true);
    try {
      await apiClient.post(`/api/v1/alerts/${caseId}/triage`, {
        status,
        notes
      });
      alert(`Case successfully marked as ${status}`);
    } catch (err) {
      console.error(err);
      alert('Failed to update case status.');
    } finally {
      setLoading(false);
    }
  };

  const rawScore = typeof entity.riskScore === 'number' ? entity.riskScore : Number(entity.riskScore ?? 0);
  const normalized = rawScore > 1 ? rawScore / 100 : rawScore || 0;
  const isHighRisk = normalized >= 0.8;

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="flex-start" mb={2}>
        <Box>
          <Typography variant="h6" sx={{ lineHeight: 1.2 }}>{entity.label}</Typography>
          <Typography variant="caption" color="text.secondary">ID: {entity.id}</Typography>
        </Box>
        <Chip 
          label={entity.type} 
          size="small" 
          icon={entity.type === 'COMPANY' ? <Building size={14} /> : <User size={14} />} 
        />
      </Box>

      {isHighRisk && (
        <Alert severity="error" icon={<ShieldAlert size={20} />} sx={{ mb: 2 }}>
          High Risk Detected: {(normalized * 100).toFixed(0)}%
        </Alert>
      )}

      <Divider sx={{ my: 2 }} />

      <Typography variant="subtitle2" gutterBottom>Risk Profile</Typography>
      <List dense>
        <ListItem disablePadding>
          <ListItemText 
            primary="Risk Status" 
            secondary={entity.status || 'ACTIVE'} 
            primaryTypographyProps={{ variant: 'caption', color: 'text.secondary' }}
          />
        </ListItem>
      </List>

      <Divider sx={{ my: 2 }} />

      <Typography variant="subtitle2" gutterBottom>Behavioral Insights</Typography>
      <Typography variant="body2" color="text.secondary" paragraph>
        Entity shows a deviation from historical transaction amounts. Large movement of funds to unverified offshore counterparties detected.
      </Typography>

      <Box mt={2}>
        <TextField
          fullWidth
          multiline
          rows={3}
          placeholder="Add investigation notes..."
          variant="outlined"
          size="small"
          value={notes}
          onChange={(e) => setNotes(e.target.value)}
          sx={{ mb: 2 }}
        />
        
        <Stack direction="row" spacing={1}>
          <Button 
            variant="contained" 
            color="success" 
            size="small" 
            startIcon={<CheckCircle size={16} />}
            fullWidth
            onClick={() => handleTriage('CLOSED')}
            disabled={loading}
          >
            Dismiss
          </Button>
          <Button 
            variant="contained" 
            color="error" 
            size="small" 
            startIcon={<FileText size={16} />}
            fullWidth
            onClick={() => setSarOpen(true)}
            disabled={loading}
          >
            File SAR
          </Button>
        </Stack>
      </Box>

      <Box mt={4}>
        <Typography variant="subtitle2" gutterBottom>Recent Transactions</Typography>
        <List dense>
          <ListItem divider>
            <ListItemText primary="-$4,500.00" secondary="To: Offshore Ltd" />
          </ListItem>
          <ListItem divider>
            <ListItemText primary="-$1,200.00" secondary="To: Local Groceries" />
          </ListItem>
        </List>
      </Box>
      
      <NarrativeDialog 
        open={sarOpen} 
        onClose={() => setSarOpen(false)} 
        caseId={caseId} 
      />
    </Box>
  );
};
