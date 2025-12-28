import React, { useState, useEffect } from 'react';
import { 
  Dialog, 
  DialogTitle, 
  DialogContent, 
  DialogActions, 
  Button, 
  TextField, 
  Typography, 
  Box,
  CircularProgress
} from '@mui/material';
import { apiClient } from '../../api/client';

interface NarrativeDialogProps {
  open: boolean;
  onClose: () => void;
  caseId: string;
}

export const NarrativeDialog: React.FC<NarrativeDialogProps> = ({ open, onClose, caseId }) => {
  const [narrative, setNarrative] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (open && caseId) {
      fetchDraft();
    }
  }, [open, caseId]);

  const fetchDraft = async () => {
    setLoading(true);
    try {
      const response = await apiClient.post(`/api/v1/narratives/draft/${caseId}`);
      setNarrative(response.data.generatedText);
    } catch (error) {
      console.error('Failed to draft narrative:', error);
      setNarrative('Error generating narrative. Please try again or write manually.');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async () => {
    setLoading(true);
    try {
      await apiClient.post('/api/v1/narratives/submit', {
        alertId: caseId,
        finalText: narrative
      });
      alert('SAR Filed Successfully!');
      onClose();
    } catch (error) {
      console.error('Failed to submit SAR:', error);
      alert('Failed to submit SAR. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Dialog open={open} onClose={onClose} maxWidth="md" fullWidth>
      <DialogTitle>Suspicious Activity Report (SAR) Narrative</DialogTitle>
      <DialogContent>
        {loading ? (
          <Box display="flex" flexDirection="column" alignItems="center" p={4}>
            <CircularProgress />
            <Typography variant="body2" sx={{ mt: 2 }}>
              Generating narrative using AI...
            </Typography>
          </Box>
        ) : (
          <TextField
            multiline
            rows={15}
            fullWidth
            variant="outlined"
            value={narrative}
            onChange={(e) => setNarrative(e.target.value)}
            sx={{ mt: 1, fontFamily: 'monospace' }}
          />
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} color="inherit">Cancel</Button>
        <Button onClick={handleSubmit} variant="contained" color="primary" disabled={loading}>
          Submit SAR
        </Button>
      </DialogActions>
    </Dialog>
  );
};
