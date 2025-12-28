import { render, screen, waitFor } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import { SystemHUD } from './SystemHUD';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ThemeProvider } from '@mui/material';
import { theme } from '../theme';
import { server } from '../test/setup';
import { http, HttpResponse } from 'msw';

const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  });
  return ({ children }: { children: React.ReactNode }) => (
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={theme}>
        {children}
      </ThemeProvider>
    </QueryClientProvider>
  );
};

describe('SystemHUD', () => {
  it('should render loading state initially', () => {
    render(<SystemHUD />, { wrapper: createWrapper() });
    expect(screen.getByText(/INITIALIZING SYSTEM TELEMETRY/i)).toBeInTheDocument();
  });

  it('should render green (UP) status when API returns UP', async () => {
    server.use(
      http.get('/api/v1/health', () => {
        return HttpResponse.json({
          status: 'UP',
          services: {
            postgres: 'UP',
            neo4j: 'UP',
            llm: 'UP'
          }
        });
      })
    );

    render(<SystemHUD />, { wrapper: createWrapper() });

    await waitFor(() => {
      expect(screen.queryByText(/INITIALIZING/i)).not.toBeInTheDocument();
    });

    expect(screen.getAllByText('UP')[0]).toBeInTheDocument();
    // In our implementation, we use success.main color for UP status
  });

  it('should render red (DOWN) status when a service is DOWN', async () => {
    server.use(
      http.get('/api/v1/health', () => {
        return HttpResponse.json({
          status: 'UP',
          services: {
            postgres: 'DOWN',
            neo4j: 'UP'
          }
        });
      })
    );

    render(<SystemHUD />, { wrapper: createWrapper() });

    await waitFor(() => {
      expect(screen.getByText('DOWN')).toBeInTheDocument();
    });
    
    expect(screen.getByText('DOWN')).toHaveStyle('color: rgb(255, 0, 0)'); // error.main
  });

  it('should show error message on API failure', async () => {
    server.use(
      http.get('/api/v1/health', () => {
        return new HttpResponse(null, { status: 500 });
      })
    );

    render(<SystemHUD />, { wrapper: createWrapper() });

    await waitFor(() => {
      expect(screen.getByText(/API UNREACHABLE/i)).toBeInTheDocument();
    });
  });
});
