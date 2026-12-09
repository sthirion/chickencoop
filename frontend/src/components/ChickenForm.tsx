import { useState, useEffect } from 'react';
import type { Chicken } from '../types/Chicken';
import type { Breed } from '../types/Breed';
import { chickenApi, breedApi } from '../services/api';

interface ChickenFormProps {
  chicken: Chicken | null;
  onSave: () => void;
  onCancel: () => void;
}

export default function ChickenForm({ chicken, onSave, onCancel }: ChickenFormProps) {
  const [formData, setFormData] = useState<Chicken>(
    chicken || {
      name: '',
      breed: '',
      birthYear: new Date().getFullYear()
    }
  );
  const [bandNumberInput, setBandNumberInput] = useState(
    chicken?.legBandNumber != null ? String(chicken.legBandNumber).padStart(3, '0') : ''
  );
  const [breeds, setBreeds] = useState<Breed[]>([]);
  const [loadingBreeds, setLoadingBreeds] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchBreeds = async () => {
      try {
        const breedsData = await breedApi.getAll();
        setBreeds(breedsData);
      } catch (error) {
        console.error('Error loading breeds:', error);
      } finally {
        setLoadingBreeds(false);
      }
    };
    
    fetchBreeds();
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      if (chicken?.id) {
        await chickenApi.update(chicken.id, formData);
      } else {
        await chickenApi.create(formData);
      }
      onSave();
    } catch (err) {
      console.error('Error saving chicken:', err);
      setError(err instanceof Error ? err.message : 'Failed to save chicken. Please try again.');
    }
  };

  return (
    <div className="chicken-form">
      <h2>{chicken ? 'Edit Chicken' : 'Add New Chicken'}</h2>
      {error && <p style={{ color: 'red' }}>{error}</p>}
      <form onSubmit={handleSubmit}>
        <div>
          <label htmlFor="name">Name:</label>
          <input
            type="text"
            id="name"
            value={formData.name}
            onChange={(e) => setFormData({ ...formData, name: e.target.value })}
            required
          />
        </div>
        <div>
          <label htmlFor="breed">Breed:</label>
          <select
            id="breed"
            value={formData.breed}
            onChange={(e) => setFormData({ ...formData, breed: e.target.value })}
            required
            disabled={loadingBreeds}
          >
            <option value="">
              {loadingBreeds ? 'Loading breeds...' : 'Select a breed'}
            </option>
            {[...breeds].sort((a, b) => a.name.localeCompare(b.name)).map((breed) => (
              <option key={breed.id} value={breed.name}>
                {breed.name}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="birthYear">Birth Year:</label>
          <input
            type="number"
            id="birthYear"
            value={formData.birthYear}
            onChange={(e) => setFormData({ ...formData, birthYear: parseInt(e.target.value) })}
            required
            min="1900"
            max={new Date().getFullYear()}
          />
        </div>
        <div>
          <label htmlFor="legBandNumber">Leg Band Number:</label>
          <input
            type="text"
            id="legBandNumber"
            value={bandNumberInput}
            onChange={(e) => {
              const digits = e.target.value.replace(/\D/g, '').slice(0, 3);
              setBandNumberInput(digits);
              setFormData({ ...formData, legBandNumber: digits ? parseInt(digits) : undefined });
            }}
            onBlur={() => {
              if (bandNumberInput) {
                setBandNumberInput(bandNumberInput.padStart(3, '0'));
              }
            }}
            placeholder="Optional (e.g. 001)"
            maxLength={3}
          />
        </div>
        <div>
          <label htmlFor="bandColor">Band Color:</label>
          <select
            id="bandColor"
            value={formData.bandColor || ''}
            onChange={(e) => setFormData({ ...formData, bandColor: (e.target.value as Chicken['bandColor']) || undefined })}
          >
            <option value="">Optional — select color</option>
            <option value="Blue">Blue</option>
            <option value="Green">Green</option>
            <option value="Purple">Purple</option>
            <option value="Red">Red</option>
            <option value="Yellow">Yellow</option>
          </select>
        </div>
        <div>
          <label htmlFor="bandLeg">Band Leg:</label>
          <select
            id="bandLeg"
            value={formData.bandLeg || ''}
            onChange={(e) => setFormData({ ...formData, bandLeg: (e.target.value as 'LEFT' | 'RIGHT') || undefined })}
          >
            <option value="">Optional — select leg</option>
            <option value="LEFT">Left</option>
            <option value="RIGHT">Right</option>
          </select>
        </div>
        <div className="form-actions">
          <button type="submit">{chicken ? 'Update' : 'Add'} Chicken</button>
          <button type="button" onClick={onCancel}>Cancel</button>
        </div>
      </form>
    </div>
  );
}
