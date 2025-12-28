import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { 
  Card, 
  CardHeader, 
  CardContent, 
  List, 
  ListItem, 
  ListItemText, 
  Typography, 
  Chip, 
  Box,
  Divider
} from '@mui/material';
import type { Transaction } from '@framl/shared-types';

// Mock API Call
const fetchRecentTransactions = async (): Promise<Transaction[]> => {
  // Simulate network delay
  await new Promise(resolve => setTimeout(resolve, 300));
  
  // Generate some dummy data
  const currencies = ['USD', 'EUR', 'GBP'];
  const data: Transaction[] = Array.from({ length: 5 }).map((_, i) => ({
    id: `txn-${Date.now()}-${i}`,
    fromEntityId: `user-${Math.floor(Math.random() * 1000)}`,
    toEntityId: `merchant-${Math.floor(Math.random() * 100)}`,
    amount: parseFloat((Math.random() * 1000).toFixed(2)),
    currency: currencies[Math.floor(Math.random() * currencies.length)],
    timestamp: new Date().toISOString()
  }));
  
  return data;
};

export const RecentTransactions: React.FC = () => {
  const { data: transactions } = useQuery({
    queryKey: ['recent-transactions'],
    queryFn: fetchRecentTransactions,
    refetchInterval: 5000, // Poll every 5 seconds for "live" feel
  });

  return (
    <Card variant="outlined" sx={{ height: '100%' }}>
      <CardHeader 
        title="LIVE TRANSACTION FEED" 
        titleTypographyProps={{ variant: 'subtitle2', fontWeight: 700, letterSpacing: '0.05em' }}
        sx={{ borderBottom: '1px solid', borderColor: 'divider', py: 1.5 }}
      />
      <CardContent sx={{ p: 0, '&:last-child': { pb: 0 } }}>
        <List dense>
          {transactions?.map((tx, index) => (
            <React.Fragment key={tx.id}>
              <ListItem>
                <ListItemText
                  primary={
                    <Box display="flex" justifyContent="space-between" alignItems="center">
                      <Typography variant="body2" fontWeight={600} fontFamily="monospace">
                        {tx.currency} {tx.amount.toFixed(2)}
                      </Typography>
                      <Chip 
                        label="CLEARED" 
                        size="small" 
                        color="success" 
                        variant="outlined" 
                        sx={{ height: 20, fontSize: '0.65rem' }} 
                      />
                    </Box>
                  }
                  secondary={
                    <Box display="flex" justifyContent="space-between" mt={0.5}>
                      <Typography variant="caption" color="text.secondary" noWrap sx={{ maxWidth: '60%' }}>
                        {tx.fromEntityId} → {tx.toEntityId}
                      </Typography>
                      <Typography variant="caption" color="text.secondary">
                        {new Date(tx.timestamp).toLocaleTimeString()}
                      </Typography>
                    </Box>
                  }
                />
              </ListItem>
              {index < transactions.length - 1 && <Divider component="li" />}
            </React.Fragment>
          ))}
          {!transactions && (
            <Box p={2} textAlign="center">
              <Typography variant="caption">Connecting to feed...</Typography>
            </Box>
          )}
        </List>
      </CardContent>
    </Card>
  );
};
