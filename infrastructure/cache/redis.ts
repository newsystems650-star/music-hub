export class RedisCache {
  private static store = new Map<string, string>();

  static async get(key: string): Promise<string | null> {
    return this.store.get(key) || null;
  }

  static async set(key: string, value: string, ttlSeconds = 3600): Promise<void> {
    this.store.set(key, value);
  }

  static async del(key: string): Promise<void> {
    this.store.delete(key);
  }
}
