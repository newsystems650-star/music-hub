import { AsyncLocalStorage } from 'async_hooks';

export interface TenantContextData {
  tenantId: string;
  userId?: string;
  role?: string;
  tier?: 'COMMUNITY_FREE' | 'PRO_CREATOR' | 'ENTERPRISE_STUDIO';
}

const asyncLocalStorage = new AsyncLocalStorage<TenantContextData>();

export class TenantContext {
  static run<R>(context: TenantContextData, fn: () => R): R {
    return asyncLocalStorage.run(context, fn);
  }

  static get(): TenantContextData {
    const store = asyncLocalStorage.getStore();
    if (!store) {
      throw new Error('TenantContext not found in active execution scope');
    }
    return store;
  }

  static getTenantId(): string {
    return this.get().tenantId;
  }
}
