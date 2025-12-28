import '@testing-library/jest-dom';
import { setupServer } from 'msw/node';
import { beforeAll, afterEach, afterAll } from 'vitest';

export const server = setupServer(
  // Handlers will be added in individual tests
);

beforeAll(() => server.listen());
afterEach(() => server.resetHandlers());
afterAll(() => server.close());


beforeAll(() => server.listen());
afterEach(() => server.resetHandlers());
afterAll(() => server.close());
