import { useState, useEffect } from 'react';
import type { Chicken } from '../types/Chicken';
import { chickenApi } from '../services/api';

type SortField = 'name' | 'breed' | 'bandNumber';
type SortDir = 'asc' | 'desc';

interface ChickenListProps {
  onEdit: (chicken: Chicken) => void;
  refresh: boolean;
}

export default function ChickenList({ onEdit, refresh }: ChickenListProps) {
  const [chickens, setChickens] = useState<Chicken[]>([]);
  const [sortField, setSortField] = useState<SortField>('name');
  const [sortDir, setSortDir] = useState<SortDir>('asc');

  const loadChickens = async () => {
    try {
      const data = await chickenApi.getAll();
      setChickens(data);
    } catch (error) {
      console.error('Error loading chickens:', error);
      if (error instanceof Error && error.message.includes('401')) {
        setChickens([]);
      }
    }
  };

  useEffect(() => {
    const fetchData = async () => {
      try {
        const data = await chickenApi.getAll();
        setChickens(data);
      } catch (error) {
        console.error('Error loading chickens:', error);
        if (error instanceof Error && error.message.includes('401')) {
          setChickens([]);
        }
      }
    };
    fetchData();
  }, [refresh]);

  const handleSort = (field: SortField) => {
    if (field === sortField) {
      setSortDir(d => d === 'asc' ? 'desc' : 'asc');
    } else {
      setSortField(field);
      setSortDir('asc');
    }
  };

  const sortIndicator = (field: SortField) =>
    sortField === field ? (sortDir === 'asc' ? ' ▲' : ' ▼') : ' ⇅';

  const sortedChickens = [...chickens].sort((a, b) => {
    let cmp = 0;
    switch (sortField) {
      case 'name':    cmp = a.name.localeCompare(b.name); break;
      case 'breed':   cmp = a.breed.localeCompare(b.breed); break;
      case 'bandNumber': {
        const an = a.legBandNumber ?? Infinity;
        const bn = b.legBandNumber ?? Infinity;
        cmp = an - bn;
        break;
      }
    }
    return sortDir === 'asc' ? cmp : -cmp;
  });

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this chicken?')) {
      try {
        await chickenApi.delete(id);
        loadChickens();
      } catch (error) {
        console.error('Error deleting chicken:', error);
      }
    }
  };

  const calculateAge = (birthYear: number) => new Date().getFullYear() - birthYear;

  return (
    <div className="chicken-list">
      <h2>My Chickens</h2>
      {sortedChickens.length === 0 ? (
        <p>No chickens yet. Add your first chicken!</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th className="sortable" onClick={() => handleSort('name')}>
                Name{sortIndicator('name')}
              </th>
              <th className="sortable" onClick={() => handleSort('bandNumber')}>
                Leg Band{sortIndicator('bandNumber')}
              </th>
              <th className="sortable" onClick={() => handleSort('breed')}>
                Breed{sortIndicator('breed')}
              </th>
              <th>Birth Year</th>
              <th>Age</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {sortedChickens.map((chicken) => (
              <tr key={chicken.id}>
                <td>{chicken.name}</td>
                <td>
                  {chicken.legBandNumber != null
                    ? String(chicken.legBandNumber).padStart(3, '0')
                    : '—'}
                  {chicken.bandColor && ` · ${chicken.bandColor}`}
                  {chicken.bandLeg && ` · ${chicken.bandLeg === 'LEFT' ? 'L' : 'R'}`}
                </td>
                <td>{chicken.breed}</td>
                <td>{chicken.birthYear}</td>
                <td>{calculateAge(chicken.birthYear)} yrs</td>
                <td>
                  <button onClick={() => onEdit(chicken)}>Edit</button>
                  <button onClick={() => handleDelete(chicken.id!)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
