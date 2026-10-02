import { EventEmitter } from 'events';

export interface DomainEvent<T = any> {
  id: string;
  topic: string;
  tenantId: string;
  payload: T;
  timestamp: Date;
}

export class EventBus {
  private static instance: EventBus;
  private emitter = new EventEmitter();

  private constructor() {
    this.emitter.setMaxListeners(100);
  }

  static getInstance(): EventBus {
    if (!EventBus.instance) {
      EventBus.instance = new EventBus();
    }
    return EventBus.instance;
  }

  publish<T>(topic: string, tenantId: string, payload: T): void {
    const event: DomainEvent<T> = {
      id: Math.random().toString(36).substring(2, 12),
      topic,
      tenantId,
      payload,
      timestamp: new Date(),
    };
    this.emitter.emit(topic, event);
  }

  subscribe<T>(topic: string, handler: (event: DomainEvent<T>) => void): void {
    this.emitter.on(topic, handler);
  }
}
