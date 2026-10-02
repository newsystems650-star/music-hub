export interface TrackedError {
  id: string;
  message: string;
  stack?: string;
  context: Record<string, any>;
  timestamp: Date;
}

export class ErrorTracker {
  private static errors: TrackedError[] = [];

  static capture(err: Error, context: Record<string, any> = {}): void {
    const record: TrackedError = {
      id: Math.random().toString(36).substring(2, 9),
      message: err.message,
      stack: err.stack,
      context,
      timestamp: new Date(),
    };
    this.errors.push(record);
    console.error(`[ErrorTracker] Captured ${record.id}: ${err.message}`);
  }

  static getRecentErrors(): TrackedError[] {
    return this.errors.slice(-50);
  }
}
