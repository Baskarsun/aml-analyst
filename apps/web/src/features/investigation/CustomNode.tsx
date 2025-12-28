import { memo } from 'react';
import { Handle, Position, type NodeProps } from 'reactflow';
import { Box, Typography, Avatar, Paper } from '@mui/material';
import { User, Building, ShieldAlert, ShieldCheck } from 'lucide-react';

export const CustomNode = memo(({ data, selected }: NodeProps) => {
  const rawScore = typeof data?.riskScore === 'number' ? data.riskScore : Number(data?.riskScore ?? 0);
  const normalized = rawScore > 1 ? rawScore / 100 : rawScore || 0;
  const isHighRisk = normalized >= 0.8;
  const isLowRisk = normalized <= 0.3;

  const getBorderColor = () => {
    if (isHighRisk) return '#f44336'; // Red
    if (isLowRisk) return '#4caf50'; // Green
    return '#2196f3'; // Blue
  };

  const getIcon = () => {
    if (data?.type === 'COMPANY') return <Building size={16} />;
    return <User size={16} />;
  };

  const getRiskIcon = () => {
    if (isHighRisk) return <ShieldAlert size={12} color="#f44336" />;
    if (isLowRisk) return <ShieldCheck size={12} color="#4caf50" />;
    return null;
  };

  return (
    <Paper
      elevation={selected ? 8 : 2}
      sx={{
        p: 1,
        borderRadius: '8px',
        border: `2px solid ${getBorderColor()}`,
        minWidth: '150px',
        background: '#fff',
        boxShadow: selected ? `0 0 10px ${getBorderColor()}` : 'none',
        position: 'relative',
      }}
    >
      <Handle type="target" position={Position.Top} style={{ background: '#555' }} />
      
      <Box display="flex" alignItems="center" gap={1}>
        <Avatar sx={{ width: 24, height: 24, bgcolor: getBorderColor(), fontSize: '12px' }}>
          {getIcon()}
        </Avatar>
        <Box flex={1}>
          <Typography variant="caption" sx={{ fontWeight: 'bold', display: 'block', lineHeight: 1.2 }}>
            {data.label}
          </Typography>
          <Box display="flex" alignItems="center" gap={0.5}>
            <Typography variant="caption" color="text.secondary">
              Score: {(normalized * 100).toFixed(0)}
            </Typography>
            {getRiskIcon()}
          </Box>
        </Box>
      </Box>

      <Handle type="source" position={Position.Bottom} style={{ background: '#555' }} />
    </Paper>
  );
});

CustomNode.displayName = 'CustomNode';
