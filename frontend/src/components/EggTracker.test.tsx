import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import EggTracker from './EggTracker';
import { chickenApi, eggRecordApi } from '../services/api';

vi.mock('../services/api');

describe('EggTracker', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders egg tracker with chickens', async () => {
    const mockChickens = [
      { id: 1, name: 'Henrietta', breed: 'Rhode Island Red', birthYear: 2022 },
    ];
    const mockEggRecords = [
      { id: 1, date: '2025-12-10', count: 2, chickenId: 1 },
    ];

    vi.mocked(chickenApi.getAll).mockResolvedValue(mockChickens);
    vi.mocked(eggRecordApi.getAll).mockResolvedValue(mockEggRecords);

    render(<EggTracker refresh={false} />);

    await waitFor(() => {
      expect(screen.getByText('Egg Tracker')).toBeInTheDocument();
    });
  });

  it('shows no chickens available message when empty', async () => {
    vi.mocked(chickenApi.getAll).mockResolvedValue([]);
    vi.mocked(eggRecordApi.getAll).mockResolvedValue([]);

    render(<EggTracker refresh={false} />);

    await waitFor(() => {
      expect(screen.getByText('No chickens available')).toBeInTheDocument();
    });
  });

  it('displays egg records', async () => {
    const mockChickens = [
      { id: 1, name: 'Henrietta', breed: 'Rhode Island Red', birthYear: 2022 },
    ];
    const mockEggRecords = [
      { id: 1, date: '2025-12-10', count: 2, chickenId: 1 },
    ];

    vi.mocked(chickenApi.getAll).mockResolvedValue(mockChickens);
    vi.mocked(eggRecordApi.getAll).mockResolvedValue(mockEggRecords);

    render(<EggTracker refresh={false} />);

    await waitFor(() => {
      const henriettaElements = screen.getAllByText('Henrietta');
      expect(henriettaElements.length).toBeGreaterThan(0);
      expect(screen.getByText('2')).toBeInTheDocument();
    });
  });

  it('refreshes when refresh prop changes', async () => {
    const mockChickens = [
      { id: 1, name: 'Henrietta', breed: 'Rhode Island Red', birthYear: 2022 },
    ];
    
    vi.mocked(chickenApi.getAll).mockResolvedValue(mockChickens);
    vi.mocked(eggRecordApi.getAll).mockResolvedValue([]);

    const { rerender } = render(<EggTracker refresh={false} />);

    await waitFor(() => {
      expect(chickenApi.getAll).toHaveBeenCalledTimes(1);
    });

    rerender(<EggTracker refresh={true} />);

    await waitFor(() => {
      expect(chickenApi.getAll).toHaveBeenCalledTimes(2);
    });
  });
});
