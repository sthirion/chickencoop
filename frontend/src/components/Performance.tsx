import { useState, useEffect } from 'react';
import { eggRecordApi } from '../services/api';
import type { ChickenPerformance } from '../types/ChickenPerformance';
import './Performance.css';

function Performance() {
  const [performances, setPerformances] = useState<ChickenPerformance[]>([]);
  const [loading, setLoading] = useState(true);
  const [selectedMonth, setSelectedMonth] = useState<string>('');
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    // Set default to current month
    const now = new Date();
    const currentMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
    setSelectedMonth(currentMonth);
  }, []);

  useEffect(() => {
    const loadPerformanceData = async () => {
      if (!selectedMonth) return;
      
      try {
        setLoading(true);
        setError(null);
        const data = await eggRecordApi.getPerformance(selectedMonth);
        setPerformances(data);
      } catch (err) {
        setError('Failed to load performance data');
        console.error('Error loading performance:', err);
      } finally {
        setLoading(false);
      }
    };

    loadPerformanceData();
  }, [selectedMonth]);

  const handleMonthChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSelectedMonth(e.target.value);
  };

  const formatDate = (dateStr: string): string => {
    // Parse the date string to avoid timezone issues
    const [year, month, day] = dateStr.split('-').map(Number);
    const date = new Date(year, month - 1, day);
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
  };

  const getDaysInMonth = (yearMonth: string): string[] => {
    const [year, month] = yearMonth.split('-').map(Number);
    // month is 1-based from the input, but Date constructor expects 0-based
    // To get days in month, we use next month (month) with day 0
    const daysInMonth = new Date(year, month, 0).getDate();
    const days: string[] = [];
    for (let day = 1; day <= daysInMonth; day++) {
      days.push(`${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`);
    }
    return days;
  };

  if (loading) {
    return <div className="performance-container">Loading performance data...</div>;
  }

  if (error) {
    return <div className="performance-container error">{error}</div>;
  }

  const daysInMonth = selectedMonth ? getDaysInMonth(selectedMonth) : [];

  return (
    <div className="performance-container">
      <div className="performance-header">
        <h2>🏆 Chicken Performance Leaderboard</h2>
        <div className="month-selector">
          <label htmlFor="month-picker">Select Month: </label>
          <input
            id="month-picker"
            type="month"
            value={selectedMonth}
            onChange={handleMonthChange}
            max={new Date().toISOString().slice(0, 7)}
          />
        </div>
      </div>

      {performances.length === 0 ? (
        <div className="no-data">
          <p>No egg records found for this period.</p>
        </div>
      ) : (
        <>
          <div className="leaderboard">
            <h3>Leaderboard Rankings</h3>
            <table className="leaderboard-table">
              <thead>
                <tr>
                  <th>Rank</th>
                  <th>Chicken</th>
                  <th>Total Eggs</th>
                  <th>Days Active</th>
                  <th>Average per Day</th>
                </tr>
              </thead>
              <tbody>
                {performances.map((perf, index) => (
                  <tr key={perf.chickenId} className={index < 3 ? `top-${index + 1}` : ''}>
                    <td className="rank">
                      {index === 0 && '🥇'}
                      {index === 1 && '🥈'}
                      {index === 2 && '🥉'}
                      {index > 2 && `#${index + 1}`}
                    </td>
                    <td className="chicken-name">{perf.chickenName}</td>
                    <td className="total-eggs">{perf.totalEggs}</td>
                    <td>{perf.daysWithRecords}</td>
                    <td className="average">{perf.averageEggsPerDay.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="daily-breakdown">
            <h3>Daily Breakdown</h3>
            <div className="daily-table-container">
              <table className="daily-table">
                <thead>
                  <tr>
                    <th className="sticky-col">Chicken</th>
                    {daysInMonth.map((date) => (
                      <th key={date} className="date-col">
                        {formatDate(date)}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {performances.map((perf) => (
                    <tr key={perf.chickenId}>
                      <td className="sticky-col chicken-name">{perf.chickenName}</td>
                      {daysInMonth.map((date) => {
                        const count = perf.dailyEggCounts[date];
                        return (
                          <td key={date} className={count ? 'has-eggs' : 'no-eggs'}>
                            {count || '-'}
                          </td>
                        );
                      })}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </div>
  );
}

export default Performance;
