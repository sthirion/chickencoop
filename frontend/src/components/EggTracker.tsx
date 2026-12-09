import { useState, useEffect } from 'react';
import type { Chicken } from '../types/Chicken';
import type { EggRecord } from '../types/EggRecord';
import { chickenApi, eggRecordApi } from '../services/api';

interface EggTrackerProps {
  refresh: boolean;
}

export default function EggTracker({ refresh }: EggTrackerProps) {
  const [chickens, setChickens] = useState<Chicken[]>([]);
  const [eggRecords, setEggRecords] = useState<EggRecord[]>([]);
  const [selectedChickenId, setSelectedChickenId] = useState<number>(0);
  const [date, setDate] = useState<string>(new Date().toISOString().split('T')[0]);
  const [count, setCount] = useState<number>(1);

  const loadEggRecords = async () => {
    try {
      const data = await eggRecordApi.getAll();
      setEggRecords(data);
    } catch (error) {
      console.error('Error loading egg records:', error);
    }
  };

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [chickensData, recordsData] = await Promise.all([
          chickenApi.getAll(),
          eggRecordApi.getAll()
        ]);
        setChickens(chickensData);
        setEggRecords(recordsData);
        if (chickensData.length > 0 && selectedChickenId === 0) {
          setSelectedChickenId(chickensData[0].id!);
        }
      } catch (error) {
        console.error('Error loading data:', error);
      }
    };
    fetchData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [refresh]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (selectedChickenId === 0) {
      alert('Please select a chicken');
      return;
    }
    try {
      await eggRecordApi.create({
        date,
        count,
        chickenId: selectedChickenId,
      });
      setCount(1);
      loadEggRecords();
    } catch (error) {
      console.error('Error recording eggs:', error);
    }
  };

  const getChickenName = (chickenId: number) => {
    const chicken = chickens.find(c => c.id === chickenId);
    return chicken ? chicken.name : 'Unknown';
  };

  return (
    <div className="egg-tracker">
      <h2>Egg Tracker</h2>
      <form onSubmit={handleSubmit}>
        <div>
          <label htmlFor="chicken">Chicken:</label>
          <select
            id="chicken"
            value={selectedChickenId}
            onChange={(e) => setSelectedChickenId(parseInt(e.target.value))}
          >
            {chickens.length === 0 ? (
              <option value="0">No chickens available</option>
            ) : (
              chickens.map((chicken) => (
                <option key={chicken.id} value={chicken.id}>
                  {chicken.name}
                </option>
              ))
            )}
          </select>
        </div>
        <div>
          <label htmlFor="date">Date:</label>
          <input
            type="date"
            id="date"
            name="date"
            value={date}
            onChange={(e) => setDate(e.target.value)}
            max={new Date().toISOString().split('T')[0]}
            pattern="\d{4}-\d{2}-\d{2}"
            required
          />
        </div>
        <div>
          <label htmlFor="count">Number of Eggs:</label>
          <input
            type="number"
            id="count"
            value={count}
            onChange={(e) => setCount(parseInt(e.target.value))}
            required
            min="0"
            max="2"
          />
        </div>
        <button type="submit" disabled={chickens.length === 0}>Record Eggs</button>
      </form>

      <div className="egg-records">
        <h3>Recent Egg Records</h3>
        {eggRecords.length === 0 ? (
          <p>No egg records yet.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Date</th>
                <th>Chicken</th>
                <th>Eggs</th>
              </tr>
            </thead>
            <tbody>
              {[...eggRecords]
                .sort((a, b) => {
                  const dateCompare = b.date.localeCompare(a.date);
                  if (dateCompare !== 0) return dateCompare;
                  return getChickenName(a.chickenId).localeCompare(getChickenName(b.chickenId));
                })
                .map((record) => (
                <tr key={record.id}>
                  <td>{record.date}</td>
                  <td>{getChickenName(record.chickenId)}</td>
                  <td>{record.count}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
