import React, { useMemo, useCallback } from 'react';
import ReactFlow, { 
  Background, 
  Controls, 
  MiniMap, 
  type Node, 
  type Edge,
  ConnectionLineType,
  type NodeMouseHandler
} from 'reactflow';
import 'reactflow/dist/style.css';
import { Box, Paper, Typography, CircularProgress } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { apiClient } from '../../api/client';
import { CustomNode } from './CustomNode';

interface GraphWorkspaceProps {
  entityId: string;
  onNodeSelect?: (nodeData: any) => void;
}

const nodeTypes = {
  custom: CustomNode,
};

export const GraphWorkspace: React.FC<GraphWorkspaceProps> = ({ entityId, onNodeSelect }) => {
  const { data, isLoading, error } = useQuery({
    queryKey: ['graph', entityId],
    queryFn: async () => {
      const response = await apiClient.get(`/api/v1/entities/${entityId}/graph`);
      return response.data;
    }
  });

  const onNodeClick: NodeMouseHandler = useCallback((_, node) => {
    if (onNodeSelect) {
      onNodeSelect({ id: node.id, ...node.data });
    }
  }, [onNodeSelect]);

  const nodes: Node[] = useMemo(() => {
    if (!data?.nodes) return [];
    return data.nodes.map((n: any) => ({
      id: n.id,
      data: n.data,
      position: n.position || { x: Math.random() * 400, y: Math.random() * 400 },
      type: 'custom',
    }));
  }, [data]);

  const edges: Edge[] = useMemo(() => {
    if (!data?.edges) return [];
    return data.edges.map((e: any) => ({
      id: e.id,
      source: e.source,
      target: e.target,
      label: e.label,
      animated: (e.data?.amount > 5000),
      style: { strokeWidth: e.data?.amount > 5000 ? 3 : 1 },
    }));
  }, [data]);

  if (isLoading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" height="100%">
        <CircularProgress />
      </Box>
    );
  }

  if (error) {
    return (
      <Box p={3}>
        <Typography color="error">Error loading graph data.</Typography>
      </Box>
    );
  }

  return (
    <Paper sx={{ width: '100%', height: '70vh', position: 'relative', overflow: 'hidden' }}>
      <ReactFlow
        nodes={nodes}
        edges={edges}
        nodeTypes={nodeTypes}
        onNodeClick={onNodeClick}
        connectionLineType={ConnectionLineType.SmoothStep}
        fitView
      >
        <Background />
        <Controls />
        <MiniMap />
      </ReactFlow>
    </Paper>
  );
};
