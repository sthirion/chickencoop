interface Chicken {
  id?: number;
  name: string;
  breed: string;
  birthYear: number;
  legBandNumber?: number;
  bandColor?: "Blue" | "Green" | "Purple" | "Red" | "Yellow";
  bandLeg?: "LEFT" | "RIGHT";
}

export type { Chicken };
