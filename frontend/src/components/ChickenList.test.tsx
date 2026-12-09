import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import ChickenList from './ChickenList';
import { chickenApi } from '../services/api';

vi.mock('../services/api');

describe('ChickenList', () => {
  const mockOnEdit = vi.fn();

  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('renders chicken list with data', async () => {
    const mockChickens = [
      { id: 1, name: 'Henrietta', breed: 'Rhode Island Red', birthYear: 2022 },
      { id: 2, name: 'Clucky', breed: 'Leghorn', birthYear: 2023 },
    ];

    vi.mocked(chickenApi.getAll).mockResolvedValue(mockChickens);

    render(<ChickenList onEdit={mockOnEdit} refresh={false} />);

    await waitFor(() => {
      expect(screen.getByText('Henrietta')).toBeInTheDocument();
      expect(screen.getByText('Clucky')).toBeInTheDocument();
    });
  });

  it('renders empty state when no chickens', async () => {
    vi.mocked(chickenApi.getAll).mockResolvedValue([]);

    render(<ChickenList onEdit={mockOnEdit} refresh={false} />);

    await waitFor(() => {
      expect(screen.getByText('No chickens yet. Add your first chicken!')).toBeInTheDocument();
    });
  });

  it('calculates age correctly', async () => {
    const currentYear = new Date().getFullYear();
    const mockChickens = [
      { id: 1, name: 'Henrietta', breed: 'Rhode Island Red', birthYear: currentYear - 3 },
    ];

    vi.mocked(chickenApi.getAll).mockResolvedValue(mockChickens);

    render(<ChickenList onEdit={mockOnEdit} refresh={false} />);

    await waitFor(() => {
      expect(screen.getByText('3 yrs')).toBeInTheDocument();
    });
  });
});
