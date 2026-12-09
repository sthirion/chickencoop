import { useState, useEffect } from 'react';
import type { Breed } from '../types/Breed';
import { breedApi } from '../services/api';
import { authService } from '../services/authService';

export default function BreedManager() {
  const [breeds, setBreeds] = useState<Breed[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [newBreed, setNewBreed] = useState({ name: '', description: '' });
  const [error, setError] = useState<string | null>(null);
  const isAuthenticated = authService.isAuthenticated();

  const loadBreeds = async () => {
    try {
      setLoading(true);
      const data = await breedApi.getAll();
      console.log('Loaded breeds:', data);
      setBreeds(data);
      setError(null);
    } catch (err) {
      console.error('Error loading breeds:', err);
      setError(`Failed to load breeds: ${err instanceof Error ? err.message : 'Unknown error'}`);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadBreeds();
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newBreed.name.trim()) {
      setError('Breed name is required');
      return;
    }

    try {
      await breedApi.create(newBreed);
      setNewBreed({ name: '', description: '' });
      setShowForm(false);
      setError(null);
      await loadBreeds();
    } catch (err) {
      setError('Failed to create breed');
      console.error(err);
    }
  };

  const handleDelete = async (id: number, name: string) => {
    if (!confirm(`Are you sure you want to delete "${name}"?`)) {
      return;
    }

    try {
      await breedApi.delete(id);
      setError(null);
      await loadBreeds();
    } catch (err) {
      setError('Failed to delete breed');
      console.error(err);
    }
  };

  if (loading) return <div className="breed-manager">Loading breeds...</div>;

  return (
    <div className="breed-manager">
      <div className="header">
        <h2>🐔 Manage Breeds</h2>
        {isAuthenticated && (
          <button onClick={() => setShowForm(!showForm)}>
            {showForm ? 'Cancel' : 'Add New Breed'}
          </button>
        )}
      </div>

      {!isAuthenticated && (
        <p className="auth-notice">Please log in to add or remove breeds</p>
      )}

      {error && <div className="error-message">{error}</div>}

      {showForm && isAuthenticated && (
        <form className="breed-form" onSubmit={handleSubmit}>
          <div>
            <label htmlFor="breedName">Breed Name:</label>
            <input
              type="text"
              id="breedName"
              value={newBreed.name}
              onChange={(e) => setNewBreed({ ...newBreed, name: e.target.value })}
              placeholder="e.g., Buff Orpington"
              required
            />
          </div>
          <div>
            <label htmlFor="breedDescription">Description (optional):</label>
            <textarea
              id="breedDescription"
              value={newBreed.description}
              onChange={(e) => setNewBreed({ ...newBreed, description: e.target.value })}
              placeholder="e.g., Large, docile breed with fluffy feathers"
              rows={3}
            />
          </div>
          <button type="submit">Add Breed</button>
        </form>
      )}

      <div className="breed-list">
        <h3>All Breeds ({breeds.length})</h3>
        {breeds.length === 0 ? (
          <p>No breeds available. Add one to get started!</p>
        ) : (
          <ul>
            {[...breeds].sort((a, b) => a.name.localeCompare(b.name)).map((breed) => (
              <li key={breed.id} className="breed-item">
                <div className="breed-info">
                  <strong>{breed.name}</strong>
                  {breed.description && <p>{breed.description}</p>}
                </div>
                {isAuthenticated && (
                  <button
                    className="delete-btn"
                    onClick={() => handleDelete(breed.id, breed.name)}
                    title="Delete breed"
                  >
                    ✕
                  </button>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
