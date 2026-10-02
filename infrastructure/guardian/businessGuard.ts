export class BusinessGuard {
  static validateStreamQuota(currentStreams: number, tierLimit: number): boolean {
    if (currentStreams >= tierLimit) {
      throw new Error(`SaaS quota exceeded: Maximum streams allowed for this tier is ${tierLimit}`);
    }
    return true;
  }

  static validateCopyrightOwnership(ownerEmail: string, currentEmail: string): boolean {
    if (ownerEmail !== currentEmail) {
      throw new Error('Copyright rights mismatch: You do not own the master rights to this track');
    }
    return true;
  }
}
