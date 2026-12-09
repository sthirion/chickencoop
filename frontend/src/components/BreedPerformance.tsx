import { useState, useEffect } from 'react';
import { chickenApi } from '../services/api';
import type { BreedPerformance as BreedPerformanceType } from '../types/BreedPerformance';
import './BreedPerformance.css';

function BreedPerformance() {
  const [performances, setPerformances] = useState<BreedPerformanceType[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const loadBreedPerformance = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await chickenApi.getBreedPerformance();
        setPerformances(data);
      } catch (err) {
        setError('Failed to load breed performance data');
        console.error('Error loading breed performance:', err);
      } finally {
        setLoading(false);
      }
    };

    loadBreedPerformance();
  }, []);

  const getMedalEmoji = (rank: number): string => {
    switch (rank) {
      case 1:
        return '🥇';
      case 2:
        return '🥈';
      case 3:
        return '🥉';
      default:
        return '';
    }
  };

  if (loading) {
    return <div className="breed-performance-container">Loading breed performance data...</div>;
  }

  if (error) {
    return <div className="breed-performance-container error">{error}</div>;
  }

  return (
    <div className="breed-performance-container">
      <h2>🏆 Breed Performance Leaderboard</h2>
      <p className="subtitle">Average eggs per day since first egg laid</p>

      {performances.length === 0 ? (
        <div className="no-data">
          <p>No breed performance data available yet.</p>
          <p>Start tracking eggs to see breed rankings!</p>
        </div>
      ) : (
        <div className="breed-leaderboard">
          <table className="breed-table">
            <thead>
              <tr>
                <th>Rank</th>
                <th>Breed</th>
                <th>Avg Eggs/Day</th>
                <th>Total Eggs</th>
                <th>Chickens</th>
                <th>Days Laying</th>
              </tr>
            </thead>
            <tbody>
              {performances.map((perf) => (
                <tr key={perf.breed} className={`rank-${perf.rank}`}>
                  <td>
                    <span className="rank-display">
                      {getMedalEmoji(perf.rank) || perf.rank}
                    </span>
                  </td>
                  <td className="breed-name">{perf.breed}</td>
                  <td className="avg-eggs">{perf.averageEggsPerDay.toFixed(3)}</td>
                  <td>{perf.totalEggs}</td>
                  <td>{perf.chickenCount}</td>
                  <td>{perf.totalDaysLaying}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default BreedPerformance;
