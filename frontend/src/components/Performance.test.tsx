import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor, fireEvent } from '@testing-library/react';
import Performance from './Performance';
import { eggRecordApi } from '../services/api';
import type { ChickenPerformance } from '../types/ChickenPerformance';

vi.mock('../services/api', () => ({
  eggRecordApi: {
    getPerformance: vi.fn(),
  },
}));

describe('Performance Component', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('displays performance data correctly', async () => {
    const mockData = [
      {
        chickenId: 1,
        chickenName: 'Betsy',
        totalEggs: 10,
        averageEggsPerDay: 0.32,
        daysWithRecords: 10,
        dailyEggCounts: {
          '2025-12-01': 1,
          '2025-12-02': 1,
          '2025-12-03': 1,
        },
      },
    ];

    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue(mockData);

    render(<Performance />);

    // Wait for loading to finish
    await waitFor(() => {
      expect(screen.queryByText(/Loading/i)).not.toBeInTheDocument();
    }, { timeout: 10000 });
    
    expect(screen.getAllByText('Betsy').length).toBeGreaterThan(0);
    expect(screen.getAllByText('10').length).toBeGreaterThan(0);
  });

  it('calculates days in month correctly for December', async () => {
    const mockData = [
      {
        chickenId: 1,
        chickenName: 'Test',
        totalEggs: 31,
        averageEggsPerDay: 1.0,
        daysWithRecords: 31,
        dailyEggCounts: {},
      },
    ];

    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue(mockData);

    render(<Performance />);

    await waitFor(() => {
      expect(screen.queryByText(/Loading/i)).not.toBeInTheDocument();
    }, { timeout: 10000 });
    
    // Change month picker to December 2025
    const monthPicker = screen.getByLabelText(/Select Month/i);
    fireEvent.change(monthPicker, { target: { value: '2025-12' } });
    
    await waitFor(() => {
      // Should show December dates (Dec 1 through Dec 31)
      expect(screen.getByText('Dec 1')).toBeInTheDocument();
      expect(screen.getByText('Dec 31')).toBeInTheDocument();
    });
    
    // Should NOT show November dates
    expect(screen.queryByText(/Nov 30/)).not.toBeInTheDocument();
  });

  it('formats dates correctly without timezone issues', async () => {
    // Bug fix test: Ensure "2025-12-30" displays as "Dec 30", not "Nov 30"
    const mockData = [
      {
        chickenId: 1,
        chickenName: 'Test',
        totalEggs: 1,
        averageEggsPerDay: 0.03,
        daysWithRecords: 1,
        dailyEggCounts: {
          '2025-12-30': 1,
        },
      },
    ];

    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue(mockData);

    render(<Performance />);

    await waitFor(() => {
      expect(screen.queryByText(/Loading/i)).not.toBeInTheDocument();
    }, { timeout: 10000 });
    
    // Change month picker to December 2025
    const monthPicker = screen.getByLabelText(/Select Month/i);
    fireEvent.change(monthPicker, { target: { value: '2025-12' } });
    
    await waitFor(() => {
      // The date header should say "Dec 30", not "Nov 30"
      const dateHeaders = screen.getAllByText(/Dec 30/);
      expect(dateHeaders.length).toBeGreaterThan(0);
    });
    
    // Make sure November is not in the headers
    expect(screen.queryByText(/Nov 30/)).not.toBeInTheDocument();
  });

  it('displays leaderboard with correct ranking', async () => {
    const mockData = [
      {
        chickenId: 1,
        chickenName: 'Winner',
        totalEggs: 30,
        averageEggsPerDay: 1.0,
        daysWithRecords: 30,
        dailyEggCounts: {},
      },
      {
        chickenId: 2,
        chickenName: 'Second Place',
        totalEggs: 20,
        averageEggsPerDay: 0.67,
        daysWithRecords: 20,
        dailyEggCounts: {},
      },
      {
        chickenId: 3,
        chickenName: 'Third Place',
        totalEggs: 10,
        averageEggsPerDay: 0.33,
        daysWithRecords: 10,
        dailyEggCounts: {},
      },
    ];

    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue(mockData);

    render(<Performance />);

    await waitFor(() => {
      expect(screen.queryByText(/Loading/i)).not.toBeInTheDocument();
    }, { timeout: 10000 });
    
    // Check that medals are shown for top 3
    expect(screen.getByText('🥇')).toBeInTheDocument();
    expect(screen.getByText('🥈')).toBeInTheDocument();
    expect(screen.getByText('🥉')).toBeInTheDocument();
  });

  it('shows daily breakdown with correct egg counts', async () => {
    const mockData = [
      {
        chickenId: 1,
        chickenName: 'Betsy',
        totalEggs: 3,
        averageEggsPerDay: 0.1,
        daysWithRecords: 3,
        dailyEggCounts: {
          '2025-12-01': 1,
          '2025-12-02': 0, // Explicitly 0
          '2025-12-03': 2,
        },
      },
    ];

    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue(mockData);

    render(<Performance />);

    await waitFor(() => {
      expect(screen.queryByText(/Loading/i)).not.toBeInTheDocument();
    }, { timeout: 10000 });
    
    // Change month picker to December 2025
    const monthPicker = screen.getByLabelText(/Select Month/i);
    fireEvent.change(monthPicker, { target: { value: '2025-12' } });
    
    await waitFor(() => {
      // Check that eggs are shown for days with eggs
      const cells = screen.getAllByRole('cell');
      const eggCell = cells.find((cell: HTMLElement) => cell.textContent === '2');
      expect(eggCell).toBeInTheDocument();
    });
    
    // Check that "-" is shown for days without eggs
    const cells = screen.getAllByRole('cell');
    const noCells = cells.filter((cell: HTMLElement) => cell.textContent === '-');
    expect(noCells.length).toBeGreaterThan(0);
  });

  it('handles empty data gracefully', async () => {
    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue([]);

    render(<Performance />);

    await waitFor(() => expect(screen.getByText('No egg records found for this period.')).toBeInTheDocument(), { timeout: 10000 });
  });

  it('displays error message on API failure', async () => {
    vi.mocked(eggRecordApi.getPerformance).mockRejectedValue(new Error('API Error'));

    render(<Performance />);

    await waitFor(() => expect(screen.getByText('Failed to load performance data')).toBeInTheDocument(), { timeout: 10000 });
  });

  it('defaults to current month', async () => {
    const mockData: ChickenPerformance[] = [];
    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue(mockData);

    render(<Performance />);

    await waitFor(() => {
      const monthPicker = screen.getByLabelText('Select Month:') as HTMLInputElement;
      expect(monthPicker.value).toMatch(/\d{4}-\d{2}/);
    }, { timeout: 10000 });
  });

  it('displays days active correctly', async () => {
    // Bug test: Days active should show total days since first egg ever
    const mockData = [
      {
        chickenId: 1,
        chickenName: 'Betsy',
        totalEggs: 10,
        averageEggsPerDay: 0.32,
        daysWithRecords: 40, // Started in November, now in December
        dailyEggCounts: {},
      },
    ];

    vi.mocked(eggRecordApi.getPerformance).mockResolvedValue(mockData);

    render(<Performance />);

    await waitFor(() => {
      expect(screen.queryByText(/Loading/i)).not.toBeInTheDocument();
    }, { timeout: 10000 });
    
    expect(screen.getAllByText('40').length).toBeGreaterThan(0);
  });
});
