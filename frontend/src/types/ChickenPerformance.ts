export interface ChickenPerformance {
  chickenId: number;
  chickenName: string;
  totalEggs: number;
  averageEggsPerDay: number;
  daysWithRecords: number;
  dailyEggCounts: { [date: string]: number };
}
