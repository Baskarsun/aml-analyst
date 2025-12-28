/**
 * Shared Type Definitions for FRAML Bridge System
 */

export type RiskLevel = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type AlertStatus = 'OPEN' | 'INVESTIGATING' | 'SUPPRESSED' | 'SAR_FILED';

export interface Entity {
  id: string;
  name: string;
  riskScore: number;
  riskLevel: RiskLevel;
  tags: string[];
}

export interface Transaction {
  id: string;
  fromEntityId: string;
  toEntityId: string;
  amount: number;
  currency: string;
  timestamp: string;
  metadata?: Record<string, any>;
}

export interface Alert {
  id: string;
  subjectId: string; // Refers to Entity.id
  reasonCode: string;
  riskScore: number;
  status: AlertStatus;
  suggestedNarrative?: string;
  createdAt: string;
}

export interface ApiError {
  error: {
    code: string;
    message: string;
    details?: Record<string, any>;
    timestamp: string;
    requestId: string;
  };
}

export interface HealthStatus {
  status: 'UP' | 'DOWN';
  services: {
    postgres: 'UP' | 'DOWN';
    neo4j: 'UP' | 'DOWN';
    llm?: 'UP' | 'DOWN';
  };
}
